package dev.obsidianreborn.android.ui.launcher;

import androidx.compose.runtime.MutableFloatState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.Updater;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.geometry.Rect;
import dev.obsidianreborn.android.ui.background.FramePacer;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.CoroutineSingletons;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt$;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;
import org.lwjgl.glfw.CallbackBridge;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/1.dex */
@DebugMetadata(c = "dev.obsidianreborn.android.ui.launcher.PlayerModel3DKt$Minecraft3DPlayer$2$1", f = "PlayerModel3D.kt", l = {364}, m = "invokeSuspend", v = CallbackBridge.GLFW_MOD_CONTROL)
public final class PlayerModel3DKt$Minecraft3DPlayer$2$1 extends SuspendLambda implements Function2 {
    final /* synthetic */ Rect[] $bounds;
    final /* synthetic */ State $idleFps$delegate;
    final /* synthetic */ boolean $isActive;
    final /* synthetic */ PlayerLookTarget $lookTarget;
    final /* synthetic */ PlayerMotion $motion;
    final /* synthetic */ MutableFloatState $timeSeconds$delegate;
    Object L$0;
    int label;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public PlayerModel3DKt$Minecraft3DPlayer$2$1(boolean z, PlayerLookTarget playerLookTarget, PlayerMotion playerMotion, Rect[] rectArr, State state, MutableFloatState mutableFloatState, Continuation continuation) {
        super(2, continuation);
        this.$isActive = z;
        this.$lookTarget = playerLookTarget;
        this.$motion = playerMotion;
        this.$bounds = rectArr;
        this.$idleFps$delegate = state;
        this.$timeSeconds$delegate = mutableFloatState;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invokeSuspend$lambda$0(PlayerLookTarget playerLookTarget, PlayerMotion playerMotion, FramePacer framePacer, Rect[] rectArr, State state, MutableFloatState mutableFloatState, long j) {
        Offset offsetM373getRootPosition_m7T9E = playerLookTarget != null ? playerLookTarget.m373getRootPosition_m7T9E() : null;
        float fAdvance = framePacer.advance(j, (offsetM373getRootPosition_m7T9E != null || playerMotion.isMoving()) ? 1000 : PlayerModel3DKt.Minecraft3DPlayer$lambda$8(state));
        Unit unit = Unit.INSTANCE;
        if (fAdvance < 0.0f) {
            return unit;
        }
        playerMotion.m378step_UaWb3I(fAdvance, offsetM373getRootPosition_m7T9E, rectArr[0]);
        PlayerModel3DKt.Minecraft3DPlayer$lambda$6(mutableFloatState, PlayerModel3DKt.Minecraft3DPlayer$lambda$5(mutableFloatState) + fAdvance);
        return unit;
    }

    public final Continuation create(Object obj, Continuation continuation) {
        return new PlayerModel3DKt$Minecraft3DPlayer$2$1(this.$isActive, this.$lookTarget, this.$motion, this.$bounds, this.$idleFps$delegate, this.$timeSeconds$delegate, continuation);
    }

    public final Object invoke(CoroutineScope coroutineScope, Continuation continuation) {
        return create(coroutineScope, continuation).invokeSuspend(Unit.INSTANCE);
    }

    public final Object invokeSuspend(Object obj) {
        final FramePacer framePacer;
        Object objWithFrameNanos;
        CoroutineSingletons coroutineSingletons;
        int i = this.label;
        if (i == 0) {
            ResultKt.throwOnFailure(obj);
            if (!this.$isActive) {
                return Unit.INSTANCE;
            }
            framePacer = new FramePacer();
        } else {
            if (i != 1) {
                FilesKt$.ExternalSyntheticBUOutline0.m("call to 'resume' before 'invoke' with coroutine");
                return null;
            }
            FramePacer framePacer2 = (FramePacer) this.L$0;
            ResultKt.throwOnFailure(obj);
            framePacer = framePacer2;
        }
        do {
            final PlayerLookTarget playerLookTarget = this.$lookTarget;
            final PlayerMotion playerMotion = this.$motion;
            final Rect[] rectArr = this.$bounds;
            final State state = this.$idleFps$delegate;
            final MutableFloatState mutableFloatState = this.$timeSeconds$delegate;
            Function1 function1 = new Function1() { // from class: dev.obsidianreborn.android.ui.launcher.PlayerModel3DKt$Minecraft3DPlayer$2$1$$ExternalSyntheticLambda0
                public final Object invoke(Object obj2) {
                    return PlayerModel3DKt$Minecraft3DPlayer$2$1.invokeSuspend$lambda$0(playerLookTarget, playerMotion, framePacer, rectArr, state, mutableFloatState, ((Long) obj2).longValue());
                }
            };
            this.L$0 = framePacer;
            this.label = 1;
            objWithFrameNanos = Updater.getMonotonicFrameClock(getContext()).withFrameNanos(function1, this);
            coroutineSingletons = CoroutineSingletons.COROUTINE_SUSPENDED;
        } while (objWithFrameNanos != coroutineSingletons);
        return coroutineSingletons;
    }
}
