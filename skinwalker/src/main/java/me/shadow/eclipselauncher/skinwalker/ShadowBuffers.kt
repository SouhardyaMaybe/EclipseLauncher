package me.shadow.eclipselauncher.skinwalker

import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode

class ShadowBuffers {
    var verts: FloatArray = FloatArray(0)
    var colors: IntArray = IntArray(0)
    val vertexPaint: Paint = Paint().apply { isAntiAlias = true }
    val layerPaint: Paint = Paint().apply { alpha = 158 }
    val fadePaint: Paint = Paint().apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
    }
}
