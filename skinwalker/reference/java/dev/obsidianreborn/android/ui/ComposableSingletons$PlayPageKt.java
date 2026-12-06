package dev.obsidianreborn.android.ui;

import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.LayoutWeightElement;
import androidx.compose.foundation.layout.OffsetKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowMeasurePolicy;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.foundation.layout.internal.InlineClassHelperKt;
import androidx.compose.material3.ColorScheme;
import androidx.compose.material3.ColorSchemeKt;
import androidx.compose.material3.IconKt;
import androidx.compose.material3.TextKt;
import androidx.compose.material3.Typography;
import androidx.compose.material3.TypographyKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerImpl;
import androidx.compose.runtime.Updater;
import androidx.compose.runtime.internal.ComposableLambdaImpl;
import androidx.compose.runtime.internal.PersistentCompositionLocalHashMap;
import androidx.compose.ui.AbsoluteAlignment;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.ColorFilter;
import androidx.compose.ui.layout.ContentScale;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.node.LayoutNode;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontFamily;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.text.style.TextDecoration;
import androidx.work.OperationKt$;
import androidx.work.impl.WorkManagerImplExtKt;
import dev.obsidian.uikit.ObsidianColors;
import dev.obsidian.uikit.R;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.math.MathKt;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/0.dex */
public final class ComposableSingletons$PlayPageKt {
    public static final ComposableSingletons$PlayPageKt INSTANCE = new ComposableSingletons$PlayPageKt();

    /* JADX INFO: renamed from: lambda$-2075692775, reason: not valid java name */
    private static Function3 f18lambda$2075692775 = new ComposableLambdaImpl(-2075692775, false, new ComposableSingletons$PlayPageKt$$ExternalSyntheticLambda0(0));

    /* JADX INFO: renamed from: lambda$-1547327512, reason: not valid java name */
    private static Function3 f16lambda$1547327512 = new ComposableLambdaImpl(-1547327512, false, new ComposableSingletons$PlayPageKt$$ExternalSyntheticLambda1(0));
    private static Function2 lambda$1606391987 = new ComposableLambdaImpl(1606391987, false, new ComposableSingletons$PlayPageKt$$ExternalSyntheticLambda2(0));
    private static Function2 lambda$393087849 = new ComposableLambdaImpl(393087849, false, new ComposableSingletons$PlayPageKt$$ExternalSyntheticLambda2(10));
    private static Function2 lambda$364635040 = new ComposableLambdaImpl(364635040, false, new ComposableSingletons$PlayPageKt$$ExternalSyntheticLambda2(11));

    /* JADX INFO: renamed from: lambda$-420751730, reason: not valid java name */
    private static Function2 f19lambda$420751730 = new ComposableLambdaImpl(-420751730, false, new ComposableSingletons$PlayPageKt$$ExternalSyntheticLambda2(12));

    /* JADX INFO: renamed from: lambda$-1134397523, reason: not valid java name */
    private static Function2 f15lambda$1134397523 = new ComposableLambdaImpl(-1134397523, false, new ComposableSingletons$PlayPageKt$$ExternalSyntheticLambda2(13));

    /* JADX INFO: renamed from: lambda$-1784507921, reason: not valid java name */
    private static Function3 f17lambda$1784507921 = new ComposableLambdaImpl(-1784507921, false, new ComposableSingletons$PlayPageKt$$ExternalSyntheticLambda1(1));

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit lambda_1606391987$lambda$0(Composer composer, int i) {
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 3) != 2)) {
            float f = 12;
            Modifier.Companion companion = Modifier.Companion.$$INSTANCE;
            Modifier modifier = OffsetKt.padding-VpY3zN4$default(companion, f, 0.0f, 2);
            RowMeasurePolicy rowMeasurePolicy = RowKt.rowMeasurePolicy(Arrangement.spacedBy-0680j_4(8), Alignment.Companion.CenterVertically, composerImpl, 54);
            int iHashCode = Long.hashCode(composerImpl.compositeKeyHashCode);
            PersistentCompositionLocalHashMap persistentCompositionLocalHashMapCurrentCompositionLocalScope = composerImpl.currentCompositionLocalScope();
            Modifier modifierMaterializeModifier = AbsoluteAlignment.materializeModifier(composerImpl, modifier);
            ComposeUiNode.Companion.getClass();
            LayoutNode.Companion.Constructor.1 r7 = ComposeUiNode.Companion.Constructor;
            composerImpl.startReusableNode();
            if (composerImpl.inserting) {
                composerImpl.createNode(r7);
            } else {
                composerImpl.useNode();
            }
            Updater.set-impl(composerImpl, rowMeasurePolicy, ComposeUiNode.Companion.SetMeasurePolicy);
            Updater.set-impl(composerImpl, persistentCompositionLocalHashMapCurrentCompositionLocalScope, ComposeUiNode.Companion.SetResolvedCompositionLocals);
            Updater.init-impl(composerImpl, Integer.valueOf(iHashCode), ComposeUiNode.Companion.SetCompositeKeyHash);
            Updater.reconcile-impl(composerImpl, ComposeUiNode.Companion.ApplyOnDeactivatedNodeAssertion);
            Updater.set-impl(composerImpl, modifierMaterializeModifier, ComposeUiNode.Companion.SetModifier);
            ImageKt.Image(MathKt.painterResource(R.drawable.obsidian_decor_chip, composerImpl, 0), (String) null, SizeKt.size-3ABfNKs(companion, 16), (Alignment) null, (ContentScale.Companion.Fit.1) null, 0.0f, (ColorFilter) null, composerImpl, 440, 120);
            String strM$1 = OperationKt$.ExternalSyntheticLambda0.m$1(WorkManagerImplExtKt.stringResource(dev.obsidianreborn.android.R.string.versions_title, composerImpl), ": ", WorkManagerImplExtKt.stringResource(dev.obsidianreborn.android.R.string.version_rust_short, composerImpl));
            TextStyle textStyle = ((Typography) composerImpl.consume(TypographyKt.LocalTypography)).labelSmall;
            FontWeight fontWeight = FontWeight.SemiBold;
            ObsidianColors obsidianColors = ObsidianColors.INSTANCE;
            long jM22getText0d7_KjU = obsidianColors.m22getText0d7_KjU();
            if (1.0f <= 0.0d) {
                InlineClassHelperKt.throwIllegalArgumentException("invalid weight; must be greater than zero");
            }
            TextKt.Text-Nvy7gAk(strM$1, new LayoutWeightElement(1.0f, true), jM22getText0d7_KjU, 0L, fontWeight, (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 1, 0, (Function1) null, textStyle, composerImpl, 1572864, 24576, 114616);
            IconKt.Icon-ww6aTOc(MathKt.painterResource(R.drawable.obsidian_06_icons_normal_chevron_right, composerImpl, 0), (String) null, SizeKt.size-3ABfNKs(companion, f), obsidianColors.m12getMuted0d7_KjU(), composerImpl, 440, 0);
            composerImpl.end(true);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit lambda_364635040$lambda$0(Composer composer, int i) {
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 3) != 2)) {
            TextKt.Text-Nvy7gAk(WorkManagerImplExtKt.stringResource(dev.obsidianreborn.android.R.string.version_configure, composerImpl), (Modifier) null, 0L, 0L, (FontWeight) null, (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 0, 0, (Function1) null, (TextStyle) null, composerImpl, 0, 0, 262142);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit lambda_393087849$lambda$0(Composer composer, int i) {
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 3) != 2)) {
            TextKt.Text-Nvy7gAk(WorkManagerImplExtKt.stringResource(dev.obsidianreborn.android.R.string.version_rust, composerImpl), (Modifier) null, 0L, 0L, FontWeight.Bold, (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 0, 0, (Function1) null, (TextStyle) null, composerImpl, 1572864, 0, 262078);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit lambda__1134397523$lambda$0(Composer composer, int i) {
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 3) != 2)) {
            TextKt.Text-Nvy7gAk(WorkManagerImplExtKt.stringResource(dev.obsidianreborn.android.R.string.play_optimize_dialog_desc, composerImpl), (Modifier) null, ((ColorScheme) composerImpl.consume(ColorSchemeKt.LocalColorScheme)).onSurfaceVariant, 0L, (FontWeight) null, (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 0, 0, (Function1) null, ((Typography) composerImpl.consume(TypographyKt.LocalTypography)).bodyMedium, composerImpl, 0, 0, 131066);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit lambda__1547327512$lambda$0(RowScope rowScope, Composer composer, int i) {
        rowScope.getClass();
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 17) != 16)) {
            TextKt.Text-Nvy7gAk(WorkManagerImplExtKt.stringResource(dev.obsidianreborn.android.R.string.play_button_download, composerImpl), (Modifier) null, 0L, 0L, (FontWeight) null, (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 0, 0, (Function1) null, (TextStyle) null, composerImpl, 0, 0, 262142);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit lambda__1784507921$lambda$0(RowScope rowScope, Composer composer, int i) {
        rowScope.getClass();
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 17) != 16)) {
            TextKt.Text-Nvy7gAk(WorkManagerImplExtKt.stringResource(dev.obsidianreborn.android.R.string.action_understood, composerImpl), (Modifier) null, 0L, 0L, (FontWeight) null, (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 0, 0, (Function1) null, (TextStyle) null, composerImpl, 0, 0, 262142);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit lambda__2075692775$lambda$0(RowScope rowScope, Composer composer, int i) {
        rowScope.getClass();
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 17) != 16)) {
            TextKt.Text-Nvy7gAk(WorkManagerImplExtKt.stringResource(dev.obsidianreborn.android.R.string.action_retry, composerImpl), (Modifier) null, 0L, 0L, (FontWeight) null, (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 0, 0, (Function1) null, (TextStyle) null, composerImpl, 0, 0, 262142);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit lambda__420751730$lambda$0(Composer composer, int i) {
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 3) != 2)) {
            TextKt.Text-Nvy7gAk(WorkManagerImplExtKt.stringResource(dev.obsidianreborn.android.R.string.play_optimize_dialog_title, composerImpl), (Modifier) null, 0L, 0L, (FontWeight) null, (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 0, 0, (Function1) null, (TextStyle) null, composerImpl, 0, 0, 262142);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: renamed from: getLambda$-1134397523$app, reason: not valid java name */
    public final Function2 m151getLambda$1134397523$app() {
        return f15lambda$1134397523;
    }

    /* JADX INFO: renamed from: getLambda$-1547327512$app, reason: not valid java name */
    public final Function3 m152getLambda$1547327512$app() {
        return f16lambda$1547327512;
    }

    /* JADX INFO: renamed from: getLambda$-1784507921$app, reason: not valid java name */
    public final Function3 m153getLambda$1784507921$app() {
        return f17lambda$1784507921;
    }

    /* JADX INFO: renamed from: getLambda$-2075692775$app, reason: not valid java name */
    public final Function3 m154getLambda$2075692775$app() {
        return f18lambda$2075692775;
    }

    /* JADX INFO: renamed from: getLambda$-420751730$app, reason: not valid java name */
    public final Function2 m155getLambda$420751730$app() {
        return f19lambda$420751730;
    }

    public final Function2 getLambda$1606391987$app() {
        return lambda$1606391987;
    }

    public final Function2 getLambda$364635040$app() {
        return lambda$364635040;
    }

    public final Function2 getLambda$393087849$app() {
        return lambda$393087849;
    }
}
