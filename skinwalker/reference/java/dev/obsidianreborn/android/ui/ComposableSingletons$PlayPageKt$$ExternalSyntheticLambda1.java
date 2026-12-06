package dev.obsidianreborn.android.ui;

import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composer;
import dev.obsidianreborn.android.BuildConfig;
import dev.obsidianreborn.android.servers.ServerList;
import dev.obsidianreborn.android.storage.SkinManager;
import kotlin.jvm.functions.Function3;
import org.lwjgl.glfw.CallbackBridge;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/0.dex */
public final /* synthetic */ class ComposableSingletons$PlayPageKt$$ExternalSyntheticLambda1 implements Function3 {
    public final /* synthetic */ int $r8$classId;

    public /* synthetic */ ComposableSingletons$PlayPageKt$$ExternalSyntheticLambda1(int i) {
        this.$r8$classId = i;
    }

    public final Object invoke(Object obj, Object obj2, Object obj3) {
        int i = this.$r8$classId;
        RowScope rowScope = (RowScope) obj;
        Composer composer = (Composer) obj2;
        int iIntValue = ((Integer) obj3).intValue();
        switch (i) {
            case 0:
                return ComposableSingletons$PlayPageKt.lambda__1547327512$lambda$0(rowScope, composer, iIntValue);
            case CallbackBridge.GLFW_MOD_SHIFT /* 1 */:
                return ComposableSingletons$PlayPageKt.lambda__1784507921$lambda$0(rowScope, composer, iIntValue);
            case CallbackBridge.GLFW_MOD_CONTROL /* 2 */:
                return ComposableSingletons$ServersScreenKt.lambda__1789413622$lambda$0(rowScope, composer, iIntValue);
            case 3:
                return ComposableSingletons$ServersScreenKt.lambda__2067531463$lambda$0(rowScope, composer, iIntValue);
            case CallbackBridge.GLFW_MOD_ALT /* 4 */:
                return ComposableSingletons$ServersScreenKt.lambda_213126280$lambda$0(rowScope, composer, iIntValue);
            case SkinManager.MAX_SLOTS /* 5 */:
                return ComposableSingletons$ServersScreenKt.lambda_57465691$lambda$0(rowScope, composer, iIntValue);
            case 6:
                return ComposableSingletons$SettingsPageKt.lambda_227493920$lambda$0(rowScope, composer, iIntValue);
            case BuildConfig.PREPARED_RESOURCE_SCHEMA /* 7 */:
                return ComposableSingletons$SettingsPageKt.lambda__935107936$lambda$0(rowScope, composer, iIntValue);
            case 8:
                return ComposableSingletons$SettingsPageKt.lambda_1519149443$lambda$0(rowScope, composer, iIntValue);
            case 9:
                return ComposableSingletons$SettingsPageKt.lambda_1446417452$lambda$0(rowScope, composer, iIntValue);
            case ServerList.TAG_COMPOUND /* 10 */:
                return ComposableSingletons$SettingsPageKt.lambda__1804666307$lambda$0(rowScope, composer, iIntValue);
            case 11:
                return ComposableSingletons$SettingsPageKt.lambda__1574555098$lambda$0(rowScope, composer, iIntValue);
            case 12:
                return ComposableSingletons$SettingsPageKt.lambda__1086648160$lambda$0(rowScope, composer, iIntValue);
            case 13:
                return ComposableSingletons$SettingsPageKt.lambda__1075917928$lambda$0(rowScope, composer, iIntValue);
            case 14:
                return ComposableSingletons$VersionAndProfilePageKt.lambda_205049133$lambda$0(rowScope, composer, iIntValue);
            case 15:
                return ComposableSingletons$VersionAndProfilePageKt.lambda_804443301$lambda$0(rowScope, composer, iIntValue);
            case CallbackBridge.GLFW_MOD_CAPS_LOCK /* 16 */:
                return ComposableSingletons$VersionAndProfilePageKt.lambda__1162124883$lambda$0(rowScope, composer, iIntValue);
            case 17:
                return ComposableSingletons$VersionAndProfilePageKt.lambda_218300710$lambda$0(rowScope, composer, iIntValue);
            case 18:
                return ComposableSingletons$VersionAndProfilePageKt.lambda__1748267474$lambda$0(rowScope, composer, iIntValue);
            case 19:
                return ComposableSingletons$VersionAndProfilePageKt.lambda__367841881$lambda$0(rowScope, composer, iIntValue);
            case 20:
                return ComposableSingletons$VersionAndProfilePageKt.lambda_1960557231$lambda$0(rowScope, composer, iIntValue);
            case 21:
                return ComposableSingletons$VersionAndProfilePageKt.lambda__42112939$lambda$0(rowScope, composer, iIntValue);
            case 22:
                return ComposableSingletons$VersionAndProfilePageKt.lambda__953984472$lambda$0(rowScope, composer, iIntValue);
            case 23:
                return ComposableSingletons$VersionAndProfilePageKt.lambda_1363807646$lambda$0(rowScope, composer, iIntValue);
            case 24:
                return ComposableSingletons$VersionAndProfilePageKt.lambda_485893625$lambda$0(rowScope, composer, iIntValue);
            case 25:
                return ComposableSingletons$VersionAndProfilePageKt.lambda__1410081835$lambda$0(rowScope, composer, iIntValue);
            case 26:
                return ComposableSingletons$VersionAndProfilePageKt.lambda_333851440$lambda$0(rowScope, composer, iIntValue);
            case 27:
                return ComposableSingletons$VersionAndProfilePageKt.lambda__1256341467$lambda$0(rowScope, composer, iIntValue);
            case 28:
                return ComposableSingletons$VersionAndProfilePageKt.lambda_1649081947$lambda$0(rowScope, composer, iIntValue);
            default:
                return ComposableSingletons$VersionAndProfilePageKt.lambda__29290883$lambda$0(rowScope, composer, iIntValue);
        }
    }
}
