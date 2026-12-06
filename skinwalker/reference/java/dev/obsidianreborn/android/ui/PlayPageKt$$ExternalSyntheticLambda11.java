package dev.obsidianreborn.android.ui;

import androidx.compose.runtime.Composer;
import kotlin.jvm.functions.Function2;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/0.dex */
public final /* synthetic */ class PlayPageKt$$ExternalSyntheticLambda11 implements Function2 {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ int f$0;

    public /* synthetic */ PlayPageKt$$ExternalSyntheticLambda11(int i, int i2) {
        this.$r8$classId = i2;
        this.f$0 = i;
    }

    public final Object invoke(Object obj, Object obj2) {
        int i = this.$r8$classId;
        Composer composer = (Composer) obj;
        int iIntValue = ((Integer) obj2).intValue();
        switch (i) {
            case 0:
                return PlayPageKt.PlayPage$lambda$35$2$0$1(this.f$0, composer, iIntValue);
            default:
                return ServersScreenKt.Gap$lambda$0(this.f$0, composer, iIntValue);
        }
    }
}
