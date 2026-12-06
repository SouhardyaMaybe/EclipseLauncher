package dev.obsidianreborn.android.ui.launcher;

import kotlin.ResultKt;
import kotlin.jvm.internal.DefaultConstructorMarker;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/1.dex */
final class PlayerMotion {
    public static final float BODY_OMEGA = 8.0f;
    public static final Companion Companion = new Companion(null);
    public static final float DRAG_DEG_PER_PX = 0.32f;
    public static final float FLING_FRICTION = 3.2f;
    public static final float HEAD_OMEGA = 12.0f;
    public static final float MAX_FLING = 540.0f;
    public static final float NECK_LIMIT = 60.0f;
    public static final float PITCH_OMEGA = 10.0f;
    public static final float REST_YAW = -20.0f;
    private float bodyVel;
    private float dragVelocity;
    private boolean dragging;
    private float fling;
    private float headPitch;
    private float headPitchVel;
    private float headYaw;
    private float headYawVel;
    private float bodyYaw = -20.0f;
    private float bodyTarget = -20.0f;

    private final float spring(float f, float f2, float f3, float f4, float f5) {
        return ((((f2 - f) * (f4 * f4)) - ((f4 * 2.0f) * f3)) * f5) + f3;
    }

    private final float wrapDegrees(float f) {
        float f2 = f % 360.0f;
        if (f2 > 180.0f) {
            f2 -= 360.0f;
        }
        return f2 < -180.0f ? f2 + 360.0f : f2;
    }

    public final void beginDrag() {
        this.dragging = true;
        this.fling = 0.0f;
        this.dragVelocity = 0.0f;
    }

    public final void drag(float f, float f2) {
        float f3 = f * 0.32f;
        this.bodyTarget += f3;
        if (f2 < 0.004f) {
            f2 = 0.004f;
        }
        this.dragVelocity = ((f3 / f2) * 0.4f) + (this.dragVelocity * 0.6f);
    }

    public final void endDrag() {
        this.dragging = false;
        this.fling = ResultKt.coerceIn(this.dragVelocity, -540.0f, 540.0f);
    }

    public final float getBodyYaw() {
        return this.bodyYaw;
    }

    public final float getHeadPitch() {
        return this.headPitch;
    }

    public final float getHeadYaw() {
        return this.headYaw;
    }

    public final boolean isMoving() {
        return this.dragging || this.fling != 0.0f || Math.abs(this.bodyVel) > 0.5f || Math.abs(this.headYawVel) > 0.5f || Math.abs(this.headPitchVel) > 0.5f;
    }

    public final void reset() {
        this.fling = 0.0f;
        this.bodyTarget = (Math.round((this.bodyYaw - (-20.0f)) / 360.0f) * 360.0f) - 20.0f;
    }

    public final void setBodyYaw(float f) {
        this.bodyYaw = f;
    }

    public final void setHeadPitch(float f) {
        this.headPitch = f;
    }

    public final void setHeadYaw(float f) {
        this.headYaw = f;
    }

    /* JADX WARN: Removed duplicated region for block: B:11:0x0059  */
    /* JADX INFO: renamed from: step-_UaWb3I, reason: not valid java name */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public final void m378step_UaWb3I(float r10, androidx.compose.ui.geometry.Offset r11, androidx.compose.ui.geometry.Rect r12) {
        /*
            Method dump skipped, instruction units count: 219
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: dev.obsidianreborn.android.ui.launcher.PlayerMotion.m378step_UaWb3I(float, androidx.compose.ui.geometry.Offset, androidx.compose.ui.geometry.Rect):void");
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
