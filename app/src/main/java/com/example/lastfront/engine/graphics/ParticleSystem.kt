package com.example.lastfront.engine.graphics

import android.opengl.GLES20
import com.example.lastfront.engine.math.Vec3
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.random.Random

class Particle(
    var pos: Vec3 = Vec3(),
    var vel: Vec3 = Vec3(),
    var r: Float = 1f,
    var g: Float = 1f,
    var b: Float = 1f,
    var a: Float = 1f,
    var size: Float = 10f,
    var life: Float = 1f,
    var maxLife: Float = 1f,
    var gravityScale: Float = 1f,
    var active: Boolean = false
)

class BulletTracer(
    var start: Vec3 = Vec3(),
    var end: Vec3 = Vec3(),
    var current: Vec3 = Vec3(),
    var speed: Float = 120f,
    var life: Float = 0.5f,
    var active: Boolean = false
)

class ParticleSystem(val maxParticles: Int = 300) {
    private val particles = Array(maxParticles) { Particle() }
    val tracers = ArrayList<BulletTracer>()

    private val vertexData = FloatArray(maxParticles * 8) // x,y,z, r,g,b,a, size
    private val buffer: FloatBuffer = ByteBuffer.allocateDirect(maxParticles * 8 * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()

    fun spawnGrenadeTrail(pos: Vec3) {
        val rnd = Random
        val p = findDeadParticle() ?: return
        p.active = true
        p.pos.set(pos.x, pos.y + 0.05f, pos.z)
        p.vel.set((rnd.nextFloat() - 0.5f) * 0.4f, rnd.nextFloat() * 0.6f + 0.2f, (rnd.nextFloat() - 0.5f) * 0.4f)
        if (rnd.nextFloat() < 0.35f) {
            p.r = 1.0f; p.g = 0.72f; p.b = 0.22f; p.a = 0.9f
            p.size = 7f
            p.maxLife = 0.18f
            p.gravityScale = 0.1f
        } else {
            p.r = 0.55f; p.g = 0.52f; p.b = 0.48f; p.a = 0.45f
            p.size = 11f
            p.maxLife = 0.42f
            p.gravityScale = -0.1f
        }
        p.life = p.maxLife
    }

    fun spawnExplosion(center: Vec3, count: Int = 48) {
        val rnd = Random
        // Bright white-yellow core flash
        for (i in 0 until 12) {
            val p = findDeadParticle() ?: break
            p.active = true
            p.pos.set(center.x + (rnd.nextFloat() - 0.5f) * 0.7f, center.y + 0.6f + rnd.nextFloat() * 0.6f, center.z + (rnd.nextFloat() - 0.5f) * 0.7f)
            p.vel.set((rnd.nextFloat() - 0.5f) * 4.5f, rnd.nextFloat() * 5.0f + 1.5f, (rnd.nextFloat() - 0.5f) * 4.5f)
            p.r = 1.0f; p.g = 0.92f; p.b = 0.55f; p.a = 1.0f
            p.size = rnd.nextFloat() * 14f + 24f
            p.maxLife = rnd.nextFloat() * 0.28f + 0.25f
            p.life = p.maxLife
            p.gravityScale = -0.15f
        }
        // Fiery orange fireball & shrapnel sparks
        for (i in 0 until count) {
            val p = findDeadParticle() ?: break
            p.active = true
            p.pos.set(center.x + (rnd.nextFloat() - 0.5f) * 0.8f, center.y + 0.35f, center.z + (rnd.nextFloat() - 0.5f) * 0.8f)
            p.vel.set(
                (rnd.nextFloat() - 0.5f) * 14f,
                rnd.nextFloat() * 11f + 3f,
                (rnd.nextFloat() - 0.5f) * 14f
            )
            p.r = 1.0f
            p.g = rnd.nextFloat() * 0.58f + 0.18f
            p.b = 0.04f
            p.a = 1.0f
            p.size = rnd.nextFloat() * 16f + 18f
            p.maxLife = rnd.nextFloat() * 0.65f + 0.45f
            p.life = p.maxLife
            p.gravityScale = 0.75f
        }

        // Rising smoke sparks/ash
        for (i in 0 until 14) {
            val p = findDeadParticle() ?: break
            p.active = true
            p.pos.set(center.x + (rnd.nextFloat() - 0.5f) * 1.8f, center.y + 0.6f, center.z + (rnd.nextFloat() - 0.5f) * 1.8f)
            p.vel.set(
                (rnd.nextFloat() - 0.5f) * 2.2f,
                rnd.nextFloat() * 3.8f + 1.8f,
                (rnd.nextFloat() - 0.5f) * 2.2f
            )
            val shade = rnd.nextFloat() * 0.18f + 0.14f
            p.r = shade; p.g = shade * 0.92f; p.b = shade * 0.86f
            p.a = 0.55f
            p.size = rnd.nextFloat() * 18f + 22f
            p.maxLife = rnd.nextFloat() * 1.4f + 1.1f
            p.life = p.maxLife
            p.gravityScale = -0.35f
        }
    }

    fun spawnMuzzleSmoke(pos: Vec3, dir: Vec3) {
        val rnd = Random
        for (i in 0 until 2) {
            val p = findDeadParticle() ?: break
            p.active = true
            p.pos.set(pos.x + dir.x * 0.65f, pos.y + dir.y * 0.65f - 0.10f, pos.z + dir.z * 0.65f)
            p.vel.set(
                dir.x * 2.2f + (rnd.nextFloat() - 0.5f) * 0.6f,
                dir.y * 2.2f + 0.35f,
                dir.z * 2.2f + (rnd.nextFloat() - 0.5f) * 0.6f
            )
            p.r = 0.72f; p.g = 0.66f; p.b = 0.58f
            p.a = 0.24f
            p.size = rnd.nextFloat() * 1.8f + 2.8f
            p.maxLife = 0.14f
            p.life = p.maxLife
            p.gravityScale = -0.05f
        }
    }

    fun spawnHitSparks(pos: Vec3, normal: Vec3) {
        val rnd = Random
        for (i in 0 until 8) {
            val p = findDeadParticle() ?: break
            p.active = true
            p.pos.set(pos)
            p.vel.set(
                normal.x * 4f + (rnd.nextFloat() - 0.5f) * 3f,
                normal.y * 4f + rnd.nextFloat() * 3f,
                normal.z * 4f + (rnd.nextFloat() - 0.5f) * 3f
            )
            p.r = 1.0f; p.g = 0.85f; p.b = 0.3f
            p.a = 1.0f
            p.size = 8f
            p.maxLife = 0.2f
            p.life = p.maxLife
        }
    }

    fun spawnBloodPuff(pos: Vec3) {
        val rnd = Random
        for (i in 0 until 6) {
            val p = findDeadParticle() ?: break
            p.active = true
            p.pos.set(pos)
            p.vel.set(
                (rnd.nextFloat() - 0.5f) * 1.5f,
                rnd.nextFloat() * 1.2f,
                (rnd.nextFloat() - 0.5f) * 1.5f
            )
            p.r = 0.65f; p.g = 0.05f; p.b = 0.05f
            p.a = 0.85f
            p.size = 12f
            p.maxLife = 0.35f
            p.life = p.maxLife
        }
    }

    fun spawnCampfireEmber(origin: Vec3) {
        val p = findDeadParticle() ?: return
        val rnd = Random
        p.active = true
        p.pos.set(origin.x + (rnd.nextFloat() - 0.5f) * 0.35f, origin.y + 1.05f, origin.z + (rnd.nextFloat() - 0.5f) * 0.35f)
        val isSmoke = rnd.nextFloat() < 0.45f
        if (isSmoke) {
            p.vel.set((rnd.nextFloat() - 0.5f) * 0.6f, 2.2f + rnd.nextFloat(), (rnd.nextFloat() - 0.5f) * 0.6f)
            val s = 0.18f + rnd.nextFloat() * 0.12f
            p.r = s; p.g = s * 0.96f; p.b = s * 0.92f; p.a = 0.42f
            p.size = 24f + rnd.nextFloat() * 18f
            p.maxLife = 2.0f + rnd.nextFloat()
            p.gravityScale = -0.22f
        } else {
            p.vel.set((rnd.nextFloat() - 0.5f) * 1.1f, 3.8f + rnd.nextFloat() * 1.5f, (rnd.nextFloat() - 0.5f) * 1.1f)
            p.r = 1.0f; p.g = 0.55f + rnd.nextFloat() * 0.3f; p.b = 0.12f; p.a = 0.95f
            p.size = 7f + rnd.nextFloat() * 6f
            p.maxLife = 0.9f + rnd.nextFloat() * 0.5f
            p.gravityScale = 0.25f
        }
        p.life = p.maxLife
    }

    fun spawnWeatherParticle(playerPos: Vec3, isSnow: Boolean) {
        val p = findDeadParticle() ?: return
        val rnd = Random
        p.active = true
        p.pos.set(
            playerPos.x + (rnd.nextFloat() - 0.5f) * 28f,
            playerPos.y + 10f + rnd.nextFloat() * 6f,
            playerPos.z + (rnd.nextFloat() - 0.5f) * 28f
        )
        if (isSnow) {
            p.vel.set((rnd.nextFloat() - 0.5f) * 1.2f, -1.6f, (rnd.nextFloat() - 0.5f) * 1.2f)
            p.r = 0.92f; p.g = 0.95f; p.b = 1.0f; p.a = 0.78f
            p.size = 7f + rnd.nextFloat() * 5f
            p.maxLife = 4.2f
            p.gravityScale = 0.06f
        } else {
            p.vel.set(-0.9f, -10.5f, -0.4f)
            p.r = 0.72f; p.g = 0.78f; p.b = 0.88f; p.a = 0.55f
            p.size = 5.5f
            p.maxLife = 1.4f
            p.gravityScale = 0.35f
        }
        p.life = p.maxLife
    }

    fun spawnDustMote(playerPos: Vec3) {
        val p = findDeadParticle() ?: return
        val rnd = Random
        p.active = true
        p.pos.set(
            playerPos.x + (rnd.nextFloat() - 0.5f) * 22f,
            playerPos.y + 0.5f + rnd.nextFloat() * 4.5f,
            playerPos.z + (rnd.nextFloat() - 0.5f) * 22f
        )
        p.vel.set(0.8f + rnd.nextFloat() * 0.6f, 0.35f, (rnd.nextFloat() - 0.5f) * 0.5f)
        p.r = 0.88f; p.g = 0.78f; p.b = 0.58f; p.a = 0.35f
        p.size = 6.5f
        p.maxLife = 2.6f
        p.gravityScale = 0.02f
        p.life = p.maxLife
    }

    fun addTracer(start: Vec3, end: Vec3) {
        tracers.add(
            BulletTracer(
                start = Vec3(start.x, start.y, start.z),
                end = Vec3(end.x, end.y, end.z),
                current = Vec3(start.x, start.y, start.z),
                speed = 140f,
                life = 0.35f,
                active = true
            )
        )
    }

    private fun findDeadParticle(): Particle? {
        for (p in particles) {
            if (!p.active) return p
        }
        return null
    }

    fun update(dt: Float) {
        // Update particles
        for (p in particles) {
            if (!p.active) continue
            p.life -= dt
            if (p.life <= 0f) {
                p.active = false
                continue
            }
            p.pos.x += p.vel.x * dt
            p.pos.y += p.vel.y * dt
            p.pos.z += p.vel.z * dt

            // Gravity & drag
            p.vel.y -= 4.0f * p.gravityScale * dt
            p.vel.x *= (1f - 1.5f * dt)
            p.vel.z *= (1f - 1.5f * dt)

            // Fade alpha
            p.a = (p.life / p.maxLife).coerceIn(0f, 1f)
        }

        // Update tracers
        val iter = tracers.iterator()
        while (iter.hasNext()) {
            val t = iter.next()
            t.life -= dt
            if (t.life <= 0f) {
                iter.remove()
                continue
            }
            val toTarget = t.end - t.current
            val dist = toTarget.length()
            val step = t.speed * dt
            if (step >= dist) {
                t.current.set(t.end)
                iter.remove()
            } else {
                t.current.plusAssign(toTarget.normalized() * step)
            }
        }
    }

    fun render(
        program: Int,
        posHandle: Int,
        colorHandle: Int,
        sizeHandle: Int,
        mvpMatrixHandle: Int,
        mvpMatrix: FloatArray
    ) {
        var activeCount = 0
        var offset = 0
        for (p in particles) {
            if (!p.active) continue
            vertexData[offset++] = p.pos.x
            vertexData[offset++] = p.pos.y
            vertexData[offset++] = p.pos.z
            vertexData[offset++] = p.r
            vertexData[offset++] = p.g
            vertexData[offset++] = p.b
            vertexData[offset++] = p.a
            vertexData[offset++] = p.size
            activeCount++
        }

        if (activeCount == 0) return

        buffer.position(0)
        buffer.put(vertexData, 0, activeCount * 8)
        buffer.position(0)

        GLES20.glUseProgram(program)
        GLES20.glUniformMatrix4fv(mvpMatrixHandle, 1, false, mvpMatrix, 0)

        val stride = 8 * 4
        buffer.position(0)
        GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, stride, buffer)
        GLES20.glEnableVertexAttribArray(posHandle)

        buffer.position(3)
        GLES20.glVertexAttribPointer(colorHandle, 4, GLES20.GL_FLOAT, false, stride, buffer)
        GLES20.glEnableVertexAttribArray(colorHandle)

        buffer.position(7)
        GLES20.glVertexAttribPointer(sizeHandle, 1, GLES20.GL_FLOAT, false, stride, buffer)
        GLES20.glEnableVertexAttribArray(sizeHandle)

        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE)
        GLES20.glDepthMask(false)

        GLES20.glDrawArrays(GLES20.GL_POINTS, 0, activeCount)

        GLES20.glDepthMask(true)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        GLES20.glDisableVertexAttribArray(posHandle)
        GLES20.glDisableVertexAttribArray(colorHandle)
        GLES20.glDisableVertexAttribArray(sizeHandle)
    }
}
