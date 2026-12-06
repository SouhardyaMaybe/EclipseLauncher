package dev.obsidianreborn.android.ui.launcher;

import androidx.work.OperationKt$;
import androidx.work.impl.WorkDatabasePathHelper$;
import java.util.List;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/1.dex */
public final class ModelPart3D {
    public static final int $stable = 8;
    private final List<ModelPart3D> children;
    private final boolean isOverlay;
    private final String name;
    private final float pivotX;
    private final float pivotY;
    private final float pivotZ;
    private final List<Quad3D> quads;

    public ModelPart3D(String str, float f, float f2, float f3, List<Quad3D> list, List<ModelPart3D> list2, boolean z) {
        str.getClass();
        list.getClass();
        list2.getClass();
        this.name = str;
        this.pivotX = f;
        this.pivotY = f2;
        this.pivotZ = f3;
        this.quads = list;
        this.children = list2;
        this.isOverlay = z;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static /* synthetic */ ModelPart3D copy$default(ModelPart3D modelPart3D, String str, float f, float f2, float f3, List list, List list2, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            str = modelPart3D.name;
        }
        if ((i & 2) != 0) {
            f = modelPart3D.pivotX;
        }
        if ((i & 4) != 0) {
            f2 = modelPart3D.pivotY;
        }
        if ((i & 8) != 0) {
            f3 = modelPart3D.pivotZ;
        }
        if ((i & 16) != 0) {
            list = modelPart3D.quads;
        }
        if ((i & 32) != 0) {
            list2 = modelPart3D.children;
        }
        if ((i & 64) != 0) {
            z = modelPart3D.isOverlay;
        }
        List list3 = list2;
        boolean z2 = z;
        List list4 = list;
        float f4 = f2;
        return modelPart3D.copy(str, f, f4, f3, list4, list3, z2);
    }

    public final String component1() {
        return this.name;
    }

    public final float component2() {
        return this.pivotX;
    }

    public final float component3() {
        return this.pivotY;
    }

    public final float component4() {
        return this.pivotZ;
    }

    public final List<Quad3D> component5() {
        return this.quads;
    }

    public final List<ModelPart3D> component6() {
        return this.children;
    }

    public final boolean component7() {
        return this.isOverlay;
    }

    public final ModelPart3D copy(String str, float f, float f2, float f3, List<Quad3D> list, List<ModelPart3D> list2, boolean z) {
        str.getClass();
        list.getClass();
        list2.getClass();
        return new ModelPart3D(str, f, f2, f3, list, list2, z);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof ModelPart3D)) {
            return false;
        }
        ModelPart3D modelPart3D = (ModelPart3D) obj;
        return Intrinsics.areEqual(this.name, modelPart3D.name) && Float.compare(this.pivotX, modelPart3D.pivotX) == 0 && Float.compare(this.pivotY, modelPart3D.pivotY) == 0 && Float.compare(this.pivotZ, modelPart3D.pivotZ) == 0 && Intrinsics.areEqual(this.quads, modelPart3D.quads) && Intrinsics.areEqual(this.children, modelPart3D.children) && this.isOverlay == modelPart3D.isOverlay;
    }

    public final List<ModelPart3D> getChildren() {
        return this.children;
    }

    public final String getName() {
        return this.name;
    }

    public final float getPivotX() {
        return this.pivotX;
    }

    public final float getPivotY() {
        return this.pivotY;
    }

    public final float getPivotZ() {
        return this.pivotZ;
    }

    public final List<Quad3D> getQuads() {
        return this.quads;
    }

    public int hashCode() {
        return Boolean.hashCode(this.isOverlay) + ((this.children.hashCode() + ((this.quads.hashCode() + OperationKt$.ExternalSyntheticLambda0.m(this.pivotZ, OperationKt$.ExternalSyntheticLambda0.m(this.pivotY, OperationKt$.ExternalSyntheticLambda0.m(this.pivotX, this.name.hashCode() * 31, 31), 31), 31)) * 31)) * 31);
    }

    public final boolean isOverlay() {
        return this.isOverlay;
    }

    public String toString() {
        String str = this.name;
        float f = this.pivotX;
        float f2 = this.pivotY;
        float f3 = this.pivotZ;
        List<Quad3D> list = this.quads;
        List<ModelPart3D> list2 = this.children;
        boolean z = this.isOverlay;
        StringBuilder sb = new StringBuilder("ModelPart3D(name=");
        sb.append(str);
        sb.append(", pivotX=");
        sb.append(f);
        sb.append(", pivotY=");
        WorkDatabasePathHelper$.ExternalSyntheticOutline0.m(sb, f2, ", pivotZ=", f3, ", quads=");
        sb.append(list);
        sb.append(", children=");
        sb.append(list2);
        sb.append(", isOverlay=");
        sb.append(z);
        sb.append(")");
        return sb.toString();
    }

    public /* synthetic */ ModelPart3D(String str, float f, float f2, float f3, List list, List list2, boolean z, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(str, f, f2, f3, list, list2, (i & 64) != 0 ? false : z);
    }
}
