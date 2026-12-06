package dev.obsidianreborn.android.ui;

import androidx.compose.runtime.MutableState;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import org.lwjgl.glfw.CallbackBridge;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/0.dex */
public final /* synthetic */ class PlayPageKt$$ExternalSyntheticLambda1 implements Function0 {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ Function0 f$0;
    public final /* synthetic */ MutableState f$1;

    public /* synthetic */ PlayPageKt$$ExternalSyntheticLambda1(Function0 function0, MutableState mutableState, int i) {
        this.$r8$classId = i;
        this.f$0 = function0;
        this.f$1 = mutableState;
    }

    public final Object invoke() {
        switch (this.$r8$classId) {
            case 0:
                return PlayPageKt.PlayPage$lambda$35$2$2$2$0$2$1$0(this.f$0, this.f$1);
            case CallbackBridge.GLFW_MOD_SHIFT /* 1 */:
                return VersionAndProfilePageKt.VersionAndProfilePage$lambda$95$0$0(this.f$0, this.f$1);
            case CallbackBridge.GLFW_MOD_CONTROL /* 2 */:
                return VersionAndProfilePageKt.VersionAndProfilePage$lambda$104$0$0$0(this.f$0, this.f$1);
            case 3:
                return VersionAndProfilePageKt.VersionAndProfilePage$lambda$104$0$1$0(this.f$0, this.f$1);
            default:
                this.f$1.setValue(Boolean.FALSE);
                this.f$0.invoke();
                return Unit.INSTANCE;
        }
    }
}
