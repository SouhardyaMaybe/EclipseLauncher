package dev.obsidianreborn.android.ui;

import androidx.compose.ui.graphics.drawscope.DrawScope;
import dev.obsidianreborn.android.BuildConfig;
import dev.obsidianreborn.android.announcements.Anuncio;
import dev.obsidianreborn.android.servers.ServerList;
import dev.obsidianreborn.android.storage.ModrinthContent;
import dev.obsidianreborn.android.storage.RegistryContent;
import dev.obsidianreborn.android.storage.SkinManager;
import kotlin.jvm.functions.Function1;
import org.lwjgl.glfw.CallbackBridge;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/0.dex */
public final /* synthetic */ class PlayPageKt$$ExternalSyntheticLambda9 implements Function1 {
    public final /* synthetic */ int $r8$classId;

    public /* synthetic */ PlayPageKt$$ExternalSyntheticLambda9(int i) {
        this.$r8$classId = i;
    }

    public final Object invoke(Object obj) {
        switch (this.$r8$classId) {
            case 0:
                return PlayPageKt.PlayPage$lambda$0$0((String) obj);
            case CallbackBridge.GLFW_MOD_SHIFT /* 1 */:
                return ServersScreenKt.ServersScreen$lambda$33$0$3$0$0((Known) obj);
            case CallbackBridge.GLFW_MOD_CONTROL /* 2 */:
                return ContentPageKt.ExploreCardItem$lambda$1$0$0$0$0$0((String) obj);
            case 3:
                return ContentPageKt.ExploreCardItem$lambda$3$0$6$0$0((DrawScope) obj);
            case CallbackBridge.GLFW_MOD_ALT /* 4 */:
                return ContentPageKt.ContentPage$lambda$2$0((String) obj);
            case SkinManager.MAX_SLOTS /* 5 */:
                return ContentPageKt.ContentPage$lambda$4$0((String) obj);
            case 6:
                return LauncherScreenKt.LauncherScreen$lambda$18$0((ModrinthContent) obj);
            case BuildConfig.PREPARED_RESOURCE_SCHEMA /* 7 */:
                return LauncherScreenKt.LauncherScreen$lambda$21$0((String) obj);
            case 8:
                return LauncherScreenKt.LauncherScreen$lambda$0$0((String) obj);
            case 9:
                return LauncherScreenKt.LauncherScreen$lambda$27$0((String) obj);
            case ServerList.TAG_COMPOUND /* 10 */:
                return LauncherScreenKt.LauncherScreen$lambda$29$0((String) obj);
            case 11:
                return LauncherScreenKt.LauncherScreen$lambda$2$0(((Boolean) obj).booleanValue());
            case 12:
                return LauncherScreenKt.LauncherScreen$lambda$13$0((String) obj);
            case 13:
                return LauncherScreenKt.LauncherScreen$lambda$14$0((Anuncio) obj);
            case 14:
                return LauncherScreenKt.LauncherScreen$lambda$16$0((RegistryContent) obj);
            case 15:
                return PlayPageKt.PlayPage$lambda$1$0((String) obj);
            case CallbackBridge.GLFW_MOD_CAPS_LOCK /* 16 */:
                return PlayPageKt.PlayPage$lambda$2$0(((Boolean) obj).booleanValue());
            case 17:
                return PlayPageKt.PlayPage$lambda$35$1$0((DrawScope) obj);
            case 18:
                return SettingsPageKt.SettingsPage$lambda$0$0((String) obj);
            case 19:
                return VersionAndProfilePageKt.VersionAndProfilePage$lambda$79$1$0$7$0((DrawScope) obj);
            default:
                return VersionAndProfilePageKt.VersionAndProfilePage$lambda$3$0((String) obj);
        }
    }
}
