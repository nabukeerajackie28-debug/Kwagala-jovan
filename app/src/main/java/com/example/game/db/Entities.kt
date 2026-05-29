package com.example.game.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_stats")
data class PlayerStats(
    @PrimaryKey val id: Int = 1,
    val name: String = "Slick",
    val style: String = "Street Punk", // "Street Punk", "Formal Executive", "Mafia Suit", "Cyber Rider"
    val health: Int = 100,
    val energy: Int = 100,
    val cash: Int = 500,
    val bankCash: Int = 1000,
    val respect: Int = 0,
    val wantedLevel: Int = 0, // 0 to 5 Stars
    val currentDay: Int = 1,
    val currentLocation: String = "Safehouse", // "Downtown", "Safehouse", "Underworld", "Casino", "GunStore", "CarGarage"
    val selectedVehicleId: String? = null,
    val selectedWeaponId: String? = null,
    val armor: Int = 0,
    val activeJobTitle: String = "Unemployed"
)

@Entity(tableName = "owned_vehicles")
data class OwnedVehicle(
    @PrimaryKey val id: String,
    val name: String,
    val category: String, // "Supercar", "Muscle", "Sport", "Motorbike"
    val cost: Int,
    val speedLevel: Int = 1, // Max 5
    val handlingLevel: Int = 1, // Max 5
    val armorLevel: Int = 1, // Max 5
    val hasNos: Boolean = false,
    val customPlate: String = "SCORPION",
    val isOwned: Boolean = false
)

@Entity(tableName = "weapons")
data class Weapon(
    @PrimaryKey val id: String,
    val name: String,
    val cost: Int,
    val damage: Int,
    val isOwned: Boolean = false,
    val ammo: Int = 0
)

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val message: String,
    val type: String // "money", "crime", "job", "system", "casino", "cop"
)
