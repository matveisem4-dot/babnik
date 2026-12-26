package com.example.lastfront.game.story

import com.example.lastfront.game.core.CampaignEnding
import com.example.lastfront.game.core.PlayableCharacter
import com.example.lastfront.game.save.CharacterCampaignSnapshot
import com.example.lastfront.game.save.InventoryEntryData
import com.example.lastfront.game.world.WorldContentRegistry

data class CharacterTransitionResult(
    val newCharacter: PlayableCharacter,
    val newSnapshot: CharacterCampaignSnapshot,
    val openingMonologue: String,
    val inheritsAlexeyGear: Boolean
)

object EndingSystem {

    /**
     * Evaluates which of the 3 mandatory endings is reached at the end of Alexey's campaign.
     */
    fun evaluateEnding(
        decisionsMade: Map<String, String>,
        foundDocuments: Set<String>,
        foundSecrets: Set<String>,
        reputation: Int,
        explicitFinalChoice: String? = null
    ): CampaignEnding {
        val secretEvidenceCount = foundDocuments.intersect(WorldContentRegistry.allSecretOrderDocIds).size
        val finalChoice = explicitFinalChoice ?: decisionsMade["d30"]

        // Secret Ending: enough evidence OR explicit delivery with key proof
        if (secretEvidenceCount >= 4 || (finalChoice == "deliver_truth" && secretEvidenceCount >= 2)) {
            return CampaignEnding.SECRET_TRUTH
        }
        // Explicit Bad Ending or reckless path / low reputation
        if (finalChoice == "draw_fire" || decisionsMade["d26"] == "reckless_rush" || reputation < 35) {
            return CampaignEnding.BAD_LAST_SHOT
        }
        // Good Ending
        return CampaignEnding.GOOD_LEGACY
    }

    /**
     * Creates the exact post-ending character snapshot enforcing strict property transfer rules:
     * - BAD_LAST_SHOT -> WIFE: 3000 rubles, 1 personal TT-33 pistol, OWN inventory. NO Alexey items!
     * - SECRET_TRUTH -> IVAN_INVESTIGATION: FULL copy of Alexey's weapons, money, inventory, docs, letters, secrets!
     * - GOOD_LEGACY -> IVAN_LEGACY: FULL copy of Alexey's legacy items, money, weapons, inventory, docs, letters!
     */
    fun createPostEndingTransition(
        ending: CampaignEnding,
        alexeySnapshot: CharacterCampaignSnapshot,
        allFoundDocs: Set<String>,
        allFoundLetters: Set<String>,
        allFoundSecrets: Set<String>
    ): CharacterTransitionResult {
        return when (ending) {
            CampaignEnding.BAD_LAST_SHOT -> {
                val wifeSnapshot = CharacterCampaignSnapshot(
                    moneyRubles = 3000,
                    health = 100f,
                    maxHealth = 100f,
                    weapons = listOf("tt33"), // Strictly ONE personal pistol
                    selectedWeaponId = "tt33",
                    isHolstered = false,
                    ammoInMag = mapOf("tt33" to 8),
                    ammoReserve = mapOf("tt33" to 24),
                    grenadesCount = 0, // Strictly NO Alexey grenades
                    inventory = listOf(
                        InventoryEntryData("medkit_bandages", 2),
                        InventoryEntryData("ammo_pistol", 2),
                        InventoryEntryData("story_ration", 1)
                    ),
                    documents = emptySet(), // Wife starts with her own discovery path
                    letters = emptySet(),
                    secrets = emptySet(),
                    completedMissions = emptySet(),
                    completedSideQuests = emptySet(),
                    activeMissionId = "wife_ch1",
                    currentRegionId = "kamensk_city",
                    playerX = 0f,
                    playerY = 0f,
                    playerZ = 18f,
                    playerYaw = 180f,
                    wifeMeleeHitCounter = 0
                )
                CharacterTransitionResult(
                    newCharacter = PlayableCharacter.WIFE,
                    newSnapshot = wifeSnapshot,
                    openingMonologue = "Алексей погиб от вражеского снайпера. Вы — Анна Морозова. У вас 3000 ₽ и личный пистолет ТТ-33. Узнайте правду о последних событиях.",
                    inheritsAlexeyGear = false
                )
            }

            CampaignEnding.SECRET_TRUTH -> {
                val ivanInvSnapshot = alexeySnapshot.copy(
                    health = 130f,
                    maxHealth = 130f,
                    weapons = alexeySnapshot.weapons.toList(),
                    ammoInMag = alexeySnapshot.ammoInMag.toMap(),
                    ammoReserve = alexeySnapshot.ammoReserve.toMap(),
                    inventory = alexeySnapshot.inventory.map { it.copy() },
                    documents = (alexeySnapshot.documents + allFoundDocs).toSet(),
                    letters = (alexeySnapshot.letters + allFoundLetters).toSet(),
                    secrets = (alexeySnapshot.secrets + allFoundSecrets).toSet(),
                    completedMissions = emptySet(), // Completely separate mission set!
                    completedSideQuests = emptySet(),
                    activeMissionId = "ivan_inv_ch1",
                    currentRegionId = "military_base",
                    playerX = 0f,
                    playerY = 0f,
                    playerZ = 20f,
                    playerYaw = 180f,
                    abilityActiveRemainingSec = 0f,
                    abilityCooldownRemainingSec = 0f,
                    wifeMeleeHitCounter = 0
                )
                CharacterTransitionResult(
                    newCharacter = PlayableCharacter.IVAN_INVESTIGATION,
                    newSnapshot = ivanInvSnapshot,
                    openingMonologue = "Алексей погиб, передав вам все вещи, оружие, деньги и секретные документы. Кампания Ивана: расследование тайны приказа №114.",
                    inheritsAlexeyGear = true
                )
            }

            CampaignEnding.GOOD_LEGACY -> {
                val ivanLegacySnapshot = alexeySnapshot.copy(
                    health = 130f,
                    maxHealth = 130f,
                    weapons = alexeySnapshot.weapons.toList(),
                    ammoInMag = alexeySnapshot.ammoInMag.toMap(),
                    ammoReserve = alexeySnapshot.ammoReserve.toMap(),
                    inventory = alexeySnapshot.inventory.map { it.copy() },
                    documents = (alexeySnapshot.documents + allFoundDocs).toSet(),
                    letters = (alexeySnapshot.letters + allFoundLetters).toSet(),
                    secrets = (alexeySnapshot.secrets + allFoundSecrets).toSet(),
                    completedMissions = emptySet(), // Completely separate legacy campaign!
                    completedSideQuests = emptySet(),
                    activeMissionId = "ivan_leg_ch1",
                    currentRegionId = "dubovka",
                    playerX = 0f,
                    playerY = 0f,
                    playerZ = 20f,
                    playerYaw = 180f,
                    abilityActiveRemainingSec = 0f,
                    abilityCooldownRemainingSec = 0f,
                    wifeMeleeHitCounter = 0
                )
                CharacterTransitionResult(
                    newCharacter = PlayableCharacter.IVAN_LEGACY,
                    newSnapshot = ivanLegacySnapshot,
                    openingMonologue = "Алексей прожил долгую жизнь и ушёл с миром. Кампания Ивана: память, наследие и продолжение начатого дела.",
                    inheritsAlexeyGear = true
                )
            }
        }
    }
}
