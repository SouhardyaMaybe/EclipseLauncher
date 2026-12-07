package dev.obsidianreborn.android.ui.launcher;

import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/1.dex */
public final class Quad3D {
    public static final int $stable = 0;
    private final boolean isOverlay;
    private final Vertex3D v0;
    private final Vertex3D v1;
    private final Vertex3D v2;
    private final Vertex3D v3;

    public Quad3D(Vertex3D vertex3D, Vertex3D vertex3D2, Vertex3D vertex3D3, Vertex3D vertex3D4, boolean z) {
        vertex3D.getClass();
        vertex3D2.getClass();
        vertex3D3.getClass();
        vertex3D4.getClass();
        this.v0 = vertex3D;
        this.v1 = vertex3D2;
        this.v2 = vertex3D3;
        this.v3 = vertex3D4;
        this.isOverlay = z;
    }

    public static /* synthetic */ Quad3D copy$default(Quad3D quad3D, Vertex3D vertex3D, Vertex3D vertex3D2, Vertex3D vertex3D3, Vertex3D vertex3D4, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            vertex3D = quad3D.v0;
        }
        if ((i & 2) != 0) {
            vertex3D2 = quad3D.v1;
        }
        if ((i & 4) != 0) {
            vertex3D3 = quad3D.v2;
        }
        if ((i & 8) != 0) {
            vertex3D4 = quad3D.v3;
        }
        if ((i & 16) != 0) {
            z = quad3D.isOverlay;
        }
        boolean z2 = z;
        Vertex3D vertex3D5 = vertex3D3;
        return quad3D.copy(vertex3D, vertex3D2, vertex3D5, vertex3D4, z2);
    }

    public final Vertex3D component1() {
        return this.v0;
    }

    public final Vertex3D component2() {
        return this.v1;
    }

    public final Vertex3D component3() {
        return this.v2;
    }

    public final Vertex3D component4() {
        return this.v3;
    }

    public final boolean component5() {
        return this.isOverlay;
    }

    public final Quad3D copy(Vertex3D vertex3D, Vertex3D vertex3D2, Vertex3D vertex3D3, Vertex3D vertex3D4, boolean z) {
        vertex3D.getClass();
        vertex3D2.getClass();
        vertex3D3.getClass();
        vertex3D4.getClass();
        return new Quad3D(vertex3D, vertex3D2, vertex3D3, vertex3D4, z);
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Quad3D)) {
            return false;
        }
        Quad3D quad3D = (Quad3D) obj;
        return Intrinsics.areEqual(this.v0, quad3D.v0) && Intrinsics.areEqual(this.v1, quad3D.v1) && Intrinsics.areEqual(this.v2, quad3D.v2) && Intrinsics.areEqual(this.v3, quad3D.v3) && this.isOverlay == quad3D.isOverlay;
    }

    public final Vertex3D getV0() {
        return this.v0;
    }

    public final Vertex3D getV1() {
        return this.v1;
    }

    public final Vertex3D getV2() {
        return this.v2;
    }

    public final Vertex3D getV3() {
        return this.v3;
    }

    public int hashCode() {
        return Boolean.hashCode(this.isOverlay) + ((this.v3.hashCode() + ((this.v2.hashCode() + ((this.v1.hashCode() + (this.v0.hashCode() * 31)) * 31)) * 31)) * 31);
    }

    public final boolean isOverlay() {
        return this.isOverlay;
    }

    public String toString() {
        return "Quad3D(v0=" + this.v0 + ", v1=" + this.v1 + ", v2=" + this.v2 + ", v3=" + this.v3 + ", isOverlay=" + this.isOverlay + ")";
    }

    public /* synthetic */ Quad3D(Vertex3D vertex3D, Vertex3D vertex3D2, Vertex3D vertex3D3, Vertex3D vertex3D4, boolean z, int i, DefaultConstructorMarker defaultConstructorMarker) {
        this(vertex3D, vertex3D2, vertex3D3, vertex3D4, (i & 16) != 0 ? false : z);
    }
}
