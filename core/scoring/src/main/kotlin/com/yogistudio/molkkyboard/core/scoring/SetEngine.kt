package com.yogistudio.molkkyboard.core.scoring

import com.yogistudio.molkkyboard.core.model.EndCondition
import com.yogistudio.molkkyboard.core.model.TeamId
import com.yogistudio.molkkyboard.core.model.startScoreFor
import com.yogistudio.molkkyboard.core.model.targetFor

/**
 * Contrôle de saisie (avant d'ajouter un événement au journal) : en plus des règles de [reduce], le joueur qui
 * saisit un lancer ou une faute ([Throw.by], [Fault.by]) doit être le lanceur attendu. Au rejeu, ce contrôle
 * n'est pas fait : un lancer appartient au lanceur de sa position dans le journal.
 */
fun checkInput(state: SetState, event: PlayEvent): ScoringError? {
    val by =
        when (event) {
            is Throw -> event.by
            is Fault -> event.by.takeIf { event.kind != FaultKind.WRONG_PLAYER }
            else -> null
        }
    val current = state.currentTeam
    val error =
        when {
            by == null || current == null -> null
            state.teams.none { by in it.players } -> ScoringError.UNKNOWN_PLAYER
            by != current.nextPlayer -> ScoringError.NOT_YOUR_TURN
            else -> null
        }
    return error ?: reduce(state, event).errorOrNull()
}

/** Applique un événement de jeu. Fonction pure : l'état reçu n'est jamais modifié. */
fun reduce(state: SetState, event: PlayEvent): Outcome<SetState> {
    if (state.status != SetStatus.IN_PROGRESS) return Outcome.Err(ScoringError.SET_FINISHED)
    state.mode.checkEvent(state, event)?.let { return Outcome.Err(it) }
    val outcome =
        when (event) {
            is Throw -> applyThrow(state, event)
            is Fault -> applyFault(state, event)
            is WrongTeam -> applyWrongTeam(state, event)
            is Abandon -> Outcome.Ok(state.copy(status = SetStatus.ABANDONED, turn = null))
            is AddPlayer -> applyAddPlayer(state, event)
            is RemovePlayer -> applyRemovePlayer(state, event)
            is Reorder -> applyReorder(state, event)
            is Draw -> state.mode.applyDraw(state, event)
        }
    return outcome.flatMap { Outcome.Ok(it.withRound()) }
}

private fun applyThrow(state: SetState, event: Throw): Outcome<SetState> {
    state.checkResult(event.result)?.let { return Outcome.Err(it) }
    val thrower = state.currentTeam!!.consumeTurn()
    return Outcome.Ok(
        state
            .settle(state.mode.applyThrow(state, thrower, event.result), thrower.id)
            .decide()
            .nextTurn(),
    )
}

/**
 * Applique les équipes renvoyées par le mode après un lancer de [thrower] : les nouvelles éliminations sont
 * enregistrées (le lanceur d'abord, puis dans l'ordre de passage), puis la victoire du lanceur ou la fin de manche
 * s'il ne reste qu'une équipe en lice.
 */
private fun SetState.settle(teams: List<TeamState>, thrower: TeamId): SetState {
    val wasEliminated =
        this.teams
            .filter { it.eliminated }
            .map { it.id }
            .toSet()
    val eliminated =
        teams
            .filter { it.eliminated && it.id !in wasEliminated }
            .sortedBy { if (it.id == thrower) 0 else 1 }
            .map { it.id }
    val next = copy(teams = teams, eliminationOrder = eliminationOrder + eliminated)
    val team = next.team(thrower)!!
    return if (team.active && mode.hasWon(config, team)) next.reachTarget(thrower) else next.finishIfOneLeft()
}

private fun applyFault(state: SetState, event: Fault): Outcome<SetState> {
    val current = state.currentTeam!!
    if (event.kind == FaultKind.WRONG_PLAYER) {
        // Mauvais joueur : le fautif doit être un coéquipier ; on avance comme si le bon joueur avait lancé.
        val by = event.by ?: return Outcome.Err(ScoringError.INVALID_EVENT)
        if (by !in current.players) return Outcome.Err(ScoringError.UNKNOWN_PLAYER)
    }
    val penalized = state.mode.afterFault(state.config, current.consumeTurn(), event.kind)
    return Outcome.Ok(state.withFault(penalized).decide().nextTurn())
}

private fun applyWrongTeam(state: SetState, event: WrongTeam): Outcome<SetState> {
    val team = state.team(event.team) ?: return Outcome.Err(ScoringError.UNKNOWN_TEAM)
    val error =
        when {
            event.team == state.turn || !team.active -> ScoringError.INVALID_EVENT
            event.player !in team.players -> ScoringError.UNKNOWN_PLAYER
            else -> state.checkResult(event.result)
        }
    if (error != null) return Outcome.Err(error)
    // Points annulés, règle des 37 appliquée tout de suite, lancer perdu au prochain tour régulier.
    val updated = state.mode.afterFault(state.config, team, kind = null).copy(pendingForfeit = team.pendingForfeit + 1)
    return Outcome.Ok(state.replace(updated))
}

private fun applyAddPlayer(state: SetState, event: AddPlayer): Outcome<SetState> {
    if (state.teams.any { event.player in it.players }) return Outcome.Err(ScoringError.PLAYER_IN_MULTIPLE_TEAMS)
    val existing = state.team(event.team)
    if (existing != null) {
        if (existing.eliminated || existing.finishedRank != null) return Outcome.Err(ScoringError.INVALID_EVENT)
        val turns = if (existing.left) state.turnsOnArrival(existing.id) else existing.turns
        val rejoined = existing.copy(players = existing.players + event.player, left = false, turns = turns)
        return Outcome.Ok(state.replace(rejoined).copy(departureOrder = state.departureOrder - existing.id))
    }
    // Nouvelle équipe en fin d'ordre : elle lancera à la fin du tour en cours.
    val newcomer =
        TeamState(
            id = event.team,
            players = listOf(event.player),
            score = state.config.startScoreFor(event.team).coerceIn(0, state.config.targetFor(event.team) - 1),
            turns = state.round - 1,
            modeState = state.mode.initialState(state.config),
        )
    return Outcome.Ok(state.copy(teams = state.teams + newcomer))
}

/**
 * Tours joués attribués à une équipe partie qui revient : si sa place dans l'ordre vient après l'équipe au
 * tour, elle lance encore dans le tour en cours ; sinon sa place est déjà passée et elle attend le suivant.
 */
private fun SetState.turnsOnArrival(id: TeamId): Int {
    val index = teams.indexOfFirst { it.id == id }
    val current = teams.indexOfFirst { it.id == turn }
    return if (index > current) round - 1 else round
}

private fun applyRemovePlayer(state: SetState, event: RemovePlayer): Outcome<SetState> {
    val team = state.teams.firstOrNull { event.player in it.players } ?: return Outcome.Err(ScoringError.UNKNOWN_PLAYER)
    // Une équipe éliminée ou déjà classée garde sa place : un départ n'y change rien.
    if (!team.active) return Outcome.Err(ScoringError.INVALID_EVENT)
    val index = team.players.indexOf(event.player)
    val players = team.players - event.player
    if (players.isNotEmpty()) {
        // Le prochain lanceur reste le même, sauf si c'est lui qui part : on passe au suivant de la rotation.
        val next =
            when {
                index < team.nextPlayerIdx -> team.nextPlayerIdx - 1
                else -> team.nextPlayerIdx % players.size
            }
        return Outcome.Ok(state.replace(team.copy(players = players, nextPlayerIdx = next)))
    }
    // Plus personne : l'équipe est partie, classée en dernier ; si c'était son tour, il passe.
    val departed =
        state
            .replace(team.copy(players = players, nextPlayerIdx = 0, left = true))
            .copy(departureOrder = state.departureOrder + team.id)
            .finishIfOneLeft()
    return Outcome.Ok(if (state.turn == team.id) departed.nextTurn() else departed)
}

private fun applyReorder(state: SetState, event: Reorder): Outcome<SetState> {
    val sameTeams = event.teams.size == state.teams.size && event.teams.toSet() == state.teams.map { it.id }.toSet()
    val samePlayers =
        event.players.all { (id, players) ->
            val team = state.team(id)
            team != null && players.size == team.players.size && players.toSet() == team.players.toSet()
        }
    val error =
        when {
            !sameTeams || !samePlayers -> ScoringError.INVALID_EVENT
            !state.betweenRounds -> ScoringError.NOT_BETWEEN_ROUNDS
            else -> null
        }
    if (error != null) return Outcome.Err(error)
    val reordered =
        event.teams.map { id ->
            val team = state.team(id)!!
            event.players[id]?.let { team.copy(players = it, nextPlayerIdx = 0) } ?: team
        }
    return Outcome.Ok(state.copy(teams = reordered, turn = reordered.first { it.active }.id))
}

private fun SetState.replace(team: TeamState): SetState = copy(teams = teams.map { if (it.id == team.id) team else it })

/** Une faute est un raté, ou un simple lancer perdu si `faultsCountAsMiss` est désactivé. */
private fun SetState.withFault(
    team: TeamState,
): SetState = if (config.faultsCountAsMiss) withMiss(team) else replace(team)

/** Ajoute un raté à [team] (dont le tour est déjà consommé) et applique la sanction éventuelle. */
private fun SetState.withMiss(team: TeamState): SetState {
    val updated = mode.afterMiss(config, team)
    if (!updated.eliminated) return replace(updated)
    return replace(updated).copy(eliminationOrder = eliminationOrder + team.id).finishIfOneLeft()
}

/** L'équipe [id] vient d'atteindre sa cible (le passage au tour suivant est fait par l'appelant). */
private fun SetState.reachTarget(id: TeamId): SetState =
    when (config.endCondition) {
        EndCondition.FirstToTarget -> {
            finish(listOf(id))
        }

        EndCondition.PlayForPlaces -> {
            val rank = teams.count { it.finishedRank != null } + 1
            replace(team(id)!!.copy(finishedRank = rank)).finishIfOneLeft()
        }
    }

/** Fin de manche décidée par le mode (duel mölkkout : fin des lancers sans égalité). */
private fun SetState.decide(): SetState {
    if (status != SetStatus.IN_PROGRESS) return this
    return mode.decidedWinner(this)?.let { finish(listOf(it)) } ?: this
}

/** S'il ne reste qu'une équipe en lice, elle prend la place suivante et la manche se termine. */
private fun SetState.finishIfOneLeft(): SetState {
    val active = teams.filter { it.active }
    if (active.size > 1) return this
    val placed = teams.filter { it.finishedRank != null }.sortedBy { it.finishedRank }.map { it.id }
    return finish(placed + active.map { it.id })
}

/**
 * Termine la manche. Classement : [leaders], puis les équipes restantes selon le critère du mode (score
 * décroissant en classique ; à égalité, ordre de passage), puis les éliminées (de la dernière à la première), puis
 * les parties (idem).
 */
private fun SetState.finish(leaders: List<TeamId>): SetState {
    val others =
        teams
            .filter { it.id !in leaders && !it.eliminated && !it.left }
            .sortedWith(mode.ranking)
            .map { it.id }
    return copy(
        status = SetStatus.FINISHED,
        turn = null,
        ranking = leaders + others + eliminationOrder.reversed() + departureOrder.reversed(),
    )
}

/**
 * Passe à la prochaine équipe en lice. Une équipe qui doit un lancer perdu (faute « mauvaise équipe »)
 * le perd automatiquement à son tour : ces lancers dérivés ne sont jamais stockés dans le journal.
 */
private fun SetState.nextTurn(): SetState {
    if (status != SetStatus.IN_PROGRESS) return this
    mode.nextTeam(this)?.let { return copy(turn = it) }
    val from = teams.indexOfFirst { it.id == turn }
    val next = (1..teams.size).map { teams[(from + it) % teams.size] }.first { it.active }
    val moved = copy(turn = next.id)
    if (next.pendingForfeit == 0) return moved
    val forfeited = next.consumeTurn().copy(pendingForfeit = next.pendingForfeit - 1)
    return moved.withFault(forfeited).nextTurn()
}
