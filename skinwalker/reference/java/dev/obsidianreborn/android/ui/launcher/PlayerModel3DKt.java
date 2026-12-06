package dev.obsidianreborn.android.ui.launcher;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableFloatState;
import androidx.compose.runtime.ParcelableSnapshotMutableFloatState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.Updater;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.AndroidCanvas_androidKt;
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.RulerKt;
import androidx.compose.ui.node.LayoutNodeDrawScope;
import dev.obsidianreborn.android.BuildConfig;
import dev.obsidianreborn.android.storage.SkinManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt__MutableCollectionsJVMKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt$;
import org.lwjgl.glfw.CallbackBridge;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/1.dex */
public final class PlayerModel3DKt {
    private static final float AMBIENT_B = 0.2f;
    private static final float AMBIENT_G = 0.28f;
    private static final float AMBIENT_R = 0.35f;
    private static final float GROUND_TILT = 0.32f;
    private static final float GROUND_Y = 16.0f;
    private static final float LIGHT_B = 0.38f;
    private static final float LIGHT_G = 0.75f;
    private static final float LIGHT_R = 1.2f;
    private static final float SHADOW_ALPHA = 0.62f;
    private static final int SHADOW_COLOR = -15069396;
    private static final float SHADOW_DIR_X = 0.45f;
    private static final float SHADOW_DIR_Y = 0.6f;
    private static final float SHADOW_DIR_Z = -0.66f;
    private static final float SKY_B = 0.92f;
    private static final float SKY_G = 0.58f;
    private static final float SKY_R = 0.62f;
    private static final float SUN_TO_X = -0.62f;
    private static final float SUN_TO_Y = -0.38f;
    private static final float SUN_TO_Z = 0.69f;

    /* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
    public static final /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[Player3DAnimation.values().length];
            try {
                iArr[Player3DAnimation.IDLE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[Player3DAnimation.WAVE.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[Player3DAnimation.CLAP.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[Player3DAnimation.CHEER.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                iArr[Player3DAnimation.DANCE.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                iArr[Player3DAnimation.ZOMBIE.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                iArr[Player3DAnimation.SNEAK.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                iArr[Player3DAnimation.WALK.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:167:0x02c3  */
    /* JADX WARN: Removed duplicated region for block: B:170:0x02d3  */
    /* JADX WARN: Removed duplicated region for block: B:172:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:23:0x0040  */
    /* JADX WARN: Removed duplicated region for block: B:25:0x0045  */
    /* JADX WARN: Removed duplicated region for block: B:34:0x005b  */
    /* JADX WARN: Removed duplicated region for block: B:35:0x005e  */
    /* JADX WARN: Removed duplicated region for block: B:47:0x007a  */
    /* JADX WARN: Removed duplicated region for block: B:49:0x007f  */
    /* JADX WARN: Removed duplicated region for block: B:58:0x0097  */
    /* JADX WARN: Removed duplicated region for block: B:59:0x009c  */
    /* JADX WARN: Removed duplicated region for block: B:68:0x00b5  */
    /* JADX WARN: Removed duplicated region for block: B:69:0x00ba  */
    /* JADX WARN: Removed duplicated region for block: B:78:0x00da  */
    /* JADX WARN: Removed duplicated region for block: B:79:0x00dc  */
    /* JADX WARN: Removed duplicated region for block: B:82:0x00e5  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public static final void Minecraft3DPlayer(final android.graphics.Bitmap r30, androidx.compose.ui.Modifier r31, boolean r32, dev.obsidianreborn.android.ui.launcher.Player3DAnimation r33, dev.obsidianreborn.android.ui.launcher.PlayerLookTarget r34, boolean r35, kotlin.jvm.functions.Function0 r36, androidx.compose.runtime.Composer r37, final int r38, final int r39) {
        /*
            Method dump skipped, instruction units count: 735
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: dev.obsidianreborn.android.ui.launcher.PlayerModel3DKt.Minecraft3DPlayer(android.graphics.Bitmap, androidx.compose.ui.Modifier, boolean, dev.obsidianreborn.android.ui.launcher.Player3DAnimation, dev.obsidianreborn.android.ui.launcher.PlayerLookTarget, boolean, kotlin.jvm.functions.Function0, androidx.compose.runtime.Composer, int, int):void");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit Minecraft3DPlayer$lambda$12$0(Rect[] rectArr, LayoutCoordinates layoutCoordinates) {
        layoutCoordinates.getClass();
        rectArr[0] = RulerKt.findRootCoordinates(layoutCoordinates).localBoundingBoxOf(layoutCoordinates, true);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit Minecraft3DPlayer$lambda$15$0(PlayerMotion playerMotion, ModelPart3D modelPart3D, Player3DAnimation player3DAnimation, ShadowBuffers shadowBuffers, Bitmap bitmap, Paint paint, MutableFloatState mutableFloatState, ContentDrawScope contentDrawScope) {
        contentDrawScope.getClass();
        LayoutNodeDrawScope layoutNodeDrawScope = (LayoutNodeDrawScope) contentDrawScope;
        layoutNodeDrawScope.drawContent();
        CanvasDrawScope canvasDrawScope = layoutNodeDrawScope.canvasDrawScope;
        Canvas nativeCanvas = AndroidCanvas_androidKt.getNativeCanvas(canvasDrawScope.drawContext.getCanvas());
        float fIntBitsToFloat = Float.intBitsToFloat((int) (canvasDrawScope.getSize-NH-jbRc() >> 32));
        float fIntBitsToFloat2 = Float.intBitsToFloat((int) (canvasDrawScope.getSize-NH-jbRc() & 4294967295L));
        Unit unit = Unit.INSTANCE;
        if (fIntBitsToFloat > 0.0f && fIntBitsToFloat2 > 0.0f) {
            ArrayList arrayList = new ArrayList();
            Mat4 mat4 = new Mat4();
            mat4.rotateEulerZYX(0.0f, (float) Math.toRadians(playerMotion.getBodyYaw()), 0.0f);
            float fMinecraft3DPlayer$lambda$5 = Minecraft3DPlayer$lambda$5(mutableFloatState);
            renderPartRecursive(modelPart3D, mat4, fMinecraft3DPlayer$lambda$5, player3DAnimation, (fIntBitsToFloat2 * 0.72f) / 32.0f, fIntBitsToFloat / 2.0f, fIntBitsToFloat2 / 2.0f, arrayList, (float) Math.toRadians(playerMotion.getHeadYaw()), (float) Math.toRadians(playerMotion.getHeadPitch()));
            drawSelfShadow(nativeCanvas, arrayList, shadowBuffers);
            char c = 1;
            if (arrayList.size() > 1) {
                CollectionsKt__MutableCollectionsJVMKt.sortWith(arrayList, new Comparator() { // from class: dev.obsidianreborn.android.ui.launcher.PlayerModel3DKt$Minecraft3DPlayer$lambda$15$0$$inlined$sortByDescending$1
                    /* JADX WARN: Multi-variable type inference failed */
                    @Override // java.util.Comparator
                    public final int compare(T t, T t2) {
                        return ResultKt.compareValues(Float.valueOf(((ProjectedQuad) t2).getDepth()), Float.valueOf(((ProjectedQuad) t).getDepth()));
                    }
                });
            }
            char c2 = 6;
            short[] sArr = {0, 1, 2, 0, 2, 3};
            float width = bitmap.getWidth();
            float height = bitmap.getHeight();
            int size = arrayList.size();
            int i = 0;
            while (i < size) {
                int i2 = i + 1;
                ProjectedQuad projectedQuad = (ProjectedQuad) arrayList.get(i);
                if (projectedQuad.isFrontFacing()) {
                    float x0 = projectedQuad.getX0();
                    float y0 = projectedQuad.getY0();
                    float x1 = projectedQuad.getX1();
                    float y1 = projectedQuad.getY1();
                    float x2 = projectedQuad.getX2();
                    float y2 = projectedQuad.getY2();
                    float x3 = projectedQuad.getX3();
                    float y3 = projectedQuad.getY3();
                    char c3 = c2;
                    float f = height;
                    float[] fArr = new float[8];
                    fArr[0] = x0;
                    fArr[c] = y0;
                    fArr[2] = x1;
                    fArr[3] = y1;
                    fArr[4] = x2;
                    fArr[5] = y2;
                    fArr[c3] = x3;
                    fArr[7] = y3;
                    float u0 = projectedQuad.getU0() * width;
                    float v0 = projectedQuad.getV0() * f;
                    float u1 = projectedQuad.getU1() * width;
                    float v1 = projectedQuad.getV1() * f;
                    float u2 = projectedQuad.getU2() * width;
                    float v2 = projectedQuad.getV2() * f;
                    float u3 = projectedQuad.getU3() * width;
                    float v3 = projectedQuad.getV3() * f;
                    float[] fArr2 = new float[8];
                    fArr2[0] = u0;
                    fArr2[c] = v0;
                    fArr2[2] = u1;
                    fArr2[3] = v1;
                    fArr2[4] = u2;
                    fArr2[5] = v2;
                    fArr2[c3] = u3;
                    fArr2[7] = v3;
                    nativeCanvas.drawVertices(Canvas.VertexMode.TRIANGLES, 8, fArr, 0, fArr2, 0, new int[]{projectedQuad.getLightingColor(), projectedQuad.getLightingColor(), projectedQuad.getLightingColor(), projectedQuad.getLightingColor()}, 0, sArr, 0, 6, paint);
                    width = width;
                    i = i2;
                    size = size;
                    c = c;
                    height = f;
                    c2 = c3;
                } else {
                    i = i2;
                }
            }
        }
        return unit;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final Unit Minecraft3DPlayer$lambda$16(Bitmap bitmap, Modifier modifier, boolean z, Player3DAnimation player3DAnimation, PlayerLookTarget playerLookTarget, boolean z2, Function0 function0, int i, int i2, Composer composer, int i3) {
        Minecraft3DPlayer(bitmap, modifier, z, player3DAnimation, playerLookTarget, z2, function0, composer, Updater.updateChangedFlags(i | 1), i2);
        return Unit.INSTANCE;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final float Minecraft3DPlayer$lambda$5(MutableFloatState mutableFloatState) {
        return ((ParcelableSnapshotMutableFloatState) mutableFloatState).getFloatValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void Minecraft3DPlayer$lambda$6(MutableFloatState mutableFloatState, float f) {
        ((ParcelableSnapshotMutableFloatState) mutableFloatState).setFloatValue(f);
    }

    private static final boolean Minecraft3DPlayer$lambda$7(State state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final int Minecraft3DPlayer$lambda$8(State state) {
        return ((Number) state.getValue()).intValue();
    }

    private static final void drawSelfShadow(Canvas canvas, List<ProjectedQuad> list, ShadowBuffers shadowBuffers) {
        Iterator<ProjectedQuad> it = list.iterator();
        int i = 0;
        while (it.hasNext()) {
            if (it.next().getShadow() != null) {
                i++;
            }
        }
        if (i == 0) {
            return;
        }
        int i2 = i * 6;
        if (shadowBuffers.getColors().length < i2) {
            shadowBuffers.setVerts(new float[i * 12]);
            shadowBuffers.setColors(new int[i2]);
        }
        Iterator<ProjectedQuad> it2 = list.iterator();
        float f = -3.4028235E38f;
        int i3 = 0;
        float f2 = Float.MAX_VALUE;
        float f3 = Float.MAX_VALUE;
        float f4 = -3.4028235E38f;
        while (it2.hasNext()) {
            float[] shadow = it2.next().getShadow();
            if (shadow != null) {
                int[] iArr = {0, 1, 2, 0, 2, 3};
                for (int i4 = 0; i4 < 6; i4++) {
                    int i5 = iArr[i4] * 2;
                    float f5 = shadow[i5];
                    float f6 = shadow[i5 + 1];
                    int i6 = i3 + 1;
                    shadowBuffers.getVerts()[i3] = f5;
                    i3 += 2;
                    shadowBuffers.getVerts()[i6] = f6;
                    if (f5 < f2) {
                        f2 = f5;
                    }
                    if (f5 > f) {
                        f = f5;
                    }
                    if (f6 < f3) {
                        f3 = f6;
                    }
                    if (f6 > f4) {
                        f4 = f6;
                    }
                }
            }
        }
        Arrays.fill(shadowBuffers.getColors(), 0, i2, SHADOW_COLOR);
        if (f - f2 < 1.0f || f4 - f3 < 0.5f) {
            return;
        }
        float f7 = f2 - 2.0f;
        float f8 = f3 - 2.0f;
        float f9 = f + 2.0f;
        float f10 = f4 + 2.0f;
        int iSaveLayer = canvas.saveLayer(f7, f8, f9, f10, shadowBuffers.getLayerPaint());
        canvas.drawVertices(Canvas.VertexMode.TRIANGLES, i * 12, shadowBuffers.getVerts(), 0, null, 0, shadowBuffers.getColors(), 0, null, 0, 0, shadowBuffers.getVertexPaint());
        shadowBuffers.getFadePaint().setShader(new LinearGradient(f7, f8, f9, f10, new int[]{-16777216, -1728053248, 570425344}, new float[]{0.0f, SHADOW_DIR_X, 1.0f}, Shader.TileMode.CLAMP));
        canvas.drawRect(f7, f8, f9, f10, shadowBuffers.getFadePaint());
        canvas.restoreToCount(iSaveLayer);
    }

    /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
    private static final PoseTransform getPartAnimationTransform(String str, float f, Player3DAnimation player3DAnimation) {
        switch (WhenMappings.$EnumSwitchMapping$0[player3DAnimation.ordinal()]) {
            case CallbackBridge.GLFW_MOD_SHIFT /* 1 */:
                switch (str.hashCode()) {
                    case -1568801351:
                        if (str.equals("right_arm")) {
                            return new PoseTransform(((float) Math.sin(1.34f * f)) * 0.04f, 0.0f, (((float) Math.cos(f * 1.8f)) * 0.04f) + 0.06f, 0.0f, 0.0f, 0.0f, 58, null);
                        }
                        break;
                    case 3029410:
                        if (str.equals("body")) {
                            return new PoseTransform(((float) Math.sin(f * 1.6f)) * 0.015f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 62, null);
                        }
                        break;
                    case 3198432:
                        if (str.equals("head")) {
                            return new PoseTransform(0.03f * ((float) Math.cos(f * 0.8f)), 0.05f * ((float) Math.sin(SHADOW_DIR_X * f)), 0.0f, 0.0f, 0.0f, 0.0f, 60, null);
                        }
                        break;
                    case 1718742564:
                        if (str.equals("left_arm")) {
                            return new PoseTransform((-((float) Math.sin(1.34f * f))) * 0.04f, 0.0f, ((-((float) Math.cos(f * 1.8f))) * 0.04f) - 0.06f, 0.0f, 0.0f, 0.0f, 58, null);
                        }
                        break;
                }
                return new PoseTransform(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 63, null);
            case CallbackBridge.GLFW_MOD_CONTROL /* 2 */:
                int iHashCode = str.hashCode();
                if (iHashCode != -1568801351) {
                    if (iHashCode != 3198432) {
                        if (iHashCode == 1718742564 && str.equals("left_arm")) {
                            return new PoseTransform(0.03f * ((float) Math.sin(LIGHT_R * f)), 0.0f, -0.06f, 0.0f, 0.0f, 0.0f, 58, null);
                        }
                    } else if (str.equals("head")) {
                        return new PoseTransform(-0.04f, 0.0f, -0.08f, 0.0f, 0.0f, 0.0f, 58, null);
                    }
                } else if (str.equals("right_arm")) {
                    return new PoseTransform(-1.95f, -0.22f, (((float) Math.sin(5.5f * f)) * 0.32f) - 0.45f, 0.0f, 0.0f, 0.0f, 56, null);
                }
                return new PoseTransform(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 63, null);
            case 3:
                float fAbs = Math.abs((float) Math.sin(6.5f * f)) * 0.22f;
                int iHashCode2 = str.hashCode();
                if (iHashCode2 != -1568801351) {
                    if (iHashCode2 != 3198432) {
                        if (iHashCode2 == 1718742564 && str.equals("left_arm")) {
                            return new PoseTransform(-1.15f, SHADOW_DIR_X - fAbs, 0.12f, 0.0f, 0.0f, 0.0f, 56, null);
                        }
                    } else if (str.equals("head")) {
                        return new PoseTransform(0.08f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 62, null);
                    }
                } else if (str.equals("right_arm")) {
                    return new PoseTransform(-1.15f, fAbs - 0.45f, -0.12f, 0.0f, 0.0f, 0.0f, 56, null);
                }
                return new PoseTransform(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 63, null);
            case CallbackBridge.GLFW_MOD_ALT /* 4 */:
                double d = 6.0f * f;
                float f2 = (-Math.abs((float) Math.sin(d))) * 1.8f;
                switch (str.hashCode()) {
                    case -1568801351:
                        if (str.equals("right_arm")) {
                            return new PoseTransform(-2.5f, 0.0f, (((float) Math.sin(d)) * 0.14f) - 0.32f, 0.0f, 0.0f, 0.0f, 58, null);
                        }
                        break;
                    case 3198432:
                        if (str.equals("head")) {
                            return new PoseTransform(-0.2f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 62, null);
                        }
                        break;
                    case 3506402:
                        if (str.equals("root")) {
                            return new PoseTransform(0.0f, 0.0f, 0.0f, 0.0f, f2, 0.0f, 47, null);
                        }
                        break;
                    case 1718742564:
                        if (str.equals("left_arm")) {
                            return new PoseTransform(-2.5f, 0.0f, 0.32f - (((float) Math.sin(d)) * 0.14f), 0.0f, 0.0f, 0.0f, 58, null);
                        }
                        break;
                }
                return new PoseTransform(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 63, null);
            case SkinManager.MAX_SLOTS /* 5 */:
                double d2 = f * 4.8f;
                float fSin = ((float) Math.sin(d2)) * 0.12f;
                float fSin2 = ((float) Math.sin(d2)) * 0.18f;
                switch (str.hashCode()) {
                    case -1568801351:
                        if (str.equals("right_arm")) {
                            return new PoseTransform(((float) Math.cos(d2)) * AMBIENT_R, 0.0f, (((float) Math.sin(d2)) * 0.18f) + AMBIENT_R, 0.0f, 0.0f, 0.0f, 58, null);
                        }
                        break;
                    case -1568791189:
                        if (str.equals("right_leg")) {
                            return new PoseTransform(fSin2, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 62, null);
                        }
                        break;
                    case 3198432:
                        if (str.equals("head")) {
                            return new PoseTransform(Math.abs((float) Math.sin(d2)) * 0.06f, ((float) Math.sin(2.4f * f)) * 0.14f, 0.0f, 0.0f, 0.0f, 0.0f, 60, null);
                        }
                        break;
                    case 3506402:
                        if (str.equals("root")) {
                            return new PoseTransform(0.0f, 0.0f, fSin * 0.8f, fSin * 1.4f, 0.0f, 0.0f, 51, null);
                        }
                        break;
                    case 1718742564:
                        if (str.equals("left_arm")) {
                            return new PoseTransform((-((float) Math.cos(d2))) * AMBIENT_R, 0.0f, (-0.35f) - (((float) Math.sin(d2)) * 0.18f), 0.0f, 0.0f, 0.0f, 58, null);
                        }
                        break;
                    case 1718752726:
                        if (str.equals("left_leg")) {
                            return new PoseTransform(-fSin2, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 62, null);
                        }
                        break;
                }
                return new PoseTransform(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 63, null);
            case 6:
                int iHashCode3 = str.hashCode();
                if (iHashCode3 != -1568801351) {
                    if (iHashCode3 != 3198432) {
                        if (iHashCode3 == 1718742564 && str.equals("left_arm")) {
                            return new PoseTransform((((float) Math.sin(f * 1.6f)) * 0.04f) - 1.57f, 0.08f, 0.0f, 0.0f, 0.0f, 0.0f, 60, null);
                        }
                    } else if (str.equals("head")) {
                        return new PoseTransform(0.12f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 62, null);
                    }
                } else if (str.equals("right_arm")) {
                    return new PoseTransform((((float) Math.sin(f * 1.6f)) * 0.04f) - 1.57f, -0.08f, 0.0f, 0.0f, 0.0f, 0.0f, 60, null);
                }
                return new PoseTransform(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 63, null);
            case BuildConfig.PREPARED_RESOURCE_SCHEMA /* 7 */:
                switch (str.hashCode()) {
                    case -1568801351:
                        if (str.equals("right_arm")) {
                            return new PoseTransform(0.4f, 0.0f, 0.0f, 0.0f, 2.0f, 0.0f, 46, null);
                        }
                        break;
                    case -1568791189:
                        if (str.equals("right_leg")) {
                            return new PoseTransform(-0.05f, 0.0f, 0.0f, 0.0f, 0.0f, 2.5f, 30, null);
                        }
                        break;
                    case 3029410:
                        if (str.equals("body")) {
                            return new PoseTransform(0.5f, 0.0f, 0.0f, 0.0f, 2.0f, 0.0f, 46, null);
                        }
                        break;
                    case 3198432:
                        if (str.equals("head")) {
                            return new PoseTransform(0.0f, 0.0f, 0.0f, 0.0f, 2.6f, 0.0f, 46, null);
                        }
                        break;
                    case 1718742564:
                        if (str.equals("left_arm")) {
                            return new PoseTransform(0.4f, 0.0f, 0.0f, 0.0f, 2.0f, 0.0f, 46, null);
                        }
                        break;
                    case 1718752726:
                        if (str.equals("left_leg")) {
                            return new PoseTransform(-0.05f, 0.0f, 0.0f, 0.0f, 0.0f, 2.5f, 30, null);
                        }
                        break;
                }
                return new PoseTransform(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 63, null);
            case 8:
                float f3 = f * 4.8f;
                switch (str.hashCode()) {
                    case -1568801351:
                        if (str.equals("right_arm")) {
                            return new PoseTransform(((float) Math.cos(f3)) * 0.65f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 62, null);
                        }
                        break;
                    case -1568791189:
                        if (str.equals("right_leg")) {
                            return new PoseTransform((-((float) Math.cos(f3))) * 0.7f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 62, null);
                        }
                        break;
                    case 3198432:
                        if (str.equals("head")) {
                            return new PoseTransform(0.0f, ((float) Math.sin(f3 * 0.5f)) * 0.04f, 0.0f, 0.0f, 0.0f, 0.0f, 61, null);
                        }
                        break;
                    case 3506402:
                        if (str.equals("root")) {
                            return new PoseTransform(0.0f, 0.0f, 0.0f, 0.0f, Math.abs((float) Math.sin(f3)) * AMBIENT_R, 0.0f, 47, null);
                        }
                        break;
                    case 1718742564:
                        if (str.equals("left_arm")) {
                            return new PoseTransform((-((float) Math.cos(f3))) * 0.65f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 62, null);
                        }
                        break;
                    case 1718752726:
                        if (str.equals("left_leg")) {
                            return new PoseTransform(((float) Math.cos(f3)) * 0.7f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 62, null);
                        }
                        break;
                }
                return new PoseTransform(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 63, null);
            default:
                StringsKt$.ExternalSyntheticBUOutline0.m$1();
                return null;
        }
    }

    private static final void renderPartRecursive(ModelPart3D modelPart3D, Mat4 mat4, float f, Player3DAnimation player3DAnimation, float f2, float f3, float f4, List<ProjectedQuad> list, float f5, float f6) {
        float[] fArr;
        Mat4 mat4Clone = mat4.clone();
        float f7 = f;
        Player3DAnimation player3DAnimation2 = player3DAnimation;
        PoseTransform partAnimationTransform = getPartAnimationTransform(modelPart3D.getName(), f7, player3DAnimation2);
        mat4Clone.translate(partAnimationTransform.getTx() + modelPart3D.getPivotX(), partAnimationTransform.getTy() + (Intrinsics.areEqual(modelPart3D.getName(), "root") ? -8.0f : modelPart3D.getPivotY()), partAnimationTransform.getTz() + modelPart3D.getPivotZ());
        boolean zContains = TuplesKt.listOf(new String[]{"right_arm", "left_arm", "right_sleeve", "left_sleeve"}).contains(modelPart3D.getName());
        boolean zAreEqual = Intrinsics.areEqual(modelPart3D.getName(), "head");
        float rx = partAnimationTransform.getRx() + (zAreEqual ? f6 : 0.0f);
        float ry = partAnimationTransform.getRy() + (zAreEqual ? f5 : 0.0f);
        if (rx != 0.0f || ry != 0.0f || partAnimationTransform.getRz() != 0.0f) {
            if (zContains) {
                mat4Clone.translate(0.0f, -2.0f, 0.0f);
                mat4Clone.rotateEulerZYX(partAnimationTransform.getRz(), ry, rx);
                mat4Clone.translate(0.0f, 2.0f, 0.0f);
            } else {
                mat4Clone.rotateEulerZYX(partAnimationTransform.getRz(), ry, rx);
            }
        }
        float[] fArr2 = new float[3];
        float[] fArr3 = new float[3];
        float[] fArr4 = new float[3];
        float[] fArr5 = new float[3];
        for (Quad3D quad3D : modelPart3D.getQuads()) {
            Mat4.transformPoint$default(mat4Clone, quad3D.getV0().getX(), quad3D.getV0().getY(), quad3D.getV0().getZ(), fArr2, 0, 16, null);
            float[] fArr6 = fArr3;
            float[] fArr7 = fArr2;
            Mat4.transformPoint$default(mat4Clone, quad3D.getV1().getX(), quad3D.getV1().getY(), quad3D.getV1().getZ(), fArr6, 0, 16, null);
            float[] fArr8 = fArr4;
            Mat4.transformPoint$default(mat4Clone, quad3D.getV2().getX(), quad3D.getV2().getY(), quad3D.getV2().getZ(), fArr8, 0, 16, null);
            float[] fArr9 = fArr5;
            Mat4.transformPoint$default(mat4Clone, quad3D.getV3().getX(), quad3D.getV3().getY(), quad3D.getV3().getZ(), fArr9, 0, 16, null);
            float f8 = fArr6[0];
            float f9 = fArr7[0];
            float f10 = f8 - f9;
            float f11 = fArr6[1];
            float f12 = fArr7[1];
            float f13 = f11 - f12;
            float f14 = fArr6[2];
            float f15 = fArr7[2];
            float f16 = f14 - f15;
            float f17 = fArr8[0] - f9;
            float f18 = fArr8[1] - f12;
            float f19 = fArr8[2] - f15;
            float f20 = (f13 * f19) - (f16 * f18);
            float f21 = (f16 * f17) - (f19 * f10);
            float f22 = (f10 * f18) - (f13 * f17);
            float fSqrt = (float) Math.sqrt((f22 * f22) + (f21 * f21) + (f20 * f20));
            if (fSqrt > 1.0E-4f) {
                f20 /= fSqrt;
                f21 /= fSqrt;
                f22 /= fSqrt;
            }
            float fMax = Math.max(0.0f, (SUN_TO_Z * f22) + (SUN_TO_Y * f21) + (SUN_TO_X * f20));
            float fMax2 = (Math.max(0.0f, ((f20 * 0.18f) - (f21 * 0.55f)) - (f22 * 0.82f)) * SHADOW_DIR_X) + 0.25f;
            float fCoerceIn = ResultKt.coerceIn((LIGHT_R * fMax * 0.8f) + (0.62f * fMax2) + AMBIENT_R, 0.0f, 1.0f);
            float fCoerceIn2 = ResultKt.coerceIn((LIGHT_G * fMax * 0.8f) + (SKY_G * fMax2) + AMBIENT_G, 0.0f, 1.0f);
            float fCoerceIn3 = ResultKt.coerceIn((fMax * LIGHT_B * 0.8f) + (fMax2 * SKY_B) + AMBIENT_B, 0.0f, 1.0f);
            float f23 = 255;
            int i = (((int) (fCoerceIn * f23)) << 16) | (-16777216) | (((int) (fCoerceIn2 * f23)) << 8) | ((int) (f23 * fCoerceIn3));
            float f24 = fArr7[2] + 80.0f;
            float f25 = fArr6[2] + 80.0f;
            float f26 = fArr8[2] + 80.0f;
            float f27 = fArr9[2] + 80.0f;
            float fCoerceIn4 = ResultKt.coerceIn(80.0f / f24, 0.5f, 2.0f);
            float fCoerceIn5 = ResultKt.coerceIn(80.0f / f25, 0.5f, 2.0f);
            float fCoerceIn6 = ResultKt.coerceIn(80.0f / f26, 0.5f, 2.0f);
            float fCoerceIn7 = ResultKt.coerceIn(80.0f / f27, 0.5f, 2.0f);
            float f28 = (fArr7[0] * f2 * fCoerceIn4) + f3;
            float f29 = (fArr7[1] * f2 * fCoerceIn4) + f4;
            float f30 = (fArr6[0] * f2 * fCoerceIn5) + f3;
            float f31 = (fArr6[1] * f2 * fCoerceIn5) + f4;
            float f32 = (fArr8[0] * f2 * fCoerceIn6) + f3;
            float f33 = (fArr8[1] * f2 * fCoerceIn6) + f4;
            float f34 = (fArr9[0] * f2 * fCoerceIn7) + f3;
            float f35 = (fArr9[1] * f2 * fCoerceIn7) + f4;
            boolean z = ((f33 - f29) * (f30 - f28)) - ((f32 - f28) * (f31 - f29)) < 0.0f;
            if (quad3D.isOverlay()) {
                fArr = null;
            } else {
                float f36 = (f2 * GROUND_Y) + f4;
                float[] fArr10 = new float[8];
                float[][] fArr11 = {fArr7, fArr6, fArr8, fArr9};
                for (int i2 = 0; i2 < 4; i2++) {
                    float[] fArr12 = fArr11[i2];
                    float f37 = (GROUND_Y - fArr12[1]) / SHADOW_DIR_Y;
                    if (f37 < 0.0f) {
                        f37 = 0.0f;
                    }
                    float f38 = (f37 * SHADOW_DIR_X) + fArr12[0];
                    float f39 = (f37 * SHADOW_DIR_Z) + fArr12[2];
                    int i3 = i2 * 2;
                    fArr10[i3] = (f38 * f2) + f3;
                    fArr10[i3 + 1] = f36 - ((f39 * f2) * 0.32f);
                }
                fArr = fArr10;
            }
            float f40 = (((fArr7[2] + fArr6[2]) + fArr8[2]) + fArr9[2]) / 4.0f;
            if (quad3D.isOverlay()) {
                f40 -= 0.08f;
            }
            list.add(new ProjectedQuad(f28, f29, f30, f31, f32, f33, f34, f35, quad3D.getV0().getU(), quad3D.getV0().getV(), quad3D.getV1().getU(), quad3D.getV1().getV(), quad3D.getV2().getU(), quad3D.getV2().getV(), quad3D.getV3().getU(), quad3D.getV3().getV(), f40, z, quad3D.isOverlay(), i, fArr));
            fArr5 = fArr9;
            fArr2 = fArr7;
            fArr3 = fArr6;
            fArr4 = fArr8;
        }
        List<ProjectedQuad> list2 = list;
        Iterator<ModelPart3D> it = modelPart3D.getChildren().iterator();
        while (it.hasNext()) {
            Mat4 mat42 = mat4Clone;
            renderPartRecursive(it.next(), mat42, f7, player3DAnimation2, f2, f3, f4, list2, f5, f6);
            f7 = f;
            player3DAnimation2 = player3DAnimation;
            list2 = list;
            mat4Clone = mat42;
        }
    }

    public static /* synthetic */ void renderPartRecursive$default(ModelPart3D modelPart3D, Mat4 mat4, float f, Player3DAnimation player3DAnimation, float f2, float f3, float f4, List list, float f5, float f6, int i, Object obj) {
        if ((i & 256) != 0) {
            f5 = 0.0f;
        }
        if ((i & 512) != 0) {
            f6 = 0.0f;
        }
        renderPartRecursive(modelPart3D, mat4, f, player3DAnimation, f2, f3, f4, list, f5, f6);
    }
}
