package dev.obsidianreborn.android.ui;

import androidx.compose.runtime.MutableState;
import dev.obsidianreborn.android.BuildConfig;
import dev.obsidianreborn.android.servers.ServerList;
import dev.obsidianreborn.android.storage.SkinManager;
import kotlin.jvm.functions.Function0;
import org.lwjgl.glfw.CallbackBridge;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/0.dex */
public final /* synthetic */ class PlayPageKt$$ExternalSyntheticLambda14 implements Function0 {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ MutableState f$0;

    public /* synthetic */ PlayPageKt$$ExternalSyntheticLambda14(MutableState mutableState, int i) {
        this.$r8$classId = i;
        this.f$0 = mutableState;
    }

    public final Object invoke() {
        switch (this.$r8$classId) {
            case 0:
                return PlayPageKt.PlayPage$lambda$35$2$2$1$0(this.f$0);
            case CallbackBridge.GLFW_MOD_SHIFT /* 1 */:
                return PlayPageKt.PlayPage$lambda$35$2$2$2$0$0$0(this.f$0);
            case CallbackBridge.GLFW_MOD_CONTROL /* 2 */:
                return PlayPageKt.PlayPage$lambda$35$2$2$2$0$1$0(this.f$0);
            case 3:
                return PlayPageKt.PlayPage$lambda$35$2$2$2$1$0$0(this.f$0);
            case CallbackBridge.GLFW_MOD_ALT /* 4 */:
                return PlayPageKt.PlayPage$lambda$35$2$2$2$1$4$0(this.f$0);
            case SkinManager.MAX_SLOTS /* 5 */:
                return PlayPageKt.PlayPage$lambda$35$2$2$4$0$0(this.f$0);
            case 6:
                return PlayPageKt.PlayPage$lambda$36$0(this.f$0);
            case BuildConfig.PREPARED_RESOURCE_SCHEMA /* 7 */:
                return PlayPageKt.PlayPage$lambda$37$0$0(this.f$0);
            case 8:
                return ServersScreenKt.ServersScreen$lambda$33$0$1$1$0(this.f$0);
            case 9:
                return ServersScreenKt.ServersScreen$lambda$33$0$1$2$0(this.f$0);
            case ServerList.TAG_COMPOUND /* 10 */:
                return ServersScreenKt.ServersScreen$lambda$33$0$1$3$0(this.f$0);
            case 11:
                return ServersScreenKt.ServersScreen$lambda$33$0$1$4$0(this.f$0);
            case 12:
                return ServersScreenKt.ServersScreen$lambda$33$0$1$5$0(this.f$0);
            case 13:
                return ServersScreenKt.ServersScreen$lambda$33$0$1$6$0(this.f$0);
            case 14:
                return ServersScreenKt.ServersScreen$lambda$33$0$1$7$0(this.f$0);
            case 15:
                return ServersScreenKt.ServersScreen$lambda$33$0$1$8$0(this.f$0);
            case CallbackBridge.GLFW_MOD_CAPS_LOCK /* 16 */:
                return ServersScreenKt.ServersScreen$lambda$33$0$1$9$0(this.f$0);
            case 17:
                return ServersScreenKt.ServersScreen$lambda$33$0$1$0$0(this.f$0);
            case 18:
                return ServersScreenKt.ServersScreen$lambda$33$0$1$11$0(this.f$0);
            case 19:
                return SettingsPageKt.SettingsPage$lambda$14$0(this.f$0);
            case 20:
                return SettingsPageKt.SettingsPage$lambda$16$0$0(this.f$0);
            case 21:
                return SettingsPageKt.SettingsPage$lambda$9$0$0$0$0$0(this.f$0);
            case 22:
                return VersionAndProfilePageKt.VersionAndProfilePage$lambda$101$0$0(this.f$0);
            case 23:
                return VersionAndProfilePageKt.VersionAndProfilePage$lambda$105$0$0(this.f$0);
            case 24:
                return VersionAndProfilePageKt.VersionAndProfilePage$lambda$88$0$0(this.f$0);
            case 25:
                return VersionAndProfilePageKt.VersionAndProfilePage$lambda$79$0$0$2$0(this.f$0);
            case 26:
                return VersionAndProfilePageKt.VersionAndProfilePage$lambda$79$0$1$0$0(this.f$0);
            case 27:
                return VersionAndProfilePageKt.VersionAndProfilePage$lambda$79$0$1$1$1$0(this.f$0);
            case 28:
                return VersionAndProfilePageKt.VersionAndProfilePage$lambda$79$0$1$2$0(this.f$0);
            default:
                return VersionAndProfilePageKt.VersionAndProfilePage$lambda$85$0(this.f$0);
        }
    }
}
