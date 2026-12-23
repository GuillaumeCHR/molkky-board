package com.yogistudio.molkkyboard.core.data.di

import com.yogistudio.molkkyboard.core.data.BackupRepository
import com.yogistudio.molkkyboard.core.data.DataStoreSettingsRepository
import com.yogistudio.molkkyboard.core.data.GameRepository
import com.yogistudio.molkkyboard.core.data.IdGenerator
import com.yogistudio.molkkyboard.core.data.JournalStatsRepository
import com.yogistudio.molkkyboard.core.data.PlayerRepository
import com.yogistudio.molkkyboard.core.data.RoomBackupRepository
import com.yogistudio.molkkyboard.core.data.RoomGameRepository
import com.yogistudio.molkkyboard.core.data.RoomPlayerRepository
import com.yogistudio.molkkyboard.core.data.SettingsRepository
import com.yogistudio.molkkyboard.core.data.StatsRepository
import com.yogistudio.molkkyboard.core.data.TimeSource
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import java.util.UUID

@ContributesTo(AppScope::class)
interface DataModule {
    @Binds
    val RoomGameRepository.gameRepository: GameRepository

    @Binds
    val RoomPlayerRepository.playerRepository: PlayerRepository

    @Binds
    val JournalStatsRepository.statsRepository: StatsRepository

    @Binds
    val RoomBackupRepository.backupRepository: BackupRepository

    @Binds
    val DataStoreSettingsRepository.settingsRepository: SettingsRepository

    @Provides
    fun timeSource(): TimeSource = TimeSource { System.currentTimeMillis() }

    @Provides
    fun idGenerator(): IdGenerator = IdGenerator { UUID.randomUUID().toString() }
}
