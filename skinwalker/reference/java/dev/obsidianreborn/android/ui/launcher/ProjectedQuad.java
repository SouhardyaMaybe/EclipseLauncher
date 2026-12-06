package dev.obsidianreborn.android.ui.launcher;

import androidx.work.OperationKt$;
import androidx.work.impl.WorkDatabasePathHelper$;
import java.util.Arrays;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/1.dex */
final class ProjectedQuad {
    private final float depth;
    private final boolean isFrontFacing;
    private final boolean isOverlay;
    private final int lightingColor;
    private final float[] shadow;
    private final float u0;
    private final float u1;
    private final float u2;
    private final float u3;
    private final float v0;
    private final float v1;
    private final float v2;
    private final float v3;
    private final float x0;
    private final float x1;
    private final float x2;
    private final float x3;
    private final float y0;
    private final float y1;
    private final float y2;
    private final float y3;

    public ProjectedQuad(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11, float f12, float f13, float f14, float f15, float f16, float f17, boolean z, boolean z2, int i, float[] fArr) {
        this.x0 = f;
        this.y0 = f2;
        this.x1 = f3;
        this.y1 = f4;
        this.x2 = f5;
        this.y2 = f6;
        this.x3 = f7;
        this.y3 = f8;
        this.u0 = f9;
        this.v0 = f10;
        this.u1 = f11;
        this.v1 = f12;
        this.u2 = f13;
        this.v2 = f14;
        this.u3 = f15;
        this.v3 = f16;
        this.depth = f17;
        this.isFrontFacing = z;
        this.isOverlay = z2;
        this.lightingColor = i;
        this.shadow = fArr;
    }

    public static /* synthetic */ ProjectedQuad copy$default(ProjectedQuad projectedQuad, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11, float f12, float f13, float f14, float f15, float f16, float f17, boolean z, boolean z2, int i, float[] fArr, int i2, Object obj) {
        float[] fArr2;
        int i3;
        float f18 = (i2 & 1) != 0 ? projectedQuad.x0 : f;
        float f19 = (i2 & 2) != 0 ? projectedQuad.y0 : f2;
        float f20 = (i2 & 4) != 0 ? projectedQuad.x1 : f3;
        float f21 = (i2 & 8) != 0 ? projectedQuad.y1 : f4;
        float f22 = (i2 & 16) != 0 ? projectedQuad.x2 : f5;
        float f23 = (i2 & 32) != 0 ? projectedQuad.y2 : f6;
        float f24 = (i2 & 64) != 0 ? projectedQuad.x3 : f7;
        float f25 = (i2 & 128) != 0 ? projectedQuad.y3 : f8;
        float f26 = (i2 & 256) != 0 ? projectedQuad.u0 : f9;
        float f27 = (i2 & 512) != 0 ? projectedQuad.v0 : f10;
        float f28 = (i2 & 1024) != 0 ? projectedQuad.u1 : f11;
        float f29 = (i2 & 2048) != 0 ? projectedQuad.v1 : f12;
        float f30 = (i2 & 4096) != 0 ? projectedQuad.u2 : f13;
        float f31 = (i2 & 8192) != 0 ? projectedQuad.v2 : f14;
        float f32 = f18;
        float f33 = (i2 & 16384) != 0 ? projectedQuad.u3 : f15;
        float f34 = (i2 & 32768) != 0 ? projectedQuad.v3 : f16;
        float f35 = (i2 & 65536) != 0 ? projectedQuad.depth : f17;
        boolean z3 = (i2 & 131072) != 0 ? projectedQuad.isFrontFacing : z;
        boolean z4 = (i2 & 262144) != 0 ? projectedQuad.isOverlay : z2;
        int i4 = (i2 & 524288) != 0 ? projectedQuad.lightingColor : i;
        if ((i2 & 1048576) != 0) {
            i3 = i4;
            fArr2 = projectedQuad.shadow;
        } else {
            fArr2 = fArr;
            i3 = i4;
        }
        return projectedQuad.copy(f32, f19, f20, f21, f22, f23, f24, f25, f26, f27, f28, f29, f30, f31, f33, f34, f35, z3, z4, i3, fArr2);
    }

    public final float component1() {
        return this.x0;
    }

    public final float component10() {
        return this.v0;
    }

    public final float component11() {
        return this.u1;
    }

    public final float component12() {
        return this.v1;
    }

    public final float component13() {
        return this.u2;
    }

    public final float component14() {
        return this.v2;
    }

    public final float component15() {
        return this.u3;
    }

    public final float component16() {
        return this.v3;
    }

    public final float component17() {
        return this.depth;
    }

    public final boolean component18() {
        return this.isFrontFacing;
    }

    public final boolean component19() {
        return this.isOverlay;
    }

    public final float component2() {
        return this.y0;
    }

    public final int component20() {
        return this.lightingColor;
    }

    public final float[] component21() {
        return this.shadow;
    }

    public final float component3() {
        return this.x1;
    }

    public final float component4() {
        return this.y1;
    }

    public final float component5() {
        return this.x2;
    }

    public final float component6() {
        return this.y2;
    }

    public final float component7() {
        return this.x3;
    }

    public final float component8() {
        return this.y3;
    }

    public final float component9() {
        return this.u0;
    }

    public final ProjectedQuad copy(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11, float f12, float f13, float f14, float f15, float f16, float f17, boolean z, boolean z2, int i, float[] fArr) {
        return new ProjectedQuad(f, f2, f3, f4, f5, f6, f7, f8, f9, f10, f11, f12, f13, f14, f15, f16, f17, z, z2, i, fArr);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ProjectedQuad)) {
            return false;
        }
        ProjectedQuad projectedQuad = (ProjectedQuad) obj;
        return Float.compare(this.x0, projectedQuad.x0) == 0 && Float.compare(this.y0, projectedQuad.y0) == 0 && Float.compare(this.x1, projectedQuad.x1) == 0 && Float.compare(this.y1, projectedQuad.y1) == 0 && Float.compare(this.x2, projectedQuad.x2) == 0 && Float.compare(this.y2, projectedQuad.y2) == 0 && Float.compare(this.x3, projectedQuad.x3) == 0 && Float.compare(this.y3, projectedQuad.y3) == 0 && Float.compare(this.u0, projectedQuad.u0) == 0 && Float.compare(this.v0, projectedQuad.v0) == 0 && Float.compare(this.u1, projectedQuad.u1) == 0 && Float.compare(this.v1, projectedQuad.v1) == 0 && Float.compare(this.u2, projectedQuad.u2) == 0 && Float.compare(this.v2, projectedQuad.v2) == 0 && Float.compare(this.u3, projectedQuad.u3) == 0 && Float.compare(this.v3, projectedQuad.v3) == 0 && Float.compare(this.depth, projectedQuad.depth) == 0 && this.isFrontFacing == projectedQuad.isFrontFacing && this.isOverlay == projectedQuad.isOverlay && this.lightingColor == projectedQuad.lightingColor && Intrinsics.areEqual(this.shadow, projectedQuad.shadow);
    }

    public final float getDepth() {
        return this.depth;
    }

    public final int getLightingColor() {
        return this.lightingColor;
    }

    public final float[] getShadow() {
        return this.shadow;
    }

    public final float getU0() {
        return this.u0;
    }

    public final float getU1() {
        return this.u1;
    }

    public final float getU2() {
        return this.u2;
    }

    public final float getU3() {
        return this.u3;
    }

    public final float getV0() {
        return this.v0;
    }

    public final float getV1() {
        return this.v1;
    }

    public final float getV2() {
        return this.v2;
    }

    public final float getV3() {
        return this.v3;
    }

    public final float getX0() {
        return this.x0;
    }

    public final float getX1() {
        return this.x1;
    }

    public final float getX2() {
        return this.x2;
    }

    public final float getX3() {
        return this.x3;
    }

    public final float getY0() {
        return this.y0;
    }

    public final float getY1() {
        return this.y1;
    }

    public final float getY2() {
        return this.y2;
    }

    public final float getY3() {
        return this.y3;
    }

    public int hashCode() {
        int iM = OperationKt$.ExternalSyntheticLambda0.m(this.lightingColor, OperationKt$.ExternalSyntheticLambda0.m(OperationKt$.ExternalSyntheticLambda0.m(OperationKt$.ExternalSyntheticLambda0.m(this.depth, OperationKt$.ExternalSyntheticLambda0.m(this.v3, OperationKt$.ExternalSyntheticLambda0.m(this.u3, OperationKt$.ExternalSyntheticLambda0.m(this.v2, OperationKt$.ExternalSyntheticLambda0.m(this.u2, OperationKt$.ExternalSyntheticLambda0.m(this.v1, OperationKt$.ExternalSyntheticLambda0.m(this.u1, OperationKt$.ExternalSyntheticLambda0.m(this.v0, OperationKt$.ExternalSyntheticLambda0.m(this.u0, OperationKt$.ExternalSyntheticLambda0.m(this.y3, OperationKt$.ExternalSyntheticLambda0.m(this.x3, OperationKt$.ExternalSyntheticLambda0.m(this.y2, OperationKt$.ExternalSyntheticLambda0.m(this.x2, OperationKt$.ExternalSyntheticLambda0.m(this.y1, OperationKt$.ExternalSyntheticLambda0.m(this.x1, OperationKt$.ExternalSyntheticLambda0.m(this.y0, Float.hashCode(this.x0) * 31, 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31), 31, this.isFrontFacing), 31, this.isOverlay), 31);
        float[] fArr = this.shadow;
        return iM + (fArr == null ? 0 : Arrays.hashCode(fArr));
    }

    public final boolean isFrontFacing() {
        return this.isFrontFacing;
    }

    public final boolean isOverlay() {
        return this.isOverlay;
    }

    public String toString() {
        float f = this.x0;
        float f2 = this.y0;
        float f3 = this.x1;
        float f4 = this.y1;
        float f5 = this.x2;
        float f6 = this.y2;
        float f7 = this.x3;
        float f8 = this.y3;
        float f9 = this.u0;
        float f10 = this.v0;
        float f11 = this.u1;
        float f12 = this.v1;
        float f13 = this.u2;
        float f14 = this.v2;
        float f15 = this.u3;
        float f16 = this.v3;
        float f17 = this.depth;
        boolean z = this.isFrontFacing;
        boolean z2 = this.isOverlay;
        int i = this.lightingColor;
        String string = Arrays.toString(this.shadow);
        StringBuilder sb = new StringBuilder("ProjectedQuad(x0=");
        sb.append(f);
        sb.append(", y0=");
        sb.append(f2);
        sb.append(", x1=");
        WorkDatabasePathHelper$.ExternalSyntheticOutline0.m(sb, f3, ", y1=", f4, ", x2=");
        WorkDatabasePathHelper$.ExternalSyntheticOutline0.m(sb, f5, ", y2=", f6, ", x3=");
        WorkDatabasePathHelper$.ExternalSyntheticOutline0.m(sb, f7, ", y3=", f8, ", u0=");
        WorkDatabasePathHelper$.ExternalSyntheticOutline0.m(sb, f9, ", v0=", f10, ", u1=");
        WorkDatabasePathHelper$.ExternalSyntheticOutline0.m(sb, f11, ", v1=", f12, ", u2=");
        WorkDatabasePathHelper$.ExternalSyntheticOutline0.m(sb, f13, ", v2=", f14, ", u3=");
        WorkDatabasePathHelper$.ExternalSyntheticOutline0.m(sb, f15, ", v3=", f16, ", depth=");
        sb.append(f17);
        sb.append(", isFrontFacing=");
        sb.append(z);
        sb.append(", isOverlay=");
        sb.append(z2);
        sb.append(", lightingColor=");
        sb.append(i);
        sb.append(", shadow=");
        sb.append(string);
        sb.append(")");
        return sb.toString();
    }
}
