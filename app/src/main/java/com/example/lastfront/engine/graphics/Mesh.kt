package com.example.lastfront.engine.graphics

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer

class Mesh(
    val vertexBuffer: FloatBuffer,
    val indexBuffer: ShortBuffer?,
    val vertexCount: Int,
    val indexCount: Int
) {
    companion object {
        const val COORDS_PER_VERTEX = 3
        const val NORMALS_PER_VERTEX = 3
        const val COLOR_COMPONENTS_PER_VERTEX = 4

        const val STRIDE_BYTES = (COORDS_PER_VERTEX + NORMALS_PER_VERTEX + COLOR_COMPONENTS_PER_VERTEX) * 4
        const val POS_OFFSET_BYTES = 0
        const val NORMAL_OFFSET_BYTES = COORDS_PER_VERTEX * 4
        const val COLOR_OFFSET_BYTES = (COORDS_PER_VERTEX + NORMALS_PER_VERTEX) * 4
    }

    fun render(
        posHandle: Int,
        normalHandle: Int,
        colorHandle: Int
    ) {
        vertexBuffer.position(POS_OFFSET_BYTES / 4)
        GLES20.glVertexAttribPointer(
            posHandle,
            COORDS_PER_VERTEX,
            GLES20.GL_FLOAT,
            false,
            STRIDE_BYTES,
            vertexBuffer
        )
        GLES20.glEnableVertexAttribArray(posHandle)

        vertexBuffer.position(NORMAL_OFFSET_BYTES / 4)
        GLES20.glVertexAttribPointer(
            normalHandle,
            NORMALS_PER_VERTEX,
            GLES20.GL_FLOAT,
            false,
            STRIDE_BYTES,
            vertexBuffer
        )
        GLES20.glEnableVertexAttribArray(normalHandle)

        vertexBuffer.position(COLOR_OFFSET_BYTES / 4)
        GLES20.glVertexAttribPointer(
            colorHandle,
            COLOR_COMPONENTS_PER_VERTEX,
            GLES20.GL_FLOAT,
            false,
            STRIDE_BYTES,
            vertexBuffer
        )
        GLES20.glEnableVertexAttribArray(colorHandle)

        if (indexBuffer != null) {
            indexBuffer.position(0)
            GLES20.glDrawElements(
                GLES20.GL_TRIANGLES,
                indexCount,
                GLES20.GL_UNSIGNED_SHORT,
                indexBuffer
            )
        } else {
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)
        }

        GLES20.glDisableVertexAttribArray(posHandle)
        GLES20.glDisableVertexAttribArray(normalHandle)
        GLES20.glDisableVertexAttribArray(colorHandle)
    }

    fun renderPositionOnly(posHandle: Int) {
        vertexBuffer.position(POS_OFFSET_BYTES / 4)
        GLES20.glVertexAttribPointer(
            posHandle,
            COORDS_PER_VERTEX,
            GLES20.GL_FLOAT,
            false,
            STRIDE_BYTES,
            vertexBuffer
        )
        GLES20.glEnableVertexAttribArray(posHandle)

        if (indexBuffer != null) {
            indexBuffer.position(0)
            GLES20.glDrawElements(
                GLES20.GL_TRIANGLES,
                indexCount,
                GLES20.GL_UNSIGNED_SHORT,
                indexBuffer
            )
        } else {
            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, vertexCount)
        }

        GLES20.glDisableVertexAttribArray(posHandle)
    }
}
