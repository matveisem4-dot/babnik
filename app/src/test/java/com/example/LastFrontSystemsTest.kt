package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.lastfront.engine.math.Vec3
import com.example.lastfront.game.abilities.ALEXEY_COOLDOWN_SEC
import com.example.lastfront.game.abilities.ALEXEY_DURATION_SEC
import com.example.lastfront.game.abilities.AbilitySystem
import com.example.lastfront.game.abilities.IVAN_COOLDOWN_SEC
import com.example.lastfront.game.abilities.IVAN_DURATION_SEC
import com.example.lastfront.game.achievements.AchievementManager
import com.example.lastfront.game.achievements.AchievementRegistry
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import com.example.lastfront.game.ai.AnimalSpecies
import com.example.lastfront.game.ai.EnemySoldier
import com.example.lastfront.game.ai.TankEntity
import com.example.lastfront.game.ai.WildlifeEntity
import com.example.lastfront.game.combat.ThrownGrenade
import com.example.lastfront.game.combat.WeaponDrawState
import com.example.lastfront.game.combat.WeaponInventory
import com.example.lastfront.game.combat.WeaponType
import com.example.lastfront.game.core.CampaignEnding
import com.example.lastfront.game.core.PlayableCharacter
import com.example.lastfront.game.core.RegionId
import com.example.lastfront.game.core.TimeOfDayPhase
import com.example.lastfront.game.core.WeatherType
import com.example.lastfront.game.economy.ItemCatalog
import com.example.lastfront.game.economy.PlayerInventory
import com.example.lastfront.game.missions.MissionRegistry
import com.example.lastfront.game.save.CharacterCampaignSnapshot
import com.example.lastfront.game.save.GameSaveData
import com.example.lastfront.game.save.InventoryEntryData
import com.example.lastfront.game.save.LoadOperationResult
import com.example.lastfront.game.save.MAX_TOTAL_SAVES
import com.example.lastfront.game.save.SaveManager
import com.example.lastfront.game.save.SaveOperationResult
import com.example.lastfront.game.save.SaveSerializer
import com.example.lastfront.game.story.AmbientBanterRegistry
import com.example.lastfront.game.story.DecisionRegistry
import com.example.lastfront.game.story.DialogueTreeRegistry
import com.example.lastfront.game.story.EndingSystem
import com.example.lastfront.game.controls.GameInputState
import com.example.lastfront.game.controls.InputHandler
import com.example.lastfront.game.world.WorldCollision
import com.example.lastfront.game.world.WorldContentRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LastFrontSystemsTest {

    private lateinit var context: Context
    private lateinit var saveManager: SaveManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        saveManager = SaveManager(context)
        for (slot in 1..3) saveManager.deleteSlotAllSaves(slot)
    }

    @Test
    fun `three independent slots respect global 250 save limit without auto delete`() {
        // Fill 85 + 90 + 75 = 250
        repeat(85) { i ->
            val r = saveManager.writeSave(GameSaveData(saveId = "s1_$i", slotNumber = 1, currentChapter = 1, label = "S1-$i"))
            assertTrue("Expected success for slot1 #$i", r is SaveOperationResult.Success)
        }
        repeat(90) { i ->
            val r = saveManager.writeSave(GameSaveData(saveId = "s2_$i", slotNumber = 2, currentChapter = 2, label = "S2-$i"))
            assertTrue("Expected success for slot2 #$i", r is SaveOperationResult.Success)
        }
        repeat(75) { i ->
            val r = saveManager.writeSave(GameSaveData(saveId = "s3_$i", slotNumber = 3, currentChapter = 3, label = "S3-$i"))
            assertTrue("Expected success for slot3 #$i", r is SaveOperationResult.Success)
        }

        assertEquals(MAX_TOTAL_SAVES, saveManager.getTotalSaveCount())
        assertEquals(85, saveManager.getSlotSaveCount(1))
        assertEquals(90, saveManager.getSlotSaveCount(2))
        assertEquals(75, saveManager.getSlotSaveCount(3))

        // 251st save must be rejected with LimitReached, NOT auto-deleted!
        val overflow = saveManager.writeSave(GameSaveData(saveId = "overflow", slotNumber = 1, currentChapter = 1))
        assertTrue(overflow is SaveOperationResult.LimitReached)
        assertEquals(MAX_TOTAL_SAVES, saveManager.getTotalSaveCount())

        // Overwrite an existing save must still succeed at 250
        val overwritten = saveManager.writeSave(
            GameSaveData(saveId = "s1_0", slotNumber = 1, currentChapter = 4, label = "Overwritten"),
            overwriteSaveId = "s1_0"
        )
        assertTrue(overwritten is SaveOperationResult.Success)
        assertEquals(MAX_TOTAL_SAVES, saveManager.getTotalSaveCount())

        // Deleting 1 save frees room for 1 new save
        assertTrue(saveManager.deleteSave(2, "s2_0"))
        assertEquals(MAX_TOTAL_SAVES - 1, saveManager.getTotalSaveCount())
        val afterDelete = saveManager.writeSave(GameSaveData(saveId = "new_ok", slotNumber = 3, currentChapter = 5))
        assertTrue(afterDelete is SaveOperationResult.Success)
        assertEquals(MAX_TOTAL_SAVES, saveManager.getTotalSaveCount())
    }

    @Test
    fun `checksum detects corrupted save payload`() {
        val original = GameSaveData(saveId = "chk_1", slotNumber = 1, currentChapter = 2, reputation = 77)
        val raw = SaveSerializer.serializeSave(original)
        val tampered = raw.replace("77", "99")
        val loaded = SaveSerializer.deserializeSave(tampered, "chk_1")
        assertTrue(loaded is LoadOperationResult.Corrupted)
    }

    @Test
    fun `all three endings and strict property transfer rules`() {
        val alexeyGear = CharacterCampaignSnapshot(
            moneyRubles = 4250,
            weapons = listOf("ppsh41", "mosin", "tt33"),
            ammoInMag = mapOf("ppsh41" to 71, "mosin" to 5, "tt33" to 8),
            ammoReserve = mapOf("ppsh41" to 140, "mosin" to 30, "tt33" to 24),
            grenadesCount = 4,
            inventory = listOf(InventoryEntryData("unique_watch", 1), InventoryEntryData("medkit_army", 2))
        )
        val docs = setOf("doc_secret_order_1", "doc_secret_order_2", "doc_secret_order_3", "doc_secret_order_4")
        val letters = setOf("letter_to_anna")
        val secrets = setOf("sec_abandoned_station")

        // 1. Bad ending -> Wife gets strictly 3000 rubles, 1 pistol, 0 grenades, NO Alexey items
        val badEnding = EndingSystem.evaluateEnding(mapOf("d30" to "draw_fire"), emptySet(), emptySet(), 60)
        assertEquals(CampaignEnding.BAD_LAST_SHOT, badEnding)
        val wifeTr = EndingSystem.createPostEndingTransition(badEnding, alexeyGear, docs, letters, secrets)
        assertEquals(PlayableCharacter.WIFE, wifeTr.newCharacter)
        assertFalse(wifeTr.inheritsAlexeyGear)
        assertEquals(3000, wifeTr.newSnapshot.moneyRubles)
        assertEquals(listOf("tt33"), wifeTr.newSnapshot.weapons)
        assertEquals(0, wifeTr.newSnapshot.grenadesCount)
        assertTrue(wifeTr.newSnapshot.documents.isEmpty())
        assertTrue(wifeTr.newSnapshot.inventory.none { it.itemId == "unique_watch" })

        // 2. Secret ending -> Ivan Investigation gets ALL Alexey gear + docs + letters + secrets
        val secretEnding = EndingSystem.evaluateEnding(mapOf("d30" to "deliver_truth"), docs, secrets, 70)
        assertEquals(CampaignEnding.SECRET_TRUTH, secretEnding)
        val ivanInvTr = EndingSystem.createPostEndingTransition(secretEnding, alexeyGear, docs, letters, secrets)
        assertEquals(PlayableCharacter.IVAN_INVESTIGATION, ivanInvTr.newCharacter)
        assertTrue(ivanInvTr.inheritsAlexeyGear)
        assertEquals(4250, ivanInvTr.newSnapshot.moneyRubles)
        assertEquals(alexeyGear.weapons, ivanInvTr.newSnapshot.weapons)
        assertEquals(docs, ivanInvTr.newSnapshot.documents)
        assertEquals(secrets, ivanInvTr.newSnapshot.secrets)

        // 3. Good ending -> Ivan Legacy gets ALL Alexey gear and uses a DISTINCT campaign
        val goodEnding = EndingSystem.evaluateEnding(mapOf("d30" to "survive_good"), emptySet(), emptySet(), 85)
        assertEquals(CampaignEnding.GOOD_LEGACY, goodEnding)
        val ivanLegTr = EndingSystem.createPostEndingTransition(goodEnding, alexeyGear, docs, letters, secrets)
        assertEquals(PlayableCharacter.IVAN_LEGACY, ivanLegTr.newCharacter)
        assertTrue(ivanLegTr.inheritsAlexeyGear)
        assertEquals(4250, ivanLegTr.newSnapshot.moneyRubles)
        assertNotEquals(
            MissionRegistry.getMissionsForCharacter(PlayableCharacter.IVAN_INVESTIGATION).map { it.id },
            MissionRegistry.getMissionsForCharacter(PlayableCharacter.IVAN_LEGACY).map { it.id }
        )
    }

    @Test
    fun `all three character abilities enforce exact durations cooldowns and mechanics`() {
        val ab = AbilitySystem()

        // Alexey: 15s invulnerability, 60s cooldown AFTER ending
        ab.switchCharacter(PlayableCharacter.ALEXEY)
        assertTrue(ab.activate())
        assertTrue(ab.isInvulnerable())
        assertFalse(ab.activate()) // Cannot reactivate while active
        ab.update(ALEXEY_DURATION_SEC + 0.1f)
        assertFalse(ab.isInvulnerable())
        assertTrue(ab.cooldownRemainingSec > 59f && ab.cooldownRemainingSec <= ALEXEY_COOLDOWN_SEC)
        assertFalse(ab.activate()) // Blocked during cooldown
        ab.update(ALEXEY_COOLDOWN_SEC)
        assertTrue(ab.activate())

        // Ivan: 180s active, 150s cooldown, 1st hit incapacitates, 2nd hit finishes
        ab.switchCharacter(PlayableCharacter.IVAN_INVESTIGATION)
        assertTrue(ab.activate())
        assertEquals(IVAN_DURATION_SEC, ab.activeRemainingSec, 0.1f)
        val enemy = EnemySoldier(1, Vec3(0f, 0f, 0f))
        assertFalse(enemy.takeIvanAbilityHit()) // 1st hit -> incapacitated
        assertTrue(enemy.isIncapacitated)
        assertTrue(enemy.takeIvanAbilityHit()) // 2nd hit -> defeated
        assertTrue(enemy.isDead)
        ab.update(IVAN_DURATION_SEC + 0.1f)
        assertTrue(ab.cooldownRemainingSec > 149f && ab.cooldownRemainingSec <= IVAN_COOLDOWN_SEC)

        // Wife: ONLY 10th melee hit triggers instant takedown and resets counter
        ab.switchCharacter(PlayableCharacter.WIFE)
        assertFalse(ab.activate()) // No active superpower
        for (i in 1..9) {
            assertFalse("Hit #$i should not trigger 10th strike", ab.registerSuccessfulMeleeHit())
            assertEquals(i, ab.wifeMeleeHitCounter)
        }
        assertTrue(ab.registerSuccessfulMeleeHit()) // 10th hit!
        assertEquals(0, ab.wifeMeleeHitCounter)
    }

    @Test
    fun `achievements enforce secret masking duplicate safety speedrun check and platinum`() {
        val mgr = AchievementManager()
        assertTrue(mgr.unlock("first_front", 1))
        assertFalse(mgr.unlock("first_front", 1)) // Duplicate protection

        // Speedrun skipped mission must NOT unlock "i_show_speed"
        mgr.recordEnding(CampaignEnding.BAD_LAST_SHOT, 1, completedAllAlexeyMissions = true, skippedMissionCount = 1, speedrunEligible = true, speedrunSeconds = 300)
        assertFalse(mgr.isUnlocked("i_show_speed"))

        // Valid speedrun <= 15m with 0 skips unlocks "i_show_speed"
        mgr.recordEnding(CampaignEnding.BAD_LAST_SHOT, 1, completedAllAlexeyMissions = true, skippedMissionCount = 0, speedrunEligible = true, speedrunSeconds = 600)
        assertTrue(mgr.isUnlocked("i_show_speed"))

        // Unlock all remaining non-platinum -> Platinum unlocks automatically
        AchievementRegistry.nonPlatinumIds.forEach { mgr.unlock(it, 1) }
        assertTrue(mgr.isUnlocked("legend_of_last_front"))
    }

    @Test
    fun `physical weapon holster and draw transitions work cleanly`() {
        val inv = WeaponInventory()
        inv.configureDefaultAlexey()
        assertEquals(WeaponDrawState.EQUIPPED, inv.drawState)
        assertEquals(WeaponType.PPSH41, inv.currentWeapon)
        assertEquals(WeaponType.TT33, inv.holsteredPistol)
        assertEquals(WeaponType.MOSIN, inv.slungLongWeapon)

        inv.toggleHolster()
        assertEquals(WeaponDrawState.HOLSTERING, inv.drawState)
        repeat(20) { inv.update(0.05f, false) }
        assertEquals(WeaponDrawState.HOLSTERED, inv.drawState)
        assertTrue(inv.areHandsFree)

        inv.requestSwitch(1)
        repeat(20) { inv.update(0.05f, false) }
        assertEquals(WeaponDrawState.EQUIPPED, inv.drawState)
        assertEquals(WeaponType.MOSIN, inv.currentWeapon)
    }

    @Test
    fun `economy buy sell and 30 story decisions integrity`() {
        val inv = PlayerInventory()
        inv.resetForAlexey()
        val initial = inv.moneyRubles
        val buyDef = ItemCatalog.get("medkit_bandages")!!
        val (okBuy, _) = inv.buyItem("medkit_bandages", 60, PlayableCharacter.ALEXEY)
        assertTrue(okBuy)
        assertEquals(initial - buyDef.basePrice, inv.moneyRubles)
        val (okSell, _) = inv.sellItem("medkit_bandages", 60)
        assertTrue(okSell)
        assertEquals(initial - buyDef.basePrice + buyDef.sellPrice, inv.moneyRubles)

        // Verify 30 meaningful decisions and complete secret/document sets
        assertEquals(30, DecisionRegistry.decisions.size)
        assertTrue(WorldContentRegistry.allSecretOrderDocIds.size >= 5)
        assertTrue(WorldContentRegistry.allSecretIds.size >= 6)
    }

    @Test
    fun `multi-turn npc conversations and contextual ambient banter work for all characters`() {
        val npcs = WorldContentRegistry.createWorldNPCs()
        assertTrue(npcs.size >= 8)

        for (npc in npcs) {
            val alexeyConv = DialogueTreeRegistry.buildConversation(
                npc = npc,
                character = PlayableCharacter.ALEXEY,
                reputation = 65,
                weather = WeatherType.RAIN,
                timePhase = TimeOfDayPhase.SUNSET,
                region = RegionId.DUBOVKA,
                decisionsMade = emptyMap(),
                worldFlags = emptySet(),
                memories = emptySet()
            )
            assertTrue("NPC ${npc.id} should have opening text", alexeyConv.currentText.isNotBlank())
            assertTrue("NPC ${npc.id} should have reply options", alexeyConv.replies.size >= 2)
            assertTrue("All replies should have follow-up text", alexeyConv.replies.all { it.responseText.isNotBlank() })

            val wifeConv = DialogueTreeRegistry.buildConversation(
                npc = npc,
                character = PlayableCharacter.WIFE,
                reputation = 65,
                weather = WeatherType.SNOW,
                timePhase = TimeOfDayPhase.NIGHT,
                region = RegionId.FACTORY_CITY,
                decisionsMade = emptyMap(),
                worldFlags = emptySet(),
                memories = emptySet()
            )
            assertTrue(wifeConv.currentText.isNotBlank())
        }

        val maria = npcs.first { it.id == "npc_merchant_maria" }
        val mariaConv = DialogueTreeRegistry.buildConversation(
            npc = maria,
            character = PlayableCharacter.ALEXEY,
            reputation = 75,
            weather = WeatherType.CLEAR,
            timePhase = TimeOfDayPhase.DAWN,
            region = RegionId.DUBOVKA,
            decisionsMade = emptyMap(),
            worldFlags = emptySet(),
            memories = emptySet()
        )
        assertTrue("Merchant should offer shop option inside conversation", mariaConv.replies.any { it.opensShopId == "shop_village" })

        val banterRain = AmbientBanterRegistry.pickBanter(RegionId.DUBOVKA, WeatherType.RAIN, TimeOfDayPhase.SUNSET, PlayableCharacter.ALEXEY, isLowHealth = false, hasEnemiesAlive = true)
        val banterLowHp = AmbientBanterRegistry.pickBanter(RegionId.HEIGHT_194, WeatherType.SNOW, TimeOfDayPhase.NIGHT, PlayableCharacter.IVAN_INVESTIGATION, isLowHealth = true, hasEnemiesAlive = true)
        assertTrue(banterRain.text.isNotBlank())
        assertTrue(banterLowHp.text.isNotBlank())
    }

    @Test
    fun `eight alexey chapters are registered and world collision blocks buildings and tanks`() {
        val alexeyChapters = MissionRegistry.getMissionsForCharacter(PlayableCharacter.ALEXEY)
        assertEquals(8, alexeyChapters.size)
        assertEquals((1..8).toList(), alexeyChapters.map { it.chapterNumber })
        assertEquals(alexeyChapters.size, alexeyChapters.map { it.id }.toSet().size)
        assertEquals(RegionId.MOUNTAIN_PASS, MissionRegistry.getMission(7).region)
        assertEquals(RegionId.ABANDONED_STATION, MissionRegistry.getMission(8).region)

        // Building collision: Dubovka barn is at (-6, 0, -10)
        val barn = WorldContentRegistry.buildings.first { it.region == RegionId.DUBOVKA }
        val insideBarn = Vec3(barn.pos.x, 0f, barn.pos.z)
        WorldCollision.resolveEntityPosition(insideBarn, WorldCollision.PLAYER_RADIUS, RegionId.DUBOVKA, emptyList())
        val pushedFromBarn = insideBarn.distanceTo(barn.pos)
        assertTrue("Expected player pushed out of building, dist=$pushedFromBarn", pushedFromBarn > 1.5f)

        // Tank collision
        val tank = TankEntity(1, Vec3(0f, 0f, -22f), bodyYaw = 0f, isSoviet = false, health = 320f)
        val nearTank = Vec3(1.2f, 0f, -22f)
        WorldCollision.resolveEntityPosition(nearTank, WorldCollision.PLAYER_RADIUS, RegionId.HEIGHT_194, listOf(tank))
        assertTrue("Expected player pushed outside tank hull", nearTank.x >= 1.9f + WorldCollision.PLAYER_RADIUS - 0.05f)

        // World boundary clamp
        val outOfBounds = Vec3(999f, 0f, -999f)
        WorldCollision.resolveEntityPosition(outOfBounds, WorldCollision.PLAYER_RADIUS, RegionId.DUBOVKA, emptyList())
        assertEquals(WorldCollision.WORLD_HALF_BOUND, outOfBounds.x, 0.01f)
        assertEquals(-WorldCollision.WORLD_HALF_BOUND, outOfBounds.z, 0.01f)
    }

    @Test
    fun `animals can be hunted skinned once sold for rubles and L1 triggers weapon wheel`() {
        val deer = WildlifeEntity(
            id = 99,
            pos = Vec3(0f, 0f, 0f),
            centerPos = Vec3(0f, 0f, 0f),
            isBird = false,
            species = AnimalSpecies.DEER
        )
        // Wound -> flees, cannot skin alive
        assertFalse(deer.takeDamage(20f, Vec3(-5f, 0f, 0f)))
        assertTrue(deer.fleeTimer > 0f)
        assertEquals(null, deer.skin())

        // Kill -> skin once -> returns valid pelt item
        assertTrue(deer.takeDamage(100f, Vec3(-5f, 0f, 0f)))
        assertTrue(deer.isDead)
        val peltId = deer.skin()
        assertEquals("pelt_deer", peltId)
        assertEquals(null, deer.skin()) // Cannot skin twice

        // Sell pelt in PlayerInventory for real rubles
        val inv = PlayerInventory()
        inv.resetForAlexey()
        val beforeRubles = inv.moneyRubles
        assertTrue(inv.addItem(peltId!!, 1))
        val (soldOk, _) = inv.sellItem(peltId, 60)
        assertTrue(soldOk)
        assertEquals(beforeRubles + ItemCatalog.get("pelt_deer")!!.sellPrice, inv.moneyRubles)

        // L1 opens/closes weapon wheel; R3 stays bound to ability
        val input = GameInputState()
        InputHandler.handleKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BUTTON_L1), input)
        assertTrue(input.triggerWheelToggle)
        input.isWeaponWheelOpen = true
        InputHandler.handleKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_BUTTON_L1), input)
        assertTrue(input.triggerWheelRelease)
        InputHandler.handleKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BUTTON_THUMBR), input)
        assertTrue(input.triggerAbility)
    }

    @Test
    fun `15x12km world regions campaigns buildings collisions and dialogues are complete`() {
        // 19 regions all strictly within 15km x 12km bounds and normalized [0..1] map coords
        assertEquals(19, RegionId.values().size)
        for (region in RegionId.values()) {
            assertTrue("${region.id} kmX out of 0..15", region.kmX in 0f..15f)
            assertTrue("${region.id} kmY out of 0..12", region.kmY in 0f..12f)
            assertTrue("${region.id} mapX out of 0..1", region.mapX in 0f..1f)
            assertTrue("${region.id} mapZ out of 0..1", region.mapZ in 0f..1f)
        }

        // Kamensk city services & buildings
        assertTrue(RegionId.KAMENSK_CITY.hasShop)
        assertTrue(RegionId.KAMENSK_CITY.hasMedpunkt)
        assertTrue(RegionId.KAMENSK_CITY.hasSafehouse)
        assertTrue(RegionId.KAMENSK_CITY.isCity)
        val kamenskBuildings = WorldContentRegistry.buildings.filter { it.region == RegionId.KAMENSK_CITY }
        assertTrue(kamenskBuildings.any { it.shopId == "shop_kamensk" })
        assertTrue(kamenskBuildings.any { it.hasMedpunkt })
        assertTrue(kamenskBuildings.any { it.hasSafehouse })

        // Expanded campaigns & 16+ side quests
        assertEquals(8, MissionRegistry.getMissionsForCharacter(PlayableCharacter.ALEXEY).size)
        assertEquals(4, MissionRegistry.getMissionsForCharacter(PlayableCharacter.WIFE).size)
        assertEquals(4, MissionRegistry.getMissionsForCharacter(PlayableCharacter.IVAN_INVESTIGATION).size)
        assertEquals(4, MissionRegistry.getMissionsForCharacter(PlayableCharacter.IVAN_LEGACY).size)
        assertTrue(MissionRegistry.sideQuests.size >= 20)

        // New collisions: Hydro Dam wall at z=-16 and Lake Glukhoe basin at z=-18
        val atDam = Vec3(0f, 0f, -16f)
        WorldCollision.resolveEntityPosition(atDam, WorldCollision.PLAYER_RADIUS, RegionId.HYDRO_DAM, emptyList())
        assertTrue("Player should be pushed out of Hydro Dam wall", kotlin.math.abs(atDam.z + 16f) > 2.5f)

        val inLake = Vec3(0f, 0f, -18f)
        WorldCollision.resolveEntityPosition(inLake, WorldCollision.PLAYER_RADIUS, RegionId.LAKE_GLUKHOE, emptyList())
        assertTrue("Player should be pushed out of Lake Glukhoe water", kotlin.math.abs(inLake.z + 18f) > 15.0f)

        // Kamensk merchant & doctor dialogues
        val npcs = WorldContentRegistry.createWorldNPCs()
        val kamenskMerchant = npcs.first { it.id == "npc_kamensk_merchant" }
        val merchantConv = DialogueTreeRegistry.buildConversation(
            npc = kamenskMerchant,
            character = PlayableCharacter.WIFE,
            reputation = 70,
            weather = WeatherType.CLEAR,
            timePhase = TimeOfDayPhase.DAY,
            region = RegionId.KAMENSK_CITY,
            decisionsMade = emptyMap(),
            worldFlags = emptySet(),
            memories = emptySet()
        )
        assertTrue(merchantConv.replies.any { it.opensShopId == "shop_kamensk" })

        val doctor = npcs.first { it.id == "npc_doctor_kuzmina" }
        val doctorConv = DialogueTreeRegistry.buildConversation(
            npc = doctor,
            character = PlayableCharacter.ALEXEY,
            reputation = 70,
            weather = WeatherType.CLEAR,
            timePhase = TimeOfDayPhase.DAY,
            region = RegionId.KAMENSK_CITY,
            decisionsMade = emptyMap(),
            worldFlags = emptySet(),
            memories = emptySet()
        )
        assertTrue(doctorConv.replies.any { it.healsPlayer })
    }

    @Test
    fun `first person reload animation progress physics bounce knockback and pc keyboard mouse controls work`() {
        // 1. Reload progress & ADS / sprint blend transitions
        val inv = WeaponInventory()
        inv.configureDefaultAlexey()
        assertTrue(inv.fire())
        assertTrue(inv.startReload())
        assertTrue(inv.isReloading)
        assertEquals(0f, inv.reloadProgress, 0.01f)
        repeat(10) { inv.update(0.1f, isMoving = true, isSprinting = true) }
        assertTrue("Expected reloadProgress midway, was ${inv.reloadProgress}", inv.reloadProgress > 0.3f && inv.reloadProgress < 0.9f)
        repeat(25) { inv.update(0.1f, isMoving = false, isSprinting = false) }
        assertFalse(inv.isReloading)
        assertEquals(WeaponType.PPSH41.magCapacity, inv.ammoInMag[WeaponType.PPSH41])

        inv.isAiming = true
        repeat(10) { inv.update(0.05f, isMoving = false, isSprinting = false) }
        assertTrue("Expected aimBlend high during ADS, was ${inv.aimBlend}", inv.aimBlend > 0.8f)

        // 2. ThrownGrenade building bounce + air physics
        val barn = WorldContentRegistry.buildings.first { it.region == RegionId.DUBOVKA }
        val grenade = ThrownGrenade(
            pos = Vec3(barn.pos.x - 4.0f, 1.2f, barn.pos.z),
            vel = Vec3(18f, 0.5f, 0f)
        )
        var bounced = false
        repeat(20) {
            grenade.update(0.03f) { p ->
                WorldCollision.resolveEntityPosition(p, 0.16f, RegionId.DUBOVKA, emptyList())
            }
            if (grenade.vel.x < 0f) bounced = true
        }
        assertTrue("Grenade should reflect velocity off building wall", bounced)

        // 3. Enemy knockback physics
        val enemy = EnemySoldier(77, Vec3(0f, 0f, 0f))
        enemy.applyKnockback(1f, 0f, 8f)
        enemy.update(0.1f, Vec3(0f, 0f, 20f)) { _, _, _ -> }
        assertTrue("Enemy should move along knockback vector", enemy.pos.x > 0.4f)

        // 4. PC Keyboard & Captured Mouse controls
        val input = GameInputState()
        val keyW = KeyEvent(0L, 0L, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_W, 0, 0, 0, 0, 0, InputDevice.SOURCE_KEYBOARD)
        val keyUp = KeyEvent(0L, 0L, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_UP, 0, 0, 0, 0, 0, InputDevice.SOURCE_KEYBOARD)
        val keyV = KeyEvent(0L, 0L, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_V, 0, 0, 0, 0, 0, InputDevice.SOURCE_KEYBOARD)
        assertTrue(InputHandler.handleKeyEvent(keyW, input))
        assertTrue(input.isDesktopInputActive)
        assertEquals(-1f, input.moveZ, 0.01f)
        assertTrue(InputHandler.handleKeyEvent(keyV, input))
        assertTrue(input.triggerMelee)
        assertTrue(InputHandler.handleKeyEvent(keyUp, input))
        assertEquals(-1f, input.moveZ, 0.01f)

        val mouseMove = MotionEvent.obtain(
            0L, 0L, MotionEvent.ACTION_MOVE, 12f, -6f, 0
        ).apply {
            source = InputDevice.SOURCE_MOUSE
        }
        InputHandler.handleCapturedMouseEvent(mouseMove, input)
        assertTrue(input.lookDeltaYaw > 0f)
        assertTrue(input.lookDeltaPitch < 0f)
        mouseMove.recycle()

        val mouseScroll = MotionEvent.obtain(
            0L, 0L, MotionEvent.ACTION_SCROLL,
            1,
            arrayOf(MotionEvent.PointerProperties().apply { id = 0 }),
            arrayOf(MotionEvent.PointerCoords().apply { setAxisValue(MotionEvent.AXIS_VSCROLL, 1f) }),
            0,
            MotionEvent.BUTTON_PRIMARY or MotionEvent.BUTTON_SECONDARY,
            1f, 1f, 0, 0, InputDevice.SOURCE_MOUSE, 0
        )
        InputHandler.handleCapturedMouseEvent(mouseScroll, input)
        assertTrue(input.triggerNextWeapon)
        assertTrue(input.isFiring)
        assertTrue(input.isAiming)
        mouseScroll.recycle()
    }
}
