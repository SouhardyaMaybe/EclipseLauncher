package dev.obsidianreborn.android.ui.launcher;

import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/1.dex */
final class ShadowBuffers {
    private final Paint fadePaint;
    private final Paint layerPaint;
    private final Paint vertexPaint;
    private float[] verts = new float[0];
    private int[] colors = new int[0];

    public ShadowBuffers() {
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        this.vertexPaint = paint;
        Paint paint2 = new Paint();
        paint2.setAlpha(158);
        this.layerPaint = paint2;
        Paint paint3 = new Paint();
        paint3.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        this.fadePaint = paint3;
    }

    public final int[] getColors() {
        return this.colors;
    }

    public final Paint getFadePaint() {
        return this.fadePaint;
    }

    public final Paint getLayerPaint() {
        return this.layerPaint;
    }

    public final Paint getVertexPaint() {
        return this.vertexPaint;
    }

    public final float[] getVerts() {
        return this.verts;
    }

    public final void setColors(int[] iArr) {
        iArr.getClass();
        this.colors = iArr;
    }

    public final void setVerts(float[] fArr) {
        fArr.getClass();
        this.verts = fArr;
    }
}
