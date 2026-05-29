package com.example.game.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM player_stats WHERE id = 1 LIMIT 1")
    fun getPlayerStatsFlow(): Flow<PlayerStats?>

    @Query("SELECT * FROM player_stats WHERE id = 1 LIMIT 1")
    suspend fun getPlayerStatsDirect(): PlayerStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdatePlayerStats(stats: PlayerStats)

    @Query("SELECT * FROM owned_vehicles")
    fun getVehiclesFlow(): Flow<List<OwnedVehicle>>

    @Query("SELECT * FROM owned_vehicles WHERE id = :id LIMIT 1")
    suspend fun getVehicleById(id: String): OwnedVehicle?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicles(vehicles: List<OwnedVehicle>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicle(vehicle: OwnedVehicle)

    @Query("SELECT * FROM weapons")
    fun getWeaponsFlow(): Flow<List<Weapon>>

    @Query("SELECT * FROM weapons WHERE id = :id LIMIT 1")
    suspend fun getWeaponById(id: String): Weapon?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeapons(weapons: List<Weapon>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeapon(weapon: Weapon)

    @Query("SELECT * FROM activity_logs ORDER BY timestamp DESC LIMIT 30")
    fun getLogsFlow(): Flow<List<ActivityLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ActivityLog)

    @Query("DELETE FROM activity_logs")
    suspend fun clearLogs()
}
