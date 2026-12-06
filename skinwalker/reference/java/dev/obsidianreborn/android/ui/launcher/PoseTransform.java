package dev.obsidianreborn.android.ui.launcher;

import androidx.work.OperationKt$;
import androidx.work.impl.WorkDatabasePathHelper$;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/1.dex */
public final class PoseTransform {
    public static final int $stable = 0;
    private final float rx;
    private final float ry;
    private final float rz;
    private final float tx;
    private final float ty;
    private final float tz;

    public /* synthetic */ PoseTransform(float f, float f2, float f3, float f4, float f5, float f6, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this((i & 1) != 0 ? 0.0f : f, (i & 2) != 0 ? 0.0f : f2, (i & 4) != 0 ? 0.0f : f3, (i & 8) != 0 ? 0.0f : f4, (i & 16) != 0 ? 0.0f : f5, (i & 32) != 0 ? 0.0f : f6);
    }

    public static /* synthetic */ PoseTransform copy$default(PoseTransform poseTransform, float f, float f2, float f3, float f4, float f5, float f6, int i, Object obj) {
        if ((i & 1) != 0) {
            f = poseTransform.rx;
        }
        if ((i & 2) != 0) {
            f2 = poseTransform.ry;
        }
        if ((i & 4) != 0) {
            f3 = poseTransform.rz;
        }
        if ((i & 8) != 0) {
            f4 = poseTransform.tx;
        }
        if ((i & 16) != 0) {
            f5 = poseTransform.ty;
        }
        if ((i & 32) != 0) {
            f6 = poseTransform.tz;
        }
        float f7 = f5;
        float f8 = f6;
        return poseTransform.copy(f, f2, f3, f4, f7, f8);
    }

    public final float component1() {
        return this.rx;
    }

    public final float component2() {
        return this.ry;
    }

    public final float component3() {
        return this.rz;
    }

    public final float component4() {
        return this.tx;
    }

    public final float component5() {
        return this.ty;
    }

    public final float component6() {
        return this.tz;
    }

    public final PoseTransform copy(float f, float f2, float f3, float f4, float f5, float f6) {
        return new PoseTransform(f, f2, f3, f4, f5, f6);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof PoseTransform)) {
            return false;
        }
        PoseTransform poseTransform = (PoseTransform) obj;
        return Float.compare(this.rx, poseTransform.rx) == 0 && Float.compare(this.ry, poseTransform.ry) == 0 && Float.compare(this.rz, poseTransform.rz) == 0 && Float.compare(this.tx, poseTransform.tx) == 0 && Float.compare(this.ty, poseTransform.ty) == 0 && Float.compare(this.tz, poseTransform.tz) == 0;
    }

    public final float getRx() {
        return this.rx;
    }

    public final float getRy() {
        return this.ry;
    }

    public final float getRz() {
        return this.rz;
    }

    public final float getTx() {
        return this.tx;
    }

    public final float getTy() {
        return this.ty;
    }

    public final float getTz() {
        return this.tz;
    }

    public int hashCode() {
        return Float.hashCode(this.tz) + OperationKt$.ExternalSyntheticLambda0.m(this.ty, OperationKt$.ExternalSyntheticLambda0.m(this.tx, OperationKt$.ExternalSyntheticLambda0.m(this.rz, OperationKt$.ExternalSyntheticLambda0.m(this.ry, Float.hashCode(this.rx) * 31, 31), 31), 31), 31);
    }

    public String toString() {
        float f = this.rx;
        float f2 = this.ry;
        float f3 = this.rz;
        float f4 = this.tx;
        float f5 = this.ty;
        float f6 = this.tz;
        StringBuilder sb = new StringBuilder("PoseTransform(rx=");
        sb.append(f);
        sb.append(", ry=");
        sb.append(f2);
        sb.append(", rz=");
        WorkDatabasePathHelper$.ExternalSyntheticOutline0.m(sb, f3, ", tx=", f4, ", ty=");
        sb.append(f5);
        sb.append(", tz=");
        sb.append(f6);
        sb.append(")");
        return sb.toString();
    }

    public PoseTransform(float f, float f2, float f3, float f4, float f5, float f6) {
        this.rx = f;
        this.ry = f2;
        this.rz = f3;
        this.tx = f4;
        this.ty = f5;
        this.tz = f6;
    }

    public PoseTransform() {
        this(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 63, null);
    }
}
