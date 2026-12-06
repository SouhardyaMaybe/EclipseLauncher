package dev.obsidianreborn.android.ui.background;

import androidx.work.OperationKt$;
import java.util.ArrayList;
import kotlin.ResultKt;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/1.dex */
final class SharedVsync {
    public static final SharedVsync INSTANCE = new SharedVsync();
    private static final ArrayList<Slot> slots = new ArrayList<>(2);

    /* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
    public static final class Slot {
        private final int fps;
        private long frame;
        private long lastTick;
        private long prevFrame;
        private boolean tick;
        private float vsync = 0.016666668f;

        public Slot(int i) {
            this.fps = i;
        }

        public final int getFps() {
            return this.fps;
        }

        public final long getFrame() {
            return this.frame;
        }

        public final long getLastTick() {
            return this.lastTick;
        }

        public final long getPrevFrame() {
            return this.prevFrame;
        }

        public final boolean getTick() {
            return this.tick;
        }

        public final float getVsync() {
            return this.vsync;
        }

        public final void setFrame(long j) {
            this.frame = j;
        }

        public final void setLastTick(long j) {
            this.lastTick = j;
        }

        public final void setPrevFrame(long j) {
            this.prevFrame = j;
        }

        public final void setTick(boolean z) {
            this.tick = z;
        }

        public final void setVsync(float f) {
            this.vsync = f;
        }
    }

    private SharedVsync() {
    }

    public final boolean isTick(long j, int i) {
        Slot slot;
        ArrayList<Slot> arrayList = slots;
        int size = arrayList.size();
        int i2 = 0;
        while (true) {
            if (i2 >= size) {
                slot = null;
                break;
            }
            slot = arrayList.get(i2);
            i2++;
            if (slot.getFps() == i) {
                break;
            }
        }
        Slot slot2 = slot;
        if (slot2 == null) {
            slot2 = new Slot(i);
            slots.add(slot2);
        }
        if (slot2.getFrame() == j) {
            return slot2.getTick();
        }
        if (slot2.getPrevFrame() != 0) {
            slot2.setVsync(OperationKt$.ExternalSyntheticLambda0.m(ResultKt.coerceIn((j - slot2.getPrevFrame()) / 1.0E9f, 0.0f, 0.05f), slot2.getVsync(), 0.1f, slot2.getVsync()));
        }
        slot2.setPrevFrame(j);
        slot2.setFrame(j);
        slot2.setTick(slot2.getLastTick() == 0 || (slot2.getVsync() * 0.5f) + (((float) (j - slot2.getLastTick())) / 1.0E9f) >= 1.0f / ((float) i));
        if (slot2.getTick()) {
            slot2.setLastTick(j);
        }
        return slot2.getTick();
    }
}
