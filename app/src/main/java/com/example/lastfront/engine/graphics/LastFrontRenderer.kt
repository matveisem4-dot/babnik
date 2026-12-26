package com.example.lastfront.engine.graphics

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.lastfront.engine.math.Vec3
import com.example.lastfront.engine.models.CharacterMeshGenerator
import com.example.lastfront.engine.models.GltfLoader
import com.example.lastfront.engine.models.LoadedGltfModel
import com.example.lastfront.engine.models.SoldierFaction
import com.example.lastfront.engine.models.WeaponMeshGenerator
import com.example.lastfront.engine.models.WorldMeshGenerator
import com.example.lastfront.game.world.PropKind
import com.example.lastfront.game.world.WorldCollision
import com.example.lastfront.game.ai.AllySoldier
import com.example.lastfront.game.ai.AnimalSpecies
import com.example.lastfront.game.ai.EnemySoldier
import com.example.lastfront.game.ai.TankEntity
import com.example.lastfront.game.ai.WildlifeEntity
import com.example.lastfront.game.ai.WorldNPC
import com.example.lastfront.game.combat.ThrownGrenade
import com.example.lastfront.game.combat.WeaponDrawState
import com.example.lastfront.game.combat.WeaponType
import com.example.lastfront.game.core.NPCRole
import com.example.lastfront.game.core.PlayableCharacter
import com.example.lastfront.game.core.RegionId
import com.example.lastfront.game.core.WeatherType
import com.example.lastfront.game.save.GraphicsQuality
import com.example.lastfront.game.world.WorldContentRegistry
import java.util.concurrent.atomic.AtomicReference
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class FootprintMarker(val x: Float, val z: Float, var life: Float = 8f)

data class ProjectedEnemyMarker(
    val id: Int,
    val screenX: Float,
    val screenY: Float,
    val distanceMeters: Float,
    val isOfficer: Boolean
)

data class ProjectedGuidePoint(
    val screenX: Float,
    val screenY: Float
)

data class HudProjectionState(
    val enemyMarkers: List<ProjectedEnemyMarker> = emptyList(),
    val guideLinePoints: List<ProjectedGuidePoint> = emptyList(),
    val objectiveEdgeAngleRad: Float? = null
)

data class ActiveExplosionEffect(
    val pos: Vec3,
    var age: Float = 0f,
    val duration: Float = 1.15f,
    val maxRadius: Float = 6.2f
)

class RenderWorldState {
    var playerPos = Vec3(0f, 0f, 22f)
    var playerYaw = 180f
    var playerPitch = 0f
    var playerEyeHeight = 1.65f
    var playerWalkPhase = 0f
    var playerSpeedRatio = 0f
    var landingDipOffset = 0f
    var playerIsCrouching = false
    var isAiming = false
    var aimBlend = 0f
    var sprintBlend = 0f
    var isReloading = false
    var reloadProgress = 0f
    var recoilPitch = 0f
    var recoilYaw = 0f
    var recoilKickZ = 0f
    var bobOffsetX = 0f
    var bobOffsetY = 0f
    var activeCharacter = PlayableCharacter.ALEXEY
    var activeWeapon: WeaponType? = WeaponType.PPSH41
    var drawState = WeaponDrawState.EQUIPPED
    var drawProgress = 1f
    var meleeAnimProgress = 0f
    var muzzleFlashIntensity = 0f
    var muzzleFlashPos = Vec3(0f, 1.5f, 0f)
    var explosionLightPos = Vec3(0f, 100f, 0f)
    var explosionLightIntensity = 0f
    var cameraShakeIntensity = 0f
    var currentRegion = RegionId.DUBOVKA
    var weatherType = WeatherType.FOG
    var worldTimeHours = 7.5f
    var graphicsQuality = GraphicsQuality.HIGH
    var fogColor = floatArrayOf(0.42f, 0.40f, 0.38f, 1.0f)
    var fogStart = 15f
    var fogEnd = 62f
    var ambientColor = floatArrayOf(0.36f, 0.35f, 0.36f)
    var sunColor = floatArrayOf(0.88f, 0.72f, 0.56f)
    var sunDir = floatArrayOf(0.5f, -0.8f, -0.4f)
    var isFlashlightOn = false
    var abilityActiveGlow = 0f // 0..1 visual feedback for active abilities

    var enemies: List<EnemySoldier> = emptyList()
    var allies: List<AllySoldier> = emptyList()
    var tanks: List<TankEntity> = emptyList()
    var worldNPCs: List<WorldNPC> = emptyList()
    var wildlife: List<WildlifeEntity> = emptyList()
    var grenades: List<ThrownGrenade> = emptyList()
    val activeExplosions: MutableList<ActiveExplosionEffect> = mutableListOf()
    var foundSecrets: Set<String> = emptySet()
    var footprints: List<FootprintMarker> = emptyList()
    var particles = ParticleSystem(320)
    var isMenuBackgroundMode = true
    var objectiveTarget: Vec3? = null
    val hudProjectionRef = AtomicReference(HudProjectionState())
}

class LastFrontRenderer(
    private val context: Context,
    private val state: RenderWorldState,
    private val onFrameTick: (Float) -> Unit
) : GLSurfaceView.Renderer {

    private var mainProgram = 0
    private var skyProgram = 0
    private var particleProgram = 0
    private var gltfProgram = 0

    // Main shader handles
    private var aPos = 0; private var aNormal = 0; private var aColor = 0
    private var uMVP = 0; private var uMV = 0; private var uNormalMat = 0; private var uModelMat = 0
    private var uLightDir = 0; private var uLightColor = 0; private var uAmbient = 0
    private var uSkyTint = 0; private var uGroundTint = 0
    private var uFogColor = 0; private var uFogStart = 0; private var uFogEnd = 0
    private var uWetness = 0; private var uTime = 0
    private var uPointPos = 0; private var uPointColor = 0; private var uPointRadius = 0
    private var uFirePos = 0; private var uFireColor = 0; private var uFireRadius = 0
    private var uTexture = 0; private var uTexScale = 0; private var uTexStrength = 0
    private val textures = TextureManager()

    // Sky shader handles
    private var sPos = 0; private var sMVP = 0
    private var sZenith = 0; private var sHorizon = 0
    private var sSunDir = 0; private var sSunColor = 0
    private var sTime = 0; private var sStarVis = 0; private var sCloudDensity = 0

    // Particle shader handles
    private var pPos = 0; private var pColor = 0; private var pSize = 0; private var pMVP = 0

    // glTF PBR shader handles
    private var gPos = 0; private var gNormal = 0; private var gTangent = 0; private var gTexCoord = 0
    private var gMVP = 0; private var gMV = 0; private var gNormalMat = 0; private var gModelMat = 0
    private var gCameraPos = 0
    private var gLightDir = 0; private var gLightColor = 0; private var gAmbient = 0
    private var gSkyTint = 0; private var gGroundTint = 0
    private var gFogColor = 0; private var gFogStart = 0; private var gFogEnd = 0
    private var gWetness = 0; private var gTime = 0
    private var gPointPos = 0; private var gPointColor = 0; private var gPointRadius = 0
    private var gFirePos = 0; private var gFireColor = 0; private var gFireRadius = 0
    private var gTexture = 0; private var gNormalMap = 0; private var gMrMap = 0
    private var gBaseTint = 0; private var gUseTexture = 0
    private var gUseNormalMap = 0; private var gUseMrMap = 0
    private var gMetallicFactor = 0; private var gRoughnessFactor = 0
    private var gAlphaCutoff = 0

    // Real PBR 3D glTF models from repository
    private var factoryModel: LoadedGltfModel? = null
    private var ppshModel: LoadedGltfModel? = null
    private var pistolModel: LoadedGltfModel? = null
    private var sovietSoldierModel: LoadedGltfModel? = null
    private var germanSoldierModel: LoadedGltfModel? = null
    private var t34TankModel: LoadedGltfModel? = null
    private var bunkerModel: LoadedGltfModel? = null
    private var villageHouseModel: LoadedGltfModel? = null
    private var gravityDamModel: LoadedGltfModel? = null
    private var treeModel: LoadedGltfModel? = null
    private var boarModel: LoadedGltfModel? = null
    private var wolfModel: LoadedGltfModel? = null
    private var zhiguliRedModel: LoadedGltfModel? = null
    private var zhiguliBlueModel: LoadedGltfModel? = null
    private var zhiguliGreenModel: LoadedGltfModel? = null
    private var zhiguliGrayModel: LoadedGltfModel? = null

    // Cached 3D Meshes
    private lateinit var skyDomeMesh: Mesh
    private lateinit var terrainMesh: Mesh
    private lateinit var shadowMesh: Mesh
    private lateinit var campfireMesh: Mesh
    private lateinit var telegraphPoleMesh: Mesh
    private lateinit var houseMesh: Mesh
    private lateinit var pineMesh: Mesh
    private lateinit var bunkerMesh: Mesh
    private lateinit var hedgehogMesh: Mesh
    private lateinit var sandbagMesh: Mesh
    private lateinit var sovietTankMesh: Mesh
    private lateinit var germanTankMesh: Mesh
    private lateinit var shopStallMesh: Mesh
    private lateinit var mountainMesh: Mesh
    private lateinit var stationMesh: Mesh
    private lateinit var birdMesh: Mesh
    private lateinit var deerMesh: Mesh
    private lateinit var boarMesh: Mesh
    private lateinit var wolfMesh: Mesh
    private lateinit var hareMesh: Mesh
    private lateinit var explosionSphereMesh: Mesh
    private lateinit var smokeCloudMesh: Mesh
    private lateinit var explosionRingMesh: Mesh
    private lateinit var fenceMesh: Mesh
    private lateinit var cratesMesh: Mesh
    private lateinit var secretCrateMesh: Mesh
    private lateinit var footprintMesh: Mesh
    private lateinit var townHallMesh: Mesh
    private lateinit var tenementMesh: Mesh
    private lateinit var medpunktMesh: Mesh
    private lateinit var damMesh: Mesh
    private lateinit var waterBasinMesh: Mesh
    private lateinit var mineHeadframeMesh: Mesh
    private lateinit var caveMouthMesh: Mesh
    private lateinit var researchLabMesh: Mesh

    private lateinit var sovietBody: Mesh; private lateinit var sovietHead: Mesh; private lateinit var sovietArms: Mesh
    private lateinit var sovietLegL: Mesh; private lateinit var sovietLegR: Mesh
    private lateinit var germanBody: Mesh; private lateinit var germanHead: Mesh; private lateinit var germanArms: Mesh
    private lateinit var germanLegL: Mesh; private lateinit var germanLegR: Mesh
    private lateinit var civilianBody: Mesh; private lateinit var merchantBody: Mesh
    private lateinit var strangerBody: Mesh; private lateinit var ivanBody: Mesh

    private lateinit var ppshMesh: Mesh; private lateinit var mosinMesh: Mesh
    private lateinit var mp40Mesh: Mesh; private lateinit var tt33Mesh: Mesh
    private lateinit var grenadeMesh: Mesh
    private lateinit var freeHandsMale: Mesh; private lateinit var freeHandsFemale: Mesh
    private lateinit var reloadBoxMagMesh: Mesh; private lateinit var reloadDrumMagMesh: Mesh
    private lateinit var reloadHandMale: Mesh; private lateinit var reloadHandFemale: Mesh
    private var viewportAspect = 16f / 9f

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)
    private val normalMatrix = FloatArray(16)
    private val normalMatrixTransposed = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val viewIdentity = FloatArray(16)
    private val skyModelMatrix = FloatArray(16)

    private var initStage = 0
    private var sceneReady = false
    private var lastTimeNs = System.nanoTime()
    private var elapsedTime = 0f
    private var menuOrbitAngle = 0f
    private var emberSpawnAccum = 0f
    private var weatherSpawnAccum = 0f
    private var dustSpawnAccum = 0f

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        Matrix.setIdentityM(viewIdentity, 0)

        // Reset staged loader so EGL context loss/recreation rebuilds cleanly.
        initStage = 0
        sceneReady = false
        factoryModel = null
        textures.initFallbackTexture()
        textures.startAsyncGeneration()
        lastTimeNs = System.nanoTime()
    }

    private fun initShaders() {
        mainProgram = ShaderUtils.createProgram(ShaderUtils.VERTEX_SHADER_MAIN, ShaderUtils.FRAGMENT_SHADER_MAIN)
        skyProgram = ShaderUtils.createProgram(ShaderUtils.VERTEX_SHADER_SKY, ShaderUtils.FRAGMENT_SHADER_SKY)
        particleProgram = ShaderUtils.createProgram(ShaderUtils.VERTEX_SHADER_PARTICLE, ShaderUtils.FRAGMENT_SHADER_PARTICLE)

        aPos = GLES20.glGetAttribLocation(mainProgram, "a_Position")
        aNormal = GLES20.glGetAttribLocation(mainProgram, "a_Normal")
        aColor = GLES20.glGetAttribLocation(mainProgram, "a_Color")
        uMVP = GLES20.glGetUniformLocation(mainProgram, "u_MVPMatrix")
        uMV = GLES20.glGetUniformLocation(mainProgram, "u_MVMatrix")
        uNormalMat = GLES20.glGetUniformLocation(mainProgram, "u_NormalMatrix")
        uModelMat = GLES20.glGetUniformLocation(mainProgram, "u_ModelMatrix")
        uLightDir = GLES20.glGetUniformLocation(mainProgram, "u_LightDir")
        uLightColor = GLES20.glGetUniformLocation(mainProgram, "u_LightColor")
        uAmbient = GLES20.glGetUniformLocation(mainProgram, "u_AmbientColor")
        uSkyTint = GLES20.glGetUniformLocation(mainProgram, "u_SkyTint")
        uGroundTint = GLES20.glGetUniformLocation(mainProgram, "u_GroundTint")
        uFogColor = GLES20.glGetUniformLocation(mainProgram, "u_FogColor")
        uFogStart = GLES20.glGetUniformLocation(mainProgram, "u_FogStart")
        uFogEnd = GLES20.glGetUniformLocation(mainProgram, "u_FogEnd")
        uWetness = GLES20.glGetUniformLocation(mainProgram, "u_Wetness")
        uTime = GLES20.glGetUniformLocation(mainProgram, "u_Time")
        uPointPos = GLES20.glGetUniformLocation(mainProgram, "u_PointLightPos")
        uPointColor = GLES20.glGetUniformLocation(mainProgram, "u_PointLightColor")
        uPointRadius = GLES20.glGetUniformLocation(mainProgram, "u_PointLightRadius")
        uFirePos = GLES20.glGetUniformLocation(mainProgram, "u_FirePos")
        uFireColor = GLES20.glGetUniformLocation(mainProgram, "u_FireColor")
        uFireRadius = GLES20.glGetUniformLocation(mainProgram, "u_FireRadius")
        uTexture = GLES20.glGetUniformLocation(mainProgram, "u_Texture")
        uTexScale = GLES20.glGetUniformLocation(mainProgram, "u_TexScale")
        uTexStrength = GLES20.glGetUniformLocation(mainProgram, "u_TexStrength")

        sPos = GLES20.glGetAttribLocation(skyProgram, "a_Position")
        sMVP = GLES20.glGetUniformLocation(skyProgram, "u_MVPMatrix")
        sZenith = GLES20.glGetUniformLocation(skyProgram, "u_ZenithColor")
        sHorizon = GLES20.glGetUniformLocation(skyProgram, "u_HorizonColor")
        sSunDir = GLES20.glGetUniformLocation(skyProgram, "u_SunDir")
        sSunColor = GLES20.glGetUniformLocation(skyProgram, "u_SunColor")
        sTime = GLES20.glGetUniformLocation(skyProgram, "u_Time")
        sStarVis = GLES20.glGetUniformLocation(skyProgram, "u_StarVisibility")
        sCloudDensity = GLES20.glGetUniformLocation(skyProgram, "u_CloudDensity")

        pPos = GLES20.glGetAttribLocation(particleProgram, "a_Position")
        pColor = GLES20.glGetAttribLocation(particleProgram, "a_Color")
        pSize = GLES20.glGetAttribLocation(particleProgram, "a_Size")
        pMVP = GLES20.glGetUniformLocation(particleProgram, "u_MVPMatrix")

        gltfProgram = ShaderUtils.createProgram(ShaderUtils.VERTEX_SHADER_GLTF, ShaderUtils.FRAGMENT_SHADER_GLTF)
        gPos = GLES20.glGetAttribLocation(gltfProgram, "a_Position")
        gNormal = GLES20.glGetAttribLocation(gltfProgram, "a_Normal")
        gTangent = GLES20.glGetAttribLocation(gltfProgram, "a_Tangent")
        gTexCoord = GLES20.glGetAttribLocation(gltfProgram, "a_TexCoord")
        gMVP = GLES20.glGetUniformLocation(gltfProgram, "u_MVPMatrix")
        gMV = GLES20.glGetUniformLocation(gltfProgram, "u_MVMatrix")
        gNormalMat = GLES20.glGetUniformLocation(gltfProgram, "u_NormalMatrix")
        gModelMat = GLES20.glGetUniformLocation(gltfProgram, "u_ModelMatrix")
        gCameraPos = GLES20.glGetUniformLocation(gltfProgram, "u_CameraPos")
        gLightDir = GLES20.glGetUniformLocation(gltfProgram, "u_LightDir")
        gLightColor = GLES20.glGetUniformLocation(gltfProgram, "u_LightColor")
        gAmbient = GLES20.glGetUniformLocation(gltfProgram, "u_AmbientColor")
        gSkyTint = GLES20.glGetUniformLocation(gltfProgram, "u_SkyTint")
        gGroundTint = GLES20.glGetUniformLocation(gltfProgram, "u_GroundTint")
        gFogColor = GLES20.glGetUniformLocation(gltfProgram, "u_FogColor")
        gFogStart = GLES20.glGetUniformLocation(gltfProgram, "u_FogStart")
        gFogEnd = GLES20.glGetUniformLocation(gltfProgram, "u_FogEnd")
        gWetness = GLES20.glGetUniformLocation(gltfProgram, "u_Wetness")
        gTime = GLES20.glGetUniformLocation(gltfProgram, "u_Time")
        gPointPos = GLES20.glGetUniformLocation(gltfProgram, "u_PointLightPos")
        gPointColor = GLES20.glGetUniformLocation(gltfProgram, "u_PointLightColor")
        gPointRadius = GLES20.glGetUniformLocation(gltfProgram, "u_PointLightRadius")
        gFirePos = GLES20.glGetUniformLocation(gltfProgram, "u_FirePos")
        gFireColor = GLES20.glGetUniformLocation(gltfProgram, "u_FireColor")
        gFireRadius = GLES20.glGetUniformLocation(gltfProgram, "u_FireRadius")
        gTexture = GLES20.glGetUniformLocation(gltfProgram, "u_Texture")
        gNormalMap = GLES20.glGetUniformLocation(gltfProgram, "u_NormalMap")
        gMrMap = GLES20.glGetUniformLocation(gltfProgram, "u_MrMap")
        gBaseTint = GLES20.glGetUniformLocation(gltfProgram, "u_BaseTint")
        gUseTexture = GLES20.glGetUniformLocation(gltfProgram, "u_UseTexture")
        gUseNormalMap = GLES20.glGetUniformLocation(gltfProgram, "u_UseNormalMap")
        gUseMrMap = GLES20.glGetUniformLocation(gltfProgram, "u_UseMrMap")
        gMetallicFactor = GLES20.glGetUniformLocation(gltfProgram, "u_MetallicFactor")
        gRoughnessFactor = GLES20.glGetUniformLocation(gltfProgram, "u_RoughnessFactor")
        gAlphaCutoff = GLES20.glGetUniformLocation(gltfProgram, "u_AlphaCutoff")
    }

    private fun advanceInitStage() {
        when (initStage) {
            0 -> {
                // Swap frame 1 immediately with only a clean clear so SurfaceSyncGroup never times out.
            }
            1 -> initShaders()
            2 -> {
                skyDomeMesh = WorldMeshGenerator.buildSkyDome(620f)
                terrainMesh = WorldMeshGenerator.buildTerrainPlane(560f, 560f, 0.30f, 0.25f, 0.17f)
                shadowMesh = WorldMeshGenerator.buildContactShadow()
                campfireMesh = WorldMeshGenerator.buildCampfireBarrel()
                telegraphPoleMesh = WorldMeshGenerator.buildTelegraphPole()
                fenceMesh = WorldMeshGenerator.buildWoodenFence()
                cratesMesh = WorldMeshGenerator.buildSupplyCrates()
                secretCrateMesh = WorldMeshGenerator.buildPickupCrate(true)
                footprintMesh = MeshBuilder().addBox(0f, 0.02f, 0f, 0.22f, 0.02f, 0.34f, 0.12f, 0.10f, 0.08f, 0.7f).build()
            }
            3 -> {
                houseMesh = WorldMeshGenerator.buildDestroyedHouse()
                pineMesh = WorldMeshGenerator.buildPineTree()
                bunkerMesh = WorldMeshGenerator.buildBunker()
                hedgehogMesh = WorldMeshGenerator.buildCzechHedgehog()
                sandbagMesh = WorldMeshGenerator.buildSandbagWall()
                sovietTankMesh = WorldMeshGenerator.buildTank(true)
                germanTankMesh = WorldMeshGenerator.buildTank(false)
                shopStallMesh = WorldMeshGenerator.buildShopStall()
                mountainMesh = WorldMeshGenerator.buildMountain(54f, 68f)
                stationMesh = WorldMeshGenerator.buildRailwayStation()
            }
            4 -> {
                birdMesh = WorldMeshGenerator.buildBird()
                deerMesh = WorldMeshGenerator.buildDeer()
                boarMesh = WorldMeshGenerator.buildBoar()
                wolfMesh = WorldMeshGenerator.buildWolf()
                hareMesh = WorldMeshGenerator.buildHare()
                explosionSphereMesh = WorldMeshGenerator.buildExplosionSphere()
                smokeCloudMesh = WorldMeshGenerator.buildSmokeCloud()
                explosionRingMesh = WorldMeshGenerator.buildExplosionRing()
            }
            5 -> {
                sovietBody = CharacterMeshGenerator.buildSoldierBody(SoldierFaction.SOVIET)
                sovietHead = CharacterMeshGenerator.buildSoldierHead(SoldierFaction.SOVIET)
                sovietArms = CharacterMeshGenerator.buildSoldierArms(SoldierFaction.SOVIET)
                sovietLegL = CharacterMeshGenerator.buildSoldierLeg(SoldierFaction.SOVIET, true)
                sovietLegR = CharacterMeshGenerator.buildSoldierLeg(SoldierFaction.SOVIET, false)

                germanBody = CharacterMeshGenerator.buildSoldierBody(SoldierFaction.GERMAN)
                germanHead = CharacterMeshGenerator.buildSoldierHead(SoldierFaction.GERMAN)
                germanArms = CharacterMeshGenerator.buildSoldierArms(SoldierFaction.GERMAN)
                germanLegL = CharacterMeshGenerator.buildSoldierLeg(SoldierFaction.GERMAN, true)
                germanLegR = CharacterMeshGenerator.buildSoldierLeg(SoldierFaction.GERMAN, false)

                civilianBody = CharacterMeshGenerator.buildStyledNPCBody(0.45f, 0.38f, 0.32f, hasScarvesOrApron = true)
                merchantBody = CharacterMeshGenerator.buildStyledNPCBody(0.38f, 0.28f, 0.22f, hasScarvesOrApron = true)
                strangerBody = CharacterMeshGenerator.buildStyledNPCBody(0.14f, 0.14f, 0.18f, hasScarvesOrApron = false)
                ivanBody = CharacterMeshGenerator.buildStyledNPCBody(0.28f, 0.34f, 0.24f, hasScarvesOrApron = true)
            }
            6 -> {
                ppshMesh = WeaponMeshGenerator.buildPPSh41()
                mosinMesh = WeaponMeshGenerator.buildMosinNagant()
                mp40Mesh = WeaponMeshGenerator.buildMP40()
                tt33Mesh = WeaponMeshGenerator.buildTT33()
                grenadeMesh = WeaponMeshGenerator.buildGrenadeF1()
                freeHandsMale = WeaponMeshGenerator.buildFreeHands(false)
                freeHandsFemale = WeaponMeshGenerator.buildFreeHands(true)
                reloadBoxMagMesh = WeaponMeshGenerator.buildReloadBoxMag()
                reloadDrumMagMesh = WeaponMeshGenerator.buildReloadDrumMag()
                reloadHandMale = WeaponMeshGenerator.buildReloadLeftHand(false)
                reloadHandFemale = WeaponMeshGenerator.buildReloadLeftHand(true)
            }
            7 -> {
                townHallMesh = WorldMeshGenerator.buildKamenskTownHall()
                tenementMesh = WorldMeshGenerator.buildCityTenement()
                medpunktMesh = WorldMeshGenerator.buildMedpunktTent()
                damMesh = WorldMeshGenerator.buildHydroDam()
                waterBasinMesh = WorldMeshGenerator.buildWaterBasin(62f, 40f)
                mineHeadframeMesh = WorldMeshGenerator.buildMineHeadframe()
                caveMouthMesh = WorldMeshGenerator.buildCaveMouth()
                researchLabMesh = WorldMeshGenerator.buildResearchLab()
            }
            8 -> {
                factoryModel = loadSafe { GltfLoader.loadFromAssets(context, "factory", targetWidth = WorldCollision.FACTORY_TARGET_WIDTH) }
                villageHouseModel = loadSafe { GltfLoader.loadFromAssets(context, "models/village_house", targetWidth = 7.4f) }
                bunkerModel = loadSafe { GltfLoader.loadFromAssets(context, "models/bunker", targetWidth = 7.8f) }
            }
            9 -> {
                gravityDamModel = loadSafe { GltfLoader.loadFromAssets(context, "models/gravity_dam", targetWidth = 42f) }
                treeModel = loadSafe { GltfLoader.loadFromAssets(context, "models/tree", targetWidth = 9.0f, targetHeight = 10.5f) }
                t34TankModel = loadSafe { GltfLoader.loadFromAssets(context, "models/t34_tank", targetWidth = 6.8f) }
            }
            10 -> {
                sovietSoldierModel = loadSafe {
                    GltfLoader.loadFromAssets(context, "models/soviet_soldier", targetHeight = 1.82f, preRotateXDeg = 90f)
                }
                germanSoldierModel = loadSafe {
                    GltfLoader.loadFromAssets(context, "models/german_soldier", targetHeight = 1.84f)
                }
            }
            11 -> {
                boarModel = loadSafe { GltfLoader.loadFromAssets(context, "models/boar", targetHeight = 0.95f) }
                wolfModel = loadSafe {
                    GltfLoader.loadFromAssets(
                        context, "models/wolf",
                        targetHeight = 0.88f,
                        preRotateYDeg = 90f,
                        excludeNodeNames = setOf("Plane_unnamed_0")
                    )
                }
                zhiguliRedModel = loadSafe { GltfLoader.loadFromAssets(context, "models/zhiguli", targetWidth = 4.2f, onlyNodeNames = setOf("zhiguli_red_zhiguli_red_0")) }
                zhiguliBlueModel = loadSafe { GltfLoader.loadFromAssets(context, "models/zhiguli", targetWidth = 4.2f, onlyNodeNames = setOf("zhiguli_blue_zhiguli_blue_0")) }
                zhiguliGreenModel = loadSafe { GltfLoader.loadFromAssets(context, "models/zhiguli", targetWidth = 4.2f, onlyNodeNames = setOf("zhiguli_green_zhiguli_green_0")) }
                zhiguliGrayModel = loadSafe { GltfLoader.loadFromAssets(context, "models/zhiguli", targetWidth = 4.2f, onlyNodeNames = setOf("zhiguli_gray_zhiguli_gray_0")) }
            }
            12 -> {
                ppshModel = loadSafe { GltfLoader.loadFromAssets(context, "models/ppsh", targetWidth = 0.62f, centerY = true) }
                pistolModel = loadSafe { GltfLoader.loadFromAssets(context, "models/pistol", targetWidth = 0.28f, preRotateYDeg = -90f, centerY = true) }
                sceneReady = true
                lastTimeNs = System.nanoTime()
            }
        }
        initStage++
    }

    private inline fun loadSafe(block: () -> LoadedGltfModel): LoadedGltfModel? = try {
        block()
    } catch (_: Exception) {
        null
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        viewportAspect = width.toFloat() / height.coerceAtLeast(1).toFloat()
        val fov = if (state.isMenuBackgroundMode) 66f else (68f - state.aimBlend * 18f)
        Matrix.perspectiveM(projMatrix, 0, fov, viewportAspect, 0.06f, 720f)
    }

    private fun getCampfirePositionsForRegion(region: RegionId): List<Vec3> = when (region) {
        RegionId.DUBOVKA -> listOf(Vec3(3.6f, 0f, 10.5f), Vec3(-4.2f, 0f, -3.5f))
        RegionId.PINE_FOREST -> listOf(Vec3(2.8f, 0f, 6.5f))
        RegionId.HEIGHT_194 -> listOf(Vec3(-2.5f, 0f, 9.0f), Vec3(5.0f, 0f, -5.0f))
        RegionId.FACTORY_CITY -> listOf(Vec3(-3.2f, 0f, 6.0f), Vec3(6.8f, 0f, -2.5f))
        RegionId.MILITARY_BASE -> listOf(Vec3(4.5f, 0f, -8.5f), Vec3(-5.0f, 0f, 5.5f))
        RegionId.NEMAN_BRIDGE -> listOf(Vec3(0f, 0f, 9.5f), Vec3(-7.0f, 0f, -2.0f))
        RegionId.KAMENSK_CITY -> listOf(Vec3(2.5f, 0f, 6.0f), Vec3(-6.0f, 0f, -4.0f))
        RegionId.HYDRO_DAM -> listOf(Vec3(6.0f, 0f, 6.5f))
        RegionId.SOSNOVKA -> listOf(Vec3(1.5f, 0f, 7.5f))
        RegionId.LAKE_GLUKHOE -> listOf(Vec3(-1.5f, 0f, 10.0f))
        RegionId.POLYANSKOE -> listOf(Vec3(-2.0f, 0f, 6.5f))
        RegionId.RUDNY_SETTLEMENT -> listOf(Vec3(4.0f, 0f, 5.0f))
        RegionId.QUIET_SWAMP -> listOf(Vec3(-5.5f, 0f, 8.5f))
        RegionId.ABANDONED_NII -> listOf(Vec3(6.5f, 0f, 6.0f))
        else -> listOf(Vec3(3.0f, 0f, 8.0f))
    }

    private fun updateAtmosphericParticles(dt: Float, firePositions: List<Vec3>) {
        val densityScale = when (state.graphicsQuality) {
            GraphicsQuality.LOW -> 0.45f
            GraphicsQuality.MEDIUM -> 0.78f
            GraphicsQuality.HIGH -> 1.0f
        }
        emberSpawnAccum += dt * densityScale
        if (emberSpawnAccum >= 0.09f) {
            emberSpawnAccum = 0f
            val fp = firePositions.firstOrNull()
            if (fp != null) state.particles.spawnCampfireEmber(fp)
        }

        val isSnow = state.weatherType == WeatherType.SNOW
        val isWetWeather = state.weatherType == WeatherType.RAIN || state.weatherType == WeatherType.STORM || isSnow
        if (isWetWeather) {
            weatherSpawnAccum += dt * densityScale
            val interval = if (state.weatherType == WeatherType.STORM) 0.025f else 0.045f
            var spawns = 0
            while (weatherSpawnAccum >= interval && spawns < 3) {
                weatherSpawnAccum -= interval
                state.particles.spawnWeatherParticle(state.playerPos, isSnow = isSnow)
                spawns++
            }
        } else {
            dustSpawnAccum += dt * densityScale
            if (dustSpawnAccum >= 0.14f) {
                dustSpawnAccum = 0f
                state.particles.spawnDustMote(state.playerPos)
            }
        }
    }

    override fun onDrawFrame(gl: GL10?) {
        if (!sceneReady) {
            // Atmospheric warm-dusk clear so the first frame swaps immediately under SurfaceSyncGroup's 1000ms limit.
            GLES20.glClearColor(0.18f, 0.16f, 0.15f, 1.0f)
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
            advanceInitStage()
            return
        }

        textures.uploadNextPendingTexture()

        val now = System.nanoTime()
        val dt = ((now - lastTimeNs) / 1_000_000_000.0).toFloat().coerceIn(0.001f, 0.05f)
        lastTimeNs = now
        elapsedTime += dt

        onFrameTick(dt)
        val firePositions = getCampfirePositionsForRegion(state.currentRegion)
        updateAtmosphericParticles(dt, firePositions)
        state.particles.update(dt)

        val qualityFogScale = when (state.graphicsQuality) {
            GraphicsQuality.LOW -> 0.72f
            GraphicsQuality.MEDIUM -> 0.88f
            GraphicsQuality.HIGH -> 1.0f
        }

        // Smooth 24-hour keyframe interpolation so sky, sun, horizon and fog NEVER snap abruptly
        val hour = ((state.worldTimeHours % 24f) + 24f) % 24f
        val skyKeys = arrayOf(
            // h,    zenithR,G,B,              horizonR,G,B,             sunR,G,B,              daylight, stars
            floatArrayOf(0.0f,  0.04f, 0.06f, 0.13f,  0.10f, 0.14f, 0.22f,  0.30f, 0.38f, 0.56f,  0.28f, 1.0f),
            floatArrayOf(4.2f,  0.06f, 0.09f, 0.18f,  0.18f, 0.20f, 0.28f,  0.36f, 0.42f, 0.58f,  0.34f, 0.85f),
            floatArrayOf(6.2f,  0.24f, 0.30f, 0.46f,  0.76f, 0.52f, 0.36f,  0.96f, 0.68f, 0.44f,  0.64f, 0.25f),
            floatArrayOf(8.5f,  0.28f, 0.40f, 0.60f,  0.78f, 0.68f, 0.52f,  1.02f, 0.86f, 0.64f,  0.88f, 0.0f),
            floatArrayOf(12.5f, 0.26f, 0.45f, 0.70f,  0.74f, 0.71f, 0.60f,  1.05f, 0.96f, 0.82f,  1.00f, 0.0f),
            floatArrayOf(16.8f, 0.29f, 0.41f, 0.60f,  0.80f, 0.67f, 0.48f,  1.08f, 0.84f, 0.58f,  0.90f, 0.0f),
            floatArrayOf(19.0f, 0.24f, 0.21f, 0.35f,  0.86f, 0.46f, 0.24f,  1.12f, 0.58f, 0.30f,  0.62f, 0.22f),
            floatArrayOf(21.2f, 0.08f, 0.10f, 0.20f,  0.24f, 0.20f, 0.26f,  0.42f, 0.40f, 0.54f,  0.34f, 0.80f),
            floatArrayOf(24.0f, 0.04f, 0.06f, 0.13f,  0.10f, 0.14f, 0.22f,  0.30f, 0.38f, 0.56f,  0.28f, 1.0f)
        )
        var k0 = skyKeys[0]
        var k1 = skyKeys[1]
        for (i in 0 until skyKeys.size - 1) {
            if (hour >= skyKeys[i][0] && hour <= skyKeys[i + 1][0]) {
                k0 = skyKeys[i]
                k1 = skyKeys[i + 1]
                break
            }
        }
        val span = (k1[0] - k0[0]).coerceAtLeast(0.001f)
        val rawT = ((hour - k0[0]) / span).coerceIn(0f, 1f)
        val t = rawT * rawT * (3f - 2f * rawT) // smoothstep easing
        fun lerp(a: Float, b: Float) = a + (b - a) * t

        val daylight = lerp(k0[10], k1[10])
        val isNightBlend = (1f - daylight).coerceIn(0f, 1f)
        val wetness = when (state.weatherType) {
            WeatherType.RAIN -> 0.72f
            WeatherType.STORM -> 0.95f
            WeatherType.FOG -> 0.25f
            WeatherType.SNOW -> 0.30f
            WeatherType.CLEAR -> 0.0f
        }
        val cloudDensity = when (state.weatherType) {
            WeatherType.STORM -> 1.0f
            WeatherType.RAIN -> 0.85f
            WeatherType.SNOW -> 0.78f
            WeatherType.FOG -> 0.65f
            WeatherType.CLEAR -> 0.28f
        }
        val starVis = (lerp(k0[11], k1[11]) * (1f - cloudDensity * 0.65f)).coerceIn(0f, 1f)

        val weatherTint = when (state.weatherType) {
            WeatherType.STORM -> floatArrayOf(0.18f, 0.21f, 0.25f, 0.55f)
            WeatherType.RAIN -> floatArrayOf(0.28f, 0.32f, 0.37f, 0.42f)
            WeatherType.SNOW -> floatArrayOf(0.60f, 0.65f, 0.72f, 0.36f)
            WeatherType.FOG -> floatArrayOf(0.54f, 0.52f, 0.46f, 0.24f)
            WeatherType.CLEAR -> floatArrayOf(0f, 0f, 0f, 0f)
        }
        val wMix = weatherTint[3]
        val zenith = floatArrayOf(
            lerp(k0[1], k1[1]) * (1f - wMix) + (weatherTint[0] * (0.32f + 0.68f * daylight)) * wMix,
            lerp(k0[2], k1[2]) * (1f - wMix) + (weatherTint[1] * (0.32f + 0.68f * daylight)) * wMix,
            lerp(k0[3], k1[3]) * (1f - wMix) + (weatherTint[2] * (0.32f + 0.68f * daylight)) * wMix
        )
        val horizon = floatArrayOf(
            lerp(k0[4], k1[4]) * (1f - wMix) + ((weatherTint[0] + 0.14f) * (0.32f + 0.68f * daylight)) * wMix,
            lerp(k0[5], k1[5]) * (1f - wMix) + ((weatherTint[1] + 0.14f) * (0.32f + 0.68f * daylight)) * wMix,
            lerp(k0[6], k1[6]) * (1f - wMix) + ((weatherTint[2] + 0.14f) * (0.32f + 0.68f * daylight)) * wMix
        )
        val dynSunColor = floatArrayOf(
            lerp(k0[7], k1[7]) * (1f - wMix * 0.55f) + 0.52f * wMix * 0.55f,
            lerp(k0[8], k1[8]) * (1f - wMix * 0.55f) + 0.54f * wMix * 0.55f,
            lerp(k0[9], k1[9]) * (1f - wMix * 0.55f) + 0.58f * wMix * 0.55f
        )

        // Smooth continuous solar/lunar arc across the full 24h cycle (no sudden jumps)
        val sunPhase = ((hour - 6f) / 24f * 2.0 * Math.PI).toFloat()
        val dynSunDirX = -cos(sunPhase) * 0.85f
        val dynSunDirY = (-sin(sunPhase)).coerceIn(-0.92f, -0.18f) * (if (sin(sunPhase) >= -0.1f) 1f else 0.72f)
        val dynSunDirZ = -0.42f

        val fr = (horizon[0] * 0.78f + state.fogColor[0] * 0.22f * daylight + state.abilityActiveGlow * 0.12f).coerceIn(0.05f, 0.95f)
        val fg = (horizon[1] * 0.78f + state.fogColor[1] * 0.22f * daylight + state.abilityActiveGlow * 0.04f).coerceIn(0.05f, 0.95f)
        val fb = (horizon[2] * 0.78f + state.fogColor[2] * 0.22f * daylight).coerceIn(0.08f, 0.95f)

        GLES20.glClearColor(fr, fg, fb, 1.0f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // Camera setup — Crisp First-Person View with dynamic ADS FOV, head-bob & landing physics!
        val activeFov = if (state.isMenuBackgroundMode) 66f else (68f - state.aimBlend * 20f)
        Matrix.perspectiveM(projMatrix, 0, activeFov, viewportAspect, 0.06f, 720f)

        val camPosX: Float
        val camPosY: Float
        val camPosZ: Float
        if (state.isMenuBackgroundMode) {
            menuOrbitAngle += dt * 0.14f
            // Showcase the real PBR Abandoned Factory glTF landmark cleanly across the front courtyard
            val focusFactory = WorldCollision.getFactoryPlacements(state.currentRegion).firstOrNull()
            val focusX = focusFactory?.x ?: 46f
            val focusZ = focusFactory?.z ?: -62f
            camPosX = focusX + sin(menuOrbitAngle) * 19f
            camPosY = 10.2f + sin(menuOrbitAngle * 0.7f) * 1.4f
            camPosZ = focusZ + 32f + cos(menuOrbitAngle * 0.5f) * 5f
            Matrix.setLookAtM(viewMatrix, 0, camPosX, camPosY, camPosZ, focusX, 5.2f, focusZ, 0f, 1f, 0f)
        } else {
            val yawRad = Math.toRadians((state.playerYaw + state.recoilYaw).toDouble())
            val pitchRad = Math.toRadians((state.playerPitch + state.recoilPitch).coerceIn(-75f, 75f).toDouble())
            val fwdX = sin(yawRad).toFloat()
            val fwdZ = cos(yawRad).toFloat()
            val rightX = -fwdZ
            val rightZ = fwdX
            val lookX = (fwdX * cos(pitchRad)).toFloat()
            val lookY = sin(pitchRad).toFloat()
            val lookZ = (fwdZ * cos(pitchRad)).toFloat()

            val shakeAmt = state.cameraShakeIntensity
            val shakeX = if (shakeAmt > 0.005f) sin(elapsedTime * 57f) * shakeAmt * 0.18f else 0f
            val shakeY = if (shakeAmt > 0.005f) cos(elapsedTime * 49f) * shakeAmt * 0.16f else 0f
            val headBobY = sin(state.playerWalkPhase * 2f) * 0.032f * state.playerSpeedRatio * (1f - state.aimBlend * 0.72f)
            val headBobX = cos(state.playerWalkPhase) * 0.018f * state.playerSpeedRatio * (1f - state.aimBlend * 0.72f)
            val camLimit = WorldCollision.WORLD_HALF_BOUND - 0.5f

            camPosX = (state.playerPos.x + rightX * headBobX + shakeX).coerceIn(-camLimit, camLimit)
            camPosY = (state.playerPos.y + state.playerEyeHeight + headBobY + state.landingDipOffset + shakeY).coerceAtLeast(0.45f)
            camPosZ = (state.playerPos.z + rightZ * headBobX).coerceIn(-camLimit, camLimit)

            val aimTargetX = camPosX + lookX * 30f
            val aimTargetY = camPosY + lookY * 30f
            val aimTargetZ = camPosZ + lookZ * 30f
            Matrix.setLookAtM(viewMatrix, 0, camPosX, camPosY, camPosZ, aimTargetX, aimTargetY, aimTargetZ, 0f, 1f, 0f)
        }

        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)
        if (!state.isMenuBackgroundMode) {
            updateHudProjections()
        }

        // 0. Draw RDR1-style procedural sky dome centered on camera
        drawSkyDome(
            camX = camPosX,
            camY = camPosY,
            camZ = camPosZ,
            zenith = zenith,
            horizon = horizon,
            sunDirX = dynSunDirX,
            sunDirY = dynSunDirY,
            sunDirZ = dynSunDirZ,
            sunColor = dynSunColor,
            starVis = starVis,
            cloudDensity = cloudDensity
        )

        GLES20.glUseProgram(mainProgram)
        GLES20.glUniform3f(uLightDir, dynSunDirX, dynSunDirY, dynSunDirZ)
        GLES20.glUniform3f(
            uLightColor,
            dynSunColor[0] * daylight,
            dynSunColor[1] * daylight,
            dynSunColor[2] * daylight
        )
        GLES20.glUniform3f(
            uAmbient,
            (state.ambientColor[0] * daylight + 0.11f).coerceAtMost(0.60f),
            (state.ambientColor[1] * daylight + 0.11f).coerceAtMost(0.60f),
            (state.ambientColor[2] * daylight + 0.13f).coerceAtMost(0.62f)
        )
        GLES20.glUniform3f(uSkyTint, zenith[0] * 0.6f + horizon[0] * 0.4f, zenith[1] * 0.6f + horizon[1] * 0.4f, zenith[2] * 0.6f + horizon[2] * 0.4f)
        GLES20.glUniform3f(uGroundTint, 0.24f * daylight + 0.05f, 0.18f * daylight + 0.04f, 0.12f * daylight + 0.03f)
        GLES20.glUniform4f(uFogColor, fr, fg, fb, 1.0f)
        val fogWeatherTighten = if (state.weatherType == WeatherType.FOG) 0.85f else if (state.weatherType == WeatherType.STORM) 0.90f else 1.25f
        val fogStartVal = (state.fogStart * 2.15f) * qualityFogScale * fogWeatherTighten
        val fogEndVal = (state.fogEnd * 2.65f) * qualityFogScale * fogWeatherTighten
        GLES20.glUniform1f(uFogStart, fogStartVal)
        GLES20.glUniform1f(uFogEnd, fogEndVal)
        GLES20.glUniform1f(uWetness, wetness)
        GLES20.glUniform1f(uTime, elapsedTime)

        // Dynamic point light for grenade explosions & subtle muzzle flash
        if (state.explosionLightIntensity > 0.02f) {
            val el = state.explosionLightPos
            GLES20.glUniform3f(uPointPos, el.x, el.y + 1.5f, el.z)
            GLES20.glUniform3f(
                uPointColor,
                2.2f * state.explosionLightIntensity,
                1.05f * state.explosionLightIntensity,
                0.28f * state.explosionLightIntensity
            )
            GLES20.glUniform1f(uPointRadius, 24f)
        } else if (state.isFlashlightOn) {
            val yawRad = Math.toRadians(state.playerYaw.toDouble()).toFloat()
            val fx = state.playerPos.x - sin(yawRad) * 3.5f
            val fy = state.playerPos.y + state.playerEyeHeight
            val fz = state.playerPos.z + cos(yawRad) * 3.5f
            GLES20.glUniform3f(uPointPos, fx, fy, fz)
            GLES20.glUniform3f(uPointColor, 1.4f, 1.35f, 1.2f)
            GLES20.glUniform1f(uPointRadius, 22f)
        } else if (state.muzzleFlashIntensity > 0.01f) {
            GLES20.glUniform3f(uPointPos, 0.25f, -0.25f, -1.8f)
            GLES20.glUniform3f(
                uPointColor,
                0.38f * state.muzzleFlashIntensity,
                0.20f * state.muzzleFlashIntensity,
                0.08f * state.muzzleFlashIntensity
            )
            GLES20.glUniform1f(uPointRadius, 5.5f)
        } else {
            GLES20.glUniform3f(uPointPos, 0f, 100f, 0f)
            GLES20.glUniform3f(uPointColor, 0f, 0f, 0f)
            GLES20.glUniform1f(uPointRadius, 1f)
        }

        // Flickering warm campfire light (smoothly brighter as dusk/night deepens)
        val primaryFire = firePositions.firstOrNull()
        if (primaryFire != null) {
            val fireBoost = 0.72f + 0.68f * isNightBlend
            GLES20.glUniform3f(uFirePos, primaryFire.x, primaryFire.y + 1.25f, primaryFire.z)
            GLES20.glUniform3f(uFireColor, 1.25f * fireBoost, 0.62f * fireBoost, 0.20f * fireBoost)
            GLES20.glUniform1f(uFireRadius, 18f)
        } else {
            GLES20.glUniform3f(uFirePos, 0f, 100f, 0f)
            GLES20.glUniform3f(uFireColor, 0f, 0f, 0f)
            GLES20.glUniform1f(uFireRadius, 1f)
        }

        // 1. Textured Terrain & Distant Mountains
        bindMaterial(textures.groundTex, scale = 0.22f, strength = 0.85f)
        drawMesh(terrainMesh, 0f, 0f, 0f, 0f)
        bindMaterial(textures.concreteTex, scale = 0.14f, strength = 0.65f)
        drawMountainRing()

        // 2. Region Environment Architecture + campfires + frontier telegraph poles
        drawRegionEnvironment(firePositions)

        // 2b. Unified PBR glTF pass: real GitHub 3D models (Factory, Houses, Bunkers, Dam, Trees, Zhiguli Cars, Tanks, Soldiers, NPCs, Wildlife)
        drawGltfWorldPass(
            camPosX = camPosX,
            camPosY = camPosY,
            camPosZ = camPosZ,
            sunDirX = dynSunDirX,
            sunDirY = dynSunDirY,
            sunDirZ = dynSunDirZ,
            sunColorR = dynSunColor[0] * daylight,
            sunColorG = dynSunColor[1] * daylight,
            sunColorB = dynSunColor[2] * daylight,
            ambR = (state.ambientColor[0] * daylight + 0.11f).coerceAtMost(0.60f),
            ambG = (state.ambientColor[1] * daylight + 0.11f).coerceAtMost(0.60f),
            ambB = (state.ambientColor[2] * daylight + 0.13f).coerceAtMost(0.62f),
            skyR = zenith[0] * 0.6f + horizon[0] * 0.4f,
            skyG = zenith[1] * 0.6f + horizon[1] * 0.4f,
            skyB = zenith[2] * 0.6f + horizon[2] * 0.4f,
            gndR = 0.24f * daylight + 0.05f,
            gndG = 0.18f * daylight + 0.04f,
            gndB = 0.12f * daylight + 0.03f,
            fr = fr,
            fg = fg,
            fb = fb,
            fogStartVal = fogStartVal,
            fogEndVal = fogEndVal,
            wetness = wetness,
            isNightBlend = isNightBlend,
            primaryFire = primaryFire
        )
        GLES20.glUseProgram(mainProgram)

        // 3. Soft contact shadows under props, characters, NPCs and tanks
        bindMaterial(textures.groundTex, scale = 0.1f, strength = 0.0f)
        drawContactShadows()

        // 4. Footprints on snow/mud
        for (fp in state.footprints) {
            drawMesh(footprintMesh, fp.x, 0f, fp.z, 0f)
        }

        // 5. Secret / Document pickup crates
        bindMaterial(textures.woodTex, scale = 1.1f, strength = 0.72f)
        for (sec in WorldContentRegistry.secrets) {
            if (sec.region == state.currentRegion && !state.foundSecrets.contains(sec.id)) {
                drawMesh(secretCrateMesh, sec.pos.x, 0f, sec.pos.z, menuOrbitAngle * 30f)
            }
        }

        // 6. Tanks fallback only if glTF failed to load
        if (t34TankModel == null) {
            bindMaterial(textures.metalTex, scale = 0.65f, strength = 0.82f)
            for (tank in state.tanks) {
                val mesh = if (tank.isSoviet) sovietTankMesh else germanTankMesh
                drawMesh(mesh, tank.pos.x, tank.pos.y, tank.pos.z, tank.bodyYaw)
            }
        }

        // 7-8. Soldiers fallback only if glTF failed to load
        if (germanSoldierModel == null) {
            bindMaterial(textures.fabricTex, scale = 1.4f, strength = 0.62f)
            for (enemy in state.enemies) {
                drawSoldier(enemy.pos, enemy.yaw, enemy.walkPhase, enemy.deathAnimTimer, isSoviet = false)
            }
        }
        if (sovietSoldierModel == null) {
            bindMaterial(textures.fabricTex, scale = 1.4f, strength = 0.62f)
            for (ally in state.allies) {
                if (!ally.isDead) drawSoldier(ally.pos, ally.yaw, ally.walkPhase, 0f, isSoviet = true)
            }
        }

        // 9. Living World NPCs fallback only if glTF failed
        if (sovietSoldierModel == null) {
            for (npc in state.worldNPCs) {
                if (npc.pos.distanceTo(state.playerPos) > 240f) continue
                val mesh = when (npc.role) {
                    NPCRole.MERCHANT -> merchantBody
                    NPCRole.STRANGER -> strangerBody
                    NPCRole.ALLY, NPCRole.STORY -> ivanBody
                    else -> civilianBody
                }
                val breathOffset = sin(elapsedTime * 1.9f + npc.id.hashCode() * 0.37f) * 0.018f
                val gentleTurn = sin(elapsedTime * 0.7f + npc.id.hashCode() * 0.51f) * 3.5f
                drawMesh(mesh, npc.pos.x, npc.pos.y + breathOffset, npc.pos.z, npc.yaw + gentleTurn)
            }
        }

        // 10. Wildlife (birds + deer/hare procedural, boar/wolf rendered via real glTF in drawGltfWorldPass)
        bindMaterial(textures.fabricTex, scale = 1.4f, strength = 0.42f)
        for (w in state.wildlife) {
            if (w.species == AnimalSpecies.BOAR && boarModel != null) continue
            if (w.species == AnimalSpecies.WOLF && wolfModel != null) continue
            when (w.species) {
                AnimalSpecies.BIRD -> drawMesh(birdMesh, w.pos.x, w.pos.y, w.pos.z, w.yaw)
                else -> {
                    val mesh = when (w.species) {
                        AnimalSpecies.DEER -> deerMesh
                        AnimalSpecies.BOAR -> boarMesh
                        AnimalSpecies.WOLF -> wolfMesh
                        else -> hareMesh
                    }
                    Matrix.setIdentityM(modelMatrix, 0)
                    val bobY = if (!w.isDead) kotlin.math.abs(sin(w.walkPhase)) * 0.06f else 0f
                    val sinkY = if (w.isSkinned) -0.10f else 0f
                    Matrix.translateM(modelMatrix, 0, w.pos.x, w.pos.y + bobY + sinkY, w.pos.z)
                    Matrix.rotateM(modelMatrix, 0, w.yaw, 0f, 1f, 0f)
                    if (w.deathAnimTimer > 0f) {
                        Matrix.rotateM(modelMatrix, 0, w.deathAnimTimer * 84f, 0f, 0f, 1f)
                        Matrix.translateM(modelMatrix, 0, 0f, w.deathAnimTimer * 0.16f, 0f)
                    }
                    renderWithModelMatrix(mesh)
                }
            }
        }

        // 11. Thrown Grenades
        bindMaterial(textures.metalTex, scale = 2.0f, strength = 0.7f)
        for (g in state.grenades) {
            if (g.active) drawMesh(grenadeMesh, g.pos.x, g.pos.y, g.pos.z, g.fuseTime * 240f)
        }

        // 12. 3D Particles (campfires, embers, rain/snow, dust motes, grenade explosion sparks)
        state.particles.render(particleProgram, pPos, pColor, pSize, pMVP, vpMatrix)

        // 12b. Visible 3D Grenade Explosions (fireball, shockwave ring & rising smoke column)
        drawActiveExplosions()

        // 13. First-Person Weapon Viewmodel & Multi-Phase Mechanical Reload Animations
        if (!state.isMenuBackgroundMode) {
            drawFirstPersonViewmodel()
        }
    }

    private fun drawPlayerCharacter() {
        val pos = state.playerPos
        val yaw = state.playerYaw
        val crouchDip = if (state.playerIsCrouching) -0.34f else 0f
        val bodyMesh = when (state.activeCharacter) {
            PlayableCharacter.WIFE -> civilianBody
            PlayableCharacter.IVAN_INVESTIGATION, PlayableCharacter.IVAN_LEGACY -> ivanBody
            else -> sovietBody
        }

        val walkBob = if (state.activeCharacter != PlayableCharacter.ALEXEY) {
            kotlin.math.abs(sin(state.playerWalkPhase)) * 0.045f
        } else 0f
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, pos.x, pos.y + crouchDip + walkBob, pos.z)
        Matrix.rotateM(modelMatrix, 0, yaw, 0f, 1f, 0f)
        renderWithModelMatrix(bodyMesh)
        if (state.activeCharacter == PlayableCharacter.ALEXEY) {
            renderWithModelMatrix(sovietHead)
            renderWithModelMatrix(sovietArms)

            val swing = sin(state.playerWalkPhase) * 24f
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, pos.x, pos.y + crouchDip, pos.z)
            Matrix.rotateM(modelMatrix, 0, yaw, 0f, 1f, 0f)
            Matrix.rotateM(modelMatrix, 0, swing, 1f, 0f, 0f)
            renderWithModelMatrix(sovietLegL)

            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, pos.x, pos.y + crouchDip, pos.z)
            Matrix.rotateM(modelMatrix, 0, yaw, 0f, 1f, 0f)
            Matrix.rotateM(modelMatrix, 0, -swing, 1f, 0f, 0f)
            renderWithModelMatrix(sovietLegR)
        }

        // Render held weapon on the character's right side when unholstered
        val wpn = state.activeWeapon
        if (wpn != null && state.drawState != WeaponDrawState.HOLSTERED) {
            bindMaterial(textures.metalTex, scale = 2.0f, strength = 0.65f)
            val wpnMesh = when (wpn) {
                WeaponType.PPSH41 -> ppshMesh
                WeaponType.MOSIN -> mosinMesh
                WeaponType.MP40 -> mp40Mesh
                WeaponType.TT33 -> tt33Mesh
            }
            val meleeThrust = sin(state.meleeAnimProgress * Math.PI.toFloat()) * 0.45f
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, pos.x, pos.y + 1.24f + crouchDip, pos.z)
            Matrix.rotateM(modelMatrix, 0, yaw, 0f, 1f, 0f)
            Matrix.translateM(modelMatrix, 0, 0.28f, 0f, 0.36f + meleeThrust)
            Matrix.rotateM(modelMatrix, 0, 180f, 0f, 1f, 0f)
            renderWithModelMatrix(wpnMesh)
        }
    }

    private fun drawActiveExplosions() {
        val list = state.activeExplosions
        if (list.isEmpty()) return
        GLES20.glUseProgram(mainProgram)
        GLES20.glDepthMask(false)
        GLES20.glDisable(GLES20.GL_CULL_FACE)
        bindMaterial(textures.groundTex, scale = 0.4f, strength = 0.0f)

        for (ex in list) {
            val t = (ex.age / ex.duration).coerceIn(0f, 1f)
            // Expanding bright fiery sphere (peaks early, rises & dissolves)
            if (t < 0.65f) {
                val ft = t / 0.65f
                val fireScale = 0.9f + kotlin.math.sqrt(ft) * (ex.maxRadius * 0.68f)
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, ex.pos.x, ex.pos.y + ft * 2.2f, ex.pos.z)
                Matrix.rotateM(modelMatrix, 0, t * 90f, 0f, 1f, 0f)
                Matrix.scaleM(modelMatrix, 0, fireScale, fireScale * 0.92f, fireScale)
                renderWithModelMatrix(explosionSphereMesh)
            }
            // Fast expanding ground shockwave ring
            if (t < 0.55f) {
                val rt = t / 0.55f
                val ringScale = 0.8f + rt * (ex.maxRadius * 1.15f)
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, ex.pos.x, 0.08f, ex.pos.z)
                Matrix.scaleM(modelMatrix, 0, ringScale, 1f - rt * 0.5f, ringScale)
                renderWithModelMatrix(explosionRingMesh)
            }
            // Billowing dark smoke plume rising above the crater
            val smokeScale = 1.0f + t * (ex.maxRadius * 0.72f)
            Matrix.setIdentityM(modelMatrix, 0)
            Matrix.translateM(modelMatrix, 0, ex.pos.x, ex.pos.y + 0.8f + t * 5.2f, ex.pos.z)
            Matrix.rotateM(modelMatrix, 0, -t * 50f, 0f, 1f, 0f)
            Matrix.scaleM(modelMatrix, 0, smokeScale, smokeScale * (0.9f + t * 0.4f), smokeScale)
            renderWithModelMatrix(smokeCloudMesh)
        }

        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glDepthMask(true)
    }

    private fun bindMaterial(textureId: Int, scale: Float, strength: Float) {
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
        GLES20.glUniform1i(uTexture, 0)
        GLES20.glUniform1f(uTexScale, scale)
        GLES20.glUniform1f(uTexStrength, strength)
    }

    private val projTempIn = FloatArray(4)
    private val projTempOut = FloatArray(4)

    private fun projectWorldToScreen(wx: Float, wy: Float, wz: Float): Pair<Float, Float>? {
        projTempIn[0] = wx
        projTempIn[1] = wy
        projTempIn[2] = wz
        projTempIn[3] = 1f
        Matrix.multiplyMV(projTempOut, 0, vpMatrix, 0, projTempIn, 0)
        val w = projTempOut[3]
        if (w <= 0.2f) return null
        val ndcX = projTempOut[0] / w
        val ndcY = projTempOut[1] / w
        val sx = (ndcX * 0.5f) + 0.5f
        val sy = 0.5f - (ndcY * 0.5f)
        return sx to sy
    }

    private fun updateHudProjections() {
        val px = state.playerPos.x
        val pz = state.playerPos.z
        val yawRad = Math.toRadians(state.playerYaw.toDouble())
        val fwdX = sin(yawRad).toFloat()
        val fwdZ = cos(yawRad).toFloat()

        // 1. Project spotted living enemy head markers
        val markers = mutableListOf<ProjectedEnemyMarker>()
        for (enemy in state.enemies) {
            if (enemy.isDead) continue
            val dx = enemy.pos.x - px
            val dz = enemy.pos.z - pz
            val dist = sqrt(dx * dx + dz * dz)
            if (dist > 60f) continue
            if (!enemy.isSpotted && dist > 0.1f) {
                val dot = (dx * fwdX + dz * fwdZ) / dist
                if (dist < 44f && dot > 0.42f) {
                    enemy.isSpotted = true
                }
            }
            if (!enemy.isSpotted) continue
            val headPt = projectWorldToScreen(enemy.pos.x, enemy.pos.y + 2.25f, enemy.pos.z) ?: continue
            if (headPt.first in -0.04f..1.04f && headPt.second in -0.04f..1.04f) {
                markers.add(
                    ProjectedEnemyMarker(
                        id = enemy.id,
                        screenX = headPt.first,
                        screenY = headPt.second,
                        distanceMeters = dist,
                        isOfficer = enemy.isOfficer
                    )
                )
            }
        }

        // 2. Project subtle green ground guide line toward active objective
        val guidePts = mutableListOf<ProjectedGuidePoint>()
        var edgeAngle: Float? = null
        val target = state.objectiveTarget
        if (target != null) {
            val tx = target.x - px
            val tz = target.z - pz
            val dist = sqrt(tx * tx + tz * tz)
            if (dist > 2.2f) {
                val dirX = tx / dist
                val dirZ = tz / dist
                val maxLen = dist.coerceAtMost(14f)
                val steps = 7
                for (i in 0..steps) {
                    val d = 2.0f + (maxLen - 2.0f) * (i.toFloat() / steps)
                    if (d <= 0f) continue
                    val pt = projectWorldToScreen(px + dirX * d, 0.08f, pz + dirZ * d)
                    if (pt != null && pt.first in -0.15f..1.15f && pt.second in 0.05f..1.15f) {
                        guidePts.add(ProjectedGuidePoint(pt.first, pt.second))
                    }
                }
                if (guidePts.size < 2) {
                    // Objective is behind or far off-side: compute clean directional angle
                    val rightX = -fwdZ
                    val rightZ = fwdX
                    val localForward = dirX * fwdX + dirZ * fwdZ
                    val localRight = dirX * rightX + dirZ * rightZ
                    edgeAngle = atan2(localRight, localForward)
                }
            }
        }

        state.hudProjectionRef.set(
            HudProjectionState(
                enemyMarkers = markers,
                guideLinePoints = guidePts,
                objectiveEdgeAngleRad = edgeAngle
            )
        )
    }

    private fun drawSkyDome(
        camX: Float,
        camY: Float,
        camZ: Float,
        zenith: FloatArray,
        horizon: FloatArray,
        sunDirX: Float,
        sunDirY: Float,
        sunDirZ: Float,
        sunColor: FloatArray,
        starVis: Float,
        cloudDensity: Float
    ) {
        GLES20.glUseProgram(skyProgram)
        GLES20.glDepthMask(false)
        GLES20.glDisable(GLES20.GL_CULL_FACE)

        Matrix.setIdentityM(skyModelMatrix, 0)
        Matrix.translateM(skyModelMatrix, 0, camX, camY - 8f, camZ)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, skyModelMatrix, 0)

        GLES20.glUniformMatrix4fv(sMVP, 1, false, mvpMatrix, 0)
        GLES20.glUniform3f(sZenith, zenith[0], zenith[1], zenith[2])
        GLES20.glUniform3f(sHorizon, horizon[0], horizon[1], horizon[2])
        GLES20.glUniform3f(sSunDir, sunDirX, sunDirY, sunDirZ)
        GLES20.glUniform3f(sSunColor, sunColor[0], sunColor[1], sunColor[2])
        GLES20.glUniform1f(sTime, elapsedTime)
        GLES20.glUniform1f(sStarVis, starVis)
        GLES20.glUniform1f(sCloudDensity, cloudDensity)

        skyDomeMesh.renderPositionOnly(sPos)

        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glDepthMask(true)
    }

    private fun drawContactShadows() {
        GLES20.glDepthMask(false)
        GLES20.glDisable(GLES20.GL_CULL_FACE)

        for (enemy in state.enemies) {
            if (!enemy.isDead) drawScaledShadow(enemy.pos.x, enemy.pos.z, 1.0f, 1.0f)
        }
        for (ally in state.allies) {
            if (!ally.isDead) drawScaledShadow(ally.pos.x, ally.pos.z, 1.0f, 1.0f)
        }
        for (npc in state.worldNPCs) {
            if (npc.pos.distanceTo(state.playerPos) <= 240f) {
                drawScaledShadow(npc.pos.x, npc.pos.z, 1.0f, 1.0f)
            }
        }
        for (tank in state.tanks) {
            drawScaledShadow(tank.pos.x, tank.pos.z, 3.8f, 5.4f)
        }
        for (sec in WorldContentRegistry.secrets) {
            if (sec.region == state.currentRegion && !state.foundSecrets.contains(sec.id)) {
                drawScaledShadow(sec.pos.x, sec.pos.z, 0.9f, 0.9f)
            }
        }
        for (w in state.wildlife) {
            if (!w.isBird) {
                val sc = if (w.species == AnimalSpecies.HARE) 0.55f else 1.15f
                drawScaledShadow(w.pos.x, w.pos.z, sc, sc * 1.25f)
            }
        }
        if (!state.isMenuBackgroundMode) {
            drawScaledShadow(state.playerPos.x, state.playerPos.z, 0.95f, 0.95f)
        }

        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glDepthMask(true)
    }

    private fun drawScaledShadow(x: Float, z: Float, scaleX: Float, scaleZ: Float) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, 0.01f, z)
        Matrix.scaleM(modelMatrix, 0, scaleX, 1f, scaleZ)
        renderWithModelMatrix(shadowMesh)
    }

    // Reusable placement queues filled by drawRegionEnvironment() so real glTF models share exact coordinates
    private data class QueuedProp(val x: Float, val y: Float, val z: Float, val yawDeg: Float)
    private val queuedHouses = ArrayList<QueuedProp>(32)
    private val queuedBunkers = ArrayList<QueuedProp>(16)
    private val queuedTrees = ArrayList<QueuedProp>(96)
    private val queuedDams = ArrayList<QueuedProp>(2)

    // Last-frame lighting snapshot reused by the first-person PBR weapon viewmodel
    private var lastSunDirX = -0.5f; private var lastSunDirY = -0.8f; private var lastSunDirZ = -0.4f
    private var lastSunR = 0.9f; private var lastSunG = 0.85f; private var lastSunB = 0.78f
    private var lastAmbR = 0.35f; private var lastAmbG = 0.35f; private var lastAmbB = 0.38f
    private var lastSkyR = 0.55f; private var lastSkyG = 0.62f; private var lastSkyB = 0.72f
    private var lastGndR = 0.24f; private var lastGndG = 0.19f; private var lastGndB = 0.14f
    private var lastWetness = 0f

    private fun drawGltfWorldPass(
        camPosX: Float, camPosY: Float, camPosZ: Float,
        sunDirX: Float, sunDirY: Float, sunDirZ: Float,
        sunColorR: Float, sunColorG: Float, sunColorB: Float,
        ambR: Float, ambG: Float, ambB: Float,
        skyR: Float, skyG: Float, skyB: Float,
        gndR: Float, gndG: Float, gndB: Float,
        fr: Float, fg: Float, fb: Float,
        fogStartVal: Float, fogEndVal: Float,
        wetness: Float, isNightBlend: Float,
        primaryFire: Vec3?
    ) {
        lastSunDirX = sunDirX; lastSunDirY = sunDirY; lastSunDirZ = sunDirZ
        lastSunR = sunColorR; lastSunG = sunColorG; lastSunB = sunColorB
        lastAmbR = ambR; lastAmbG = ambG; lastAmbB = ambB
        lastSkyR = skyR; lastSkyG = skyG; lastSkyB = skyB
        lastGndR = gndR; lastGndG = gndG; lastGndB = gndB
        lastWetness = wetness

        GLES20.glUseProgram(gltfProgram)
        GLES20.glUniform3f(gCameraPos, camPosX, camPosY, camPosZ)
        GLES20.glUniform3f(gLightDir, sunDirX, sunDirY, sunDirZ)
        GLES20.glUniform3f(gLightColor, sunColorR, sunColorG, sunColorB)
        GLES20.glUniform3f(gAmbient, ambR, ambG, ambB)
        GLES20.glUniform3f(gSkyTint, skyR, skyG, skyB)
        GLES20.glUniform3f(gGroundTint, gndR, gndG, gndB)
        GLES20.glUniform4f(gFogColor, fr, fg, fb, 1.0f)
        GLES20.glUniform1f(gFogStart, fogStartVal)
        GLES20.glUniform1f(gFogEnd, fogEndVal)
        GLES20.glUniform1f(gWetness, wetness)
        GLES20.glUniform1f(gTime, elapsedTime)

        if (state.explosionLightIntensity > 0.02f) {
            val el = state.explosionLightPos
            GLES20.glUniform3f(gPointPos, el.x, el.y + 1.5f, el.z)
            GLES20.glUniform3f(
                gPointColor,
                2.2f * state.explosionLightIntensity,
                1.05f * state.explosionLightIntensity,
                0.28f * state.explosionLightIntensity
            )
            GLES20.glUniform1f(gPointRadius, 28f)
        } else if (state.isFlashlightOn) {
            val yawRad = Math.toRadians(state.playerYaw.toDouble()).toFloat()
            GLES20.glUniform3f(
                gPointPos,
                state.playerPos.x + sin(yawRad) * 2.5f,
                state.playerPos.y + state.playerEyeHeight,
                state.playerPos.z + cos(yawRad) * 2.5f
            )
            GLES20.glUniform3f(gPointColor, 1.4f, 1.35f, 1.2f)
            GLES20.glUniform1f(gPointRadius, 24f)
        } else {
            GLES20.glUniform3f(gPointPos, 0f, 100f, 0f)
            GLES20.glUniform3f(gPointColor, 0f, 0f, 0f)
            GLES20.glUniform1f(gPointRadius, 1f)
        }

        if (primaryFire != null) {
            val fireBoost = 0.72f + 0.68f * isNightBlend
            GLES20.glUniform3f(gFirePos, primaryFire.x, primaryFire.y + 1.25f, primaryFire.z)
            GLES20.glUniform3f(gFireColor, 1.25f * fireBoost, 0.62f * fireBoost, 0.20f * fireBoost)
            GLES20.glUniform1f(gFireRadius, 22f)
        } else {
            GLES20.glUniform3f(gFirePos, 0f, 100f, 0f)
            GLES20.glUniform3f(gFireColor, 0f, 0f, 0f)
            GLES20.glUniform1f(gFireRadius, 1f)
        }

        GLES20.glUniform1i(gTexture, 0)
        GLES20.glUniform1i(gNormalMap, 1)
        GLES20.glUniform1i(gMrMap, 2)

        // 1. Abandoned Factory landmarks
        factoryModel?.let { m ->
            for (fp in WorldCollision.getFactoryPlacements(state.currentRegion)) {
                drawGltfModel(m, fp.x, 0f, fp.z, fp.yawDeg, fp.scale)
            }
        }

        // 2. Real Soviet Village Houses & Ruins
        villageHouseModel?.let { m ->
            for (q in queuedHouses) {
                drawGltfModel(m, q.x, q.y, q.z, q.yawDeg)
            }
        }

        // 3. Real WW2 Concrete Field Bunkers
        bunkerModel?.let { m ->
            for (q in queuedBunkers) {
                drawGltfModel(m, q.x, q.y, q.z, q.yawDeg)
            }
        }

        // 4. Real Gravity Dam
        gravityDamModel?.let { m ->
            for (q in queuedDams) {
                drawGltfModel(m, q.x, q.y, q.z, q.yawDeg)
            }
        }

        // 5. Real Forest Trees (alpha-cutout foliage, culled past 220m)
        treeModel?.let { m ->
            for (q in queuedTrees) {
                val dx = q.x - camPosX
                val dz = q.z - camPosZ
                if (dx * dx + dz * dz < 220f * 220f) {
                    drawGltfModel(m, q.x, q.y, q.z, q.yawDeg)
                }
            }
        }

        // 6. Parked Soviet Zhiguli cars (red, blue, green, gray) along outskirts & towns
        drawParkedZhigulis()

        // 7. Real T-34 Heavy Tanks
        t34TankModel?.let { m ->
            for (tank in state.tanks) {
                if (tank.isSoviet) {
                    drawGltfModel(m, tank.pos.x, tank.pos.y, tank.pos.z, tank.bodyYaw)
                } else {
                    drawGltfModel(m, tank.pos.x, tank.pos.y, tank.pos.z, tank.bodyYaw, tintR = 0.68f, tintG = 0.72f, tintB = 0.78f)
                }
            }
        }

        // 8. Real German Wehrmacht Soldiers (enemies)
        germanSoldierModel?.let { m ->
            for (enemy in state.enemies) {
                val bob = if (enemy.deathAnimTimer <= 0f) kotlin.math.abs(sin(enemy.walkPhase)) * 0.04f else 0f
                val tiltX = if (enemy.deathAnimTimer > 0f) -enemy.deathAnimTimer * 86f else 0f
                drawGltfModel(m, enemy.pos.x, enemy.pos.y + bob, enemy.pos.z, enemy.yaw, tiltXDeg = tiltX)
            }
        }

        // 9. Real Soviet Uniform Soldiers (allies + living world NPCs with subtle role tint)
        sovietSoldierModel?.let { m ->
            for (ally in state.allies) {
                if (!ally.isDead) {
                    val bob = kotlin.math.abs(sin(ally.walkPhase)) * 0.04f
                    drawGltfModel(m, ally.pos.x, ally.pos.y + bob, ally.pos.z, ally.yaw)
                }
            }
            for (npc in state.worldNPCs) {
                if (npc.pos.distanceTo(state.playerPos) > 240f) continue
                val breathOffset = sin(elapsedTime * 1.9f + npc.id.hashCode() * 0.37f) * 0.015f
                val gentleTurn = sin(elapsedTime * 0.7f + npc.id.hashCode() * 0.51f) * 3.5f
                when (npc.role) {
                    NPCRole.MERCHANT -> drawGltfModel(m, npc.pos.x, npc.pos.y + breathOffset, npc.pos.z, npc.yaw + gentleTurn, tintR = 1.08f, tintG = 0.98f, tintB = 0.86f)
                    NPCRole.STRANGER -> drawGltfModel(m, npc.pos.x, npc.pos.y + breathOffset, npc.pos.z, npc.yaw + gentleTurn, tintR = 0.72f, tintG = 0.74f, tintB = 0.78f)
                    else -> drawGltfModel(m, npc.pos.x, npc.pos.y + breathOffset, npc.pos.z, npc.yaw + gentleTurn)
                }
            }
        }

        // 10. Real Wildlife: Boar & Wolf
        for (w in state.wildlife) {
            val bobY = if (!w.isDead) kotlin.math.abs(sin(w.walkPhase)) * 0.05f else 0f
            val sinkY = if (w.isSkinned) -0.10f else 0f
            val tiltZ = if (w.deathAnimTimer > 0f) w.deathAnimTimer * 84f else 0f
            val liftY = if (w.deathAnimTimer > 0f) w.deathAnimTimer * 0.16f else 0f
            when (w.species) {
                AnimalSpecies.BOAR -> boarModel?.let { m ->
                    drawGltfModel(m, w.pos.x, w.pos.y + bobY + sinkY + liftY, w.pos.z, w.yaw, tiltZDeg = tiltZ)
                }
                AnimalSpecies.WOLF -> wolfModel?.let { m ->
                    drawGltfModel(m, w.pos.x, w.pos.y + bobY + sinkY + liftY, w.pos.z, w.yaw, tiltZDeg = tiltZ)
                }
                else -> {}
            }
        }

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
    }

    private fun drawParkedZhigulis() {
        when (state.currentRegion) {
            RegionId.DUBOVKA -> {
                zhiguliRedModel?.let { drawGltfModel(it, 15.5f, 0f, -18f, 12f) }
                zhiguliBlueModel?.let { drawGltfModel(it, 26f, 0f, -44f, 82f) }
                zhiguliGreenModel?.let { drawGltfModel(it, -19f, 0f, 19f, -24f) }
            }
            RegionId.KAMENSK_CITY -> {
                zhiguliRedModel?.let { drawGltfModel(it, -11f, 0f, -6f, 6f) }
                zhiguliGrayModel?.let { drawGltfModel(it, 12f, 0f, 8f, -172f) }
                zhiguliBlueModel?.let { drawGltfModel(it, -10f, 0f, 22f, 18f) }
            }
            RegionId.FACTORY_CITY -> {
                zhiguliGrayModel?.let { drawGltfModel(it, 24f, 0f, -14f, 40f) }
                zhiguliGreenModel?.let { drawGltfModel(it, -22f, 0f, -20f, -75f) }
            }
            RegionId.MILITARY_BASE -> {
                zhiguliGreenModel?.let { drawGltfModel(it, -18f, 0f, 10f, 90f) }
                zhiguliGrayModel?.let { drawGltfModel(it, 19f, 0f, 12f, -86f) }
            }
            else -> {
                zhiguliBlueModel?.let { drawGltfModel(it, 22f, 0f, 14f, 16f) }
            }
        }
    }

    private fun drawGltfModel(
        model: LoadedGltfModel,
        x: Float, y: Float, z: Float,
        yawDeg: Float,
        scale: Float = 1f,
        tiltXDeg: Float = 0f,
        tiltZDeg: Float = 0f,
        tintR: Float = 1f, tintG: Float = 1f, tintB: Float = 1f,
        useIdentityView: Boolean = false
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        if (yawDeg != 0f) Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)
        if (tiltXDeg != 0f) Matrix.rotateM(modelMatrix, 0, tiltXDeg, 1f, 0f, 0f)
        if (tiltZDeg != 0f) Matrix.rotateM(modelMatrix, 0, tiltZDeg, 0f, 0f, 1f)
        if (scale != 1f) Matrix.scaleM(modelMatrix, 0, scale, scale, scale)

        val vMat = if (useIdentityView) viewIdentity else viewMatrix
        Matrix.multiplyMM(mvMatrix, 0, vMat, 0, modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, projMatrix, 0, mvMatrix, 0)
        Matrix.invertM(normalMatrix, 0, mvMatrix, 0)
        Matrix.transposeM(normalMatrixTransposed, 0, normalMatrix, 0)

        GLES20.glUniformMatrix4fv(gModelMat, 1, false, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(gMV, 1, false, mvMatrix, 0)
        GLES20.glUniformMatrix4fv(gMVP, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(gNormalMat, 1, false, normalMatrixTransposed, 0)

        val stride = GltfLoader.VERTEX_STRIDE_BYTES
        for (prim in model.primitives) {
            if (prim.doubleSided) GLES20.glDisable(GLES20.GL_CULL_FACE)
            else GLES20.glEnable(GLES20.GL_CULL_FACE)

            GLES20.glUniform3f(gBaseTint, prim.tintR * tintR, prim.tintG * tintG, prim.tintB * tintB)
            GLES20.glUniform1f(gMetallicFactor, prim.metallicFactor)
            GLES20.glUniform1f(gRoughnessFactor, prim.roughnessFactor)
            GLES20.glUniform1f(gAlphaCutoff, prim.alphaCutoff)

            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            if (prim.useTexture && prim.textureId != 0) {
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, prim.textureId)
                GLES20.glUniform1f(gUseTexture, 1.0f)
            } else {
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textures.concreteTex)
                GLES20.glUniform1f(gUseTexture, 0.0f)
            }

            GLES20.glActiveTexture(GLES20.GL_TEXTURE1)
            if (prim.useNormalMap && prim.normalTextureId != 0) {
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, prim.normalTextureId)
                GLES20.glUniform1f(gUseNormalMap, 1.0f)
            } else {
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textures.concreteTex)
                GLES20.glUniform1f(gUseNormalMap, 0.0f)
            }

            GLES20.glActiveTexture(GLES20.GL_TEXTURE2)
            if (prim.useMrMap && prim.mrTextureId != 0) {
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, prim.mrTextureId)
                GLES20.glUniform1f(gUseMrMap, 1.0f)
            } else {
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textures.concreteTex)
                GLES20.glUniform1f(gUseMrMap, 0.0f)
            }

            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, prim.vboId)
            GLES20.glEnableVertexAttribArray(gPos)
            GLES20.glVertexAttribPointer(gPos, 3, GLES20.GL_FLOAT, false, stride, 0)

            GLES20.glEnableVertexAttribArray(gNormal)
            GLES20.glVertexAttribPointer(gNormal, 3, GLES20.GL_FLOAT, false, stride, 3 * 4)

            GLES20.glEnableVertexAttribArray(gTangent)
            GLES20.glVertexAttribPointer(gTangent, 4, GLES20.GL_FLOAT, false, stride, 6 * 4)

            GLES20.glEnableVertexAttribArray(gTexCoord)
            GLES20.glVertexAttribPointer(gTexCoord, 2, GLES20.GL_FLOAT, false, stride, 10 * 4)

            if (prim.iboId != 0 && prim.indexCount > 0) {
                GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, prim.iboId)
                GLES20.glDrawElements(GLES20.GL_TRIANGLES, prim.indexCount, GLES20.GL_UNSIGNED_SHORT, 0)
            } else {
                GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, prim.vertexCount)
            }

            GLES20.glDisableVertexAttribArray(gPos)
            GLES20.glDisableVertexAttribArray(gNormal)
            GLES20.glDisableVertexAttribArray(gTangent)
            GLES20.glDisableVertexAttribArray(gTexCoord)
        }
    }

    private fun drawGltfViewmodel(
        model: LoadedGltfModel,
        baseX: Float, baseY: Float, baseZ: Float,
        yawDeg: Float, pitchDeg: Float, rollDeg: Float
    ) {
        GLES20.glUseProgram(gltfProgram)
        GLES20.glUniform3f(gCameraPos, 0f, 0f, 0f)
        GLES20.glUniform3f(gLightDir, lastSunDirX, lastSunDirY, lastSunDirZ)
        GLES20.glUniform3f(gLightColor, (lastSunR + 0.35f).coerceAtMost(1.3f), (lastSunG + 0.32f).coerceAtMost(1.25f), (lastSunB + 0.28f).coerceAtMost(1.2f))
        GLES20.glUniform3f(gAmbient, lastAmbR.coerceAtLeast(0.42f), lastAmbG.coerceAtLeast(0.42f), lastAmbB.coerceAtLeast(0.44f))
        GLES20.glUniform3f(gSkyTint, lastSkyR, lastSkyG, lastSkyB)
        GLES20.glUniform3f(gGroundTint, lastGndR, lastGndG, lastGndB)
        GLES20.glUniform4f(gFogColor, 0f, 0f, 0f, 1f)
        GLES20.glUniform1f(gFogStart, 50f)
        GLES20.glUniform1f(gFogEnd, 120f)
        GLES20.glUniform1f(gWetness, lastWetness)
        GLES20.glUniform1f(gTime, elapsedTime)
        GLES20.glUniform3f(gPointPos, 0.2f, 0.1f, -1.0f)
        GLES20.glUniform3f(gPointColor, state.muzzleFlashIntensity * 2.5f, state.muzzleFlashIntensity * 1.4f, state.muzzleFlashIntensity * 0.5f)
        GLES20.glUniform1f(gPointRadius, 3.0f)
        GLES20.glUniform3f(gFirePos, 0f, 100f, 0f)
        GLES20.glUniform3f(gFireColor, 0f, 0f, 0f)
        GLES20.glUniform1f(gFireRadius, 1f)
        GLES20.glUniform1i(gTexture, 0)
        GLES20.glUniform1i(gNormalMap, 1)
        GLES20.glUniform1i(gMrMap, 2)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, baseX, baseY, baseZ)
        if (yawDeg != 0f) Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)
        if (pitchDeg != 0f) Matrix.rotateM(modelMatrix, 0, pitchDeg, 1f, 0f, 0f)
        if (rollDeg != 0f) Matrix.rotateM(modelMatrix, 0, rollDeg, 0f, 0f, 1f)

        Matrix.multiplyMM(mvMatrix, 0, viewIdentity, 0, modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, projMatrix, 0, mvMatrix, 0)
        Matrix.invertM(normalMatrix, 0, mvMatrix, 0)
        Matrix.transposeM(normalMatrixTransposed, 0, normalMatrix, 0)

        GLES20.glUniformMatrix4fv(gModelMat, 1, false, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(gMV, 1, false, mvMatrix, 0)
        GLES20.glUniformMatrix4fv(gMVP, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(gNormalMat, 1, false, normalMatrixTransposed, 0)

        val stride = GltfLoader.VERTEX_STRIDE_BYTES
        for (prim in model.primitives) {
            if (prim.doubleSided) GLES20.glDisable(GLES20.GL_CULL_FACE)
            else GLES20.glEnable(GLES20.GL_CULL_FACE)
            GLES20.glUniform3f(gBaseTint, prim.tintR, prim.tintG, prim.tintB)
            GLES20.glUniform1f(gMetallicFactor, prim.metallicFactor)
            GLES20.glUniform1f(gRoughnessFactor, prim.roughnessFactor)
            GLES20.glUniform1f(gAlphaCutoff, prim.alphaCutoff)

            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, if (prim.useTexture && prim.textureId != 0) prim.textureId else textures.metalTex)
            GLES20.glUniform1f(gUseTexture, if (prim.useTexture && prim.textureId != 0) 1.0f else 0.0f)

            GLES20.glActiveTexture(GLES20.GL_TEXTURE1)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, if (prim.useNormalMap && prim.normalTextureId != 0) prim.normalTextureId else textures.metalTex)
            GLES20.glUniform1f(gUseNormalMap, if (prim.useNormalMap && prim.normalTextureId != 0) 1.0f else 0.0f)

            GLES20.glActiveTexture(GLES20.GL_TEXTURE2)
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, if (prim.useMrMap && prim.mrTextureId != 0) prim.mrTextureId else textures.metalTex)
            GLES20.glUniform1f(gUseMrMap, if (prim.useMrMap && prim.mrTextureId != 0) 1.0f else 0.0f)

            GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, prim.vboId)
            GLES20.glEnableVertexAttribArray(gPos)
            GLES20.glVertexAttribPointer(gPos, 3, GLES20.GL_FLOAT, false, stride, 0)
            GLES20.glEnableVertexAttribArray(gNormal)
            GLES20.glVertexAttribPointer(gNormal, 3, GLES20.GL_FLOAT, false, stride, 3 * 4)
            GLES20.glEnableVertexAttribArray(gTangent)
            GLES20.glVertexAttribPointer(gTangent, 4, GLES20.GL_FLOAT, false, stride, 6 * 4)
            GLES20.glEnableVertexAttribArray(gTexCoord)
            GLES20.glVertexAttribPointer(gTexCoord, 2, GLES20.GL_FLOAT, false, stride, 10 * 4)

            if (prim.iboId != 0 && prim.indexCount > 0) {
                GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, prim.iboId)
                GLES20.glDrawElements(GLES20.GL_TRIANGLES, prim.indexCount, GLES20.GL_UNSIGNED_SHORT, 0)
            } else {
                GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, prim.vertexCount)
            }
            GLES20.glDisableVertexAttribArray(gPos)
            GLES20.glDisableVertexAttribArray(gNormal)
            GLES20.glDisableVertexAttribArray(gTangent)
            GLES20.glDisableVertexAttribArray(gTexCoord)
        }
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
        GLES20.glBindBuffer(GLES20.GL_ELEMENT_ARRAY_BUFFER, 0)
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glUseProgram(mainProgram)
    }

    private fun queueHouse(x: Float, y: Float, z: Float, yawDeg: Float) {
        if (villageHouseModel != null) queuedHouses.add(QueuedProp(x, y, z, yawDeg))
        else drawMesh(houseMesh, x, y, z, yawDeg)
    }

    private fun queueBunker(x: Float, y: Float, z: Float, yawDeg: Float) {
        if (bunkerModel != null) queuedBunkers.add(QueuedProp(x, y, z, yawDeg))
        else drawMesh(bunkerMesh, x, y, z, yawDeg)
    }

    private fun queueTree(x: Float, y: Float, z: Float, yawDeg: Float) {
        if (treeModel != null) queuedTrees.add(QueuedProp(x, y, z, yawDeg))
        else drawMesh(pineMesh, x, y, z, yawDeg)
    }

    private fun queueDam(x: Float, y: Float, z: Float, yawDeg: Float) {
        if (gravityDamModel != null) queuedDams.add(QueuedProp(x, y, z, yawDeg))
        else drawMesh(damMesh, x, y, z, yawDeg)
    }

    private fun drawMountainRing() {
        val count = 18
        for (i in 0 until count) {
            val ang = i * (2.0 * Math.PI / count).toFloat()
            val r = 238f + (i % 3) * 14f
            val x = sin(ang) * r
            val z = cos(ang) * r
            drawMesh(mountainMesh, x, -4f, z, (x + z) * 0.9f)
        }
    }

    private fun drawRegionEnvironment(firePositions: List<Vec3>) {
        queuedHouses.clear()
        queuedBunkers.clear()
        queuedTrees.clear()
        queuedDams.clear()
        // Enterable buildings & landmarks in current region (textured per architectural material)
        for (b in WorldContentRegistry.buildings) {
            if (b.region == state.currentRegion) {
                when {
                    b.id == "bld_kamensk_hall" -> {
                        bindMaterial(textures.concreteTex, scale = 0.42f, strength = 0.85f)
                        drawMesh(townHallMesh, b.pos.x, 0f, b.pos.z, 0f)
                    }
                    b.hasMedpunkt -> {
                        bindMaterial(textures.fabricTex, scale = 0.75f, strength = 0.70f)
                        drawMesh(medpunktMesh, b.pos.x, 0f, b.pos.z, 0f)
                    }
                    b.hasSafehouse && b.region == RegionId.KAMENSK_CITY -> {
                        bindMaterial(textures.brickTex, scale = 0.48f, strength = 0.85f)
                        drawMesh(tenementMesh, b.pos.x, 0f, b.pos.z, 0f)
                    }
                    b.id.contains("turbine") -> {
                        // Draw turbine powerhouse directly at its collider pos (dam wall is rendered separately at z=-16)
                        bindMaterial(textures.concreteTex, scale = 0.44f, strength = 0.86f)
                        drawMesh(researchLabMesh, b.pos.x, 0f, b.pos.z, 0f)
                    }
                    b.id.contains("nii") -> {
                        bindMaterial(textures.concreteTex, scale = 0.46f, strength = 0.85f)
                        drawMesh(researchLabMesh, b.pos.x, 0f, b.pos.z, 0f)
                    }
                    b.id.contains("cave") -> {
                        bindMaterial(textures.concreteTex, scale = 0.50f, strength = 0.90f)
                        drawMesh(caveMouthMesh, b.pos.x, 0f, b.pos.z, 0f)
                    }
                    b.id.contains("rudny") -> {
                        bindMaterial(textures.metalTex, scale = 0.75f, strength = 0.82f)
                        drawMesh(mineHeadframeMesh, b.pos.x, 0f, b.pos.z, 0f)
                    }
                    b.id.contains("station") -> {
                        bindMaterial(textures.concreteTex, scale = 0.45f, strength = 0.80f)
                        drawMesh(stationMesh, b.pos.x, 0f, b.pos.z, 0f)
                    }
                    b.shopId != null -> {
                        bindMaterial(textures.woodTex, scale = 0.65f, strength = 0.85f)
                        drawMesh(shopStallMesh, b.pos.x, 0f, b.pos.z, 180f)
                    }
                    b.id.contains("bunker") || b.id.contains("hq") || b.id.contains("vault") -> {
                        bindMaterial(textures.concreteTex, scale = 0.48f, strength = 0.85f)
                        queueBunker(b.pos.x, 0f, b.pos.z, 0f)
                    }
                    else -> {
                        bindMaterial(textures.brickTex, scale = 0.55f, strength = 0.88f)
                        queueHouse(b.pos.x, 0f, b.pos.z, 0f)
                    }
                }
            }
        }

        // Warm burning barrels / campfires
        bindMaterial(textures.metalTex, scale = 0.9f, strength = 0.72f)
        for (fp in firePositions) {
            drawMesh(campfireMesh, fp.x, fp.y, fp.z, 0f)
        }

        // Frontier telegraph poles lining the winding dirt road across the entire 440x440 valley
        bindMaterial(textures.woodTex, scale = 0.8f, strength = 0.80f)
        for ((px, pz, yaw) in WorldCollision.getTelegraphPolePlacements()) {
            drawMesh(telegraphPoleMesh, px, 0f, pz, yaw)
        }

        // Multi-ring pine groves spanning the expanded 440x440 playable valley
        bindMaterial(textures.foliageTex, scale = 0.52f, strength = 0.82f)
        for ((tx, tz, yaw) in WorldCollision.getOuterPinePlacements()) {
            queueTree(tx, 0f, tz, yaw)
        }

        // Shared outskirt fences, crates, ruined hamlets & watch bunkers matching WorldCollision
        val outskirtProps = WorldCollision.getOutskirtProps()
        bindMaterial(textures.woodTex, scale = 0.72f, strength = 0.86f)
        for (p in outskirtProps) {
            if (p.kind == PropKind.FENCE) drawMesh(fenceMesh, p.x, 0f, p.z, p.yawDeg)
            else if (p.kind == PropKind.CRATES) drawMesh(cratesMesh, p.x, 0f, p.z, p.yawDeg)
        }
        bindMaterial(textures.brickTex, scale = 0.55f, strength = 0.88f)
        for (p in outskirtProps) {
            if (p.kind == PropKind.RUIN_HOUSE) queueHouse(p.x, 0f, p.z, p.yawDeg)
        }
        bindMaterial(textures.concreteTex, scale = 0.48f, strength = 0.85f)
        for (p in outskirtProps) {
            if (p.kind == PropKind.BUNKER) queueBunker(p.x, 0f, p.z, p.yawDeg)
        }

        // Additional atmospheric props per region
        when (state.currentRegion) {
            RegionId.DUBOVKA -> {
                bindMaterial(textures.brickTex, scale = 0.55f, strength = 0.88f)
                queueHouse(-12f, 0f, 2f, 90f)
                queueHouse(11f, 0f, -12f, -40f)
                bindMaterial(textures.fabricTex, scale = 0.9f, strength = 0.78f)
                drawMesh(sandbagMesh, 0f, 0f, 4f, 0f)
                drawMesh(sandbagMesh, 22f, 0f, -2f, 90f)
                bindMaterial(textures.metalTex, scale = 0.9f, strength = 0.82f)
                drawMesh(hedgehogMesh, -18f, 0f, -22f, 25f)
                bindMaterial(textures.foliageTex, scale = 0.52f, strength = 0.82f)
                queueTree(-18f, 0f, -16f, 0f)
                queueTree(18f, 0f, -6f, 45f)
                queueTree(-28f, 0f, 6f, 110f)
            }
            RegionId.PINE_FOREST -> {
                bindMaterial(textures.foliageTex, scale = 0.52f, strength = 0.82f)
                for (i in 0..16) {
                    val ang = i * 0.42f
                    val r = 10f + (i % 4) * 8f
                    queueTree(sin(ang) * r, 0f, cos(ang) * r - 4f, i * 33f)
                }
                bindMaterial(textures.fabricTex, scale = 0.9f, strength = 0.78f)
                drawMesh(sandbagMesh, -3f, 0f, -6f, 20f)
                drawMesh(sandbagMesh, 14f, 0f, 8f, -40f)
            }
            RegionId.HEIGHT_194 -> {
                bindMaterial(textures.metalTex, scale = 0.9f, strength = 0.82f)
                drawMesh(hedgehogMesh, -5f, 0f, -2f, 15f)
                drawMesh(hedgehogMesh, 4f, 0f, -4f, 45f)
                drawMesh(hedgehogMesh, 0f, 0f, -8f, 0f)
                drawMesh(hedgehogMesh, -18f, 0f, -18f, 30f)
                drawMesh(hedgehogMesh, 22f, 0f, -20f, -30f)
                bindMaterial(textures.fabricTex, scale = 0.9f, strength = 0.78f)
                drawMesh(sandbagMesh, -4f, 0f, 6f, 0f)
                drawMesh(sandbagMesh, 4f, 0f, 6f, 0f)
                drawMesh(sandbagMesh, 0f, 0f, -26f, 0f)
            }
            RegionId.FACTORY_CITY -> {
                bindMaterial(textures.brickTex, scale = 0.55f, strength = 0.88f)
                queueHouse(-14f, 0f, -10f, 15f)
                queueHouse(14f, 0f, 12f, 170f)
                queueHouse(-26f, 0f, 14f, 85f)
                queueHouse(26f, 0f, -24f, -35f)
                bindMaterial(textures.fabricTex, scale = 0.9f, strength = 0.78f)
                drawMesh(sandbagMesh, 0f, 0f, -2f, 0f)
                bindMaterial(textures.metalTex, scale = 0.9f, strength = 0.82f)
                drawMesh(hedgehogMesh, -4f, 0f, 12f, 25f)
            }
            RegionId.MILITARY_BASE -> {
                bindMaterial(textures.concreteTex, scale = 0.48f, strength = 0.85f)
                queueBunker(-10f, 0f, -6f, 35f)
                queueBunker(10f, 0f, -6f, -35f)
                queueBunker(-28f, 0f, -22f, 15f)
                bindMaterial(textures.metalTex, scale = 0.9f, strength = 0.82f)
                drawMesh(hedgehogMesh, -3f, 0f, 4f, 0f)
                drawMesh(hedgehogMesh, 3f, 0f, 4f, 0f)
            }
            RegionId.NEMAN_BRIDGE -> {
                bindMaterial(textures.fabricTex, scale = 0.9f, strength = 0.78f)
                drawMesh(sandbagMesh, -3f, 0f, 4f, 0f)
                drawMesh(sandbagMesh, 3f, 0f, 4f, 0f)
                bindMaterial(textures.metalTex, scale = 0.9f, strength = 0.82f)
                drawMesh(hedgehogMesh, -6f, 0f, -5f, 30f)
                drawMesh(hedgehogMesh, 6f, 0f, -5f, -30f)
                bindMaterial(textures.foliageTex, scale = 0.52f, strength = 0.82f)
                queueTree(-18f, 0f, -10f, 0f)
                queueTree(18f, 0f, -10f, 0f)
            }
            RegionId.KAMENSK_CITY -> {
                bindMaterial(textures.brickTex, scale = 0.48f, strength = 0.85f)
                drawMesh(tenementMesh, -22f, 0f, -12f, 90f)
                drawMesh(tenementMesh, 22f, 0f, -12f, -90f)
                drawMesh(tenementMesh, -22f, 0f, 12f, 90f)
                drawMesh(tenementMesh, 22f, 0f, 14f, -90f)
                bindMaterial(textures.fabricTex, scale = 0.9f, strength = 0.78f)
                drawMesh(sandbagMesh, 0f, 0f, -2f, 0f)
                drawMesh(sandbagMesh, 9f, 0f, 12f, -35f)
            }
            RegionId.HYDRO_DAM -> {
                bindMaterial(textures.concreteTex, scale = 0.42f, strength = 0.88f)
                queueDam(0f, 0f, -16f, 0f)
                bindMaterial(textures.groundTex, scale = 0.25f, strength = 0.25f)
                drawMesh(waterBasinMesh, 0f, 0f, -36f, 0f)
                bindMaterial(textures.concreteTex, scale = 0.48f, strength = 0.85f)
                queueBunker(12f, 0f, -4f, -20f)
                bindMaterial(textures.metalTex, scale = 0.9f, strength = 0.82f)
                drawMesh(hedgehogMesh, -4f, 0f, 2f, 15f)
                drawMesh(hedgehogMesh, 5f, 0f, 2f, -15f)
            }
            RegionId.SOSNOVKA -> {
                bindMaterial(textures.brickTex, scale = 0.55f, strength = 0.88f)
                queueHouse(-15f, 0f, -10f, 25f)
                queueHouse(15f, 0f, -12f, -45f)
                bindMaterial(textures.foliageTex, scale = 0.52f, strength = 0.82f)
                for (i in 0..7) {
                    val a = i * 0.78f
                    queueTree(sin(a) * 20f, 0f, cos(a) * 18f - 6f, i * 25f)
                }
            }
            RegionId.LAKE_GLUKHOE -> {
                bindMaterial(textures.groundTex, scale = 0.25f, strength = 0.25f)
                drawMesh(waterBasinMesh, 0f, 0f, -18f, 0f)
                bindMaterial(textures.foliageTex, scale = 0.52f, strength = 0.82f)
                queueTree(-18f, 0f, 4f, 15f)
                queueTree(16f, 0f, 6f, -30f)
                queueTree(-24f, 0f, 16f, 65f)
                queueTree(20f, 0f, 18f, 110f)
            }
            RegionId.POLYANSKOE -> {
                bindMaterial(textures.brickTex, scale = 0.55f, strength = 0.88f)
                queueHouse(-12f, 0f, -12f, 10f)
                queueHouse(16f, 0f, 10f, 175f)
                bindMaterial(textures.fabricTex, scale = 0.9f, strength = 0.78f)
                drawMesh(sandbagMesh, 0f, 0f, 4f, 0f)
                bindMaterial(textures.foliageTex, scale = 0.52f, strength = 0.82f)
                queueTree(-18f, 0f, -6f, 0f)
                queueTree(18f, 0f, -14f, 40f)
            }
            RegionId.RUDNY_SETTLEMENT -> {
                bindMaterial(textures.metalTex, scale = 0.75f, strength = 0.82f)
                drawMesh(mineHeadframeMesh, 14f, 0f, -6f, -30f)
                drawMesh(hedgehogMesh, -4f, 0f, 2f, 20f)
                drawMesh(hedgehogMesh, 6f, 0f, 4f, -25f)
                bindMaterial(textures.brickTex, scale = 0.55f, strength = 0.88f)
                queueHouse(-16f, 0f, -8f, 60f)
            }
            RegionId.QUIET_SWAMP -> {
                bindMaterial(textures.groundTex, scale = 0.25f, strength = 0.25f)
                drawMesh(waterBasinMesh, 6f, 0f, -16f, 12f)
                bindMaterial(textures.foliageTex, scale = 0.52f, strength = 0.82f)
                for (i in 0..9) {
                    val a = i * 0.62f
                    queueTree(sin(a) * 18f, 0f, cos(a) * 16f, i * 40f)
                }
            }
            RegionId.SECRET_CAVE -> {
                bindMaterial(textures.concreteTex, scale = 0.45f, strength = 0.80f)
                drawMesh(mountainMesh, -24f, -2f, -24f, 15f)
                drawMesh(mountainMesh, 24f, -2f, -24f, -25f)
                bindMaterial(textures.foliageTex, scale = 0.52f, strength = 0.82f)
                queueTree(-12f, 0f, 4f, 10f)
                queueTree(12f, 0f, 4f, -10f)
            }
            RegionId.ABANDONED_NII -> {
                bindMaterial(textures.concreteTex, scale = 0.48f, strength = 0.85f)
                queueBunker(-14f, 0f, -4f, 35f)
                queueBunker(14f, 0f, -4f, -35f)
                bindMaterial(textures.metalTex, scale = 0.9f, strength = 0.82f)
                drawMesh(hedgehogMesh, -5f, 0f, 3f, 0f)
                drawMesh(hedgehogMesh, 5f, 0f, 3f, 0f)
            }
            else -> {
                bindMaterial(textures.concreteTex, scale = 0.45f, strength = 0.80f)
                queueBunker(-14f, 0f, -14f, 20f)
                bindMaterial(textures.foliageTex, scale = 0.52f, strength = 0.82f)
                queueTree(-12f, 0f, -6f, 0f)
                queueTree(12f, 0f, -4f, 0f)
            }
        }
    }

    private fun drawSoldier(pos: Vec3, yaw: Float, walkPhase: Float, deathProgress: Float, isSoviet: Boolean) {
        val body = if (isSoviet) sovietBody else germanBody
        val head = if (isSoviet) sovietHead else germanHead
        val arms = if (isSoviet) sovietArms else germanArms
        val legL = if (isSoviet) sovietLegL else germanLegL
        val legR = if (isSoviet) sovietLegR else germanLegR

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, pos.x, pos.y, pos.z)
        Matrix.rotateM(modelMatrix, 0, yaw, 0f, 1f, 0f)
        if (deathProgress > 0f) {
            Matrix.rotateM(modelMatrix, 0, -deathProgress * 86f, 1f, 0f, 0f)
        }
        renderWithModelMatrix(body)
        renderWithModelMatrix(head)
        renderWithModelMatrix(arms)

        // Simple leg swing
        val swing = if (deathProgress > 0f) 0f else sin(walkPhase) * 20f
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, pos.x, pos.y, pos.z)
        Matrix.rotateM(modelMatrix, 0, yaw, 0f, 1f, 0f)
        Matrix.rotateM(modelMatrix, 0, swing, 1f, 0f, 0f)
        renderWithModelMatrix(legL)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, pos.x, pos.y, pos.z)
        Matrix.rotateM(modelMatrix, 0, yaw, 0f, 1f, 0f)
        Matrix.rotateM(modelMatrix, 0, -swing, 1f, 0f, 0f)
        renderWithModelMatrix(legR)
    }

    private fun drawFirstPersonViewmodel() {
        GLES20.glClear(GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(mainProgram)

        val weapon = state.activeWeapon
        val progress = state.drawProgress.coerceIn(0f, 1f)
        val isHolstered = state.drawState == WeaponDrawState.HOLSTERED || weapon == null

        Matrix.setIdentityM(modelMatrix, 0)
        if (isHolstered) {
            bindMaterial(textures.fabricTex, scale = 1.2f, strength = 0.55f)
            val meleePunch = sin(state.meleeAnimProgress * Math.PI.toFloat()) * 0.24f
            Matrix.translateM(modelMatrix, 0, state.bobOffsetX, state.bobOffsetY + state.landingDipOffset * 0.35f, -meleePunch)
            val handsMesh = if (state.activeCharacter == PlayableCharacter.WIFE) freeHandsFemale else freeHandsMale
            renderViewModel(handsMesh, viewIdentity)
            return
        }

        bindMaterial(textures.metalTex, scale = 1.8f, strength = 0.72f)
        val mesh = when (weapon) {
            WeaponType.PPSH41 -> ppshMesh
            WeaponType.MOSIN -> mosinMesh
            WeaponType.MP40 -> mp40Mesh
            WeaponType.TT33 -> tt33Mesh
        }

        // Smooth interpolation between Hipfire <-> Iron-Sight ADS stance
        val ab = state.aimBlend
        val sb = state.sprintBlend
        val hipX = 0.19f
        val hipY = -0.17f
        val hipZ = -0.42f
        val adsX = 0f
        val adsY = when (weapon) {
            WeaponType.TT33 -> -0.072f
            WeaponType.MOSIN -> -0.078f
            else -> -0.082f
        }
        val adsZ = if (weapon == WeaponType.TT33) -0.28f else -0.30f

        var baseX = hipX + (adsX - hipX) * ab + sb * -0.08f
        var baseY = hipY + (adsY - hipY) * ab + sb * -0.045f + state.landingDipOffset * 0.28f
        var baseZ = hipZ + (adsZ - hipZ) * ab + state.recoilKickZ + sb * 0.04f

        val holsterDropY = -(1f - progress) * 0.34f
        val meleeThrust = sin(state.meleeAnimProgress * Math.PI.toFloat()) * 0.26f

        var pitchDeg = state.recoilPitch * 1.45f + (1f - progress) * -32f + sb * -14f
        var yawDeg = sb * 28f
        var rollDeg = sb * 16f

        // Multi-phase mechanical reload choreography
        val rp = if (state.isReloading) state.reloadProgress.coerceIn(0f, 1f) else 0f
        var magOffsetX = 0f
        var magOffsetY = -10f
        var magOffsetZ = 0f
        var magRotZ = 0f
        var handAlphaActive = false

        if (state.isReloading && rp > 0f) {
            handAlphaActive = true
            when {
                // Phase 1 (0.00 -> 0.28): Tilt weapon left & drop old magazine out
                rp < 0.28f -> {
                    val p = rp / 0.28f
                    val ease = p * p * (3f - 2f * p)
                    baseX -= 0.045f * ease
                    baseY -= 0.035f * ease
                    pitchDeg += 14f * ease
                    rollDeg += 26f * ease
                    yawDeg += 12f * ease
                    magOffsetX = -0.02f * ease
                    magOffsetY = -0.08f - 0.32f * ease
                    magOffsetZ = -0.04f
                    magRotZ = 18f * ease
                }
                // Phase 2 (0.28 -> 0.66): Insert fresh magazine / stripper clip cleanly upward with lock snap
                rp < 0.66f -> {
                    val p = (rp - 0.28f) / 0.38f
                    val insert = if (p < 0.8f) (p / 0.8f) else 1f
                    val snapBump = if (p >= 0.8f) sin(((p - 0.8f) / 0.2f) * Math.PI.toFloat()) * 0.022f else 0f
                    baseX -= 0.045f
                    baseY -= 0.035f - snapBump
                    pitchDeg += 14f - snapBump * 140f
                    rollDeg += 26f - (p * 8f)
                    yawDeg += 12f
                    magOffsetX = -0.035f * (1f - insert)
                    magOffsetY = -0.36f * (1f - insert) - 0.075f
                    magOffsetZ = -0.04f + 0.05f * (1f - insert)
                    magRotZ = 14f * (1f - insert)
                }
                // Phase 3 (0.66 -> 0.90): Pull charging bolt / rack slide back sharply
                rp < 0.90f -> {
                    val p = (rp - 0.66f) / 0.24f
                    val rack = sin(p * Math.PI.toFloat())
                    val settle = p
                    baseX -= 0.045f * (1f - settle * 0.6f)
                    baseY -= 0.035f * (1f - settle * 0.6f)
                    baseZ += 0.055f * rack
                    pitchDeg += 14f * (1f - settle * 0.5f) - 11f * rack
                    rollDeg += 18f * (1f - settle * 0.5f) + (if (weapon == WeaponType.MOSIN) -22f else -10f) * rack
                    yawDeg += 12f * (1f - settle * 0.7f)
                    magOffsetX = -0.08f * settle
                    magOffsetY = -0.08f - 0.24f * settle
                    magOffsetZ = 0.03f * rack
                }
                // Phase 4 (0.90 -> 1.00): Return smoothly to combat stance
                else -> {
                    val p = ((rp - 0.90f) / 0.10f).coerceIn(0f, 1f)
                    val inv = 1f - p
                    baseX -= 0.018f * inv
                    baseY -= 0.014f * inv
                    pitchDeg += 6f * inv
                    rollDeg += 9f * inv
                    handAlphaActive = false
                }
            }
        }

        val swayScale = 1f - ab * 0.78f
        val finalX = baseX + state.bobOffsetX * 0.55f * swayScale
        val finalY = baseY + state.bobOffsetY * 0.55f * swayScale + holsterDropY
        val finalZ = baseZ - meleeThrust

        val activeGltfWeapon = when (weapon) {
            WeaponType.PPSH41 -> ppshModel
            WeaponType.TT33 -> pistolModel
            else -> null
        }
        if (activeGltfWeapon != null) {
            // Render the real PBR glTF weapon model from the repository!
            drawGltfViewmodel(
                model = activeGltfWeapon,
                baseX = finalX,
                baseY = finalY,
                baseZ = finalZ + (if (weapon == WeaponType.TT33) 0.06f else -0.02f),
                yawDeg = yawDeg,
                pitchDeg = pitchDeg,
                rollDeg = rollDeg
            )
        } else {
            Matrix.translateM(modelMatrix, 0, finalX, finalY, finalZ)
            Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)
            Matrix.rotateM(modelMatrix, 0, pitchDeg, 1f, 0f, 0f)
            Matrix.rotateM(modelMatrix, 0, rollDeg, 0f, 0f, 1f)
            renderWithModelMatrixViewSaved(mesh)
        }

        // Render animated magazine & left charging hand attached during reload!
        if (handAlphaActive && rp < 0.92f) {
            val reloadPosX = baseX + state.bobOffsetX * 0.55f * swayScale
            val reloadPosY = baseY + state.bobOffsetY * 0.55f * swayScale + holsterDropY
            val reloadPosZ = baseZ

            if (rp < 0.72f) {
                bindMaterial(textures.metalTex, scale = 1.6f, strength = 0.7f)
                Matrix.setIdentityM(modelMatrix, 0)
                Matrix.translateM(modelMatrix, 0, reloadPosX + magOffsetX, reloadPosY + magOffsetY, reloadPosZ + magOffsetZ)
                Matrix.rotateM(modelMatrix, 0, rollDeg + magRotZ, 0f, 0f, 1f)
                val magMesh = if (weapon == WeaponType.PPSH41) reloadDrumMagMesh else reloadBoxMagMesh
                renderViewModel(magMesh, viewIdentity)
            }

            bindMaterial(textures.fabricTex, scale = 1.2f, strength = 0.55f)
            Matrix.setIdentityM(modelMatrix, 0)
            val handShiftX = if (rp >= 0.66f) 0.03f else magOffsetX - 0.02f
            val handShiftY = if (rp >= 0.66f) 0.01f else magOffsetY - 0.02f
            val handShiftZ = if (rp >= 0.66f) 0.04f else magOffsetZ + 0.04f
            Matrix.translateM(modelMatrix, 0, reloadPosX + handShiftX, reloadPosY + handShiftY, reloadPosZ + handShiftZ)
            val handMesh = if (state.activeCharacter == PlayableCharacter.WIFE) reloadHandFemale else reloadHandMale
            renderViewModel(handMesh, viewIdentity)
        }
    }

    private fun renderWithModelMatrixViewSaved(mesh: Mesh) {
        renderViewModel(mesh, viewIdentity)
    }

    private fun renderViewModel(mesh: Mesh, identityView: FloatArray) {
        Matrix.multiplyMM(mvMatrix, 0, identityView, 0, modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, projMatrix, 0, mvMatrix, 0)
        Matrix.setIdentityM(normalMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelMat, 1, false, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uMV, 1, false, mvMatrix, 0)
        GLES20.glUniformMatrix4fv(uMVP, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uNormalMat, 1, false, normalMatrix, 0)
        mesh.render(aPos, aNormal, aColor)
    }

    private fun drawMesh(mesh: Mesh, x: Float, y: Float, z: Float, yawDeg: Float) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        if (yawDeg != 0f) Matrix.rotateM(modelMatrix, 0, yawDeg, 0f, 1f, 0f)
        renderWithModelMatrix(mesh)
    }

    private fun renderWithModelMatrix(mesh: Mesh) {
        Matrix.multiplyMM(mvMatrix, 0, viewMatrix, 0, modelMatrix, 0)
        Matrix.multiplyMM(mvpMatrix, 0, projMatrix, 0, mvMatrix, 0)
        Matrix.invertM(normalMatrix, 0, mvMatrix, 0)
        Matrix.transposeM(normalMatrixTransposed, 0, normalMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelMat, 1, false, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uMV, 1, false, mvMatrix, 0)
        GLES20.glUniformMatrix4fv(uMVP, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uNormalMat, 1, false, normalMatrixTransposed, 0)
        mesh.render(aPos, aNormal, aColor)
    }
}
