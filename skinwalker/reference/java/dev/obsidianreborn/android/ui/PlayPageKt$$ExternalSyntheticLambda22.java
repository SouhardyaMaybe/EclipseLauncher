package dev.obsidianreborn.android.ui;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.ui.hapticfeedback.HapticFeedback;
import kotlin.jvm.functions.Function2;
import kotlinx.coroutines.CoroutineScope;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/0.dex */
public final /* synthetic */ class PlayPageKt$$ExternalSyntheticLambda22 implements Function2 {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ HapticFeedback f$0;
    public final /* synthetic */ CoroutineScope f$1;
    public final /* synthetic */ MutableState f$2;
    public final /* synthetic */ MutableState f$3;
    public final /* synthetic */ MutableState f$4;

    public /* synthetic */ PlayPageKt$$ExternalSyntheticLambda22(HapticFeedback hapticFeedback, CoroutineScope coroutineScope, MutableState mutableState, MutableState mutableState2, MutableState mutableState3, int i) {
        this.$r8$classId = i;
        this.f$0 = hapticFeedback;
        this.f$1 = coroutineScope;
        this.f$2 = mutableState;
        this.f$3 = mutableState2;
        this.f$4 = mutableState3;
    }

    public final Object invoke(Object obj, Object obj2) {
        switch (this.$r8$classId) {
            case 0:
                int iIntValue = ((Integer) obj2).intValue();
                return PlayPageKt.PlayPage$lambda$35$2$2$2$1$5(this.f$0, this.f$1, this.f$2, this.f$3, this.f$4, (Composer) obj, iIntValue);
            default:
                int iIntValue2 = ((Integer) obj2).intValue();
                return PlayPageKt.PlayPage$lambda$35$2$2$2$1$5$0(this.f$0, this.f$1, this.f$2, this.f$3, this.f$4, (Composer) obj, iIntValue2);
        }
    }
}
