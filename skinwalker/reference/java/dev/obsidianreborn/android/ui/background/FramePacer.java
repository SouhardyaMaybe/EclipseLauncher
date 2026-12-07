package dev.obsidianreborn.android.ui.background;

import kotlin.ResultKt;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/1.dex */
public final class FramePacer {
    public static final int FULL_RATE = 1000;
    private long last;
    private float pending;
    public static final Companion Companion = new Companion(null);
    public static final int $stable = 8;

    public final float advance(long j, int i) {
        if (this.last == 0) {
            this.last = j;
            return 0.0f;
        }
        this.pending = ResultKt.coerceIn((j - r0) / 1.0E9f, 0.0f, 0.05f) + this.pending;
        this.last = j;
        if (i < 1000 && !SharedVsync.INSTANCE.isTick(j, i)) {
            return -1.0f;
        }
        float f = this.pending;
        float f2 = f <= 0.05f ? f : 0.05f;
        this.pending = 0.0f;
        return f2;
    }

    /* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }
    }
}
