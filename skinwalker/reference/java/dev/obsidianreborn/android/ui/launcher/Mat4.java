package dev.obsidianreborn.android.ui.launcher;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/1.dex */
public final class Mat4 {
    public static final int $stable = 8;
    private final float[] m = new float[16];

    public Mat4() {
        identity();
    }

    public static /* synthetic */ void transformPoint$default(Mat4 mat4, float f, float f2, float f3, float[] fArr, int i, int i2, Object obj) {
        if ((i2 & 16) != 0) {
            i = 0;
        }
        mat4.transformPoint(f, f2, f3, fArr, i);
    }

    public final Mat4 clone() {
        return new Mat4().copyFrom(this);
    }

    public final Mat4 copyFrom(Mat4 mat4) {
        mat4.getClass();
        System.arraycopy(mat4.m, 0, this.m, 0, 16);
        return this;
    }

    public final float[] getM() {
        return this.m;
    }

    public final Mat4 identity() {
        int i = 0;
        while (true) {
            float[] fArr = this.m;
            if (i >= 16) {
                fArr[0] = 1.0f;
                fArr[5] = 1.0f;
                fArr[10] = 1.0f;
                fArr[15] = 1.0f;
                return this;
            }
            fArr[i] = 0.0f;
            i++;
        }
    }

    public final Mat4 multiply(Mat4 mat4) {
        mat4.getClass();
        float[] fArr = new float[16];
        for (int i = 0; i < 4; i++) {
            for (int i2 = 0; i2 < 4; i2++) {
                float f = 0.0f;
                for (int i3 = 0; i3 < 4; i3++) {
                    f += this.m[(i3 * 4) + i2] * mat4.m[(i * 4) + i3];
                }
                fArr[(i * 4) + i2] = f;
            }
        }
        System.arraycopy(fArr, 0, this.m, 0, 16);
        return this;
    }

    public final Mat4 rotateEulerZYX(float f, float f2, float f3) {
        double d = f;
        float fCos = (float) Math.cos(d);
        float fSin = (float) Math.sin(d);
        double d2 = f2;
        float fCos2 = (float) Math.cos(d2);
        float fSin2 = (float) Math.sin(d2);
        double d3 = f3;
        float fCos3 = (float) Math.cos(d3);
        float fSin3 = (float) Math.sin(d3);
        Mat4 mat4 = new Mat4();
        float[] fArr = mat4.m;
        fArr[0] = fCos * fCos2;
        fArr[1] = fSin * fCos2;
        fArr[2] = -fSin2;
        fArr[3] = 0.0f;
        float f4 = fCos * fSin2;
        fArr[4] = (f4 * fSin3) - (fSin * fCos3);
        float f5 = fSin2 * fSin;
        fArr[5] = (fCos * fCos3) + (f5 * fSin3);
        fArr[6] = fCos2 * fSin3;
        fArr[7] = 0.0f;
        fArr[8] = (fSin * fSin3) + (f4 * fCos3);
        fArr[9] = (f5 * fCos3) - (fCos * fSin3);
        fArr[10] = fCos2 * fCos3;
        fArr[11] = 0.0f;
        fArr[12] = 0.0f;
        fArr[13] = 0.0f;
        fArr[14] = 0.0f;
        fArr[15] = 1.0f;
        return multiply(mat4);
    }

    public final void transformPoint(float f, float f2, float f3, float[] fArr, int i) {
        fArr.getClass();
        float[] fArr2 = this.m;
        fArr[i] = (fArr2[8] * f3) + (fArr2[4] * f2) + (fArr2[0] * f) + fArr2[12];
        fArr[i + 1] = (fArr2[9] * f3) + (fArr2[5] * f2) + (fArr2[1] * f) + fArr2[13];
        fArr[i + 2] = (fArr2[10] * f3) + (fArr2[6] * f2) + (fArr2[2] * f) + fArr2[14];
    }

    public final Mat4 translate(float f, float f2, float f3) {
        Mat4 mat4 = new Mat4();
        float[] fArr = mat4.m;
        fArr[12] = f;
        fArr[13] = f2;
        fArr[14] = f3;
        return multiply(mat4);
    }
}
