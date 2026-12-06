package dev.obsidianreborn.android.ui;

import android.content.SharedPreferences;
import android.graphics.Bitmap;
import androidx.compose.foundation.BorderStroke;
import androidx.compose.foundation.ImageKt;
import androidx.compose.foundation.interaction.MutableInteractionSourceImpl;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.BoxWithConstraintsScope;
import androidx.compose.foundation.layout.BoxWithConstraintsScopeImpl;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnMeasurePolicy;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.FillElement;
import androidx.compose.foundation.layout.LayoutWeightElement;
import androidx.compose.foundation.layout.OffsetKt;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowMeasurePolicy;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.SizeKt;
import androidx.compose.foundation.layout.internal.InlineClassHelperKt;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.material3.AndroidMenu_androidKt;
import androidx.compose.material3.ButtonColors;
import androidx.compose.material3.ButtonKt;
import androidx.compose.material3.ColorScheme;
import androidx.compose.material3.ColorSchemeKt;
import androidx.compose.material3.IconKt;
import androidx.compose.material3.MenuItemColors;
import androidx.compose.material3.ProgressIndicatorKt;
import androidx.compose.material3.SliderDefaults$;
import androidx.compose.material3.SurfaceKt;
import androidx.compose.material3.TextKt;
import androidx.compose.material3.Typography;
import androidx.compose.material3.TypographyKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerImpl;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImpl;
import androidx.compose.runtime.StaticProvidableCompositionLocal;
import androidx.compose.runtime.Updater;
import androidx.compose.runtime.internal.PersistentCompositionLocalHashMap;
import androidx.compose.runtime.internal.Thread_jvmKt;
import androidx.compose.ui.AbsoluteAlignment;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.BiasAlignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.RadialGradient;
import androidx.compose.ui.graphics.Shadow;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.DrawStyle;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.hapticfeedback.HapticFeedback;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.node.LayoutNode;
import androidx.compose.ui.node.OwnerSnapshotObserver;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontFamily;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.text.style.TextDecoration;
import androidx.compose.ui.unit.Constraints;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.DpKt;
import androidx.work.OperationKt$;
import androidx.work.impl.WorkManagerImplExtKt;
import dev.obsidian.uikit.ObsidianButtonStyle;
import dev.obsidian.uikit.ObsidianColors;
import dev.obsidian.uikit.ObsidianComponentsKt;
import dev.obsidian.uikit.ObsidianType;
import dev.obsidianreborn.android.BuildConfig;
import dev.obsidianreborn.android.GamePrewarm;
import dev.obsidianreborn.android.OfflineProfiles;
import dev.obsidianreborn.android.R;
import dev.obsidianreborn.android.storage.SkinManager;
import dev.obsidianreborn.android.ui.background.DynamicLandscapeConfig;
import dev.obsidianreborn.android.ui.background.LandscapeClockState;
import dev.obsidianreborn.android.ui.background.ParallaxMotionState;
import dev.obsidianreborn.android.ui.launcher.Player3DAnimation;
import dev.obsidianreborn.android.ui.launcher.PlayerLookTarget;
import dev.obsidianreborn.android.ui.launcher.PlayerModel3DKt;
import java.util.ArrayList;
import java.util.List;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.coroutines.CoroutineContext;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.math.MathKt;
import kotlin.text.StringsKt;
import kotlin.text.StringsKt$;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineStart;
import kotlinx.coroutines.JobKt;
import org.lwjgl.glfw.CallbackBridge;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/0.dex */
public final class PlayPageKt {
    private static final float CHARACTER_FEET_FRACTION = 0.86f;
    private static final float CHARACTER_GROUND_FRACTION = 0.825f;
    private static final float CHARACTER_BOX_WIDTH = 216;
    private static final float CHARACTER_BOX_HEIGHT = 252;
    private static final float PLAY_PANEL_WIDTH = 236;
    private static final float PLAY_PANEL_ROW = 36;
    private static final float NAMETAG_TOP_OFFSET = -16;

    /* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
    public static final /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[Player3DAnimation.values().length];
            try {
                iArr[Player3DAnimation.WAVE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[Player3DAnimation.CLAP.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[Player3DAnimation.CHEER.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[Player3DAnimation.DANCE.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                iArr[Player3DAnimation.ZOMBIE.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                iArr[Player3DAnimation.SNEAK.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                iArr[Player3DAnimation.WALK.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                iArr[Player3DAnimation.IDLE.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    /* JADX INFO: renamed from: EmotePoseIcon-3IgeMak, reason: not valid java name */
    public static final void m281EmotePoseIcon3IgeMak(final Player3DAnimation player3DAnimation, final long j, Modifier modifier, Composer composer, final int i, final int i2) {
        int i3;
        final Modifier modifier2;
        player3DAnimation.getClass();
        ComposerImpl composerImpl = (ComposerImpl) composer;
        composerImpl.startRestartGroup(710438610);
        if ((i & 6) == 0) {
            i3 = (composerImpl.changed(player3DAnimation.ordinal()) ? 4 : 2) | i;
        } else {
            i3 = i;
        }
        if ((i & 48) == 0) {
            i3 |= composerImpl.changed(j) ? 32 : 16;
        }
        int i4 = i2 & 4;
        if (i4 != 0) {
            i3 |= 384;
        } else if ((i & 384) == 0) {
            i3 |= composerImpl.changed(modifier) ? 256 : 128;
        }
        if (composerImpl.shouldExecute(i3 & 1, (i3 & 147) != 146)) {
            Modifier modifier3 = i4 != 0 ? Modifier.Companion.$$INSTANCE : modifier;
            boolean z = ((i3 & 112) == 32) | ((i3 & 14) == 4);
            Object objRememberedValue = composerImpl.rememberedValue();
            if (z || objRememberedValue == Composer.Companion.Empty) {
                objRememberedValue = new PlayPageKt$$ExternalSyntheticLambda2(player3DAnimation, j, 0);
                composerImpl.updateRememberedValue(objRememberedValue);
            }
            ImageKt.Canvas(modifier3, (Function1) objRememberedValue, composerImpl, (i3 >> 6) & 14);
            modifier2 = modifier3;
        } else {
            composerImpl.skipToGroupEnd();
            modifier2 = modifier;
        }
        RecomposeScopeImpl recomposeScopeImplEndRestartGroup = composerImpl.endRestartGroup();
        if (recomposeScopeImplEndRestartGroup != null) {
            recomposeScopeImplEndRestartGroup.block = new Function2() { // from class: dev.obsidianreborn.android.ui.PlayPageKt$$ExternalSyntheticLambda3
                public final Object invoke(Object obj, Object obj2) {
                    int iIntValue = ((Integer) obj2).intValue();
                    return PlayPageKt.EmotePoseIcon_3IgeMak$lambda$1(player3DAnimation, j, modifier2, i, i2, (Composer) obj, iIntValue);
                }
            };
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit EmotePoseIcon_3IgeMak$lambda$0$0(Player3DAnimation player3DAnimation, long j, DrawScope drawScope) {
        drawScope.getClass();
        float fIntBitsToFloat = Float.intBitsToFloat((int) (drawScope.getSize-NH-jbRc() >> 32)) / 24.0f;
        float fIntBitsToFloat2 = Float.intBitsToFloat((int) (drawScope.getSize-NH-jbRc() & 4294967295L)) / 24.0f;
        switch (WhenMappings.$EnumSwitchMapping$0[player3DAnimation.ordinal()]) {
            case CallbackBridge.GLFW_MOD_SHIFT /* 1 */:
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 10.0f, 2.0f, 4.0f, 4.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 9.0f, 7.0f, 6.0f, 7.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 6.0f, 7.0f, 2.0f, 7.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 16.0f, 4.0f, 2.0f, 5.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 18.0f, 2.0f, 3.0f, 3.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 9.0f, 15.0f, 2.0f, 7.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 13.0f, 15.0f, 2.0f, 7.0f);
                break;
            case CallbackBridge.GLFW_MOD_CONTROL /* 2 */:
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 10.0f, 2.0f, 4.0f, 4.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 9.0f, 7.0f, 6.0f, 7.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 6.0f, 8.0f, 4.0f, 2.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 14.0f, 8.0f, 4.0f, 2.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 10.0f, 7.0f, 4.0f, 3.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 9.0f, 15.0f, 2.0f, 7.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 13.0f, 15.0f, 2.0f, 7.0f);
                break;
            case 3:
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 10.0f, 3.0f, 4.0f, 4.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 9.0f, 8.0f, 6.0f, 6.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 5.0f, 3.0f, 2.0f, 6.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 4.0f, 2.0f, 2.0f, 2.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 17.0f, 3.0f, 2.0f, 6.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 18.0f, 2.0f, 2.0f, 2.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 8.0f, 15.0f, 2.0f, 6.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 14.0f, 15.0f, 2.0f, 6.0f);
                break;
            case CallbackBridge.GLFW_MOD_ALT /* 4 */:
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 11.0f, 2.0f, 4.0f, 4.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 9.0f, 7.0f, 6.0f, 7.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 5.0f, 5.0f, 2.0f, 5.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 16.0f, 9.0f, 2.0f, 5.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 8.0f, 15.0f, 2.0f, 6.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 14.0f, 14.0f, 2.0f, 7.0f);
                DrawScope.drawCircle-VaOC9Bg$default(drawScope, j, fIntBitsToFloat * 1.5f, (((long) Float.floatToRawIntBits(19.0f * fIntBitsToFloat)) << 32) | (((long) Float.floatToRawIntBits(5.0f * fIntBitsToFloat2)) & 4294967295L), (Stroke) null, 120);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 19.5f, 2.0f, 1.0f, 3.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 20.5f, 2.0f, 2.0f, 1.0f);
                break;
            case SkinManager.MAX_SLOTS /* 5 */:
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 10.0f, 2.0f, 4.0f, 4.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 9.0f, 7.0f, 6.0f, 7.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 6.0f, 8.0f, 12.0f, 2.5f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 9.0f, 15.0f, 2.0f, 7.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 13.0f, 15.0f, 2.0f, 7.0f);
                break;
            case 6:
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 10.0f, 6.0f, 4.0f, 4.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 8.0f, 11.0f, 7.0f, 4.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 6.0f, 11.0f, 2.0f, 4.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 15.0f, 11.0f, 2.0f, 4.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 8.0f, 16.0f, 3.0f, 4.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 13.0f, 16.0f, 3.0f, 4.0f);
                break;
            case BuildConfig.PREPARED_RESOURCE_SCHEMA /* 7 */:
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 10.0f, 2.0f, 4.0f, 4.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 9.0f, 7.0f, 6.0f, 7.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 6.0f, 6.0f, 2.0f, 6.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 16.0f, 9.0f, 2.0f, 6.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 7.0f, 15.0f, 2.5f, 6.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 14.0f, 15.0f, 2.5f, 6.0f);
                break;
            case 8:
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 10.0f, 2.0f, 4.0f, 4.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 9.0f, 7.0f, 6.0f, 7.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 6.0f, 7.0f, 2.0f, 7.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 16.0f, 7.0f, 2.0f, 7.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 9.0f, 15.0f, 2.0f, 7.0f);
                EmotePoseIcon_3IgeMak$lambda$0$0$r(drawScope, j, fIntBitsToFloat, fIntBitsToFloat2, 13.0f, 15.0f, 2.0f, 7.0f);
                break;
            default:
                StringsKt$.ExternalSyntheticBUOutline0.m$1();
                return null;
        }
        return Unit.INSTANCE;
    }

    private static final void EmotePoseIcon_3IgeMak$lambda$0$0$r(DrawScope drawScope, long j, float f, float f2, float f3, float f4, float f5, float f6) {
        DrawScope.drawRect-n-J9OG0$default(drawScope, j, (((long) Float.floatToRawIntBits(f3 * f)) << 32) | (((long) Float.floatToRawIntBits(f4 * f2)) & 4294967295L), (((long) Float.floatToRawIntBits(f5 * f)) << 32) | (((long) Float.floatToRawIntBits(f6 * f2)) & 4294967295L), 0.0f, (Stroke) null, 120);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit EmotePoseIcon_3IgeMak$lambda$1(Player3DAnimation player3DAnimation, long j, Modifier modifier, int i, int i2, Composer composer, int i3) {
        m281EmotePoseIcon3IgeMak(player3DAnimation, j, modifier, composer, Updater.updateChangedFlags(i | 1), i2);
        return Unit.INSTANCE;
    }

    /* JADX WARN: Removed duplicated region for block: B:316:0x048b  */
    /* JADX WARN: Removed duplicated region for block: B:317:0x048d  */
    /* JADX WARN: Removed duplicated region for block: B:323:0x049d  */
    /* JADX WARN: Removed duplicated region for block: B:326:0x04cf  */
    /* JADX WARN: Removed duplicated region for block: B:327:0x04d1  */
    /* JADX WARN: Removed duplicated region for block: B:331:0x04e1  */
    /* JADX WARN: Removed duplicated region for block: B:334:0x04f2  */
    /* JADX WARN: Removed duplicated region for block: B:337:0x0503  */
    /* JADX WARN: Removed duplicated region for block: B:343:0x052f  */
    /* JADX WARN: Removed duplicated region for block: B:347:0x0551  */
    /* JADX WARN: Removed duplicated region for block: B:350:0x058e  */
    /* JADX WARN: Removed duplicated region for block: B:351:0x0592  */
    /* JADX WARN: Removed duplicated region for block: B:354:0x0610  */
    /* JADX WARN: Removed duplicated region for block: B:357:0x06a1  */
    /* JADX WARN: Removed duplicated region for block: B:358:0x06a5  */
    /* JADX WARN: Removed duplicated region for block: B:361:0x06f7  */
    /* JADX WARN: Removed duplicated region for block: B:362:0x06fb  */
    /* JADX WARN: Removed duplicated region for block: B:365:0x0715  */
    /* JADX WARN: Removed duplicated region for block: B:366:0x0774  */
    /* JADX WARN: Removed duplicated region for block: B:370:0x07e2  */
    /* JADX WARN: Removed duplicated region for block: B:374:0x0855  */
    /* JADX WARN: Removed duplicated region for block: B:377:0x08ac  */
    /* JADX WARN: Removed duplicated region for block: B:378:0x08b0  */
    /* JADX WARN: Removed duplicated region for block: B:386:0x08d8  */
    /* JADX WARN: Removed duplicated region for block: B:388:0x08de  */
    /* JADX WARN: Removed duplicated region for block: B:389:0x08e1  */
    /* JADX WARN: Removed duplicated region for block: B:392:0x0a8c  */
    /* JADX WARN: Removed duplicated region for block: B:393:0x0a90  */
    /* JADX WARN: Removed duplicated region for block: B:396:0x0ac0  */
    /* JADX WARN: Removed duplicated region for block: B:399:0x0b1b  */
    /* JADX WARN: Removed duplicated region for block: B:404:0x0b3a  */
    /* JADX WARN: Removed duplicated region for block: B:407:0x0b6a  */
    /* JADX WARN: Removed duplicated region for block: B:408:0x0b6e  */
    /* JADX WARN: Removed duplicated region for block: B:412:0x0b84  */
    /* JADX WARN: Removed duplicated region for block: B:415:0x0b90  */
    /* JADX WARN: Removed duplicated region for block: B:417:0x0b96  */
    /* JADX WARN: Removed duplicated region for block: B:420:0x0bc1  */
    /* JADX WARN: Removed duplicated region for block: B:421:0x0bc5  */
    /* JADX WARN: Removed duplicated region for block: B:424:0x0bfd  */
    /* JADX WARN: Removed duplicated region for block: B:425:0x0c09  */
    /* JADX WARN: Removed duplicated region for block: B:428:0x0c42  */
    /* JADX WARN: Removed duplicated region for block: B:431:0x0cb6  */
    /* JADX WARN: Removed duplicated region for block: B:432:0x0cba  */
    /* JADX WARN: Removed duplicated region for block: B:435:0x0cce  */
    /* JADX WARN: Removed duplicated region for block: B:436:0x0ce2  */
    /* JADX WARN: Removed duplicated region for block: B:439:0x0cfc  */
    /* JADX WARN: Removed duplicated region for block: B:441:0x0d14  */
    /* JADX WARN: Removed duplicated region for block: B:444:0x0d37  */
    /* JADX WARN: Removed duplicated region for block: B:447:0x0d7d  */
    /* JADX WARN: Removed duplicated region for block: B:451:0x0de5  */
    /* JADX WARN: Removed duplicated region for block: B:454:0x0e67  */
    /* JADX WARN: Removed duplicated region for block: B:455:0x0e6b  */
    /* JADX WARN: Removed duplicated region for block: B:459:0x0e93  */
    /* JADX WARN: Removed duplicated region for block: B:462:0x0e9c  */
    /* JADX WARN: Removed duplicated region for block: B:465:0x0ea8  */
    /* JADX WARN: Removed duplicated region for block: B:466:0x0eb4  */
    /* JADX WARN: Removed duplicated region for block: B:470:0x0f03  */
    /* JADX WARN: Removed duplicated region for block: B:473:0x0f58  */
    /* JADX WARN: Removed duplicated region for block: B:477:0x0fa3  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static final void PlayPage(final boolean r82, final boolean r83, final java.lang.String r84, boolean r85, final kotlin.jvm.functions.Function0 r86, boolean r87, int r88, final kotlin.jvm.functions.Function0 r89, final kotlin.jvm.functions.Function0 r90, final java.lang.String r91, java.lang.String r92, java.lang.String r93, dev.obsidianreborn.android.OfflineProfiles r94, boolean r95, boolean r96, kotlin.jvm.functions.Function1 r97, kotlin.jvm.functions.Function1 r98, kotlin.jvm.functions.Function1 r99, kotlin.jvm.functions.Function0 r100, boolean r101, kotlin.jvm.functions.Function0 r102, kotlin.jvm.functions.Function0 r103, kotlin.jvm.functions.Function0 r104, java.lang.String r105, boolean r106, int r107, boolean r108, final dev.obsidianreborn.android.ui.background.DynamicLandscapeConfig r109, final dev.obsidianreborn.android.ui.background.LandscapeClockState r110, final dev.obsidianreborn.android.ui.background.ParallaxMotionState r111, androidx.compose.runtime.Composer r112, final int r113, final int r114, final int r115, final int r116) {
        /*
            Method dump skipped, instruction units count: 4139
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: dev.obsidianreborn.android.ui.PlayPageKt.PlayPage(boolean, boolean, java.lang.String, boolean, kotlin.jvm.functions.Function0, boolean, int, kotlin.jvm.functions.Function0, kotlin.jvm.functions.Function0, java.lang.String, java.lang.String, java.lang.String, dev.obsidianreborn.android.OfflineProfiles, boolean, boolean, kotlin.jvm.functions.Function1, kotlin.jvm.functions.Function1, kotlin.jvm.functions.Function1, kotlin.jvm.functions.Function0, boolean, kotlin.jvm.functions.Function0, kotlin.jvm.functions.Function0, kotlin.jvm.functions.Function0, java.lang.String, boolean, int, boolean, dev.obsidianreborn.android.ui.background.DynamicLandscapeConfig, dev.obsidianreborn.android.ui.background.LandscapeClockState, dev.obsidianreborn.android.ui.background.ParallaxMotionState, androidx.compose.runtime.Composer, int, int, int, int):void");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$0$0(String str) {
        str.getClass();
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$1$0(String str) {
        str.getClass();
        return Unit.INSTANCE;
    }

    private static final void PlayPage$lambda$10(MutableState mutableState, boolean z) {
        mutableState.setValue(Boolean.valueOf(z));
    }

    private static final boolean PlayPage$lambda$12(MutableState mutableState) {
        return ((Boolean) mutableState.getValue()).booleanValue();
    }

    private static final void PlayPage$lambda$13(MutableState mutableState, boolean z) {
        mutableState.setValue(Boolean.valueOf(z));
    }

    private static final boolean PlayPage$lambda$15(MutableState mutableState) {
        return ((Boolean) mutableState.getValue()).booleanValue();
    }

    private static final void PlayPage$lambda$16(MutableState mutableState, boolean z) {
        mutableState.setValue(Boolean.valueOf(z));
    }

    private static final Player3DAnimation PlayPage$lambda$18(MutableState mutableState) {
        return (Player3DAnimation) mutableState.getValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$2$0(boolean z) {
        return Unit.INSTANCE;
    }

    private static final String PlayPage$lambda$21(MutableState mutableState) {
        return (String) mutableState.getValue();
    }

    private static final boolean PlayPage$lambda$24(MutableState mutableState) {
        return ((Boolean) mutableState.getValue()).booleanValue();
    }

    private static final void PlayPage$lambda$25(MutableState mutableState, boolean z) {
        mutableState.setValue(Boolean.valueOf(z));
    }

    private static final boolean PlayPage$lambda$27(MutableState mutableState) {
        return ((Boolean) mutableState.getValue()).booleanValue();
    }

    private static final void PlayPage$lambda$28(MutableState mutableState, boolean z) {
        mutableState.setValue(Boolean.valueOf(z));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$33$0(float[] fArr, LayoutCoordinates layoutCoordinates) {
        layoutCoordinates.getClass();
        long j = layoutCoordinates.localToRoot-MK-Hz9U(0L);
        fArr[0] = Float.intBitsToFloat((int) (j >> 32));
        fArr[1] = Float.intBitsToFloat((int) (j & 4294967295L));
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$0(Bitmap bitmap, boolean z, PlayerLookTarget playerLookTarget, boolean z2, HapticFeedback hapticFeedback, CoroutineScope coroutineScope, Function0 function0, MutableState mutableState, MutableState mutableState2, boolean z3, String str, String str2, BoxScope boxScope, Composer composer, int i) {
        boxScope.getClass();
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 17) != 16)) {
            OffsetKt.BoxWithConstraints(SizeKt.FillWholeMaxSize, (Alignment) null, Thread_jvmKt.rememberComposableLambda(-894093065, new PlayPageKt$$ExternalSyntheticLambda4(bitmap, z, playerLookTarget, z2, hapticFeedback, coroutineScope, function0, mutableState, mutableState2, z3, str, str2, 0), composerImpl), composerImpl, 3078);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$0$0(Bitmap bitmap, boolean z, PlayerLookTarget playerLookTarget, boolean z2, HapticFeedback hapticFeedback, CoroutineScope coroutineScope, Function0 function0, MutableState mutableState, MutableState mutableState2, final boolean z3, final String str, final String str2, BoxWithConstraintsScope boxWithConstraintsScope, Composer composer, int i) {
        int i2;
        boxWithConstraintsScope.getClass();
        if ((i & 6) == 0) {
            i2 = i | (((ComposerImpl) composer).changed(boxWithConstraintsScope) ? 4 : 2);
        } else {
            i2 = i;
        }
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i2 & 1, (i2 & 19) != 18)) {
            BoxWithConstraintsScopeImpl boxWithConstraintsScopeImpl = (BoxWithConstraintsScopeImpl) boxWithConstraintsScope;
            Density density = boxWithConstraintsScopeImpl.density;
            long j = boxWithConstraintsScopeImpl.constraints;
            float f = (Constraints.getHasBoundedHeight-impl(j) ? density.toDp-u2uoSUM(Constraints.getMaxHeight-impl(j)) : Float.POSITIVE_INFINITY) * CHARACTER_GROUND_FRACTION;
            float f2 = CHARACTER_BOX_HEIGHT;
            float f3 = f - (CHARACTER_FEET_FRACTION * f2);
            BiasAlignment biasAlignment = Alignment.Companion.TopCenter;
            BoxScopeInstance boxScopeInstance = BoxScopeInstance.INSTANCE;
            Modifier.Companion companion = Modifier.Companion.$$INSTANCE;
            Modifier modifier = OffsetKt.offset-VpY3zN4$default(boxScopeInstance.align(companion, biasAlignment), 0.0f, f3, 1);
            BiasAlignment biasAlignment2 = Alignment.Companion.Center;
            MeasurePolicy measurePolicyMaybeCachedBoxMeasurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(biasAlignment2, false);
            int iHashCode = Long.hashCode(composerImpl.compositeKeyHashCode);
            PersistentCompositionLocalHashMap persistentCompositionLocalHashMapCurrentCompositionLocalScope = composerImpl.currentCompositionLocalScope();
            Modifier modifierMaterializeModifier = AbsoluteAlignment.materializeModifier(composerImpl, modifier);
            ComposeUiNode.Companion.getClass();
            LayoutNode.Companion.Constructor.1 r12 = ComposeUiNode.Companion.Constructor;
            composerImpl.startReusableNode();
            if (composerImpl.inserting) {
                composerImpl.createNode(r12);
            } else {
                composerImpl.useNode();
            }
            ComposeUiNode.Companion.SetModifier.1 r8 = ComposeUiNode.Companion.SetMeasurePolicy;
            Updater.set-impl(composerImpl, measurePolicyMaybeCachedBoxMeasurePolicy, r8);
            ComposeUiNode.Companion.SetModifier.1 r13 = ComposeUiNode.Companion.SetResolvedCompositionLocals;
            Updater.set-impl(composerImpl, persistentCompositionLocalHashMapCurrentCompositionLocalScope, r13);
            Integer numValueOf = Integer.valueOf(iHashCode);
            ComposeUiNode.Companion.SetModifier.1 r15 = ComposeUiNode.Companion.SetCompositeKeyHash;
            Updater.init-impl(composerImpl, numValueOf, r15);
            OwnerSnapshotObserver.onCommitAffectingLayout.1 r14 = ComposeUiNode.Companion.ApplyOnDeactivatedNodeAssertion;
            Updater.reconcile-impl(composerImpl, r14);
            ComposeUiNode.Companion.SetModifier.1 r7 = ComposeUiNode.Companion.SetModifier;
            Updater.set-impl(composerImpl, modifierMaterializeModifier, r7);
            Modifier modifier2 = SizeKt.size-VpY3zN4(companion, CHARACTER_BOX_WIDTH, f2);
            MeasurePolicy measurePolicyMaybeCachedBoxMeasurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(biasAlignment2, false);
            int iHashCode2 = Long.hashCode(composerImpl.compositeKeyHashCode);
            PersistentCompositionLocalHashMap persistentCompositionLocalHashMapCurrentCompositionLocalScope2 = composerImpl.currentCompositionLocalScope();
            Modifier modifierMaterializeModifier2 = AbsoluteAlignment.materializeModifier(composerImpl, modifier2);
            composerImpl.startReusableNode();
            if (composerImpl.inserting) {
                composerImpl.createNode(r12);
            } else {
                composerImpl.useNode();
            }
            Updater.set-impl(composerImpl, measurePolicyMaybeCachedBoxMeasurePolicy2, r8);
            Updater.set-impl(composerImpl, persistentCompositionLocalHashMapCurrentCompositionLocalScope2, r13);
            OperationKt$.ExternalSyntheticLambda0.m(iHashCode2, composerImpl, r15, composerImpl, r14);
            Updater.set-impl(composerImpl, modifierMaterializeModifier2, r7);
            Player3DAnimation player3DAnimationPlayPage$lambda$18 = PlayPage$lambda$18(mutableState);
            FillElement fillElement = SizeKt.FillWholeMaxSize;
            boolean zChangedInstance = composerImpl.changedInstance(hapticFeedback) | composerImpl.changedInstance(coroutineScope);
            Object objRememberedValue = composerImpl.rememberedValue();
            if (zChangedInstance || objRememberedValue == Composer.Companion.Empty) {
                objRememberedValue = new PlayPageKt$$ExternalSyntheticLambda6(mutableState, hapticFeedback, coroutineScope, mutableState2);
                composerImpl.updateRememberedValue(objRememberedValue);
            }
            PlayerModel3DKt.Minecraft3DPlayer(bitmap, fillElement, z, player3DAnimationPlayPage$lambda$18, playerLookTarget, z2, (Function0) objRememberedValue, composerImpl, (PlayerLookTarget.$stable << 12) | 48, 0);
            Modifier modifierAlign = boxScopeInstance.align(companion, biasAlignment);
            float f4 = NAMETAG_TOP_OFFSET;
            SurfaceKt.Surface-o_FOJdg(function0, OffsetKt.offset-VpY3zN4$default(modifierAlign, 0.0f, f4, 1), false, RoundedCornerShapeKt.RoundedCornerShape-0680j_4(3), ColorKt.Color(2147483648L), 0L, 0, (BorderStroke) null, (MutableInteractionSourceImpl) null, Thread_jvmKt.rememberComposableLambda(-1225381170, new Function2() { // from class: dev.obsidianreborn.android.ui.PlayPageKt$$ExternalSyntheticLambda7
                public final Object invoke(Object obj, Object obj2) {
                    int iIntValue = ((Integer) obj2).intValue();
                    return PlayPageKt.PlayPage$lambda$35$0$0$0$0$1(z3, str, str2, (Composer) obj, iIntValue);
                }
            }, composerImpl), composerImpl, 12607488, 868);
            if (PlayPage$lambda$21(mutableState2) != null) {
                composerImpl.startReplaceGroup(-488906669);
                SurfaceKt.Surface-T9BRK9s(OffsetKt.offset-VpY3zN4$default(boxScopeInstance.align(companion, biasAlignment), 0.0f, f4 - 30, 1), RoundedCornerShapeKt.RoundedCornerShape-0680j_4(10), Color.copy-wmQWz5c$default(0.95f, ObsidianColors.INSTANCE.m15getPanel0d7_KjU()), 0L, 0.0f, 6, ImageKt.BorderStroke-cXLIe8U(1, Color.copy-wmQWz5c$default(0.8f, ((ColorScheme) composerImpl.consume(ColorSchemeKt.LocalColorScheme)).primary)), Thread_jvmKt.rememberComposableLambda(819474873, new PlayPageKt$$ExternalSyntheticLambda8(mutableState2, 0), composerImpl), composerImpl, 12779520, 24);
                composerImpl.end(false);
            } else {
                composerImpl.startReplaceGroup(-488110465);
                composerImpl.end(false);
            }
            composerImpl.end(true);
            composerImpl.end(true);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$0$0$0$0$0$0(MutableState mutableState, HapticFeedback hapticFeedback, CoroutineScope coroutineScope, MutableState mutableState2) {
        Player3DAnimation player3DAnimationPlayPage$lambda$18 = PlayPage$lambda$18(mutableState);
        Player3DAnimation player3DAnimation = Player3DAnimation.IDLE;
        if (player3DAnimationPlayPage$lambda$18 == player3DAnimation) {
            PlayPage$triggerAnimation(hapticFeedback, coroutineScope, mutableState, mutableState2, Player3DAnimation.WAVE, "¡Hola!");
        } else {
            PlayPage$triggerAnimation$default(hapticFeedback, coroutineScope, mutableState, mutableState2, player3DAnimation, null, 32, null);
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$0$0$0$0$1(boolean z, String str, String str2, Composer composer, int i) {
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 3) != 2)) {
            BiasAlignment.Vertical vertical = Alignment.Companion.CenterVertically;
            float f = 6;
            Arrangement.SpacedAligned spacedAligned = Arrangement.spacedBy-0680j_4(f);
            Modifier.Companion companion = Modifier.Companion.$$INSTANCE;
            Modifier modifier = OffsetKt.padding-VpY3zN4(companion, 8, 3);
            RowMeasurePolicy rowMeasurePolicy = RowKt.rowMeasurePolicy(spacedAligned, vertical, composerImpl, 54);
            int iHashCode = Long.hashCode(composerImpl.compositeKeyHashCode);
            PersistentCompositionLocalHashMap persistentCompositionLocalHashMapCurrentCompositionLocalScope = composerImpl.currentCompositionLocalScope();
            Modifier modifierMaterializeModifier = AbsoluteAlignment.materializeModifier(composerImpl, modifier);
            ComposeUiNode.Companion.getClass();
            LayoutNode.Companion.Constructor.1 r9 = ComposeUiNode.Companion.Constructor;
            composerImpl.startReusableNode();
            if (composerImpl.inserting) {
                composerImpl.createNode(r9);
            } else {
                composerImpl.useNode();
            }
            Updater.set-impl(composerImpl, rowMeasurePolicy, ComposeUiNode.Companion.SetMeasurePolicy);
            Updater.set-impl(composerImpl, persistentCompositionLocalHashMapCurrentCompositionLocalScope, ComposeUiNode.Companion.SetResolvedCompositionLocals);
            Updater.init-impl(composerImpl, Integer.valueOf(iHashCode), ComposeUiNode.Companion.SetCompositeKeyHash);
            Updater.reconcile-impl(composerImpl, ComposeUiNode.Companion.ApplyOnDeactivatedNodeAssertion);
            Updater.set-impl(composerImpl, modifierMaterializeModifier, ComposeUiNode.Companion.SetModifier);
            if (z) {
                composerImpl.startReplaceGroup(589140698);
                BoxKt.Box(ImageKt.background-bw27NRU(SizeKt.size-3ABfNKs(companion, f), ColorKt.Color(4284729675L), RoundedCornerShapeKt.CircleShape), composerImpl, 0);
                composerImpl.end(false);
            } else {
                composerImpl.startReplaceGroup(589346352);
                composerImpl.end(false);
            }
            TextKt.Text-Nvy7gAk((!z || str == null || StringsKt.isBlank(str)) ? StringsKt.isBlank(str2) ? "Player" : str2 : str, (Modifier) null, Color.White, DpKt.getSp(12), FontWeight.Normal, ObsidianType.INSTANCE.getMinecraftThin(), 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 0, 0, (Function1) null, new TextStyle(0L, 0L, (FontWeight) null, (FontFamily) null, 0L, new Shadow(ColorKt.Color(4282335039L), (((long) Float.floatToRawIntBits(2.0f)) << 32) | (((long) Float.floatToRawIntBits(2.0f)) & 4294967295L), 0.0f), 0, 0L, 16769023), composerImpl, 1597824, 12582912, 130858);
            composerImpl.end(true);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$0$0$0$0$2(MutableState mutableState, Composer composer, int i) {
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 3) != 2)) {
            String strPlayPage$lambda$21 = PlayPage$lambda$21(mutableState);
            if (strPlayPage$lambda$21 == null) {
                strPlayPage$lambda$21 = "";
            }
            TextStyle textStyle = ((Typography) composerImpl.consume(TypographyKt.LocalTypography)).labelMedium;
            TextKt.Text-Nvy7gAk(strPlayPage$lambda$21, OffsetKt.padding-VpY3zN4(Modifier.Companion.$$INSTANCE, 10, 3), ((ColorScheme) composerImpl.consume(ColorSchemeKt.LocalColorScheme)).primary, 0L, FontWeight.Bold, (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 0, 0, (Function1) null, textStyle, composerImpl, 1572912, 0, 131000);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$1$0(DrawScope drawScope) {
        drawScope.getClass();
        long j = Color.Transparent;
        List listListOf = TuplesKt.listOf(new Color[]{new Color(j), new Color(j), new Color(ColorKt.Color(1493829144))});
        float fIntBitsToFloat = Float.intBitsToFloat((int) (drawScope.getSize-NH-jbRc() >> 32)) * 0.48f;
        float fIntBitsToFloat2 = Float.intBitsToFloat((int) (drawScope.getSize-NH-jbRc() & 4294967295L)) * 0.46f;
        long jFloatToRawIntBits = (((long) Float.floatToRawIntBits(fIntBitsToFloat)) << 32) | (((long) Float.floatToRawIntBits(fIntBitsToFloat2)) & 4294967295L);
        long j2 = drawScope.getSize-NH-jbRc();
        DrawScope.drawRect-AsUm42w$default(drawScope, new RadialGradient(listListOf, (ArrayList) null, jFloatToRawIntBits, Math.max(Float.intBitsToFloat((int) ((j2 >> 32) & 2147483647L)), Float.intBitsToFloat((int) (j2 & 2147483647L))) * 0.62f), 0L, 0L, 0.0f, (DrawStyle) null, 126);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$0$0(String str, Function0 function0, Composer composer, int i) {
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 3) != 2)) {
            Modifier.Companion companion = Modifier.Companion.$$INSTANCE;
            Modifier modifier = OffsetKt.padding-VpY3zN4(companion, 12, 6);
            RowMeasurePolicy rowMeasurePolicy = RowKt.rowMeasurePolicy(Arrangement.spacedBy-0680j_4(8), Alignment.Companion.CenterVertically, composerImpl, 54);
            int iHashCode = Long.hashCode(composerImpl.compositeKeyHashCode);
            PersistentCompositionLocalHashMap persistentCompositionLocalHashMapCurrentCompositionLocalScope = composerImpl.currentCompositionLocalScope();
            Modifier modifierMaterializeModifier = AbsoluteAlignment.materializeModifier(composerImpl, modifier);
            ComposeUiNode.Companion.getClass();
            LayoutNode.Companion.Constructor.1 r6 = ComposeUiNode.Companion.Constructor;
            composerImpl.startReusableNode();
            if (composerImpl.inserting) {
                composerImpl.createNode(r6);
            } else {
                composerImpl.useNode();
            }
            Updater.set-impl(composerImpl, rowMeasurePolicy, ComposeUiNode.Companion.SetMeasurePolicy);
            Updater.set-impl(composerImpl, persistentCompositionLocalHashMapCurrentCompositionLocalScope, ComposeUiNode.Companion.SetResolvedCompositionLocals);
            Updater.init-impl(composerImpl, Integer.valueOf(iHashCode), ComposeUiNode.Companion.SetCompositeKeyHash);
            Updater.reconcile-impl(composerImpl, ComposeUiNode.Companion.ApplyOnDeactivatedNodeAssertion);
            Updater.set-impl(composerImpl, modifierMaterializeModifier, ComposeUiNode.Companion.SetModifier);
            TextStyle textStyle = ((Typography) composerImpl.consume(TypographyKt.LocalTypography)).bodySmall;
            long j = ((ColorScheme) composerImpl.consume(ColorSchemeKt.LocalColorScheme)).onErrorContainer;
            if (1.0f <= 0.0d) {
                InlineClassHelperKt.throwIllegalArgumentException("invalid weight; must be greater than zero");
            }
            TextKt.Text-Nvy7gAk(str, new LayoutWeightElement(1.0f, true), j, 0L, (FontWeight) null, (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 0, 0, (Function1) null, textStyle, composerImpl, 0, 0, 131064);
            ObsidianComponentsKt.ObsidianButton(function0, SizeKt.height-3ABfNKs(companion, 32), false, ObsidianButtonStyle.Secondary, false, null, null, null, null, ComposableSingletons$PlayPageKt.INSTANCE.m154getLambda$2075692775$app(), composerImpl, 805309488, 500);
            composerImpl.end(true);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$0$1(int i, Composer composer, int i2) {
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i2 & 1, (i2 & 3) != 2)) {
            Modifier.Companion companion = Modifier.Companion.$$INSTANCE;
            Modifier modifier = OffsetKt.padding-VpY3zN4(companion, 12, 6);
            float f = 4;
            ColumnMeasurePolicy columnMeasurePolicy = ColumnKt.columnMeasurePolicy(Arrangement.spacedBy-0680j_4(f), Alignment.Companion.Start, composerImpl, 6);
            int iHashCode = Long.hashCode(composerImpl.compositeKeyHashCode);
            PersistentCompositionLocalHashMap persistentCompositionLocalHashMapCurrentCompositionLocalScope = composerImpl.currentCompositionLocalScope();
            Modifier modifierMaterializeModifier = AbsoluteAlignment.materializeModifier(composerImpl, modifier);
            ComposeUiNode.Companion.getClass();
            LayoutNode.Companion.Constructor.1 r9 = ComposeUiNode.Companion.Constructor;
            composerImpl.startReusableNode();
            if (composerImpl.inserting) {
                composerImpl.createNode(r9);
            } else {
                composerImpl.useNode();
            }
            ComposeUiNode.Companion.SetModifier.1 r10 = ComposeUiNode.Companion.SetMeasurePolicy;
            Updater.set-impl(composerImpl, columnMeasurePolicy, r10);
            ComposeUiNode.Companion.SetModifier.1 r6 = ComposeUiNode.Companion.SetResolvedCompositionLocals;
            Updater.set-impl(composerImpl, persistentCompositionLocalHashMapCurrentCompositionLocalScope, r6);
            Integer numValueOf = Integer.valueOf(iHashCode);
            ComposeUiNode.Companion.SetModifier.1 r8 = ComposeUiNode.Companion.SetCompositeKeyHash;
            Updater.init-impl(composerImpl, numValueOf, r8);
            OwnerSnapshotObserver.onCommitAffectingLayout.1 r7 = ComposeUiNode.Companion.ApplyOnDeactivatedNodeAssertion;
            Updater.reconcile-impl(composerImpl, r7);
            ComposeUiNode.Companion.SetModifier.1 r11 = ComposeUiNode.Companion.SetModifier;
            Updater.set-impl(composerImpl, modifierMaterializeModifier, r11);
            Modifier modifierFillMaxWidth = SizeKt.fillMaxWidth(companion, 1.0f);
            RowMeasurePolicy rowMeasurePolicy = RowKt.rowMeasurePolicy(Arrangement.SpaceBetween, Alignment.Companion.Top, composerImpl, 6);
            int iHashCode2 = Long.hashCode(composerImpl.compositeKeyHashCode);
            PersistentCompositionLocalHashMap persistentCompositionLocalHashMapCurrentCompositionLocalScope2 = composerImpl.currentCompositionLocalScope();
            Modifier modifierMaterializeModifier2 = AbsoluteAlignment.materializeModifier(composerImpl, modifierFillMaxWidth);
            composerImpl.startReusableNode();
            if (composerImpl.inserting) {
                composerImpl.createNode(r9);
            } else {
                composerImpl.useNode();
            }
            Updater.set-impl(composerImpl, rowMeasurePolicy, r10);
            Updater.set-impl(composerImpl, persistentCompositionLocalHashMapCurrentCompositionLocalScope2, r6);
            OperationKt$.ExternalSyntheticLambda0.m(iHashCode2, composerImpl, r8, composerImpl, r7);
            Updater.set-impl(composerImpl, modifierMaterializeModifier2, r11);
            String strStringResource = WorkManagerImplExtKt.stringResource(R.string.play_installing_resources, composerImpl);
            StaticProvidableCompositionLocal staticProvidableCompositionLocal = TypographyKt.LocalTypography;
            TextStyle textStyle = ((Typography) composerImpl.consume(staticProvidableCompositionLocal)).labelSmall;
            StaticProvidableCompositionLocal staticProvidableCompositionLocal2 = ColorSchemeKt.LocalColorScheme;
            TextKt.Text-Nvy7gAk(strStringResource, (Modifier) null, ((ColorScheme) composerImpl.consume(staticProvidableCompositionLocal2)).onSurface, 0L, (FontWeight) null, (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 0, 0, (Function1) null, textStyle, composerImpl, 0, 0, 131066);
            TextKt.Text-Nvy7gAk(i + "%", (Modifier) null, ((ColorScheme) composerImpl.consume(staticProvidableCompositionLocal2)).primary, 0L, FontWeight.Bold, (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 0, 0, (Function1) null, ((Typography) composerImpl.consume(staticProvidableCompositionLocal)).labelSmall, composerImpl, 1572864, 0, 131002);
            composerImpl.end(true);
            boolean zChanged = composerImpl.changed(i);
            Object objRememberedValue = composerImpl.rememberedValue();
            if (zChanged || objRememberedValue == Composer.Companion.Empty) {
                objRememberedValue = new PlayPageKt$$ExternalSyntheticLambda5(i, 0);
                composerImpl.updateRememberedValue(objRememberedValue);
            }
            ProgressIndicatorKt.LinearProgressIndicator-GJbTh5U((Function0) objRememberedValue, SizeKt.height-3ABfNKs(SizeKt.fillMaxWidth(companion, 1.0f), f), ((ColorScheme) composerImpl.consume(staticProvidableCompositionLocal2)).primary, ((ColorScheme) composerImpl.consume(staticProvidableCompositionLocal2)).surfaceVariant, 0, 0.0f, (Function1) null, composerImpl, 48);
            composerImpl.end(true);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final float PlayPage$lambda$35$2$0$1$0$1$0(int i) {
        return i / 100.0f;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$0$2(Function0 function0, Composer composer, int i) {
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 3) != 2)) {
            Modifier.Companion companion = Modifier.Companion.$$INSTANCE;
            Modifier modifier = OffsetKt.padding-VpY3zN4(companion, 12, 6);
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
            IconKt.Icon-ww6aTOc(MathKt.painterResource(dev.obsidian.uikit.R.drawable.obsidian_06_icons_normal_info, composerImpl, 0), (String) null, SizeKt.size-3ABfNKs(companion, 16), ColorKt.Color(4293238797L), composerImpl, 3512, 0);
            String strStringResource = WorkManagerImplExtKt.stringResource(R.string.play_download_resources_hint, composerImpl);
            TextStyle textStyle = ((Typography) composerImpl.consume(TypographyKt.LocalTypography)).labelSmall;
            long j = ((ColorScheme) composerImpl.consume(ColorSchemeKt.LocalColorScheme)).onSurface;
            if (1.0f <= 0.0d) {
                InlineClassHelperKt.throwIllegalArgumentException("invalid weight; must be greater than zero");
            }
            TextKt.Text-Nvy7gAk(strStringResource, new LayoutWeightElement(1.0f, true), j, 0L, (FontWeight) null, (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 0, 0, (Function1) null, textStyle, composerImpl, 0, 0, 131064);
            ObsidianComponentsKt.ObsidianTextButton(function0, null, false, ComposableSingletons$PlayPageKt.INSTANCE.m152getLambda$1547327512$app(), composerImpl, 3072, 6);
            composerImpl.end(true);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$2$0$0(MutableState mutableState) {
        PlayPage$lambda$28(mutableState, true);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$2$1$0(MutableState mutableState) {
        PlayPage$lambda$28(mutableState, false);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$2$2$0$0$0(MutableState mutableState) {
        PlayPage$lambda$25(mutableState, true);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$2$2$0$1$0(MutableState mutableState) {
        PlayPage$lambda$25(mutableState, false);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$2$2$0$2(Function0 function0, MutableState mutableState, ColumnScope columnScope, Composer composer, int i) {
        columnScope.getClass();
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 17) != 16)) {
            ComposableSingletons$PlayPageKt composableSingletons$PlayPageKt = ComposableSingletons$PlayPageKt.INSTANCE;
            Function2 lambda$393087849$app = composableSingletons$PlayPageKt.getLambda$393087849$app();
            Object objRememberedValue = composerImpl.rememberedValue();
            Object obj = Composer.Companion.Empty;
            if (objRememberedValue == obj) {
                objRememberedValue = new PlayPageKt$$ExternalSyntheticLambda0(mutableState, 0);
                composerImpl.updateRememberedValue(objRememberedValue);
            }
            AndroidMenu_androidKt.DropdownMenuItem(lambda$393087849$app, (Function0) objRememberedValue, (Modifier) null, (Function2) null, false, (MenuItemColors) null, (PaddingValues) null, composerImpl, 54, 508);
            Function2 lambda$364635040$app = composableSingletons$PlayPageKt.getLambda$364635040$app();
            boolean zChanged = composerImpl.changed(function0);
            Object objRememberedValue2 = composerImpl.rememberedValue();
            if (zChanged || objRememberedValue2 == obj) {
                objRememberedValue2 = new PlayPageKt$$ExternalSyntheticLambda1(function0, mutableState, 0);
                composerImpl.updateRememberedValue(objRememberedValue2);
            }
            AndroidMenu_androidKt.DropdownMenuItem(lambda$364635040$app, (Function0) objRememberedValue2, (Modifier) null, (Function2) null, false, (MenuItemColors) null, (PaddingValues) null, composerImpl, 6, 508);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$2$2$0$2$0$0(MutableState mutableState) {
        PlayPage$lambda$25(mutableState, false);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$2$2$0$2$1$0(Function0 function0, MutableState mutableState) {
        PlayPage$lambda$25(mutableState, false);
        function0.invoke();
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$2$2$1$0$0(MutableState mutableState) {
        PlayPage$lambda$16(mutableState, !PlayPage$lambda$15(mutableState));
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$2$2$1$1(MutableState mutableState, Composer composer, int i) {
        long j;
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 3) != 2)) {
            MeasurePolicy measurePolicyMaybeCachedBoxMeasurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.Center, false);
            int iHashCode = Long.hashCode(composerImpl.compositeKeyHashCode);
            PersistentCompositionLocalHashMap persistentCompositionLocalHashMapCurrentCompositionLocalScope = composerImpl.currentCompositionLocalScope();
            Modifier.Companion companion = Modifier.Companion.$$INSTANCE;
            Modifier modifierMaterializeModifier = AbsoluteAlignment.materializeModifier(composerImpl, companion);
            ComposeUiNode.Companion.getClass();
            LayoutNode.Companion.Constructor.1 r5 = ComposeUiNode.Companion.Constructor;
            composerImpl.startReusableNode();
            if (composerImpl.inserting) {
                composerImpl.createNode(r5);
            } else {
                composerImpl.useNode();
            }
            Updater.set-impl(composerImpl, measurePolicyMaybeCachedBoxMeasurePolicy, ComposeUiNode.Companion.SetMeasurePolicy);
            Updater.set-impl(composerImpl, persistentCompositionLocalHashMapCurrentCompositionLocalScope, ComposeUiNode.Companion.SetResolvedCompositionLocals);
            Updater.init-impl(composerImpl, Integer.valueOf(iHashCode), ComposeUiNode.Companion.SetCompositeKeyHash);
            Updater.reconcile-impl(composerImpl, ComposeUiNode.Companion.ApplyOnDeactivatedNodeAssertion);
            Updater.set-impl(composerImpl, modifierMaterializeModifier, ComposeUiNode.Companion.SetModifier);
            Painter painterPainterResource = MathKt.painterResource(R.drawable.ic_mc_emote, composerImpl, 0);
            Modifier modifier = SizeKt.size-3ABfNKs(companion, 20);
            if (PlayPage$lambda$15(mutableState)) {
                composerImpl.startReplaceGroup(-1322246531);
                j = ((ColorScheme) composerImpl.consume(ColorSchemeKt.LocalColorScheme)).primary;
            } else {
                composerImpl.startReplaceGroup(-1322245281);
                j = ((ColorScheme) composerImpl.consume(ColorSchemeKt.LocalColorScheme)).onSurface;
            }
            composerImpl.end(false);
            IconKt.Icon-ww6aTOc(painterPainterResource, "Gestos", modifier, j, composerImpl, 440, 0);
            composerImpl.end(true);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$2$2$1$4$0(MutableState mutableState) {
        PlayPage$lambda$16(mutableState, false);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$2$2$1$5(HapticFeedback hapticFeedback, CoroutineScope coroutineScope, MutableState mutableState, MutableState mutableState2, MutableState mutableState3, Composer composer, int i) {
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 3) != 2)) {
            SurfaceKt.Surface-T9BRK9s((Modifier) null, RoundedCornerShapeKt.RoundedCornerShape-0680j_4(12), Color.copy-wmQWz5c$default(0.96f, ObsidianColors.INSTANCE.m15getPanel0d7_KjU()), 0L, 0.0f, 10, ImageKt.BorderStroke-cXLIe8U(1, Color.copy-wmQWz5c$default(0.6f, ((ColorScheme) composerImpl.consume(ColorSchemeKt.LocalColorScheme)).primary)), Thread_jvmKt.rememberComposableLambda(1003917258, new PlayPageKt$$ExternalSyntheticLambda22(hapticFeedback, coroutineScope, mutableState, mutableState2, mutableState3, 1), composerImpl), composerImpl, 12779520, 25);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$2$2$1$5$0(HapticFeedback hapticFeedback, CoroutineScope coroutineScope, MutableState mutableState, MutableState mutableState2, MutableState mutableState3, Composer composer, int i) {
        long j;
        long j2;
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 3) != 2)) {
            Modifier modifier = Modifier.Companion.$$INSTANCE;
            Modifier modifier2 = OffsetKt.padding-3ABfNKs(modifier, 6);
            float f = 4;
            ColumnMeasurePolicy columnMeasurePolicy = ColumnKt.columnMeasurePolicy(Arrangement.spacedBy-0680j_4(f), Alignment.Companion.Start, composerImpl, 6);
            int iHashCode = Long.hashCode(composerImpl.compositeKeyHashCode);
            PersistentCompositionLocalHashMap persistentCompositionLocalHashMapCurrentCompositionLocalScope = composerImpl.currentCompositionLocalScope();
            Modifier modifierMaterializeModifier = AbsoluteAlignment.materializeModifier(composerImpl, modifier2);
            ComposeUiNode.Companion.getClass();
            LayoutNode.Companion.Constructor.1 r12 = ComposeUiNode.Companion.Constructor;
            composerImpl.startReusableNode();
            if (composerImpl.inserting) {
                composerImpl.createNode(r12);
            } else {
                composerImpl.useNode();
            }
            Updater.set-impl(composerImpl, columnMeasurePolicy, ComposeUiNode.Companion.SetMeasurePolicy);
            Updater.set-impl(composerImpl, persistentCompositionLocalHashMapCurrentCompositionLocalScope, ComposeUiNode.Companion.SetResolvedCompositionLocals);
            Updater.init-impl(composerImpl, Integer.valueOf(iHashCode), ComposeUiNode.Companion.SetCompositeKeyHash);
            Updater.reconcile-impl(composerImpl, ComposeUiNode.Companion.ApplyOnDeactivatedNodeAssertion);
            Updater.set-impl(composerImpl, modifierMaterializeModifier, ComposeUiNode.Companion.SetModifier);
            Player3DAnimation[] player3DAnimationArrValues = Player3DAnimation.values();
            List listListOf = TuplesKt.listOf(new Player3DAnimation[]{player3DAnimationArrValues[0], player3DAnimationArrValues[1], player3DAnimationArrValues[2], player3DAnimationArrValues[3]});
            List listListOf2 = TuplesKt.listOf(new Player3DAnimation[]{player3DAnimationArrValues[4], player3DAnimationArrValues[5], player3DAnimationArrValues[6], player3DAnimationArrValues[7]});
            composerImpl.startReplaceGroup(-393026085);
            for (List<Player3DAnimation> list : TuplesKt.listOf(new List[]{listListOf, listListOf2})) {
                RowMeasurePolicy rowMeasurePolicy = RowKt.rowMeasurePolicy(Arrangement.spacedBy-0680j_4(f), Alignment.Companion.Top, composerImpl, 6);
                int iHashCode2 = Long.hashCode(composerImpl.compositeKeyHashCode);
                PersistentCompositionLocalHashMap persistentCompositionLocalHashMapCurrentCompositionLocalScope2 = composerImpl.currentCompositionLocalScope();
                Modifier modifierMaterializeModifier2 = AbsoluteAlignment.materializeModifier(composerImpl, modifier);
                ComposeUiNode.Companion.getClass();
                LayoutNode.Companion.Constructor.1 r13 = ComposeUiNode.Companion.Constructor;
                composerImpl.startReusableNode();
                if (composerImpl.inserting) {
                    composerImpl.createNode(r13);
                } else {
                    composerImpl.useNode();
                }
                Updater.set-impl(composerImpl, rowMeasurePolicy, ComposeUiNode.Companion.SetMeasurePolicy);
                Updater.set-impl(composerImpl, persistentCompositionLocalHashMapCurrentCompositionLocalScope2, ComposeUiNode.Companion.SetResolvedCompositionLocals);
                Updater.init-impl(composerImpl, Integer.valueOf(iHashCode2), ComposeUiNode.Companion.SetCompositeKeyHash);
                Updater.reconcile-impl(composerImpl, ComposeUiNode.Companion.ApplyOnDeactivatedNodeAssertion);
                Updater.set-impl(composerImpl, modifierMaterializeModifier2, ComposeUiNode.Companion.SetModifier);
                composerImpl.startReplaceGroup(-913543035);
                for (Player3DAnimation player3DAnimation : list) {
                    boolean z = player3DAnimation == PlayPage$lambda$18(mutableState);
                    RoundedCornerShape roundedCornerShape = RoundedCornerShapeKt.RoundedCornerShape-0680j_4(8);
                    if (z) {
                        composerImpl.startReplaceGroup(-913511458);
                        j = ((ColorScheme) composerImpl.consume(ColorSchemeKt.LocalColorScheme)).primaryContainer;
                        composerImpl.end(false);
                    } else {
                        composerImpl.startReplaceGroup(-913510367);
                        composerImpl.end(false);
                        j = Color.copy-wmQWz5c$default(0.06f, Color.White);
                    }
                    long j3 = j;
                    float f2 = z ? (float) 1.5d : 1;
                    if (z) {
                        composerImpl.startReplaceGroup(-913503403);
                        j2 = ((ColorScheme) composerImpl.consume(ColorSchemeKt.LocalColorScheme)).primary;
                        composerImpl.end(false);
                    } else {
                        composerImpl.startReplaceGroup(-913502591);
                        composerImpl.end(false);
                        j2 = Color.copy-wmQWz5c$default(0.12f, Color.White);
                    }
                    BorderStroke borderStroke = ImageKt.BorderStroke-cXLIe8U(f2, j2);
                    Modifier modifier3 = SizeKt.size-3ABfNKs(modifier, 38);
                    boolean zChanged = composerImpl.changed(player3DAnimation.ordinal()) | composerImpl.changedInstance(hapticFeedback) | composerImpl.changedInstance(coroutineScope);
                    Object objRememberedValue = composerImpl.rememberedValue();
                    if (zChanged || objRememberedValue == Composer.Companion.Empty) {
                        PlayPageKt$$ExternalSyntheticLambda39 playPageKt$$ExternalSyntheticLambda39 = new PlayPageKt$$ExternalSyntheticLambda39(player3DAnimation, hapticFeedback, coroutineScope, mutableState, mutableState2, mutableState3, 0);
                        composerImpl.updateRememberedValue(playPageKt$$ExternalSyntheticLambda39);
                        objRememberedValue = playPageKt$$ExternalSyntheticLambda39;
                    }
                    ComposerImpl composerImpl2 = composerImpl;
                    SurfaceKt.Surface-o_FOJdg((Function0) objRememberedValue, modifier3, false, roundedCornerShape, j3, 0L, 0.0f, borderStroke, (MutableInteractionSourceImpl) null, Thread_jvmKt.rememberComposableLambda(676109377, new SliderDefaults$.ExternalSyntheticLambda0(player3DAnimation, z, 2), composerImpl), composerImpl2, 48, 740);
                    composerImpl = composerImpl2;
                    f = f;
                    modifier = modifier;
                }
                composerImpl.end(false);
                composerImpl.end(true);
            }
            composerImpl.end(false);
            composerImpl.end(true);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$2$2$1$5$0$0$0$0$0(Player3DAnimation player3DAnimation, HapticFeedback hapticFeedback, CoroutineScope coroutineScope, MutableState mutableState, MutableState mutableState2, MutableState mutableState3) {
        String str;
        switch (WhenMappings.$EnumSwitchMapping$0[player3DAnimation.ordinal()]) {
            case CallbackBridge.GLFW_MOD_SHIFT /* 1 */:
                str = "¡Hola!";
                break;
            case CallbackBridge.GLFW_MOD_CONTROL /* 2 */:
                str = "¡Aplausos!";
                break;
            case 3:
                str = "¡Victoria!";
                break;
            case CallbackBridge.GLFW_MOD_ALT /* 4 */:
                str = "¡A bailar!";
                break;
            case SkinManager.MAX_SLOTS /* 5 */:
                str = "¡Zombi!";
                break;
            case 6:
                str = "Sigilo";
                break;
            case BuildConfig.PREPARED_RESOURCE_SCHEMA /* 7 */:
                str = "Caminar";
                break;
            case 8:
                str = null;
                break;
            default:
                StringsKt$.ExternalSyntheticBUOutline0.m$1();
                return null;
        }
        PlayPage$triggerAnimation(hapticFeedback, coroutineScope, mutableState, mutableState2, player3DAnimation, str);
        PlayPage$lambda$16(mutableState3, false);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$2$2$1$5$0$0$0$1(Player3DAnimation player3DAnimation, boolean z, Composer composer, int i) {
        long j;
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 3) != 2)) {
            BiasAlignment biasAlignment = Alignment.Companion.Center;
            FillElement fillElement = SizeKt.FillWholeMaxSize;
            MeasurePolicy measurePolicyMaybeCachedBoxMeasurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(biasAlignment, false);
            int iHashCode = Long.hashCode(composerImpl.compositeKeyHashCode);
            PersistentCompositionLocalHashMap persistentCompositionLocalHashMapCurrentCompositionLocalScope = composerImpl.currentCompositionLocalScope();
            Modifier modifierMaterializeModifier = AbsoluteAlignment.materializeModifier(composerImpl, fillElement);
            ComposeUiNode.Companion.getClass();
            LayoutNode.Companion.Constructor.1 r4 = ComposeUiNode.Companion.Constructor;
            composerImpl.startReusableNode();
            if (composerImpl.inserting) {
                composerImpl.createNode(r4);
            } else {
                composerImpl.useNode();
            }
            Updater.set-impl(composerImpl, measurePolicyMaybeCachedBoxMeasurePolicy, ComposeUiNode.Companion.SetMeasurePolicy);
            Updater.set-impl(composerImpl, persistentCompositionLocalHashMapCurrentCompositionLocalScope, ComposeUiNode.Companion.SetResolvedCompositionLocals);
            Updater.init-impl(composerImpl, Integer.valueOf(iHashCode), ComposeUiNode.Companion.SetCompositeKeyHash);
            Updater.reconcile-impl(composerImpl, ComposeUiNode.Companion.ApplyOnDeactivatedNodeAssertion);
            Updater.set-impl(composerImpl, modifierMaterializeModifier, ComposeUiNode.Companion.SetModifier);
            if (z) {
                composerImpl.startReplaceGroup(174043074);
                j = ((ColorScheme) composerImpl.consume(ColorSchemeKt.LocalColorScheme)).primary;
                composerImpl.end(false);
            } else {
                composerImpl.startReplaceGroup(174043886);
                composerImpl.end(false);
                j = Color.copy-wmQWz5c$default(0.9f, Color.White);
            }
            m281EmotePoseIcon3IgeMak(player3DAnimation, j, SizeKt.size-3ABfNKs(Modifier.Companion.$$INSTANCE, 22), composerImpl, 384, 0);
            composerImpl.end(true);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$2$3(boolean z, boolean z2, boolean z3, RowScope rowScope, Composer composer, int i) {
        String strStringResource;
        int i2;
        rowScope.getClass();
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 17) != 16)) {
            RowMeasurePolicy rowMeasurePolicy = RowKt.rowMeasurePolicy(Arrangement.spacedBy-0680j_4(8), Alignment.Companion.CenterVertically, composerImpl, 54);
            int iHashCode = Long.hashCode(composerImpl.compositeKeyHashCode);
            PersistentCompositionLocalHashMap persistentCompositionLocalHashMapCurrentCompositionLocalScope = composerImpl.currentCompositionLocalScope();
            Modifier.Companion companion = Modifier.Companion.$$INSTANCE;
            Modifier modifierMaterializeModifier = AbsoluteAlignment.materializeModifier(composerImpl, companion);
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
            if (z || z2) {
                composerImpl.startReplaceGroup(-1576359373);
                ProgressIndicatorKt.CircularProgressIndicator-4lLiAd8(SizeKt.size-3ABfNKs(companion, 20), ((ColorScheme) composerImpl.consume(ColorSchemeKt.LocalColorScheme)).onPrimary, 2, 0L, 0, 0.0f, composerImpl, 390, 56);
                composerImpl.end(false);
            } else {
                composerImpl.startReplaceGroup(-1576148418);
                IconKt.Icon-ww6aTOc(MathKt.painterResource(dev.obsidian.uikit.R.drawable.obsidian_06_icons_normal_play, composerImpl, 0), (String) null, SizeKt.size-3ABfNKs(companion, 22), 0L, composerImpl, 440, 8);
                composerImpl.end(false);
            }
            if (z3) {
                composerImpl.startReplaceGroup(-1575871402);
                if (z) {
                    composerImpl.startReplaceGroup(1473187116);
                    i2 = R.string.play_starting_game;
                } else {
                    composerImpl.startReplaceGroup(1473188682);
                    i2 = R.string.play_button_play;
                }
                strStringResource = WorkManagerImplExtKt.stringResource(i2, composerImpl);
                composerImpl.end(false);
                composerImpl.end(false);
            } else {
                composerImpl.startReplaceGroup(-1575729546);
                strStringResource = WorkManagerImplExtKt.stringResource(R.string.play_button_download, composerImpl);
                composerImpl.end(false);
            }
            TextKt.Text-Nvy7gAk(strStringResource, (Modifier) null, 0L, 0L, FontWeight.Black, (FontFamily) null, 0L, (TextDecoration) null, (TextAlign) null, 0L, 0, false, 0, 0, (Function1) null, ((Typography) composerImpl.consume(TypographyKt.LocalTypography)).titleMedium, composerImpl, 1572864, 0, 131006);
            composerImpl.end(true);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$2$4$0$0(MutableState mutableState) {
        PlayPage$lambda$13(mutableState, true);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$35$2$2$4$1$0(SharedPreferences sharedPreferences, MutableState mutableState, boolean z) {
        PlayPage$lambda$10(mutableState, z);
        sharedPreferences.edit().putBoolean(GamePrewarm.PREFERENCE, z).apply();
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$36$0(MutableState mutableState) {
        PlayPage$lambda$13(mutableState, false);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$37(MutableState mutableState, Composer composer, int i) {
        ComposerImpl composerImpl = (ComposerImpl) composer;
        if (composerImpl.shouldExecute(i & 1, (i & 3) != 2)) {
            Object objRememberedValue = composerImpl.rememberedValue();
            if (objRememberedValue == Composer.Companion.Empty) {
                objRememberedValue = new PlayPageKt$$ExternalSyntheticLambda14(mutableState, 7);
                composerImpl.updateRememberedValue(objRememberedValue);
            }
            ButtonKt.TextButton((Function0) objRememberedValue, (Modifier) null, false, (Shape) null, (ButtonColors) null, (PaddingValues) null, ComposableSingletons$PlayPageKt.INSTANCE.m153getLambda$1784507921$app(), composerImpl, 805306374);
        } else {
            composerImpl.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$37$0$0(MutableState mutableState) {
        PlayPage$lambda$13(mutableState, false);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit PlayPage$lambda$38(boolean z, boolean z2, String str, boolean z3, Function0 function0, boolean z4, int i, Function0 function02, Function0 function03, String str2, String str3, String str4, OfflineProfiles offlineProfiles, boolean z5, boolean z6, Function1 function1, Function1 function12, Function1 function13, Function0 function04, boolean z7, Function0 function05, Function0 function06, Function0 function07, String str5, boolean z8, int i2, boolean z9, DynamicLandscapeConfig dynamicLandscapeConfig, LandscapeClockState landscapeClockState, ParallaxMotionState parallaxMotionState, int i3, int i4, int i5, int i6, Composer composer, int i7) {
        PlayPage(z, z2, str, z3, function0, z4, i, function02, function03, str2, str3, str4, offlineProfiles, z5, z6, function1, function12, function13, function04, z7, function05, function06, function07, str5, z8, i2, z9, dynamicLandscapeConfig, landscapeClockState, parallaxMotionState, composer, Updater.updateChangedFlags(i3 | 1), Updater.updateChangedFlags(i4), Updater.updateChangedFlags(i5), i6);
        return Unit.INSTANCE;
    }

    private static final boolean PlayPage$lambda$9(MutableState mutableState) {
        return ((Boolean) mutableState.getValue()).booleanValue();
    }

    private static final void PlayPage$triggerAnimation(HapticFeedback hapticFeedback, CoroutineScope coroutineScope, MutableState mutableState, MutableState mutableState2, Player3DAnimation player3DAnimation, String str) {
        mutableState.setValue(player3DAnimation);
        hapticFeedback.performHapticFeedback-CdsT49E(0);
        if (str != null) {
            mutableState2.setValue(str);
            JobKt.launch$default(coroutineScope, (CoroutineContext) null, (CoroutineStart) null, new PlayPageKt$PlayPage$triggerAnimation$1(mutableState2, null), 3);
        }
    }

    public static /* synthetic */ void PlayPage$triggerAnimation$default(HapticFeedback hapticFeedback, CoroutineScope coroutineScope, MutableState mutableState, MutableState mutableState2, Player3DAnimation player3DAnimation, String str, int i, Object obj) {
        if ((i & 32) != 0) {
            str = null;
        }
        PlayPage$triggerAnimation(hapticFeedback, coroutineScope, mutableState, mutableState2, player3DAnimation, str);
    }
}
