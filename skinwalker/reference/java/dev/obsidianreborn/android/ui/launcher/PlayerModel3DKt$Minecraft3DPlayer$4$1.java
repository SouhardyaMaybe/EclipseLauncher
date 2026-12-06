package dev.obsidianreborn.android.ui.launcher;

import androidx.compose.foundation.gestures.DragGestureDetectorKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNodeImpl;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.CoroutineSingletons;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Ref;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/1.dex */
public final class PlayerModel3DKt$Minecraft3DPlayer$4$1 implements PointerInputEventHandler {
    final /* synthetic */ PlayerMotion $motion;

    public PlayerModel3DKt$Minecraft3DPlayer$4$1(PlayerMotion playerMotion) {
        this.$motion = playerMotion;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$0(Ref.BooleanRef booleanRef, PointerInputScope pointerInputScope, PlayerMotion playerMotion, Offset offset) {
        long j = offset.packedValue;
        long j2 = offset.packedValue;
        boolean z = Float.intBitsToFloat((int) (j >> 32)) >= 0.0f && Float.intBitsToFloat((int) (j2 & 4294967295L)) >= 0.0f && Float.intBitsToFloat((int) (j2 >> 32)) <= ((float) ((int) (((SuspendingPointerInputModifierNodeImpl) pointerInputScope).boundsSize >> 32))) && Float.intBitsToFloat((int) (j2 & 4294967295L)) <= ((float) ((int) (((SuspendingPointerInputModifierNodeImpl) pointerInputScope).boundsSize & 4294967295L)));
        booleanRef.element = z;
        if (z) {
            playerMotion.beginDrag();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$1(Ref.BooleanRef booleanRef, PlayerMotion playerMotion) {
        if (booleanRef.element) {
            playerMotion.endDrag();
        }
        booleanRef.element = false;
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$2(Ref.BooleanRef booleanRef, PlayerMotion playerMotion) {
        if (booleanRef.element) {
            playerMotion.endDrag();
        }
        booleanRef.element = false;
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$3(Ref.BooleanRef booleanRef, PlayerMotion playerMotion, PointerInputChange pointerInputChange, Offset offset) {
        pointerInputChange.getClass();
        boolean z = booleanRef.element;
        Unit unit = Unit.INSTANCE;
        if (!z) {
            return unit;
        }
        pointerInputChange.consume();
        long j = pointerInputChange.uptimeMillis - pointerInputChange.previousUptimeMillis;
        if (j < 1) {
            j = 1;
        }
        playerMotion.drag(Float.intBitsToFloat((int) (offset.packedValue >> 32)), j / 1000.0f);
        return unit;
    }

    public final Object invoke(final PointerInputScope pointerInputScope, Continuation continuation) {
        final Ref.BooleanRef booleanRef = new Ref.BooleanRef();
        final PlayerMotion playerMotion = this.$motion;
        Function1 function1 = new Function1() { // from class: dev.obsidianreborn.android.ui.launcher.PlayerModel3DKt$Minecraft3DPlayer$4$1$$ExternalSyntheticLambda0
            public final Object invoke(Object obj) {
                return PlayerModel3DKt$Minecraft3DPlayer$4$1.invoke$lambda$0(booleanRef, pointerInputScope, playerMotion, (Offset) obj);
            }
        };
        final int i = 0;
        Function0 function0 = new Function0() { // from class: dev.obsidianreborn.android.ui.launcher.PlayerModel3DKt$Minecraft3DPlayer$4$1$$ExternalSyntheticLambda1
            public final Object invoke() {
                switch (i) {
                    case 0:
                        return PlayerModel3DKt$Minecraft3DPlayer$4$1.invoke$lambda$1(booleanRef, playerMotion);
                    default:
                        return PlayerModel3DKt$Minecraft3DPlayer$4$1.invoke$lambda$2(booleanRef, playerMotion);
                }
            }
        };
        final int i2 = 1;
        Object objDetectDragGestures = DragGestureDetectorKt.detectDragGestures(pointerInputScope, function1, function0, new Function0() { // from class: dev.obsidianreborn.android.ui.launcher.PlayerModel3DKt$Minecraft3DPlayer$4$1$$ExternalSyntheticLambda1
            public final Object invoke() {
                switch (i2) {
                    case 0:
                        return PlayerModel3DKt$Minecraft3DPlayer$4$1.invoke$lambda$1(booleanRef, playerMotion);
                    default:
                        return PlayerModel3DKt$Minecraft3DPlayer$4$1.invoke$lambda$2(booleanRef, playerMotion);
                }
            }
        }, new Function2() { // from class: dev.obsidianreborn.android.ui.launcher.PlayerModel3DKt$Minecraft3DPlayer$4$1$$ExternalSyntheticLambda3
            public final Object invoke(Object obj, Object obj2) {
                return PlayerModel3DKt$Minecraft3DPlayer$4$1.invoke$lambda$3(booleanRef, playerMotion, (PointerInputChange) obj, (Offset) obj2);
            }
        }, continuation);
        return objDetectDragGestures == CoroutineSingletons.COROUTINE_SUSPENDED ? objDetectDragGestures : Unit.INSTANCE;
    }
}
