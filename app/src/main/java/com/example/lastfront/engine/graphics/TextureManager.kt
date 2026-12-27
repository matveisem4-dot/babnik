package com.example.lastfront.engine.graphics

import android.graphics.Bitmap
import android.graphics.Color
import android.opengl.GLES20
import android.opengl.GLUtils
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates seamless procedural 256x256 OpenGL ES 2.0 diffuse/detail textures with mipmaps.
 * Used with triplanar sampling in ShaderUtils.FRAGMENT_SHADER_MAIN so every surface
 * (ground, brick, concrete, wood, cloth, metal, pine foliage) has real bitmap detail.
 *
 * Textures are generated asynchronously off the GL thread and uploaded one per frame
 * so the first GLSurfaceView frame renders immediately without SurfaceSyncGroup timeouts.
 */
class TextureManager {
    private enum class TexSlot { GROUND, BRICK, CONCRETE, WOOD, FABRIC, METAL, FOLIAGE }
    private class PendingTexture(val gen: Int, val slot: TexSlot, val bitmap: Bitmap)

    private val generation = AtomicInteger(0)
    private val pendingQueue = ConcurrentLinkedQueue<PendingTexture>()
    private var fallbackTex = 0

    var groundTex = 0; private set
    var brickTex = 0; private set
    var concreteTex = 0; private set
    var woodTex = 0; private set
    var fabricTex = 0; private set
    var metalTex = 0; private set
    var foliageTex = 0; private set

    fun initFallbackTexture() {
        val gen = generation.incrementAndGet()
        drainAndRecycleStale(gen)

        val px = intArrayOf(Color.rgb(212, 212, 212))
        val bmp = Bitmap.createBitmap(px, 1, 1, Bitmap.Config.ARGB_8888)
        fallbackTex = uploadBitmap(bmp, generateMipmaps = false)

        groundTex = fallbackTex
        brickTex = fallbackTex
        concreteTex = fallbackTex
        woodTex = fallbackTex
        fabricTex = fallbackTex
        metalTex = fallbackTex
        foliageTex = fallbackTex
    }

    fun startAsyncGeneration() {
        val gen = generation.get()
        val worker = Thread({
            val jobs: List<Pair<TexSlot, () -> Bitmap>> = listOf(
                TexSlot.GROUND to { generateGroundTexture(256) },
                TexSlot.BRICK to { generateBrickTexture(256) },
                TexSlot.CONCRETE to { generateConcreteTexture(256) },
                TexSlot.WOOD to { generateWoodTexture(256) },
                TexSlot.FABRIC to { generateFabricTexture(256) },
                TexSlot.METAL to { generateMetalTexture(256) },
                TexSlot.FOLIAGE to { generateFoliageTexture(256) }
            )
            for ((slot, factory) in jobs) {
                if (generation.get() != gen) return@Thread
                val bmp = factory()
                if (generation.get() != gen) {
                    bmp.recycle()
                    return@Thread
                }
                pendingQueue.add(PendingTexture(gen, slot, bmp))
            }
        }, "LastFront-TexGen")
        worker.isDaemon = true
        worker.priority = Thread.MIN_PRIORITY + 1
        worker.start()
    }

    fun uploadNextPendingTexture(): Boolean {
        val currentGen = generation.get()
        while (true) {
            val item = pendingQueue.poll() ?: return false
            if (item.gen != currentGen || item.bitmap.isRecycled) {
                if (!item.bitmap.isRecycled) item.bitmap.recycle()
                continue
            }
            val texId = uploadBitmap(item.bitmap, generateMipmaps = true)
            if (texId != 0) {
                when (item.slot) {
                    TexSlot.GROUND -> groundTex = texId
                    TexSlot.BRICK -> brickTex = texId
                    TexSlot.CONCRETE -> concreteTex = texId
                    TexSlot.WOOD -> woodTex = texId
                    TexSlot.FABRIC -> fabricTex = texId
                    TexSlot.METAL -> metalTex = texId
                    TexSlot.FOLIAGE -> foliageTex = texId
                }
            }
            return true
        }
    }

    private fun drainAndRecycleStale(currentGen: Int) {
        while (true) {
            val item = pendingQueue.peek() ?: break
            if (item.gen != currentGen) {
                pendingQueue.poll()?.let {
                    if (!it.bitmap.isRecycled) it.bitmap.recycle()
                }
            } else {
                break
            }
        }
    }

    private fun uploadBitmap(bmp: Bitmap, generateMipmaps: Boolean): Int {
        val ids = IntArray(1)
        GLES20.glGenTextures(1, ids, 0)
        val id = ids[0]
        if (id != 0) {
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, id)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_REPEAT)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_REPEAT)
            GLES20.glTexParameteri(
                GLES20.GL_TEXTURE_2D,
                GLES20.GL_TEXTURE_MIN_FILTER,
                if (generateMipmaps) GLES20.GL_LINEAR_MIPMAP_LINEAR else GLES20.GL_LINEAR
            )
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
            GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
            if (generateMipmaps) {
                GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D)
            }
        }
        bmp.recycle()
        return id
    }

    private fun clampByte(v: Float): Int = v.coerceIn(0f, 255f).toInt()

    private fun grayPixel(lum: Float, rTint: Float = 1f, gTint: Float = 1f, bTint: Float = 1f): Int {
        val r = clampByte(lum * rTint)
        val g = clampByte(lum * gTint)
        val b = clampByte(lum * bTint)
        return Color.rgb(r, g, b)
    }

    // Tileable earth/grass/pebble/mud texture (neutral bright base multiplied by vertex color)
    private fun generateGroundTexture(size: Int): Bitmap {
        val rnd = Random(1944)
        val pixels = IntArray(size * size)
        for (y in 0 until size) {
            val v = y.toFloat() / size
            for (x in 0 until size) {
                val u = x.toFloat() / size
                val wave = sin(u * Math.PI * 4.0) * cos(v * Math.PI * 4.0) * 18.0 +
                    sin((u + v) * Math.PI * 8.0) * 10.0 +
                    cos((u - v) * Math.PI * 16.0) * 7.0
                val pebble = if (rnd.nextFloat() > 0.985f) -36f else if (rnd.nextFloat() > 0.975f) 24f else 0f
                val grain = (rnd.nextFloat() - 0.5f) * 34f
                val lum = 205f + wave.toFloat() + grain + pebble
                val grassBias = if (wave > 6.0) 1.06f else 1.0f
                pixels[y * size + x] = grayPixel(lum, 1.0f, grassBias, 0.93f)
            }
        }
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    }

    // Weathered brick & cracked mortar texture
    private fun generateBrickTexture(size: Int): Bitmap {
        val rnd = Random(1941)
        val pixels = IntArray(size * size)
        val brickH = size / 8
        val brickW = size / 4
        for (y in 0 until size) {
            val row = y / brickH
            val ly = y % brickH
            val offsetX = if (row % 2 == 0) 0 else brickW / 2
            for (x in 0 until size) {
                val sx = (x + offsetX) % size
                val col = sx / brickW
                val lx = sx % brickW
                val isMortar = ly < 3 || lx < 3
                val brickVar = ((row * 31 + col * 17) % 11) * 4.5f - 22f
                val grain = (rnd.nextFloat() - 0.5f) * 26f
                val lum = if (isMortar) 138f + grain * 0.6f else 212f + brickVar + grain
                pixels[y * size + x] = if (isMortar) {
                    grayPixel(lum, 0.96f, 0.96f, 0.95f)
                } else {
                    grayPixel(lum, 1.05f, 0.96f, 0.93f)
                }
            }
        }
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    }

    // Poured bunker concrete with subtle formwork seams & water stains
    private fun generateConcreteTexture(size: Int): Bitmap {
        val rnd = Random(1943)
        val pixels = IntArray(size * size)
        for (y in 0 until size) {
            val v = y.toFloat() / size
            val seam = y % 64 < 2
            for (x in 0 until size) {
                val u = x.toFloat() / size
                val blotch = (sin(u * Math.PI * 6.0) * cos(v * Math.PI * 4.0) * 16.0).toFloat()
                val streak = (sin(u * Math.PI * 24.0) * 8.0 * (1.0 - v * 0.5)).toFloat()
                val grain = (rnd.nextFloat() - 0.5f) * 28f
                val base = if (seam) 145f else 210f
                val lum = base + blotch + streak + grain
                pixels[y * size + x] = grayPixel(lum, 0.99f, 1.0f, 0.98f)
            }
        }
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    }

    // Weathered timber plank grain texture
    private fun generateWoodTexture(size: Int): Bitmap {
        val rnd = Random(1942)
        val pixels = IntArray(size * size)
        for (y in 0 until size) {
            val v = y.toFloat() / size
            val plankSeam = y % 42 < 2
            for (x in 0 until size) {
                val u = x.toFloat() / size
                val ring = sin((v * 26.0 + sin(u * Math.PI * 2.0) * 0.9) * Math.PI).toFloat() * 18f
                val fiber = (rnd.nextFloat() - 0.5f) * 18f
                val lum = (if (plankSeam) 128f else 208f) + ring + fiber
                pixels[y * size + x] = grayPixel(lum, 1.06f, 0.98f, 0.88f)
            }
        }
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    }

    // Woven military canvas / uniform / burlap fabric texture
    private fun generateFabricTexture(size: Int): Bitmap {
        val rnd = Random(1945)
        val pixels = IntArray(size * size)
        for (y in 0 until size) {
            for (x in 0 until size) {
                val weave = if ((x + y) % 4 < 2) 10f else -10f
                val cross = if (x % 6 == 0 || y % 6 == 0) -6f else 4f
                val grain = (rnd.nextFloat() - 0.5f) * 16f
                val lum = 212f + weave + cross + grain
                pixels[y * size + x] = grayPixel(lum)
            }
        }
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    }

    // Brushed dark armor steel with panel rivets & rust specks
    private fun generateMetalTexture(size: Int): Bitmap {
        val rnd = Random(1940)
        val pixels = IntArray(size * size)
        for (y in 0 until size) {
            val seamY = y % 64 < 2
            for (x in 0 until size) {
                val seamX = x % 64 < 2
                val dx = (x % 64) - 6
                val dy = (y % 64) - 6
                val rivet = (dx * dx + dy * dy) < 9
                val brush = sin(y * 0.85) * 6.0 + (rnd.nextFloat() - 0.5f) * 16f
                val rust = if (rnd.nextFloat() > 0.988f) -32f else 0f
                val lum = when {
                    seamX || seamY -> 125f
                    rivet -> 240f
                    else -> 208f + brush.toFloat() + rust
                }
                pixels[y * size + x] = grayPixel(lum, if (rust < 0f) 1.18f else 0.98f, 0.99f, if (rust < 0f) 0.80f else 1.02f)
            }
        }
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    }

    // Dense dappled pine needle canopy texture
    private fun generateFoliageTexture(size: Int): Bitmap {
        val rnd = Random(1946)
        val pixels = IntArray(size * size)
        for (y in 0 until size) {
            val v = y.toFloat() / size
            for (x in 0 until size) {
                val u = x.toFloat() / size
                val cluster = abs(sin((u + v * 0.4) * Math.PI * 14.0) * cos((v - u * 0.3) * Math.PI * 14.0)).toFloat() * 44f
                val grain = (rnd.nextFloat() - 0.5f) * 38f
                val lum = 185f + cluster + grain
                pixels[y * size + x] = grayPixel(lum, 0.92f, 1.08f, 0.88f)
            }
        }
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888)
    }
}
