package com.example.game.db

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class GameRepository(private val gameDao: GameDao) {

    val playerStats: Flow<PlayerStats?> = gameDao.getPlayerStatsFlow()
    val vehicles: Flow<List<OwnedVehicle>> = gameDao.getVehiclesFlow()
    val weapons: Flow<List<Weapon>> = gameDao.getWeaponsFlow()
    val logs: Flow<List<ActivityLog>> = gameDao.getLogsFlow()

    suspend fun initializeGameIfNeeded() {
        val existingStats = gameDao.getPlayerStatsDirect()
        if (existingStats == null) {
            // First time initialization
            val defaultStats = PlayerStats(
                name = "Slick",
                style = "Street Punk",
                cash = 500,
                bankCash = 1000,
                health = 100,
                energy = 100,
                respect = 0,
                wantedLevel = 0,
                currentDay = 1,
                currentLocation = "Safehouse",
                activeJobTitle = "Unemployed"
            )
            gameDao.insertOrUpdatePlayerStats(defaultStats)

            // Seed Vehicles
            val defaultVehicles = listOf(
                OwnedVehicle("muscle_stallion", "Stallion Muscle", "Muscle", 4000, speedLevel = 2, handlingLevel = 2, armorLevel = 2),
                OwnedVehicle("sport_sentinel", "Sentinel XS", "Sport", 9500, speedLevel = 3, handlingLevel = 3, armorLevel = 2),
                OwnedVehicle("bike_bati", "Bati 801 Bike", "Motorbike", 15000, speedLevel = 4, handlingLevel = 2, armorLevel = 1),
                OwnedVehicle("super_cheetah", "Cheetah X-Type", "Supercar", 45000, speedLevel = 5, handlingLevel = 4, armorLevel = 3),
                OwnedVehicle("armored_crawler", "Scorpion Crawler", "Supercar", 120000, speedLevel = 3, handlingLevel = 3, armorLevel = 5)
            )
            gameDao.insertVehicles(defaultVehicles)

            // Seed Weapons
            val defaultWeapons = listOf(
                Weapon("melee_crowbar", "Rusty Crowbar", 50, damage = 10, isOwned = true, ammo = 1),
                Weapon("gun_pistol", "Heavy Pistol", 450, damage = 25, isOwned = false, ammo = 50),
                Weapon("gun_smg", "Compact SMG", 1800, damage = 40, isOwned = false, ammo = 120),
                Weapon("gun_rifle", "Assault Rifle", 7500, damage = 65, isOwned = false, ammo = 200),
                Weapon("gun_rpg", "Scorpion RPG", 24000, damage = 100, isOwned = false, ammo = 5)
            )
            gameDao.insertWeapons(defaultWeapons)

            // Seed First Log
            gameDao.insertLog(ActivityLog(message = "Arrived at Scorpion City safehouse. Time to make a name for yourself.", type = "system"))
        }
    }

    suspend fun updatePlayerStats(stats: PlayerStats) {
        gameDao.insertOrUpdatePlayerStats(stats)
    }

    suspend fun getPlayerStatsDirect(): PlayerStats? {
        return gameDao.getPlayerStatsDirect()
    }

    suspend fun updateVehicle(vehicle: OwnedVehicle) {
        gameDao.insertVehicle(vehicle)
    }

    suspend fun updateWeapon(weapon: Weapon) {
        gameDao.insertWeapon(weapon)
    }

    suspend fun addLog(message: String, type: String) {
        gameDao.insertLog(ActivityLog(message = message, type = type))
    }

    suspend fun clearAllLogs() {
        gameDao.clearLogs()
    }
}
