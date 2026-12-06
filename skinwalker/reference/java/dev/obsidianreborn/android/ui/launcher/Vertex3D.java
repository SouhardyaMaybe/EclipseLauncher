package dev.obsidianreborn.android.ui.launcher;

import androidx.work.OperationKt$;
import androidx.work.impl.WorkDatabasePathHelper$;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/1.dex */
public final class Vertex3D {
    public static final int $stable = 0;
    private final float u;
    private final float v;
    private final float x;
    private final float y;
    private final float z;

    public Vertex3D(float f, float f2, float f3, float f4, float f5) {
        this.x = f;
        this.y = f2;
        this.z = f3;
        this.u = f4;
        this.v = f5;
    }

    public static /* synthetic */ Vertex3D copy$default(Vertex3D vertex3D, float f, float f2, float f3, float f4, float f5, int i, Object obj) {
        if ((i & 1) != 0) {
            f = vertex3D.x;
        }
        if ((i & 2) != 0) {
            f2 = vertex3D.y;
        }
        if ((i & 4) != 0) {
            f3 = vertex3D.z;
        }
        if ((i & 8) != 0) {
            f4 = vertex3D.u;
        }
        if ((i & 16) != 0) {
            f5 = vertex3D.v;
        }
        float f6 = f5;
        float f7 = f3;
        return vertex3D.copy(f, f2, f7, f4, f6);
    }

    public final float component1() {
        return this.x;
    }

    public final float component2() {
        return this.y;
    }

    public final float component3() {
        return this.z;
    }

    public final float component4() {
        return this.u;
    }

    public final float component5() {
        return this.v;
    }

    public final Vertex3D copy(float f, float f2, float f3, float f4, float f5) {
        return new Vertex3D(f, f2, f3, f4, f5);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Vertex3D)) {
            return false;
        }
        Vertex3D vertex3D = (Vertex3D) obj;
        return Float.compare(this.x, vertex3D.x) == 0 && Float.compare(this.y, vertex3D.y) == 0 && Float.compare(this.z, vertex3D.z) == 0 && Float.compare(this.u, vertex3D.u) == 0 && Float.compare(this.v, vertex3D.v) == 0;
    }

    public final float getU() {
        return this.u;
    }

    public final float getV() {
        return this.v;
    }

    public final float getX() {
        return this.x;
    }

    public final float getY() {
        return this.y;
    }

    public final float getZ() {
        return this.z;
    }

    public int hashCode() {
        return Float.hashCode(this.v) + OperationKt$.ExternalSyntheticLambda0.m(this.u, OperationKt$.ExternalSyntheticLambda0.m(this.z, OperationKt$.ExternalSyntheticLambda0.m(this.y, Float.hashCode(this.x) * 31, 31), 31), 31);
    }

    public String toString() {
        float f = this.x;
        float f2 = this.y;
        float f3 = this.z;
        float f4 = this.u;
        float f5 = this.v;
        StringBuilder sb = new StringBuilder("Vertex3D(x=");
        sb.append(f);
        sb.append(", y=");
        sb.append(f2);
        sb.append(", z=");
        WorkDatabasePathHelper$.ExternalSyntheticOutline0.m(sb, f3, ", u=", f4, ", v=");
        sb.append(f5);
        sb.append(")");
        return sb.toString();
    }
}
