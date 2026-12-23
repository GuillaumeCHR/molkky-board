package com.yogistudio.molkkyboard.core.data.di

import android.content.Context

/**
 * L'`Application` qui détient le graphe de dépendances (Metro). Les composants qu'Android crée lui-même (activité,
 * service) y lisent ce dont ils ont besoin, au lieu d'une injection de champs.
 */
interface AppGraphOwner {
    val appGraph: Any
}

/** Le graphe de l'app vu sous l'interface [T] qu'un module lui contribue (`@ContributesTo(AppScope::class)`). */
inline fun <reified T : Any> Context.appGraph(): T = (applicationContext as AppGraphOwner).appGraph as T
