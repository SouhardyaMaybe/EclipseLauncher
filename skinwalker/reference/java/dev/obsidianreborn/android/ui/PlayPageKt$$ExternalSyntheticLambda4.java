package dev.obsidianreborn.android.ui;

import android.graphics.Bitmap;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxWithConstraintsScope;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.ui.hapticfeedback.HapticFeedback;
import dev.obsidianreborn.android.ui.launcher.PlayerLookTarget;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function3;
import kotlinx.coroutines.CoroutineScope;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/0.dex */
public final /* synthetic */ class PlayPageKt$$ExternalSyntheticLambda4 implements Function3 {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ Bitmap f$0;
    public final /* synthetic */ boolean f$1;
    public final /* synthetic */ String f$10;
    public final /* synthetic */ String f$11;
    public final /* synthetic */ PlayerLookTarget f$2;
    public final /* synthetic */ boolean f$3;
    public final /* synthetic */ HapticFeedback f$4;
    public final /* synthetic */ CoroutineScope f$5;
    public final /* synthetic */ Function0 f$6;
    public final /* synthetic */ MutableState f$7;
    public final /* synthetic */ MutableState f$8;
    public final /* synthetic */ boolean f$9;

    public /* synthetic */ PlayPageKt$$ExternalSyntheticLambda4(Bitmap bitmap, boolean z, PlayerLookTarget playerLookTarget, boolean z2, HapticFeedback hapticFeedback, CoroutineScope coroutineScope, Function0 function0, MutableState mutableState, MutableState mutableState2, boolean z3, String str, String str2, int i) {
        this.$r8$classId = i;
        this.f$0 = bitmap;
        this.f$1 = z;
        this.f$2 = playerLookTarget;
        this.f$3 = z2;
        this.f$4 = hapticFeedback;
        this.f$5 = coroutineScope;
        this.f$6 = function0;
        this.f$7 = mutableState;
        this.f$8 = mutableState2;
        this.f$9 = z3;
        this.f$10 = str;
        this.f$11 = str2;
    }

    public final Object invoke(Object obj, Object obj2, Object obj3) {
        switch (this.$r8$classId) {
            case 0:
                int iIntValue = ((Integer) obj3).intValue();
                return PlayPageKt.PlayPage$lambda$35$0$0(this.f$0, this.f$1, this.f$2, this.f$3, this.f$4, this.f$5, this.f$6, this.f$7, this.f$8, this.f$9, this.f$10, this.f$11, (BoxWithConstraintsScope) obj, (Composer) obj2, iIntValue);
            default:
                int iIntValue2 = ((Integer) obj3).intValue();
                return PlayPageKt.PlayPage$lambda$35$0(this.f$0, this.f$1, this.f$2, this.f$3, this.f$4, this.f$5, this.f$6, this.f$7, this.f$8, this.f$9, this.f$10, this.f$11, (BoxScope) obj, (Composer) obj2, iIntValue2);
        }
    }
}
