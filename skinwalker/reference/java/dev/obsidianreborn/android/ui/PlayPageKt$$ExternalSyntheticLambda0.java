package dev.obsidianreborn.android.ui;

import androidx.compose.foundation.internal.InlineClassHelperKt;
import androidx.compose.foundation.lazy.LazyListIntervalContent;
import androidx.compose.foundation.lazy.grid.LazyGridIntervalContent;
import androidx.compose.foundation.lazy.layout.LazyLayoutItemProvider;
import androidx.compose.runtime.MutableState;
import androidx.compose.ui.layout.LayoutCoordinates;
import dev.obsidianreborn.android.BuildConfig;
import dev.obsidianreborn.android.servers.ServerList;
import dev.obsidianreborn.android.storage.SkinManager;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt$;
import org.lwjgl.glfw.CallbackBridge;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/0.dex */
public final /* synthetic */ class PlayPageKt$$ExternalSyntheticLambda0 implements Function0 {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ MutableState f$0;

    public /* synthetic */ PlayPageKt$$ExternalSyntheticLambda0(MutableState mutableState, int i) {
        this.$r8$classId = i;
        this.f$0 = mutableState;
    }

    public final Object invoke() {
        switch (this.$r8$classId) {
            case 0:
                return PlayPageKt.PlayPage$lambda$35$2$2$2$0$2$0$0(this.f$0);
            case CallbackBridge.GLFW_MOD_SHIFT /* 1 */:
                return new LazyListIntervalContent((Function1) this.f$0.getValue());
            case CallbackBridge.GLFW_MOD_CONTROL /* 2 */:
                return new LazyGridIntervalContent((Function1) this.f$0.getValue());
            case 3:
                return (LazyLayoutItemProvider) ((Function0) this.f$0.getValue()).invoke();
            case CallbackBridge.GLFW_MOD_ALT /* 4 */:
                Boolean bool = (Boolean) this.f$0.getValue();
                bool.booleanValue();
                return bool;
            case SkinManager.MAX_SLOTS /* 5 */:
                LayoutCoordinates layoutCoordinates = (LayoutCoordinates) this.f$0.getValue();
                if (layoutCoordinates != null) {
                    return layoutCoordinates;
                }
                InlineClassHelperKt.throwIllegalStateExceptionForNullCheck("Required value was null.");
                StringsKt$.ExternalSyntheticBUOutline0.m();
                return null;
            case 6:
                LayoutCoordinates layoutCoordinates2 = (LayoutCoordinates) this.f$0.getValue();
                if (layoutCoordinates2 != null) {
                    return layoutCoordinates2;
                }
                InlineClassHelperKt.throwIllegalStateExceptionForNullCheck("Required value was null.");
                StringsKt$.ExternalSyntheticBUOutline0.m();
                return null;
            case BuildConfig.PREPARED_RESOURCE_SCHEMA /* 7 */:
                LayoutCoordinates layoutCoordinates3 = (LayoutCoordinates) this.f$0.getValue();
                if (layoutCoordinates3 != null) {
                    return layoutCoordinates3;
                }
                InlineClassHelperKt.throwIllegalStateExceptionForNullCheck("Required value was null.");
                StringsKt$.ExternalSyntheticBUOutline0.m();
                return null;
            case 8:
                return ContentPageKt.ContentPage$lambda$77$4$2$0$1$0$0$0$0(this.f$0);
            case 9:
                return ContentPageKt.ContentPage$lambda$77$4$2$0$1$0$0$2$0(this.f$0);
            case ServerList.TAG_COMPOUND /* 10 */:
                return ContentPageKt.ContentPage$lambda$77$4$2$0$1$0$1$0$0(this.f$0);
            case 11:
                return ContentPageKt.ContentPage$lambda$77$4$2$0$1$0$1$2$0(this.f$0);
            case 12:
                return ContentPageKt.ContentPage$lambda$77$4$2$0$1$0$2$0(this.f$0);
            case 13:
                return ContentPageKt.ContentPage$lambda$77$6$5$0$0(this.f$0);
            case 14:
                return ContentPageKt.ContentPage$lambda$77$5$4$0$0(this.f$0);
            case 15:
                return ContentPageKt.ContentPage$lambda$77$5$9$0$0(this.f$0);
            case CallbackBridge.GLFW_MOD_CAPS_LOCK /* 16 */:
                return ContentPageKt.ContentPage$lambda$77$4$0$0$0$0(this.f$0);
            case 17:
                return ContentPageKt.ContentPage$lambda$77$4$0$0$2$0(this.f$0);
            case 18:
                return ContentPageKt.ContentPage$lambda$77$4$0$0$4$0(this.f$0);
            case 19:
                return ContentPageKt.ContentPage$lambda$77$4$1$0$0(this.f$0);
            case 20:
                return ContentPageKt.ContentPage$lambda$77$4$1$2$0(this.f$0);
            case 21:
                return ContentPageKt.ContentPage$lambda$77$4$1$4$0(this.f$0);
            case 22:
                return ContentPageKt.ContentPage$lambda$77$5$0$0(this.f$0);
            case 23:
                return ContentPageKt.ContentPage$lambda$77$5$5$0(this.f$0);
            case 24:
                return ContentPageKt.ContentPage$lambda$77$6$1$0(this.f$0);
            case 25:
                return ContentPageKt.ContentPage$lambda$77$7$0$0(this.f$0);
            case 26:
                return LauncherScreenKt.LauncherScreen$lambda$43$0$0$1$0$0$0(this.f$0);
            case 27:
                return LauncherScreenKt.LauncherScreen$lambda$43$0$0$1$0$2$0(this.f$0);
            case 28:
                return LauncherScreenKt.LauncherScreen$lambda$43$0$0$1$0$6$0(this.f$0);
            default:
                return PlayPageKt.PlayPage$lambda$35$2$2$0$0(this.f$0);
        }
    }
}
