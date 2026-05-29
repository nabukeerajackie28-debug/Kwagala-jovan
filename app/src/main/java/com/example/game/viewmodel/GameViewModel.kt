package com.example.game.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.db.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: GameRepository

    val playerStats: StateFlow<PlayerStats?>
    val vehicles: StateFlow<List<OwnedVehicle>>
    val weapons: StateFlow<List<Weapon>>
    val logs: StateFlow<List<ActivityLog>>

    // UI state states
    private val _notification = MutableStateFlow<NotificationData?>(null)
    val notification: StateFlow<NotificationData?> = _notification.asStateFlow()

    // --- Blackjack States ---
    private val _bjState = MutableStateFlow<BlackjackState>(BlackjackState())
    val bjState: StateFlow<BlackjackState> = _bjState.asStateFlow()

    // --- Race Mini-game States ---
    private val _raceState = MutableStateFlow<RaceState>(RaceState())
    val raceState: StateFlow<RaceState> = _raceState.asStateFlow()

    // --- Safecracking/Hacking Mini-game States ---
    private val _hackState = MutableStateFlow<HackState>(HackState())
    val hackState: StateFlow<HackState> = _hackState.asStateFlow()

    // Active Mission info (if playing one)
    private val _activeMission = MutableStateFlow<MissionData?>(null)
    val activeMission: StateFlow<MissionData?> = _activeMission.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = GameRepository(database.gameDao())

        playerStats = repository.playerStats.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

        vehicles = repository.vehicles.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        weapons = repository.weapons.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        logs = repository.logs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed data
        viewModelScope.launch {
            repository.initializeGameIfNeeded()
        }
    }

    // --- HUD Utilities ---
    fun postNotification(message: String, type: String = "info") {
        viewModelScope.launch {
            _notification.value = NotificationData(message, type)
            delay(2500)
            if (_notification.value?.message == message) {
                _notification.value = null
            }
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            repository.clearAllLogs()
        }
    }

    // --- Location Travel ---
    fun travelTo(location: String) {
        val stats = playerStats.value ?: return
        if (stats.currentLocation == location) return

        if (stats.energy < 10) {
            postNotification("Not enough energy to travel!", "warning")
            return
        }

        viewModelScope.launch {
            val updated = stats.copy(
                currentLocation = location,
                energy = (stats.energy - 8).coerceAtLeast(0)
            )
            repository.updatePlayerStats(updated)
            repository.addLog("Navigated to ${location}. Spent 8 energy.", "system")
            postNotification("Arrived at $location", "success")
        }
    }

    // --- Styling Player Suit ---
    fun buyStyle(styleName: String, price: Int) {
        val stats = playerStats.value ?: return
        if (stats.cash < price) {
            postNotification("Insufficent cash to buy custom outfit!", "warning")
            return
        }
        viewModelScope.launch {
            val updated = stats.copy(
                style = styleName,
                cash = stats.cash - price
            )
            repository.updatePlayerStats(updated)
            repository.addLog("Purchased custom outfit: $styleName for $$price", "purchases")
            postNotification("Equipped styling: $styleName", "success")
        }
    }

    // --- Safehouse Sleep ---
    fun sleepAndSave() {
        val stats = playerStats.value ?: return
        viewModelScope.launch {
            val interest = (stats.bankCash * 0.05).toInt()
            val updated = stats.copy(
                health = 100,
                energy = 100,
                currentDay = stats.currentDay + 1,
                bankCash = stats.bankCash + interest,
                wantedLevel = (stats.wantedLevel - 1).coerceAtLeast(0)
            )
            repository.updatePlayerStats(updated)
            repository.addLog("Deep sleep at Safehouse. Restored stats to full. Advanced to Day ${updated.currentDay}. Received bank deposit interest of $$interest.", "system")
            postNotification("Rested & Progress Saved. Cops lost track!", "success")
        }
    }

    // --- Bank Functions ---
    fun depositToBank(amount: Int) {
        val stats = playerStats.value ?: return
        if (stats.cash < amount) {
            postNotification("You don't have that much physical cash!", "warning")
            return
        }
        viewModelScope.launch {
            val updated = stats.copy(
                cash = stats.cash - amount,
                bankCash = stats.bankCash + amount
            )
            repository.updatePlayerStats(updated)
            repository.addLog("Deposited $$amount in Maze Bank. Safe from mugging.", "money")
            postNotification("Deposited $$amount", "success")
        }
    }

    fun withdrawFromBank(amount: Int) {
        val stats = playerStats.value ?: return
        if (stats.bankCash < amount) {
            postNotification("Insufficient bank balance!", "warning")
            return
        }
        viewModelScope.launch {
            val updated = stats.copy(
                cash = stats.cash + amount,
                bankCash = stats.bankCash - amount
            )
            repository.updatePlayerStats(updated)
            repository.addLog("Withdrew $$amount from ATM.", "money")
            postNotification("Withdrew $$amount", "success")
        }
    }

    // --- Vehicle Handling ---
    fun purchaseVehicle(vehicle: OwnedVehicle) {
        val stats = playerStats.value ?: return
        if (stats.cash < vehicle.cost) {
            postNotification("You need more cash to buy ${vehicle.name}", "warning")
            return
        }
        viewModelScope.launch {
            val updatedStats = stats.copy(
                cash = stats.cash - vehicle.cost,
                selectedVehicleId = vehicle.id
            )
            val updatedVehicle = vehicle.copy(isOwned = true)
            repository.updatePlayerStats(updatedStats)
            repository.updateVehicle(updatedVehicle)
            repository.addLog("Bought custom customized ${vehicle.name} for $$${vehicle.cost}!", "purchases")
            postNotification("Bought ${vehicle.name}!", "success")
        }
    }

    fun selectVehicle(vehicleId: String) {
        val stats = playerStats.value ?: return
        viewModelScope.launch {
            val updated = stats.copy(selectedVehicleId = vehicleId)
            repository.updatePlayerStats(updated)
            postNotification("Equipped vehicle!", "success")
        }
    }

    fun upgradeVehicleStats(vehicle: OwnedVehicle, type: String, price: Int) {
        val stats = playerStats.value ?: return
        if (stats.cash < price) {
            postNotification("Insufficient cash for tuning upgrade", "warning")
            return
        }
        viewModelScope.launch {
            val upgradedVehicle = when (type) {
                "speed" -> vehicle.copy(speedLevel = (vehicle.speedLevel + 1).coerceAtMost(5))
                "handling" -> vehicle.copy(handlingLevel = (vehicle.handlingLevel + 1).coerceAtMost(5))
                "armor" -> vehicle.copy(armorLevel = (vehicle.armorLevel + 1).coerceAtMost(5))
                "nos" -> vehicle.copy(hasNos = true)
                else -> vehicle
            }
            val updatedStats = stats.copy(cash = stats.cash - price)
            repository.updatePlayerStats(updatedStats)
            repository.updateVehicle(upgradedVehicle)
            repository.addLog("Upgraded ${vehicle.name} $type tuning. Cost $$price", "purchases")
            postNotification("Upgraded vehicle $type!", "success")
        }
    }

    fun customizePlate(vehicle: OwnedVehicle, rawPlate: String, price: Int = 200) {
        val stats = playerStats.value ?: return
        if (stats.cash < price) {
            postNotification("Insufficient cash for custom plates", "warning")
            return
        }
        val plate = rawPlate.uppercase().take(8)
        viewModelScope.launch {
            val upgradedVehicle = vehicle.copy(customPlate = plate)
            val updatedStats = stats.copy(cash = stats.cash - price)
            repository.updatePlayerStats(updatedStats)
            repository.updateVehicle(upgradedVehicle)
            repository.addLog("Configured custom license plates '$plate' on ${vehicle.name}.", "purchases")
            postNotification("Custom Plates: $plate", "success")
        }
    }

    // --- Weapons & Weapon Ammu-Nation Shop ---
    fun purchaseWeapon(weapon: Weapon) {
        val stats = playerStats.value ?: return
        if (stats.cash < weapon.cost) {
            postNotification("Need more bills to buy ${weapon.name}!", "warning")
            return
        }
        viewModelScope.launch {
            val updatedStats = stats.copy(
                cash = stats.cash - weapon.cost,
                selectedWeaponId = weapon.id
            )
            val updatedWeapon = weapon.copy(isOwned = true, ammo = weapon.ammo + 100)
            repository.updatePlayerStats(updatedStats)
            repository.updateWeapon(updatedWeapon)
            repository.addLog("Armed with ${weapon.name} for $$${weapon.cost}!", "purchases")
            postNotification("Equipped ${weapon.name}!", "success")
        }
    }

    fun purchaseAmmo(weaponId: String, cost: Int = 150) {
        val stats = playerStats.value ?: return
        if (stats.cash < cost) {
            postNotification("Not enough cash!", "warning")
            return
        }
        viewModelScope.launch {
            val weapon = weapons.value.find { it.id == weaponId } ?: return@launch
            val updatedWeapon = weapon.copy(ammo = weapon.ammo + 80)
            val updatedStats = stats.copy(cash = stats.cash - cost)
            repository.updatePlayerStats(updatedStats)
            repository.updateWeapon(updatedWeapon)
            postNotification("Refilled ammo +80 for ${weapon.name}", "success")
        }
    }

    fun selectWeapon(weaponId: String) {
        val stats = playerStats.value ?: return
        viewModelScope.launch {
            val updated = stats.copy(selectedWeaponId = weaponId)
            repository.updatePlayerStats(updated)
            postNotification("Selected Weapon!", "success")
        }
    }

    fun purchaseBodyArmor(cost: Int = 300) {
        val stats = playerStats.value ?: return
        if (stats.cash < cost) {
            postNotification("Need $$cost for full body armor!", "warning")
            return
        }
        viewModelScope.launch {
            val updated = stats.copy(
                cash = stats.cash - cost,
                armor = 100
            )
            repository.updatePlayerStats(updated)
            repository.addLog("Fitted Kevlar lightweight body armor.", "purchases")
            postNotification("Kevlar armor fitted!", "success")
        }
    }

    // --- Gym/Health Boosts ---
    fun gymTraining(cost: Int = 120) {
        val stats = playerStats.value ?: return
        if (stats.cash < cost) {
            postNotification("Not enough cash!", "warning")
            return
        }
        if (stats.energy < 25) {
            postNotification("Need at least 25 energy to pump weight!", "warning")
            return
        }
        viewModelScope.launch {
            val updated = stats.copy(
                cash = stats.cash - cost,
                energy = stats.energy - 25,
                respect = stats.respect + 20,
                health = (stats.health + 15).coerceAtMost(100)
            )
            repository.updatePlayerStats(updated)
            repository.addLog("Heavy training at Downtown Gym. Health +15, Respect +20.", "job")
            postNotification("Completed Workout!", "success")
        }
    }

    fun eatFastFood(cost: Int = 30) {
        val stats = playerStats.value ?: return
        if (stats.cash < cost) {
            postNotification("No coins for Cluckin' Bell!", "warning")
            return
        }
        viewModelScope.launch {
            val updated = stats.copy(
                cash = stats.cash - cost,
                health = (stats.health + 25).coerceAtMost(100),
                energy = (stats.energy + 35).coerceAtMost(100)
            )
            repository.updatePlayerStats(updated)
            repository.addLog("Ate a Double Cluck at Cluckin' Bell Burger Diner. Heeled Stats.", "system")
            postNotification("Ate Burger Combo!", "success")
        }
    }

    // --- Legal Jobs of Scorpion City ---
    fun runLegalJob(job: JobDefinition) {
        val stats = playerStats.value ?: return
        if (stats.energy < job.energyCost) {
            postNotification("Exhausted! Rest or sleep to regain energy.", "warning")
            return
        }
        if (stats.respect < job.respectRequired) {
            postNotification("You need ${job.respectRequired} Respect for this professional role!", "warning")
            return
        }
        if (job.styleRequired != null && stats.style != job.styleRequired) {
            postNotification("You must buy the outfit style '${job.styleRequired}' to work here!", "warning")
            return
        }

        viewModelScope.launch {
            // Check police encounter (lower chance if wanted level is higher)
            val isBusted = stats.wantedLevel > 0 && Random.nextInt(100) < (stats.wantedLevel * 15)
            if (isBusted) {
                confrontPolice(stats, "While working as ${job.title}, street spotters notified the SWAT.")
                return@launch
            }

            val fineCut = Random.nextInt(job.payMin, job.payMax + 1)
            val updated = stats.copy(
                energy = stats.energy - job.energyCost,
                cash = stats.cash + fineCut,
                respect = stats.respect + job.respectGain,
                activeJobTitle = job.title
            )
            repository.updatePlayerStats(updated)
            repository.addLog("Completed shifts as a ${job.title}. Unearned salary: +$$fineCut, +${job.respectGain} street cred.", "job")
            postNotification("Work complete: +$$fineCut", "success")
        }
    }

    // --- Underworld/Illegal Missions ---
    fun startCampaignMission(mission: MissionData) {
        val stats = playerStats.value ?: return
        if (stats.energy < mission.energyCost) {
            postNotification("Need ${mission.energyCost} to start heist operation!", "warning")
            return
        }
        if (stats.respect < mission.respectRequired) {
            postNotification("Tony 'The Scorpion' doesn't trust you. Reach ${mission.respectRequired} respect!", "warning")
            return
        }

        _activeMission.value = mission

        // Initialize corresponding mini-games
        when (mission.miniGameType) {
            "race" -> {
                initRaceGame()
            }
            "hack" -> {
                initHackGame(dials = if (mission.id == "heist_federal") 4 else 3)
            }
            else -> {
                // Direct instant luck-based heist
            }
        }
    }

    fun exitMission() {
        _activeMission.value = null
    }

    fun completeActiveMissionDirectly() {
        val mission = _activeMission.value ?: return
        val stats = playerStats.value ?: return
        _activeMission.value = null

        viewModelScope.launch {
            // Check weapon benefit
            val hasArmedWeapon = stats.selectedWeaponId != null
            val weaponBonus = if (hasArmedWeapon) 15 else 0
            val armorBonus = if (stats.armor > 0) 20 else 0
            val totalSuccessChance = (mission.baseSuccessRate + weaponBonus + armorBonus).coerceAtMost(98)

            val r = Random.nextInt(100)
            if (r < totalSuccessChance) {
                // SUCCESS
                val pCash = Random.nextInt(mission.payMin, mission.payMax + 1)
                val armorDamage = Random.nextInt(15, 30)
                val newWanted = (stats.wantedLevel + mission.wantedGain).coerceAtMost(5)
                val updated = stats.copy(
                    cash = stats.cash + pCash,
                    respect = stats.respect + mission.respectGain,
                    energy = (stats.energy - mission.energyCost).coerceAtLeast(0),
                    wantedLevel = newWanted,
                    armor = (stats.armor - armorDamage).coerceAtLeast(0)
                )
                repository.updatePlayerStats(updated)
                repository.addLog("Mission SUCCESSFUL: ${mission.title}. Splitted shares: +$$pCash. Heat increased to $newWanted Stars.", "crime")
                postNotification("Mission Succeeded! +$$pCash", "success")
            } else {
                // FAIL / Police chase!
                val rawHealthDamage = Random.nextInt(20, 45)
                val (newHealth, newArmor) = applyDamage(stats.health, stats.armor, rawHealthDamage)
                val newWanted = (stats.wantedLevel + 2).coerceAtMost(5)

                val updatedStats = stats.copy(
                    health = newHealth,
                    armor = newArmor,
                    energy = (stats.energy - mission.energyCost / 2).coerceAtLeast(0),
                    wantedLevel = newWanted
                )
                repository.updatePlayerStats(updatedStats)
                repository.addLog("Mission FAILED: ${mission.title}. Suffered injuries. Alert status spiked or tactical deployment triggered.", "cop")
                postNotification("Stole failed! Police are on your tail!", "warning")

                // Trigger a pursuit
                confrontPolice(updatedStats, "Caught fleeing the scene of ${mission.title}.")
            }
        }
    }

    // --- Police Confrontation State Machine ---
    private fun confrontPolice(stats: PlayerStats, backupMsg: String) {
        viewModelScope.launch {
            repository.addLog("POLICE CHASE TRIGGERED: $backupMsg", "cop")
            // Instantly transition to Map/Underworld screen where player has options:
            // Pay Bribe ($200 per star), Try to Evade (Quick time minigame), or Shootout (Requires ammo, risk of cell).
            val updated = stats.copy(currentLocation = "Underworld", wantedLevel = stats.wantedLevel.coerceAtLeast(1))
            repository.updatePlayerStats(updated)
        }
    }

    fun handlePoliceBribe() {
        val stats = playerStats.value ?: return
        val bribeCost = stats.wantedLevel * 250
        if (stats.cash < bribeCost) {
            postNotification("You don't have $$bribeCost cash to pay off officers!", "warning")
            return
        }
        viewModelScope.launch {
            val updated = stats.copy(
                cash = stats.cash - bribeCost,
                wantedLevel = 0
            )
            repository.updatePlayerStats(updated)
            repository.addLog("Paid off corrupt police captain. Cash: -$$bribeCost. Alert status reset.", "system")
            postNotification("Bribed cops! Status clean.", "success")
        }
    }

    fun handlePoliceFight() {
        val stats = playerStats.value ?: return
        viewModelScope.launch {
            val hasMajorWeapon = stats.selectedWeaponId != null && stats.selectedWeaponId != "melee_crowbar"
            val successRate = if (hasMajorWeapon) 55 else 15
            val roll = Random.nextInt(100)

            if (roll < successRate) {
                // Got away with violence
                val score = stats.wantedLevel * 50
                val updated = stats.copy(
                    wantedLevel = 0,
                    respect = stats.respect + score
                )
                repository.updatePlayerStats(updated)
                repository.addLog("Fought off the police barricade and escaped. Cops lost track. Respect +$score.", "cop")
                postNotification("You fought through! Escaped!", "success")
            } else {
                // Busted! Sent to jail
                val bailFee = (stats.cash * 0.40).toInt() + 200
                val finalCash = (stats.cash - bailFee).coerceAtLeast(0)
                val updated = stats.copy(
                    health = 50,
                    energy = 30,
                    cash = finalCash,
                    wantedLevel = 0,
                    respect = (stats.respect - 30).coerceAtLeast(0)
                )
                repository.updatePlayerStats(updated)
                repository.addLog("BUSTED BY SWAT! Served overnight. Bail bondsmen took $$bailFee from safe. Lost 30 Respect.", "cop")
                postNotification("BUSTED! Tax and bail applied.", "warning")
            }
        }
    }

    fun handlePoliceEvade() {
        val stats = playerStats.value ?: return
        viewModelScope.launch {
            val speedBonus = when (stats.selectedVehicleId) {
                "super_cheetah" -> 35
                "sport_sentinel" -> 20
                "bike_bati" -> 25
                else -> 0
            }
            val success = Random.nextInt(100) < (40 + speedBonus)

            if (success) {
                val updated = stats.copy(wantedLevel = 0)
                repository.updatePlayerStats(updated)
                repository.addLog("Lost patrol units in alleys. Chase terminated successfully.", "cop")
                postNotification("Evaded pursuit!", "success")
            } else {
                val dmg = Random.nextInt(15, 30)
                val (nh, na) = applyDamage(stats.health, stats.armor, dmg)
                val updated = stats.copy(health = nh, armor = na, wantedLevel = (stats.wantedLevel + 1).coerceAtMost(5))
                repository.updatePlayerStats(updated)
                repository.addLog("Failed evasion maneuvers. Crash damage suffered. Cops reinforced.", "cop")
                postNotification("Crash! Cops closed in.", "warning")
            }
        }
    }

    private fun applyDamage(health: Int, armor: Int, rawDmg: Int): Pair<Int, Int> {
        var remainingDmg = rawDmg
        var currentArmor = armor
        var currentHealth = health

        if (currentArmor > 0) {
            val absorbed = (remainingDmg * 0.75).toInt()
            currentArmor = (currentArmor - absorbed).coerceAtLeast(0)
            remainingDmg -= absorbed
        }

        currentHealth = (currentHealth - remainingDmg).coerceAtLeast(0)
        if (currentHealth <= 0) {
            // Player dies, respawns with heavy stats penalty at safehouse
            currentHealth = 80
            currentArmor = 0
            // Lost money in pocket (not bank!)
            viewModelScope.launch {
                repository.addLog("Wasted! Recovered outside hospital. Pocket money lost.", "system")
            }
        }
        return Pair(currentHealth, currentArmor)
    }

    // --- MINI GAME: RIVAL BLACKJACK ---
    fun startBlackjack(bet: Int) {
        val stats = playerStats.value ?: return
        if (stats.cash < bet) {
            postNotification("Can't afford bet $$bet", "warning")
            return
        }
        val deck = (2..11).toMutableList() // Simulated deck
        val pHand = mutableListOf(drawCard(), drawCard())
        val dHand = mutableListOf(drawCard(), drawCard())

        _bjState.value = BlackjackState(
            playerHand = pHand,
            dealerHand = dHand,
            bet = bet,
            status = "PlayerTurn"
        )
    }

    fun blackjackHit() {
        val current = _bjState.value
        if (current.status != "PlayerTurn") return

        val nextHand = current.playerHand.toMutableList().apply { add(drawCard()) }
        val score = calculateScore(nextHand)

        if (score > 21) {
            // Bust
            resolveBlackjackResult(current.copy(playerHand = nextHand, status = "DealerWon"))
        } else {
            _bjState.value = current.copy(playerHand = nextHand)
        }
    }

    fun blackjackStand() {
        val current = _bjState.value
        if (current.status != "PlayerTurn") return

        var nextDealerHand = current.dealerHand.toMutableList()
        while (calculateScore(nextDealerHand) < 17) {
            nextDealerHand.add(drawCard())
        }

        val dScore = calculateScore(nextDealerHand)
        val pScore = calculateScore(current.playerHand)

        val updatedStatus = when {
            dScore > 21 -> "PlayerWon"
            pScore > dScore -> "PlayerWon"
            pScore < dScore -> "DealerWon"
            else -> "Push"
        }

        resolveBlackjackResult(current.copy(dealerHand = nextDealerHand, status = updatedStatus))
    }

    private fun resolveBlackjackResult(finalState: BlackjackState) {
        val stats = playerStats.value ?: return
        _bjState.value = finalState

        viewModelScope.launch {
            val originalCash = stats.cash
            val updated = when (finalState.status) {
                "PlayerWon" -> {
                    val gain = finalState.bet
                    repository.addLog("Won hand at blackjack table! Net: +$$gain", "casino")
                    postNotification("You Won! +$$gain", "success")
                    stats.copy(cash = originalCash + gain)
                }
                "DealerWon" -> {
                    val loss = finalState.bet
                    repository.addLog("Dealer won at blackjack. Lost -$$loss", "casino")
                    postNotification("Dealer wins. Lost $$loss", "warning")
                    stats.copy(cash = (originalCash - loss).coerceAtLeast(0))
                }
                else -> {
                    repository.addLog("Tie hand at blackjack table. Chips returned.", "casino")
                    postNotification("Tie push. Chips returned.", "info")
                    stats
                }
            }
            repository.updatePlayerStats(updated)
        }
    }

    fun resetBlackjack() {
        _bjState.value = BlackjackState()
    }

    private fun drawCard(): Int = Random.nextInt(2, 11)

    private fun calculateScore(hand: List<Int>): Int {
        var score = hand.sum()
        var aces = hand.count { it == 11 }
        while (score > 21 && aces > 0) {
            score -= 10
            aces--
        }
        return score
    }

    // --- MINI GAME: STREET TIMING/RACE ---
    private fun initRaceGame() {
        _raceState.value = RaceState(
            progress = 0f,
            carPosition = 0f,
            targetSweetSpotMin = 50f,
            targetSweetSpotMax = 80f,
            hasShifted = false,
            message = "Target sweet spot: Wait for the indicator!"
        )
    }

    fun clickShiftGear() {
        val r = _raceState.value
        val speedValue = r.indicatorPosition
        val wonShift = speedValue in r.targetSweetSpotMin..r.targetSweetSpotMax
        val activeM = _activeMission.value ?: return

        viewModelScope.launch {
            if (wonShift) {
                val bonus = if (_raceState.value.hasShifted) 50 else 30
                _raceState.value = r.copy(
                    progress = (r.progress + bonus).coerceAtMost(100f),
                    hasShifted = true,
                    message = "PERFECT SHIFT! Accelerator pumping!",
                    indicatorPosition = 0f
                )
            } else {
                _raceState.value = r.copy(
                    progress = (r.progress + 10).coerceAtMost(100f),
                    message = "Late shift! Grinding gears...",
                    indicatorPosition = 0f
                )
            }

            if (_raceState.value.progress >= 100f) {
                // Completed Race successfully!
                _activeMission.value = null
                val payout = Random.nextInt(activeM.payMin, activeM.payMax)
                val stats = playerStats.value ?: return@launch
                val updated = stats.copy(
                    cash = stats.cash + payout,
                    respect = stats.respect + activeM.respectGain,
                    energy = (stats.energy - activeM.energyCost).coerceAtLeast(0),
                    wantedLevel = (stats.wantedLevel + activeM.wantedGain).coerceAtMost(5)
                )
                repository.updatePlayerStats(updated)
                repository.addLog("Race heist completed perfectly! Paid: +$$payout, respect +${activeM.respectGain}", "crime")
                postNotification("Race Won! +$$payout", "success")
            }
        }
    }

    fun updateRaceIndicatorTick() {
        val r = _raceState.value
        if (r.progress >= 100f) return
        var nextPos = r.indicatorPosition + 6f
        if (nextPos > 100) {
            nextPos = 0f
        }
        _raceState.value = r.copy(indicatorPosition = nextPos)
    }

    // --- MINI GAME: DIAL SAFECRACKING / WIRE HACKING ---
    private fun initHackGame(dials: Int) {
        val targets = List(dials) { Random.nextInt(1, 10).toString() }
        _hackState.value = HackState(
            combinationSize = dials,
            targetCode = targets,
            currentInput = MutableList(dials) { "0" },
            activeDialIndex = 0,
            feedback = "Lockpick tensioners set! Rotate dial elements to match trigger lines."
        )
    }

    fun rotateDial(index: Int, isUp: Boolean) {
        val s = _hackState.value
        val list = s.currentInput.toMutableList()
        if (index !in list.indices) return
        val curNum = list[index].toIntOrNull() ?: 0
        val nextNum = if (isUp) {
            (curNum + 1).coerceAtMost(9)
        } else {
            (curNum - 1).coerceAtLeast(0)
        }
        list[index] = nextNum.toString()

        val isMatches = list == s.targetCode
        val activeM = _activeMission.value ?: return

        _hackState.value = s.copy(currentInput = list)

        if (isMatches) {
            // Success! Vault is open!
            viewModelScope.launch {
                _activeMission.value = null
                val payout = Random.nextInt(activeM.payMin, activeM.payMax)
                val stats = playerStats.value ?: return@launch
                val updated = stats.copy(
                    cash = stats.cash + payout,
                    respect = stats.respect + activeM.respectGain,
                    energy = (stats.energy - activeM.energyCost).coerceAtLeast(0),
                    wantedLevel = (stats.wantedLevel + activeM.wantedGain).coerceAtMost(5)
                )
                repository.updatePlayerStats(updated)
                repository.addLog("Unlocked vault dials successfully on ${activeM.title}! Secured +$$payout.", "crime")
                postNotification("Vault Opened! +$$payout", "success")
            }
        } else {
            // Show tips like high/low clue
            var helperText = "Dial elements clicked. "
            for (i in 0 until s.combinationSize) {
                val inputVal = list.getOrNull(i)?.toIntOrNull() ?: 0
                val targetVal = s.targetCode.getOrNull(i)?.toIntOrNull() ?: 0
                helperText += if (inputVal == targetVal) {
                    "[$i]: OK! "
                } else if (inputVal < targetVal) {
                    "[$i]: 🔺 "
                } else {
                    "[$i]: 🔻 "
                }
            }
            _hackState.value = _hackState.value.copy(feedback = helperText)
        }
    }
}

// Data models for states
data class NotificationData(val message: String, val type: String)

data class BlackjackState(
    val playerHand: List<Int> = emptyList(),
    val dealerHand: List<Int> = emptyList(),
    val bet: Int = 0,
    val status: String = "Betting" // "Betting", "PlayerTurn", "DealerWon", "PlayerWon", "Push"
) {
    val playerScore: Int get() {
        var score = playerHand.sum()
        var aces = playerHand.count { it == 11 }
        while (score > 21 && aces > 0) {
            score -= 10
            aces--
        }
        return score
    }

    val dealerScore: Int get() {
        var score = dealerHand.sum()
        var aces = dealerHand.count { it == 11 }
        while (score > 21 && aces > 0) {
            score -= 10
            aces--
        }
        return score
    }
}

data class RaceState(
    val progress: Float = 0f,
    val carPosition: Float = 0f,
    val indicatorPosition: Float = 0f,
    val targetSweetSpotMin: Float = 55f,
    val targetSweetSpotMax: Float = 80f,
    val hasShifted: Boolean = false,
    val message: String = ""
)

data class HackState(
    val combinationSize: Int = 3,
    val targetCode: List<String> = listOf("1", "2", "3"),
    val currentInput: List<String> = listOf("0", "0", "0"),
    val activeDialIndex: Int = 0,
    val feedback: String = ""
)

data class JobDefinition(
    val title: String,
    val respectRequired: Int,
    val energyCost: Int,
    val respectGain: Int,
    val payMin: Int,
    val payMax: Int,
    val styleRequired: String? = null
)

val LEGAL_JOBS = listOf(
    JobDefinition("Cluckin Bell Crew", respectRequired = 0, energyCost = 10, respectGain = 3, payMin = 45, payMax = 70),
    JobDefinition("Safehouse Gym Assistant", respectRequired = 40, energyCost = 15, respectGain = 6, payMin = 90, payMax = 125),
    JobDefinition("Downtown Taxi Dispatcher", respectRequired = 100, energyCost = 18, respectGain = 12, payMin = 180, payMax = 250),
    JobDefinition("Maze Bank Security", respectRequired = 250, energyCost = 25, respectGain = 20, payMin = 340, payMax = 420),
    JobDefinition("Corporate Stock Trader", respectRequired = 550, energyCost = 15, respectGain = 30, payMin = 750, payMax = 1100, styleRequired = "Formal Executive")
)

data class MissionData(
    val id: String,
    val title: String,
    val desc: String,
    val respectRequired: Int,
    val energyCost: Int,
    val payMin: Int,
    val payMax: Int,
    val respectGain: Int,
    val wantedGain: Int,
    val baseSuccessRate: Int,
    val miniGameType: String // "instant", "race", "hack"
)

val ILLEGAL_MISSIONS = listOf(
    MissionData(
        id = "car_theft_stallion",
        title = "Boost Stallion Muscle",
        desc = "Tony wants a solid muscle car delivered safely to the dock warehouses. Beat out local spotters.",
        respectRequired = 0,
        energyCost = 20,
        payMin = 800,
        payMax = 1500,
        respectGain = 20,
        wantedGain = 1,
        baseSuccessRate = 80,
        miniGameType = "race"
    ),
    MissionData(
        id = "store_express",
        title = "Hit 24/7 Conv Store",
        desc = "Crack secure registers at standard Conv gas station on Scenic Avenue. Watch for Silent alarms.",
        respectRequired = 50,
        energyCost = 25,
        payMin = 1100,
        payMax = 1900,
        respectGain = 35,
        wantedGain = 1,
        baseSuccessRate = 70,
        miniGameType = "hack"
    ),
    MissionData(
        id = "heist_armored_car",
        title = "Attack Gruppe Sechs Truck",
        desc = "Intercept a heavily armored corporate cash transporter while stopping in the docks district.",
        respectRequired = 220,
        energyCost = 35,
        payMin = 4500,
        payMax = 7200,
        respectGain = 80,
        wantedGain = 2,
        baseSuccessRate = 60,
        miniGameType = "instant"
    ),
    MissionData(
        id = "heist_federal",
        title = "Maze Bank Main Vault Heist",
        desc = "The ultimate crime operation: bypass physical locks, crack laser security & empty vaults.",
        respectRequired = 550,
        energyCost = 50,
        payMin = 22000,
        payMax = 35000,
        respectGain = 250,
        wantedGain = 3,
        baseSuccessRate = 45,
        miniGameType = "hack"
    )
)
