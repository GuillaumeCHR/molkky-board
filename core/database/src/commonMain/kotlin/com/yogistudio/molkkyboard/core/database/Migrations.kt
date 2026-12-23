package com.yogistudio.molkkyboard.core.database

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * 1 → 2 : la table `game_player` (noms des joueurs d'une partie) a été ajoutée au J4 sans changer la version.
 * Une base du J3 ne l'a pas (plantage au lancement constaté sur téléphone) ; une base plus récente l'a déjà :
 * `IF NOT EXISTS` couvre les deux cas.
 */
val MIGRATION_1_2 =
    object : Migration(1, 2) {
        override fun migrate(connection: SQLiteConnection) {
            connection.execSQL(
                "CREATE TABLE IF NOT EXISTS `game_player` (`gameId` TEXT NOT NULL, `playerId` TEXT NOT NULL, " +
                    "`name` TEXT NOT NULL, `profileId` TEXT, PRIMARY KEY(`gameId`, `playerId`), " +
                    "FOREIGN KEY(`gameId`) REFERENCES `game`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
            )
        }
    }

/**
 * 3 → 4 : préparation des parties à plusieurs téléphones (A1, 2026-10-28) : origine de la partie et téléphone auteur
 * de chaque événement. Ajouts de colonnes seulement ; les parties existantes restent « locales ».
 */
val MIGRATION_3_4 =
    object : Migration(3, 4) {
        override fun migrate(connection: SQLiteConnection) {
            connection.execSQL("ALTER TABLE `game` ADD COLUMN `origin` TEXT NOT NULL DEFAULT 'LOCAL'")
            connection.execSQL("ALTER TABLE `game_event` ADD COLUMN `authorDevice` TEXT")
            connection.execSQL("ALTER TABLE `molkkout_throw` ADD COLUMN `authorDevice` TEXT")
        }
    }

/** 2 → 3 : lancers du Mölkkout (J5). */
val MIGRATION_2_3 =
    object : Migration(2, 3) {
        override fun migrate(connection: SQLiteConnection) {
            connection.execSQL(
                "CREATE TABLE IF NOT EXISTS `molkkout_throw` (`gameId` TEXT NOT NULL, `seq` INTEGER NOT NULL, " +
                    "`payloadJson` TEXT NOT NULL, PRIMARY KEY(`gameId`, `seq`), " +
                    "FOREIGN KEY(`gameId`) REFERENCES `game`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
            )
        }
    }
