package dev.obsidianreborn.android.ui;

import androidx.compose.runtime.Composer;
import dev.obsidianreborn.android.BuildConfig;
import dev.obsidianreborn.android.servers.ServerList;
import dev.obsidianreborn.android.storage.SkinManager;
import kotlin.jvm.functions.Function2;
import org.lwjgl.glfw.CallbackBridge;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/0.dex */
public final /* synthetic */ class ComposableSingletons$PlayPageKt$$ExternalSyntheticLambda2 implements Function2 {
    public final /* synthetic */ int $r8$classId;

    public /* synthetic */ ComposableSingletons$PlayPageKt$$ExternalSyntheticLambda2(int i) {
        this.$r8$classId = i;
    }

    public final Object invoke(Object obj, Object obj2) {
        int i = this.$r8$classId;
        Composer composer = (Composer) obj;
        int iIntValue = ((Integer) obj2).intValue();
        switch (i) {
            case 0:
                return ComposableSingletons$PlayPageKt.lambda_1606391987$lambda$0(composer, iIntValue);
            case CallbackBridge.GLFW_MOD_SHIFT /* 1 */:
                return ComposableSingletons$ContentPageKt.lambda_690366970$lambda$0(composer, iIntValue);
            case CallbackBridge.GLFW_MOD_CONTROL /* 2 */:
                return ComposableSingletons$ContentPageKt.lambda_1933384433$lambda$0(composer, iIntValue);
            case 3:
                return ComposableSingletons$ContentPageKt.lambda_1259861447$lambda$0(composer, iIntValue);
            case CallbackBridge.GLFW_MOD_ALT /* 4 */:
                return ComposableSingletons$LauncherScreenKt.lambda_728334939$lambda$0(composer, iIntValue);
            case SkinManager.MAX_SLOTS /* 5 */:
                return ComposableSingletons$LauncherScreenKt.lambda_1973266043$lambda$0(composer, iIntValue);
            case 6:
                return ComposableSingletons$LauncherScreenKt.lambda_1494690394$lambda$0(composer, iIntValue);
            case BuildConfig.PREPARED_RESOURCE_SCHEMA /* 7 */:
                return ComposableSingletons$LauncherScreenKt.lambda__1198660036$lambda$0(composer, iIntValue);
            case 8:
                return ComposableSingletons$LauncherScreenKt.lambda__154808902$lambda$0(composer, iIntValue);
            case 9:
                return ComposableSingletons$LauncherScreenKt.lambda_918689092$lambda$0(composer, iIntValue);
            case ServerList.TAG_COMPOUND /* 10 */:
                return ComposableSingletons$PlayPageKt.lambda_393087849$lambda$0(composer, iIntValue);
            case 11:
                return ComposableSingletons$PlayPageKt.lambda_364635040$lambda$0(composer, iIntValue);
            case 12:
                return ComposableSingletons$PlayPageKt.lambda__420751730$lambda$0(composer, iIntValue);
            case 13:
                return ComposableSingletons$PlayPageKt.lambda__1134397523$lambda$0(composer, iIntValue);
            case 14:
                return ComposableSingletons$ServersScreenKt.lambda_650917473$lambda$0(composer, iIntValue);
            case 15:
                return ComposableSingletons$SettingsPageKt.lambda_339169996$lambda$0(composer, iIntValue);
            case CallbackBridge.GLFW_MOD_CAPS_LOCK /* 16 */:
                return ComposableSingletons$VersionAndProfilePageKt.lambda_1940179607$lambda$0(composer, iIntValue);
            case 17:
                return ComposableSingletons$VersionAndProfilePageKt.lambda_1606904825$lambda$0(composer, iIntValue);
            case 18:
                return ComposableSingletons$VersionAndProfilePageKt.lambda_1587449331$lambda$0(composer, iIntValue);
            case 19:
                return ComposableSingletons$VersionAndProfilePageKt.lambda_1020762234$lambda$0(composer, iIntValue);
            case 20:
                return ComposableSingletons$VersionAndProfilePageKt.lambda_434619643$lambda$0(composer, iIntValue);
            case 21:
                return ComposableSingletons$VersionAndProfilePageKt.lambda__572916324$lambda$0(composer, iIntValue);
            case 22:
                return ComposableSingletons$VersionAndProfilePageKt.lambda__151522948$lambda$0(composer, iIntValue);
            case 23:
                return ComposableSingletons$VersionAndProfilePageKt.lambda__989065477$lambda$0(composer, iIntValue);
            case 24:
                return ComposableSingletons$VersionAndProfilePageKt.lambda__1437391717$lambda$0(composer, iIntValue);
            case 25:
                return ComposableSingletons$VersionAndProfilePageKt.lambda_1018293988$lambda$0(composer, iIntValue);
            case 26:
                return ComposableSingletons$VersionAndProfilePageKt.lambda_648803872$lambda$0(composer, iIntValue);
            case 27:
                return ComposableSingletons$VersionAndProfilePageKt.lambda__401225479$lambda$0(composer, iIntValue);
            case 28:
                return ComposableSingletons$VersionAndProfilePageKt.lambda__1515777289$lambda$0(composer, iIntValue);
            default:
                return ComposableSingletons$VersionAndProfilePageKt.lambda__1535232783$lambda$0(composer, iIntValue);
        }
    }
}
