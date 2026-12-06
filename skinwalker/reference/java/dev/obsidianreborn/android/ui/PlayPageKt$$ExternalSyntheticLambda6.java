package dev.obsidianreborn.android.ui;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.os.PowerManager;
import androidx.compose.animation.core.AnimationVector;
import androidx.compose.animation.core.ArcSplineKt;
import androidx.compose.animation.core.InfiniteRepeatableSpec;
import androidx.compose.animation.core.InfiniteTransition;
import androidx.compose.animation.core.TargetBasedAnimation;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import androidx.compose.runtime.snapshots.SnapshotStateMap;
import androidx.compose.ui.hapticfeedback.HapticFeedback;
import androidx.work.ForegroundInfo;
import androidx.work.Logger;
import androidx.work.impl.Processor;
import androidx.work.impl.WorkerWrapper;
import androidx.work.impl.foreground.SystemForegroundDispatcher;
import androidx.work.impl.foreground.SystemForegroundService;
import androidx.work.impl.model.WorkGenerationalId;
import androidx.work.impl.model.WorkSpec;
import androidx.work.impl.utils.WakeLocks;
import androidx.work.impl.utils.WorkForegroundUpdater;
import dev.obsidianreborn.android.BuildConfig;
import dev.obsidianreborn.android.storage.ShaderOptionItem;
import dev.obsidianreborn.android.storage.ShaderPackInfo;
import dev.obsidianreborn.android.storage.SkinManager;
import dev.obsidianreborn.controles.Acc;
import dev.obsidianreborn.controles.Almacen;
import dev.obsidianreborn.controles.Control;
import dev.obsidianreborn.controles.MainActivityKt;
import dev.obsidianreborn.controles.Perfil;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt__IterablesKt;
import kotlin.io.FilesKt$;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import org.lwjgl.glfw.CallbackBridge;

/* JADX INFO: compiled from: r8-map-id-5b7fee8aadd02ec3b38e8252e0b933d6fb265d1e333285e8141a2c3852c3abc5 */
/* JADX INFO: loaded from: /storage/emulated/0/Documents/jadec/sources/dev.horizon.android.debug/dex-files/0.dex */
public final /* synthetic */ class PlayPageKt$$ExternalSyntheticLambda6 implements Function0 {
    public final /* synthetic */ int $r8$classId;
    public final /* synthetic */ Object f$0;
    public final /* synthetic */ Object f$1;
    public final /* synthetic */ Object f$2;
    public final /* synthetic */ Object f$3;

    public /* synthetic */ PlayPageKt$$ExternalSyntheticLambda6(MutableState mutableState, Function0 function0, MutableState mutableState2, MutableState mutableState3) {
        this.$r8$classId = 8;
        this.f$0 = mutableState;
        this.f$1 = function0;
        this.f$3 = mutableState2;
        this.f$2 = mutableState3;
    }

    public final Object invoke() {
        ClipData.Item itemAt;
        CharSequence charSequenceCoerceToText;
        string = null;
        string = null;
        string = null;
        String string = null;
        switch (this.$r8$classId) {
            case 0:
                return PlayPageKt.PlayPage$lambda$35$0$0$0$0$0$0((MutableState) this.f$0, (HapticFeedback) this.f$1, (CoroutineScope) this.f$2, (MutableState) this.f$3);
            case CallbackBridge.GLFW_MOD_SHIFT /* 1 */:
                Float f = (Float) this.f$0;
                InfiniteTransition.TransitionAnimationState transitionAnimationState = (InfiniteTransition.TransitionAnimationState) this.f$3;
                Float f2 = (Float) this.f$1;
                InfiniteRepeatableSpec infiniteRepeatableSpec = (InfiniteRepeatableSpec) this.f$2;
                if (!f.equals(transitionAnimationState.initialValue) || !f2.equals(transitionAnimationState.targetValue)) {
                    transitionAnimationState.initialValue = f;
                    transitionAnimationState.targetValue = f2;
                    transitionAnimationState.animation = new TargetBasedAnimation(infiniteRepeatableSpec, ArcSplineKt.FloatToVector, f, f2, (AnimationVector) null);
                    transitionAnimationState.this$0.refreshChildNeeded$delegate.setValue(Boolean.TRUE);
                    transitionAnimationState.isFinished = false;
                    transitionAnimationState.startOnTheNextFrame = true;
                }
                return Unit.INSTANCE;
            case CallbackBridge.GLFW_MOD_CONTROL /* 2 */:
                WorkForegroundUpdater workForegroundUpdater = (WorkForegroundUpdater) this.f$0;
                UUID uuid = (UUID) this.f$3;
                ForegroundInfo foregroundInfo = (ForegroundInfo) this.f$1;
                Context context = (Context) this.f$2;
                String string2 = uuid.toString();
                WorkSpec workSpec = workForegroundUpdater.mWorkSpecDao.getWorkSpec(string2);
                if (workSpec == null || workSpec.state.isFinished()) {
                    FilesKt$.ExternalSyntheticBUOutline0.m("Calls to setForegroundAsync() must complete before a ListenableWorker signals completion of work by returning an instance of Result.");
                } else {
                    Processor processor = workForegroundUpdater.mForegroundProcessor;
                    synchronized (processor.mLock) {
                        try {
                            Logger.LogcatLogger.get().info(Processor.TAG, "Moving WorkSpec (" + string2 + ") to the foreground");
                            WorkerWrapper workerWrapper = (WorkerWrapper) processor.mEnqueuedWorkMap.remove(string2);
                            if (workerWrapper != null) {
                                if (processor.mForegroundLock == null) {
                                    PowerManager.WakeLock wakeLockNewWakeLock = WakeLocks.newWakeLock(processor.mAppContext);
                                    processor.mForegroundLock = wakeLockNewWakeLock;
                                    wakeLockNewWakeLock.acquire();
                                }
                                processor.mForegroundWorkMap.put(string2, workerWrapper);
                                processor.mAppContext.startForegroundService(SystemForegroundDispatcher.createStartForegroundIntent(processor.mAppContext, ResultKt.generationalId(workerWrapper.workSpec), foregroundInfo));
                            }
                        } catch (Throwable th) {
                            throw th;
                        }
                        break;
                    }
                    WorkGenerationalId workGenerationalIdGenerationalId = ResultKt.generationalId(workSpec);
                    String str = SystemForegroundDispatcher.TAG;
                    Intent intent = new Intent(context, (Class<?>) SystemForegroundService.class);
                    intent.setAction("ACTION_NOTIFY");
                    intent.putExtra("KEY_NOTIFICATION_ID", foregroundInfo.mNotificationId);
                    intent.putExtra("KEY_FOREGROUND_SERVICE_TYPE", foregroundInfo.mForegroundServiceType);
                    intent.putExtra("KEY_NOTIFICATION", foregroundInfo.mNotification);
                    intent.putExtra("KEY_WORKSPEC_ID", workGenerationalIdGenerationalId.workSpecId);
                    intent.putExtra("KEY_GENERATION", workGenerationalIdGenerationalId.generation);
                    context.startService(intent);
                }
                return null;
            case 3:
                return ContentPageKt.ShaderSettingsDialog$lambda$6$0$0((ShaderPackInfo) this.f$0, (Function0) this.f$3, (SnapshotStateMap) this.f$1, (Function2) this.f$2);
            case CallbackBridge.GLFW_MOD_ALT /* 4 */:
                return ContentPageKt.ShaderSettingsDialog$lambda$5$0$1$0$0$4$0$0$0((SnapshotStateMap) this.f$3, (ShaderOptionItem) this.f$1, (String) this.f$2, (MutableState) this.f$0);
            case SkinManager.MAX_SLOTS /* 5 */:
                SnapshotStateList snapshotStateList = (SnapshotStateList) this.f$1;
                MutableState mutableState = (MutableState) this.f$0;
                MutableState mutableState2 = (MutableState) this.f$3;
                MutableState mutableState3 = (MutableState) this.f$2;
                MainActivityKt.Editar$push(snapshotStateList, mutableState, mutableState2);
                String str2 = Intrinsics.areEqual((String) mutableState3.getValue(), "inventario") ? "inventario" : "juego";
                Perfil perfil = (Perfil) mutableState.getValue();
                List<Control> list = ((Perfil) mutableState.getValue()).controles;
                ArrayList arrayList = new ArrayList(CollectionsKt__IterablesKt.collectionSizeOrDefault(list));
                for (Control controlCopy$default : list) {
                    if (!Intrinsics.areEqual(controlCopy$default.tipo, "hotbar") && Intrinsics.areEqual(controlCopy$default.contexto, str2)) {
                        controlCopy$default = Control.copy$default(controlCopy$default, null, null, null, false, null, 1.0f - controlCopy$default.x, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, null, null, false, false, null, 0.0f, 0.0f, 0.0f, false, false, false, null, 0.0f, 67108799);
                    }
                    arrayList.add(controlCopy$default);
                }
                mutableState.setValue(Perfil.copy$default(perfil, null, null, arrayList, 7));
                return Unit.INSTANCE;
            case 6:
                Almacen almacen = (Almacen) this.f$1;
                Context baseContext = (Context) this.f$2;
                MutableState mutableState4 = (MutableState) this.f$0;
                MutableState mutableState5 = (MutableState) this.f$3;
                if (Acc.superposicion) {
                    almacen.usar((String) mutableState4.getValue());
                    while ((baseContext instanceof ContextWrapper) && !(baseContext instanceof Activity)) {
                        baseContext = ((ContextWrapper) baseContext).getBaseContext();
                        baseContext.getClass();
                    }
                    Activity activity = baseContext instanceof Activity ? (Activity) baseContext : null;
                    if (activity != null) {
                        activity.finish();
                    }
                } else {
                    mutableState5.setValue("jugar");
                }
                return Unit.INSTANCE;
            case BuildConfig.PREPARED_RESOURCE_SCHEMA /* 7 */:
                Context context2 = (Context) this.f$1;
                MutableState mutableState6 = (MutableState) this.f$0;
                MutableState mutableState7 = (MutableState) this.f$3;
                MutableState mutableState8 = (MutableState) this.f$2;
                Object systemService = context2.getSystemService("clipboard");
                systemService.getClass();
                ClipData primaryClip = ((ClipboardManager) systemService).getPrimaryClip();
                if (primaryClip != null) {
                    if (primaryClip.getItemCount() <= 0) {
                        primaryClip = null;
                    }
                    if (primaryClip != null && (itemAt = primaryClip.getItemAt(0)) != null && (charSequenceCoerceToText = itemAt.coerceToText(context2)) != null) {
                        string = charSequenceCoerceToText.toString();
                    }
                }
                if (string == null) {
                    string = "";
                }
                if (!StringsKt.contains(string, "OBSHUD1:", false)) {
                    string = "";
                }
                mutableState6.setValue(string);
                mutableState7.setValue("");
                mutableState8.setValue("codigo");
                return Unit.INSTANCE;
            default:
                MutableState mutableState9 = (MutableState) this.f$0;
                Function0 function0 = (Function0) this.f$1;
                MutableState mutableState10 = (MutableState) this.f$3;
                MutableState mutableState11 = (MutableState) this.f$2;
                if (((Boolean) mutableState9.getValue()).booleanValue()) {
                    mutableState9.setValue(Boolean.FALSE);
                } else if (((Boolean) mutableState10.getValue()).booleanValue()) {
                    mutableState11.setValue(Boolean.TRUE);
                } else {
                    function0.invoke();
                }
                return Unit.INSTANCE;
        }
    }

    public /* synthetic */ PlayPageKt$$ExternalSyntheticLambda6(MutableState mutableState, HapticFeedback hapticFeedback, CoroutineScope coroutineScope, MutableState mutableState2) {
        this.$r8$classId = 0;
        this.f$0 = mutableState;
        this.f$1 = hapticFeedback;
        this.f$2 = coroutineScope;
        this.f$3 = mutableState2;
    }

    public /* synthetic */ PlayPageKt$$ExternalSyntheticLambda6(SnapshotStateMap snapshotStateMap, ShaderOptionItem shaderOptionItem, String str, MutableState mutableState) {
        this.$r8$classId = 4;
        this.f$3 = snapshotStateMap;
        this.f$1 = shaderOptionItem;
        this.f$2 = str;
        this.f$0 = mutableState;
    }

    public /* synthetic */ PlayPageKt$$ExternalSyntheticLambda6(Almacen almacen, Context context, MutableState mutableState, MutableState mutableState2) {
        this.$r8$classId = 6;
        this.f$1 = almacen;
        this.f$2 = context;
        this.f$0 = mutableState;
        this.f$3 = mutableState2;
    }

    public /* synthetic */ PlayPageKt$$ExternalSyntheticLambda6(Object obj, MutableState mutableState, MutableState mutableState2, MutableState mutableState3, int i) {
        this.$r8$classId = i;
        this.f$1 = obj;
        this.f$0 = mutableState;
        this.f$3 = mutableState2;
        this.f$2 = mutableState3;
    }

    public /* synthetic */ PlayPageKt$$ExternalSyntheticLambda6(Object obj, Object obj2, Object obj3, Object obj4, int i) {
        this.$r8$classId = i;
        this.f$0 = obj;
        this.f$3 = obj2;
        this.f$1 = obj3;
        this.f$2 = obj4;
    }
}
