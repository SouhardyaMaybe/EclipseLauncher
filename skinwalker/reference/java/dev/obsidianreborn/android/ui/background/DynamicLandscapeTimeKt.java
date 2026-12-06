package dev.obsidianreborn.android.ui.background;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.PowerManager;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerImpl;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.NeverEqualPolicy;
import androidx.compose.runtime.State;
import androidx.compose.runtime.Updater;
import androidx.compose.ui.platform.AndroidCompositionLocals_androidKt;
import androidx.core.content.ContextCompat;
import androidx.work.impl.model.WorkTagDao_Impl$;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/1.dex */
public final class DynamicLandscapeTimeKt {
    public static final int backgroundFps(boolean z) {
        return z ? 30 : 60;
    }

    public static final LandscapeClockState rememberLandscapeClock(DynamicLandscapeConfig dynamicLandscapeConfig, boolean z, Composer composer, int i, int i2) {
        DynamicLandscapeConfig dynamicLandscapeConfig2 = (i2 & 1) != 0 ? new DynamicLandscapeConfig(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, null, 0.0f, null, 0.0f, null, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, -1, 255, null) : dynamicLandscapeConfig;
        boolean z2 = true;
        boolean z3 = (i2 & 2) != 0 ? true : z;
        boolean z4 = (((i & 14) ^ 6) > 4 && ((ComposerImpl) composer).changed(dynamicLandscapeConfig2)) || (i & 6) == 4;
        ComposerImpl composerImpl = (ComposerImpl) composer;
        Object objRememberedValue = composerImpl.rememberedValue();
        Object obj = Composer.Companion.Empty;
        if (z4 || objRememberedValue == obj) {
            objRememberedValue = new LandscapeClockState(dynamicLandscapeConfig2);
            composerImpl.updateRememberedValue(objRememberedValue);
        }
        LandscapeClockState landscapeClockState = (LandscapeClockState) objRememberedValue;
        MutableState mutableStateRememberUpdatedState = Updater.rememberUpdatedState(Integer.valueOf(backgroundFps(rememberLandscapeClock$lambda$1(rememberPowerSaveMode(composerImpl, 0)))), composerImpl);
        Boolean boolValueOf = Boolean.valueOf(z3);
        if ((((i & 112) ^ 48) <= 32 || !composerImpl.changed(z3)) && (i & 48) != 32) {
            z2 = false;
        }
        boolean zChanged = z2 | composerImpl.changed(mutableStateRememberUpdatedState) | composerImpl.changed(landscapeClockState);
        Object objRememberedValue2 = composerImpl.rememberedValue();
        if (zChanged || objRememberedValue2 == obj) {
            objRememberedValue2 = new DynamicLandscapeTimeKt$rememberLandscapeClock$1$1(z3, landscapeClockState, mutableStateRememberUpdatedState, null);
            composerImpl.updateRememberedValue(objRememberedValue2);
        }
        Updater.LaunchedEffect(composerImpl, boolValueOf, (Function2) objRememberedValue2);
        return landscapeClockState;
    }

    private static final boolean rememberLandscapeClock$lambda$1(State state) {
        return ((Boolean) state.getValue()).booleanValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final int rememberLandscapeClock$lambda$2(State state) {
        return ((Number) state.getValue()).intValue();
    }

    public static final State rememberPowerSaveMode(Composer composer, int i) {
        ComposerImpl composerImpl = (ComposerImpl) composer;
        Context applicationContext = ((Context) composerImpl.consume(AndroidCompositionLocals_androidKt.LocalContext)).getApplicationContext();
        Object objRememberedValue = composerImpl.rememberedValue();
        NeverEqualPolicy neverEqualPolicy = Composer.Companion.Empty;
        if (objRememberedValue == neverEqualPolicy) {
            Object systemService = applicationContext.getSystemService("power");
            PowerManager powerManager = systemService instanceof PowerManager ? (PowerManager) systemService : null;
            boolean z = false;
            if (powerManager != null && powerManager.isPowerSaveMode()) {
                z = true;
            }
            objRememberedValue = Updater.mutableStateOf$default(Boolean.valueOf(z));
            composerImpl.updateRememberedValue(objRememberedValue);
        }
        MutableState mutableState = (MutableState) objRememberedValue;
        boolean zChangedInstance = composerImpl.changedInstance(applicationContext);
        Object objRememberedValue2 = composerImpl.rememberedValue();
        if (zChangedInstance || objRememberedValue2 == neverEqualPolicy) {
            objRememberedValue2 = new WorkTagDao_Impl$.ExternalSyntheticLambda1(12, applicationContext, mutableState);
            composerImpl.updateRememberedValue(objRememberedValue2);
        }
        Updater.DisposableEffect(applicationContext, (Function1) objRememberedValue2, composerImpl);
        return mutableState;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r1v0, types: [android.content.BroadcastReceiver, dev.obsidianreborn.android.ui.background.DynamicLandscapeTimeKt$rememberPowerSaveMode$1$1$receiver$1] */
    public static final DisposableEffectResult rememberPowerSaveMode$lambda$1$0(Context context, final MutableState mutableState, DisposableEffectScope disposableEffectScope) {
        final Context context2;
        disposableEffectScope.getClass();
        Object systemService = context.getSystemService("power");
        final PowerManager powerManager = systemService instanceof PowerManager ? (PowerManager) systemService : null;
        final ?? r1 = new BroadcastReceiver() { // from class: dev.obsidianreborn.android.ui.background.DynamicLandscapeTimeKt$rememberPowerSaveMode$1$1$receiver$1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context3, Intent intent) {
                MutableState mutableState2 = mutableState;
                PowerManager powerManager2 = powerManager;
                boolean z = false;
                if (powerManager2 != null && powerManager2.isPowerSaveMode()) {
                    z = true;
                }
                mutableState2.setValue(Boolean.valueOf(z));
            }
        };
        IntentFilter intentFilter = new IntentFilter("android.os.action.POWER_SAVE_MODE_CHANGED");
        if (Build.VERSION.SDK_INT >= 33) {
            Context context3 = context;
            context3.registerReceiver(r1, intentFilter, null, null, 4);
            context2 = context3;
        } else {
            Context context4 = context;
            context4.registerReceiver(r1, intentFilter, ContextCompat.obtainAndCheckReceiverPermission(context4), null);
            context2 = context4;
        }
        return new DisposableEffectResult() { // from class: dev.obsidianreborn.android.ui.background.DynamicLandscapeTimeKt$rememberPowerSaveMode$lambda$1$0$$inlined$onDispose$1
            public void dispose() {
                context2.unregisterReceiver(r1);
            }
        };
    }
}
