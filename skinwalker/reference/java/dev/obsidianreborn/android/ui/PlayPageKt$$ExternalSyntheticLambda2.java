package dev.obsidianreborn.android.ui;

import androidx.compose.ui.graphics.drawscope.DrawScope;
import dev.obsidianreborn.android.diagnostics.PlayAttempt;
import dev.obsidianreborn.android.diagnostics.ReportAttribution;
import dev.obsidianreborn.android.ui.launcher.Player3DAnimation;
import java.io.File;
import kotlin.jvm.functions.Function1;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/0.dex */
public final /* synthetic */ class PlayPageKt$$ExternalSyntheticLambda2 implements Function1 {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ Object f$0;
    public final /* synthetic */ long f$1;

    public /* synthetic */ PlayPageKt$$ExternalSyntheticLambda2(Object obj, long j, int i) {
        this.$r8$classId = i;
        this.f$0 = obj;
        this.f$1 = j;
    }

    public final Object invoke(Object obj) {
        switch (this.$r8$classId) {
            case 0:
                return PlayPageKt.EmotePoseIcon_3IgeMak$lambda$0$0((Player3DAnimation) this.f$0, this.f$1, (DrawScope) obj);
            default:
                return ReportAttribution.javaCrash$lambda$1((PlayAttempt) this.f$0, this.f$1, (File) obj);
        }
    }
}
