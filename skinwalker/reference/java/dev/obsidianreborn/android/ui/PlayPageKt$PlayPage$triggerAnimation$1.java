package dev.obsidianreborn.android.ui;

import androidx.compose.runtime.MutableState;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.CoroutineSingletons;
import kotlin.coroutines.jvm.internal.DebugMetadata;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt$;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.JobKt;
import org.lwjgl.glfw.CallbackBridge;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/0.dex */
@DebugMetadata(c = "dev.obsidianreborn.android.ui.PlayPageKt$PlayPage$triggerAnimation$1", f = "PlayPage.kt", l = {157}, m = "invokeSuspend", v = CallbackBridge.GLFW_MOD_CONTROL)
public final class PlayPageKt$PlayPage$triggerAnimation$1 extends SuspendLambda implements Function2 {
    final /* synthetic */ MutableState $balloonText$delegate;
    int label;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public PlayPageKt$PlayPage$triggerAnimation$1(MutableState mutableState, Continuation continuation) {
        super(2, continuation);
        this.$balloonText$delegate = mutableState;
    }

    public final Continuation create(Object obj, Continuation continuation) {
        return new PlayPageKt$PlayPage$triggerAnimation$1(this.$balloonText$delegate, continuation);
    }

    public final Object invoke(CoroutineScope coroutineScope, Continuation continuation) {
        return create(coroutineScope, continuation).invokeSuspend(Unit.INSTANCE);
    }

    public final Object invokeSuspend(Object obj) {
        int i = this.label;
        if (i == 0) {
            ResultKt.throwOnFailure(obj);
            this.label = 1;
            Object objDelay = JobKt.delay(2200L, this);
            CoroutineSingletons coroutineSingletons = CoroutineSingletons.COROUTINE_SUSPENDED;
            if (objDelay == coroutineSingletons) {
                return coroutineSingletons;
            }
        } else {
            if (i != 1) {
                FilesKt$.ExternalSyntheticBUOutline0.m("call to 'resume' before 'invoke' with coroutine");
                return null;
            }
            ResultKt.throwOnFailure(obj);
        }
        this.$balloonText$delegate.setValue(null);
        return Unit.INSTANCE;
    }
}
