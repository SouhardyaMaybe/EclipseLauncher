package dev.obsidianreborn.android.ui;

import androidx.compose.runtime.Composer;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import org.lwjgl.glfw.CallbackBridge;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/0.dex */
public final /* synthetic */ class PlayPageKt$$ExternalSyntheticLambda12 implements Function2 {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ Function0 f$0;

    public /* synthetic */ PlayPageKt$$ExternalSyntheticLambda12(int i, Function0 function0) {
        this.$r8$classId = i;
        this.f$0 = function0;
    }

    public final Object invoke(Object obj, Object obj2) {
        int i = this.$r8$classId;
        Composer composer = (Composer) obj;
        int iIntValue = ((Integer) obj2).intValue();
        switch (i) {
            case 0:
                return PlayPageKt.PlayPage$lambda$35$2$0$2(this.f$0, composer, iIntValue);
            case CallbackBridge.GLFW_MOD_SHIFT /* 1 */:
                return LauncherScreenKt.LauncherScreen$lambda$43$0$0$5(this.f$0, composer, iIntValue);
            case CallbackBridge.GLFW_MOD_CONTROL /* 2 */:
                return LauncherScreenKt.LauncherScreen$lambda$43$0$0$7(this.f$0, composer, iIntValue);
            case 3:
                return LauncherScreenKt.LauncherScreen$lambda$43$0$0$9(this.f$0, composer, iIntValue);
            case CallbackBridge.GLFW_MOD_ALT /* 4 */:
                return LauncherScreenKt.LauncherScreen$lambda$43$0$0$2(this.f$0, composer, iIntValue);
            default:
                return LauncherScreenKt.LauncherScreen$lambda$43$0$0$3(this.f$0, composer, iIntValue);
        }
    }
}
