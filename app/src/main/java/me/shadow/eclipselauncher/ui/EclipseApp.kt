/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 *
 * The app root: dependency access and the Navigation 3 back stack (HOME at the
 * root plus overlay routes for ACCOUNTS, Microsoft sign-in, instance creation,
 * the instance editor, UTILS and SETTINGS — there is no bottom navigation bar;
 * HOME's top-right buttons open the latter two). The tasks dialog floats
 * above everything, and play holds an honest stop: no runtime is wired yet.
 */
package me.shadow.eclipselauncher.ui

import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import me.shadow.eclipselauncher.EclipseContainer
import me.shadow.eclipselauncher.R
import me.shadow.eclipselauncher.data.Account
import me.shadow.eclipselauncher.data.AccountKind
import me.shadow.eclipselauncher.data.Instance
import me.shadow.eclipselauncher.data.LoaderKind
import me.shadow.eclipselauncher.data.newId
import me.shadow.eclipselauncher.data.offlineUuid
import me.shadow.eclipselauncher.ui.components.AddAccountGate
import me.shadow.eclipselauncher.ui.components.TasksDialog
import me.shadow.eclipselauncher.ui.components.loaderNameString
import me.shadow.eclipselauncher.ui.motion.MotionRole
import me.shadow.eclipselauncher.ui.motion.motionSpec
import me.shadow.eclipselauncher.ui.screens.AccountsScreen
import me.shadow.eclipselauncher.ui.screens.CreateInstanceScreen
import me.shadow.eclipselauncher.ui.screens.HomeScreen
import me.shadow.eclipselauncher.ui.screens.InstanceEditorScreen
import me.shadow.eclipselauncher.ui.screens.LoaderPickerScreen
import me.shadow.eclipselauncher.ui.screens.ContentManagerScreen
import me.shadow.eclipselauncher.ui.screens.MicrosoftAuthScreen
import me.shadow.eclipselauncher.ui.screens.ModpackBrowserScreen
import me.shadow.eclipselauncher.ui.screens.SettingsPage
import me.shadow.eclipselauncher.ui.screens.SettingsScreen
import me.shadow.eclipselauncher.ui.theme.EclipseTheme
import dagger.hilt.EntryPoints
import java.io.FileOutputStream
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

/** Destinations: HOME plus the overlay screens. */
@Serializable
private sealed interface Route : NavKey {
    @Serializable
    data object Home : Route

    @Serializable
    data object Accounts : Route

    @Serializable
    data object MsAuth : Route

    @Serializable
    data object Create : Route

    /** Step 2 of creation: the six loaders for one Minecraft version. */
    @Serializable
    data class LoaderPicker(val mcVersion: String) : Route

    @Serializable
    data object ModpackBrowser : Route

    @Serializable
    data class ManageContent(val instanceId: String? = null) : Route

    @Serializable
    data class Editor(val instanceId: String?, val presetLoader: LoaderKind?) : Route

    @Serializable
    data class Settings(val initialPage: SettingsPage?) : Route
}

@Composable
fun EclipseApp() {
    val context = LocalContext.current
    // The process-wide Hilt graph is created by the Application.
    val container = remember {
        EntryPoints.get(context.applicationContext, EclipseContainer::class.java)
    }
    val scope = rememberCoroutineScope()

    val accountState by container.accounts.state.collectAsState()
    val instances by container.instances.state.collectAsState()
    val tasks by container.tasks.state.collectAsState()

    val backStack = remember { NavBackStack<Route>(Route.Home) }

    // Task dialog visibility.
    var showTasks by remember { mutableStateOf(false) }
    // Account gate for actions that require a signed-in account.
    var showAccountGate by remember { mutableStateOf(false) }

    // Instance HOME should select after a create; consumed once applied.
    var pendingSelectionId by remember { mutableStateOf<String?>(null) }

    fun push(route: Route) {
        backStack.add(route)
    }

    fun pop() {
        if (backStack.size > 1) backStack.removeLastOrNull()
    }

    // The play button is honest this round: no game runtime is wired yet.
    val playToast = stringResource(R.string.play_not_wired)
    val playTaskTitle = stringResource(R.string.play_task_title)
    val importTaskTitle = stringResource(R.string.import_task_title)
    val importError = stringResource(R.string.error_import_file)
    val instanceCreatedToast = stringResource(R.string.instance_created_toast)

    // Observe theme changes so selection updates the running app immediately.
    val themeMode by container.settings.themeModeFlow().collectAsState()

    fun play(instance: Instance) {
        Toast.makeText(context, playToast, Toast.LENGTH_SHORT).show()
        scope.launch {
            val taskId = container.tasks.start("$playTaskTitle: ${instance.name}")
            try {
                delay(2_500)
                container.tasks.finish(taskId, error = playToast)
            } catch (e: CancellationException) {
                throw e
            }
        }
    }

    // Modpack import: a real tracked task — stream-copy the archive with
    // progress, honouring pause and cancel, then create the instance and
    // open its editor so the user can name it and set version/loader/icon.
    suspend fun importPack(uri: Uri) {
        val name = importedPackName(uri)
        val target = newId() + ".zip"
        val taskId = container.tasks.start("$importTaskTitle: $name")
        try {
            val stored = withContext(Dispatchers.IO) {
                val out = container.media.file(target)
                val total = runCatching {
                    context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length }
                }.getOrNull() ?: -1L
                val input = context.contentResolver.openInputStream(uri)
                    ?: error("unreadable")
                input.use { ins ->
                    FileOutputStream(out).use { outs ->
                        val buffer = ByteArray(64 * 1024)
                        var copied = 0L
                        while (true) {
                            // Suspends while paused, throws once cancelled.
                            container.tasks.step(taskId)
                            val read = ins.read(buffer)
                            if (read < 0) break
                            outs.write(buffer, 0, read)
                            copied += read
                            if (total > 0) {
                                container.tasks.report(taskId, copied.toFloat() / total)
                            }
                        }
                    }
                }
                target
            }
            val created = container.instances.create(
                Instance(
                    id = newId(),
                    name = name,
                    minecraftVersion = "1.21",
                    loader = LoaderKind.VANILLA,
                    importFileName = stored,
                ),
            )
            container.tasks.finish(taskId)
            backStack.add(Route.Editor(created.id, null))
        } catch (cancelled: CancellationException) {
            // Partial file is garbage; the task status is already CANCELLED.
            withContext(Dispatchers.IO) { container.media.delete(target) }
            throw cancelled
        } catch (e: Exception) {
            withContext(Dispatchers.IO) { container.media.delete(target) }
            container.tasks.finish(taskId, error = e.message ?: importError)
            Toast.makeText(context, importError, Toast.LENGTH_SHORT).show()
        }
    }

    EclipseTheme(themeMode = themeMode) {
        val navigationEnterSpatial = motionSpec<IntOffset>(MotionRole.ENTER)
        val navigationExitSpatial = motionSpec<IntOffset>(MotionRole.EXIT)
        val navigationEnterEffects = motionSpec<Float>(MotionRole.COLOR)
        val navigationExitEffects = motionSpec<Float>(MotionRole.EXIT)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            NavDisplay(
                backStack = backStack,
                onBack = ::pop,
                transitionSpec = {
                    (slideInHorizontally(
                        initialOffsetX = { it },
                        animationSpec = navigationEnterSpatial,
                    ) + fadeIn(navigationEnterEffects)) togetherWith
                        (slideOutHorizontally(
                            targetOffsetX = { -it / 3 },
                            animationSpec = navigationExitSpatial,
                        ) + fadeOut(navigationExitEffects))
                },
                popTransitionSpec = {
                    (slideInHorizontally(
                        initialOffsetX = { -it },
                        animationSpec = navigationEnterSpatial,
                    ) + fadeIn(navigationEnterEffects)) togetherWith
                        (slideOutHorizontally(
                            targetOffsetX = { it },
                            animationSpec = navigationExitSpatial,
                        ) + fadeOut(navigationExitEffects))
                },
                predictivePopTransitionSpec = {
                    (slideInHorizontally(
                        initialOffsetX = { -it },
                        animationSpec = navigationEnterSpatial,
                    ) + fadeIn(navigationEnterEffects)) togetherWith
                        (slideOutHorizontally(
                            targetOffsetX = { it },
                            animationSpec = navigationExitSpatial,
                        ) + fadeOut(navigationExitEffects))
                },
                entryProvider = entryProvider {
                    entry<Route.Home> {
                        HomeScreen(
                            accountState = accountState,
                            instances = instances,
                            media = container.media,
                            onOpenAccounts = { push(Route.Accounts) },
                            onSelectAccount = { id -> scope.launch { container.accounts.select(id) } },
                            onCreateInstance = { push(Route.Create) },
                            onEditInstance = { push(Route.Editor(it.id, null)) },
                            onPlay = ::play,
                            onOpenFileManager = { instanceId ->
                                if (accountState.isEmpty) {
                                    showAccountGate = true
                                } else {
                                    push(Route.ManageContent(instanceId))
                                }
                            },
                            onOpenManageLogs = { /* TODO: open manage logs */ },
                            onOpenSettings = { push(Route.Settings(initialPage = null)) },
                            onOpenTasks = { showTasks = true },
                            onOpenContentManager = { push(Route.ManageContent(null)) },
                            hasActiveTasks = tasks.any { !it.isFinished },
                            pendingSelectionId = pendingSelectionId,
                        )
                    }

                    entry<Route.Accounts> {
                        AccountsScreen(
                            accountState = accountState,
                            media = container.media,
                            onBack = ::pop,
                            onAddMicrosoft = { push(Route.MsAuth) },
                            onSelect = { id -> scope.launch { container.accounts.select(id) } },
                            onCreateLocal = { name ->
                                scope.launch {
                                    container.accounts.add(
                                        Account(
                                            id = newId(),
                                            kind = AccountKind.LOCAL,
                                            username = name,
                                            uuid = offlineUuid(name),
                                        ),
                                    )
                                }
                            },
                            onUpdate = { account -> scope.launch { container.accounts.update(account) } },
                            onRemove = { id -> scope.launch { container.accounts.remove(id) } },
                            onRefresh = { id -> scope.launch { container.accounts.refreshSingleAccount(id, container.media) } },
                        )
                    }

                    entry<Route.MsAuth> {
                        MicrosoftAuthScreen(
                            auth = container.auth,
                            media = container.media,
                            onSignedIn = { account, skinUrl, capeUrl ->
                                scope.launch {
                                    // If skin/cape URLs were provided, they're already downloaded
                                    // and stored as local file names in the account.
                                    container.accounts.add(account)
                                    // Success returns to the screen beneath: HOME
                                    // or ACCOUNTS, depending on the entry point.
                                    pop()
                                }
                            },
                            onCancel = ::pop,
                        )
                    }

                    entry<Route.Create> {
                        CreateInstanceScreen(
                            versions = container.versions,
                            onBack = ::pop,
                            onPickVersion = { mcVersion -> push(Route.LoaderPicker(mcVersion)) },
                            onModpack = { push(Route.ModpackBrowser) },
                        )
                    }

                    entry<Route.LoaderPicker> { route ->
                        LoaderPickerScreen(
                            mcVersion = route.mcVersion,
                            versions = container.versions,
                            onBack = ::pop,
                            onInstall = { loader, loaderVersion ->
                                // TODO(install): Install is recorded, not performed —
                                // this block is the hook the real installer plugs
                                // into. When the download pipeline lands, start a
                                // tracked task here (client jar, assets, libraries,
                                // natives and the loader's own install step) before
                                // the instance record is written, and keep the
                                // toast + return-home behaviour underneath it.
                                // The record itself stays exactly as it is today.
                                scope.launch {
                                    val created = container.instances.create(
                                        Instance(
                                            id = newId(),
                                            name = loaderNameString(loader) + " " + route.mcVersion,
                                            minecraftVersion = route.mcVersion,
                                            loader = loader,
                                            loaderVersion = loaderVersion,
                                        ),
                                    )
                                    Toast.makeText(
                                        context,
                                        instanceCreatedToast,
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                    pendingSelectionId = created.id
                                    repeat(2) { pop() }
                                }
                            },
                        )
                    }

                    entry<Route.ModpackBrowser> {
                        ModpackBrowserScreen(
                            client = container.modrinth,
                            versionRepository = container.versions,
                            onBack = ::pop,
                            onPickModpack = { uri -> scope.launch { importPack(uri) } },
                        )
                    }

                    entry<Route.Editor> { route ->
                        InstanceEditorScreen(
                            instanceId = route.instanceId,
                            presetLoader = route.presetLoader,
                            instances = instances,
                            media = container.media,
                            versions = container.versions,
                            controlmapsDir = container.controlmapsDir,
                            onSave = { instance ->
                                scope.launch {
                                    if (instances.any { it.id == instance.id }) {
                                        container.instances.update(instance)
                                    } else {
                                        container.instances.create(instance)
                                    }
                                    pop()
                                }
                            },
                            onDelete = { instance ->
                                scope.launch {
                                    container.instances.remove(instance.id)
                                    pop()
                                }
                            },
                            onDuplicate = { instance ->
                                scope.launch { container.instances.duplicate(instance.id) }
                            },
                            onBack = ::pop,
                        )
                    }

                    entry<Route.ManageContent> { route ->
                        ContentManagerScreen(
                            client = container.modrinth,
                            instance = instances.firstOrNull { it.id == route.instanceId }
                                ?: instances.firstOrNull(),
                            media = container.media,
                            versionRepository = container.versions,
                            onBack = ::pop,
                        )
                    }

                    entry<Route.Settings> { route ->
                        SettingsScreen(
                            settings = container.settings,
                            initialPage = route.initialPage,
                            onBack = ::pop,
                        )
                    }
                },
            )

            // The tasks dialog is always composed; `visible` drives its
            // spring-open / corner-suck animation. Opening it first sweeps
            // finished tasks so the list is ongoing-only.
            TasksDialog(
                visible = showTasks,
                tasks = tasks,
                onPause = { id -> scope.launch { container.tasks.pause(id) } },
                onResume = { id -> scope.launch { container.tasks.resume(id) } },
                onCancel = { id -> scope.launch { container.tasks.cancel(id) } },
                onDismiss = { showTasks = false },
            )
            AddAccountGate(
                visible = showAccountGate,
                onConnect = {
                    showAccountGate = false
                    push(Route.Accounts)
                },
                onDismiss = { showAccountGate = false },
            )
            LaunchedEffect(showTasks) {
                if (showTasks) container.tasks.clearFinished()
            }
        }
    }
}

/** Best-effort display name for an imported modpack archive. */
private fun importedPackName(uri: android.net.Uri): String {
    val display = runCatching {
        uri.lastPathSegment
    }.getOrNull()
    val base = display
        ?.substringAfterLast('/')
        ?.substringBeforeLast('.')
        ?.replace('_', ' ')
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
    return base ?: "Imported pack"
}
