package dev.obsidianreborn.android.ui.launcher;

import androidx.compose.foundation.gestures.TapGestureDetectorKt;
import androidx.compose.material3.SliderKt;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.CoroutineSingletons;
import kotlin.jvm.functions.Function0;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/1.dex */
public final class PlayerModel3DKt$Minecraft3DPlayer$5$1 implements PointerInputEventHandler {
    final /* synthetic */ PlayerMotion $motion;
    final /* synthetic */ Function0 $onCharacterTapped;

    public PlayerModel3DKt$Minecraft3DPlayer$5$1(PlayerMotion playerMotion, Function0 function0) {
        this.$motion = playerMotion;
        this.$onCharacterTapped = function0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$0(PlayerMotion playerMotion, Offset offset) {
        playerMotion.reset();
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit invoke$lambda$1(Function0 function0, Offset offset) {
        function0.invoke();
        return Unit.INSTANCE;
    }

    public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
        Object objDetectTapGestures$default = TapGestureDetectorKt.detectTapGestures$default(pointerInputScope, new LaunchIntroKt$$ExternalSyntheticLambda3(1, this.$motion), (SliderKt.sliderTapModifier.1.1) null, new LaunchIntroKt$$ExternalSyntheticLambda3(2, this.$onCharacterTapped), continuation, 6);
        return objDetectTapGestures$default == CoroutineSingletons.COROUTINE_SUSPENDED ? objDetectTapGestures$default : Unit.INSTANCE;
    }
}
