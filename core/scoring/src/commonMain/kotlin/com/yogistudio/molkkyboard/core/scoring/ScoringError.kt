package com.yogistudio.molkkyboard.core.scoring

enum class ScoringError {
    // Création d'une manche
    NOT_ENOUGH_TEAMS,
    EMPTY_TEAM,
    PLAYER_IN_MULTIPLE_TEAMS,
    DUPLICATE_TEAM,
    INVALID_CONFIG,

    /** Mode de jeu inconnu de cette version de l'app (ou version de ses règles plus récente). */
    UNKNOWN_MODE,

    // Événements
    SET_FINISHED,
    NOT_YOUR_TURN,
    UNKNOWN_TEAM,
    UNKNOWN_PLAYER,
    INVALID_PIN,
    DUPLICATE_PIN,
    INVALID_POINTS,

    /** Le mode exige la saisie des quilles touchées : le pavé rapide est refusé. */
    INPUT_NOT_ALLOWED,
    INVALID_EVENT,
    NOT_BETWEEN_ROUNDS,
    NOTHING_TO_UNDO,
    UNKNOWN_EVENT,
    CORRECTION_INVALIDATES_LOG,
}
