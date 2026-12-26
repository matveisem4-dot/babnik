package com.example.lastfront.engine.math

import android.opengl.Matrix
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class Vec3(
    var x: Float = 0f,
    var y: Float = 0f,
    var z: Float = 0f
) {
    operator fun plus(other: Vec3) = Vec3(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vec3) = Vec3(x - other.x, y - other.y, z - other.z)
    operator fun times(scalar: Float) = Vec3(x * scalar, y * scalar, z * scalar)
    operator fun div(scalar: Float) = if (scalar != 0f) Vec3(x / scalar, y / scalar, z / scalar) else Vec3()

    fun plusAssign(other: Vec3) {
        x += other.x
        y += other.y
        z += other.z
    }

    fun minusAssign(other: Vec3) {
        x -= other.x
        y -= other.y
        z -= other.z
    }

    fun set(nx: Float, ny: Float, nz: Float) {
        x = nx
        y = ny
        z = nz
    }

    fun set(other: Vec3) {
        x = other.x
        y = other.y
        z = other.z
    }

    fun length(): Float = sqrt(x * x + y * y + z * z)
    fun lengthSq(): Float = x * x + y * y + z * z

    fun distanceTo(other: Vec3): Float = (this - other).length()
    fun distanceSqTo(other: Vec3): Float = (this - other).lengthSq()

    fun normalized(): Vec3 {
        val len = length()
        return if (len > 0.00001f) Vec3(x / len, y / len, z / len) else Vec3(0f, 0f, 0f)
    }

    fun dot(other: Vec3): Float = x * other.x + y * other.y + z * other.z

    fun cross(other: Vec3) = Vec3(
        y * other.z - z * other.y,
        z * other.x - x * other.z,
        x * other.y - y * other.x
    )

    fun lerp(target: Vec3, alpha: Float): Vec3 {
        return Vec3(
            x + (target.x - x) * alpha,
            y + (target.y - y) * alpha,
            z + (target.z - z) * alpha
        )
    }

    companion object {
        val ZERO get() = Vec3(0f, 0f, 0f)
        val UP get() = Vec3(0f, 1f, 0f)
        val FORWARD get() = Vec3(0f, 0f, -1f)
        val RIGHT get() = Vec3(1f, 0f, 0f)
    }
}

data class AABB(
    var min: Vec3 = Vec3(),
    var max: Vec3 = Vec3()
) {
    fun intersects(other: AABB): Boolean {
        return (min.x <= other.max.x && max.x >= other.min.x) &&
                (min.y <= other.max.y && max.y >= other.min.y) &&
                (min.z <= other.max.z && max.z >= other.min.z)
    }

    fun contains(point: Vec3): Boolean {
        return point.x in min.x..max.x &&
                point.y in min.y..max.y &&
                point.z in min.z..max.z
    }

    fun offset(dx: Float, dy: Float, dz: Float): AABB {
        return AABB(
            Vec3(min.x + dx, min.y + dy, min.z + dz),
            Vec3(max.x + dx, max.y + dy, max.z + dz)
        )
    }
}

data class Ray(
    val origin: Vec3,
    val direction: Vec3
) {
    val dirNormalized = direction.normalized()

    fun intersectsAABB(box: AABB): Float? {
        var tmin = (box.min.x - origin.x) / if (dirNormalized.x != 0f) dirNormalized.x else 0.00001f
        var tmax = (box.max.x - origin.x) / if (dirNormalized.x != 0f) dirNormalized.x else 0.00001f
        if (tmin > tmax) {
            val temp = tmin; tmin = tmax; tmax = temp
        }

        var tymin = (box.min.y - origin.y) / if (dirNormalized.y != 0f) dirNormalized.y else 0.00001f
        var tymax = (box.max.y - origin.y) / if (dirNormalized.y != 0f) dirNormalized.y else 0.00001f
        if (tymin > tymax) {
            val temp = tymin; tymin = tymax; tymax = temp
        }

        if (tmin > tymax || tymin > tmax) return null
        if (tymin > tmin) tmin = tymin
        if (tymax < tmax) tmax = tymax

        var tzmin = (box.min.z - origin.z) / if (dirNormalized.z != 0f) dirNormalized.z else 0.00001f
        var tzmax = (box.max.z - origin.z) / if (dirNormalized.z != 0f) dirNormalized.z else 0.00001f
        if (tzmin > tzmax) {
            val temp = tzmin; tzmin = tzmax; tzmax = temp
        }

        if (tmin > tzmax || tzmin > tmax) return null
        if (tzmin > tmin) tmin = tzmin

        return if (tmin >= 0f) tmin else null
    }
}
