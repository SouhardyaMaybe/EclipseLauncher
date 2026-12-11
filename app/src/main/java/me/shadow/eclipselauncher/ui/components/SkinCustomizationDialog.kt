/* Skin customization dialog with an interactive 3D player preview. */
package me.shadow.eclipselauncher.ui.components

import android.net.Uri
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.animation.animateContentSize
import androidx.compose.ui.unit.IntSize
import kotlinx.coroutines.launch
import java.io.FileInputStream
import me.shadow.eclipselauncher.R
import me.shadow.eclipselauncher.data.Account
import me.shadow.eclipselauncher.skinwalker.R as SkinWalkerR
import me.shadow.eclipselauncher.data.ImportKind
import me.shadow.eclipselauncher.data.MediaStorage
import me.shadow.eclipselauncher.data.newId
import me.shadow.eclipselauncher.skinwalker.FULLSCREEN_BUTTON_TAG
import me.shadow.eclipselauncher.skinwalker.EMOTE_BUTTON_TAG
import me.shadow.eclipselauncher.skinwalker.EMOTE_PICKER_LIST_TAG
import me.shadow.eclipselauncher.skinwalker.SKIN_MODEL_CANVAS_TAG
import me.shadow.eclipselauncher.skinwalker.EmotePoseIcon
import me.shadow.eclipselauncher.skinwalker.SkinWalkerPlayer
import me.shadow.eclipselauncher.skinwalker.Player3DAnimation
import me.shadow.eclipselauncher.skinwalker.PlayerLookTarget
import me.shadow.eclipselauncher.ui.character.SkinManager
import me.shadow.eclipselauncher.ui.character.defaultSkinForVariant
import me.shadow.eclipselauncher.ui.character.loadCape
import androidx.compose.material3.BasicAlertDialog
import me.shadow.eclipselauncher.ui.motion.MotionRole
import me.shadow.eclipselauncher.ui.motion.motionSpec
import me.shadow.eclipselauncher.ui.theme.EclipseRadius

internal const val NORMAL_MODEL_HEIGHT_FRACTION = 0.72f
internal const val FULLSCREEN_MODEL_HEIGHT_FRACTION = 0.70f

internal data class SkinPreview(
    val bitmap: android.graphics.Bitmap,
    val isSlim: Boolean,
)

/** An explicit or detected slim model wins over wide metadata. */
internal fun shouldUseSlimModel(skinVariant: String?, detectedSlim: Boolean): Boolean =
    skinVariant == "SLIM" || detectedSlim

@Composable
fun SkinCustomizationDialog(
    account: Account,
    media: MediaStorage,
    onUpdate: (Account) -> Unit,
    onDismiss: () -> Unit,
    canCustomize: Boolean = true,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val skinError = stringResource(R.string.error_skin_size)
    val capeError = stringResource(R.string.error_cape_size)
    var isFullscreen by rememberSaveable { mutableStateOf(false) }

    val pickSkin = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val stored = media.importImage(newId() + "_skin.png", uri, ImportKind.SKIN)
                if (stored != null) {
                    onUpdate(account.copy(skinFileName = stored))
                } else {
                    Toast.makeText(context, skinError, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    val pickCape = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val stored = media.importImage(newId() + "_cape.png", uri, ImportKind.CAPE)
                if (stored != null) {
                    onUpdate(account.copy(capeFileName = stored))
                } else {
                    Toast.makeText(context, capeError, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    var showEmotes by remember { mutableStateOf(false) }
    var selectedEmote by remember { mutableStateOf(Player3DAnimation.IDLE) }

    if (isFullscreen) {
        Dialog(
            onDismissRequest = { isFullscreen = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
            ),
        ) {
            val context = LocalContext.current
            DisposableEffect(context) {
                var window: android.view.Window? = null
                var ctx: android.content.Context? = context
                while (ctx != null) {
                    val currentWindow = when {
                        (ctx as? android.app.Activity)?.window != null -> (ctx as android.app.Activity).window
                        (ctx as? android.app.Dialog)?.window != null -> (ctx as android.app.Dialog).window
                        else -> null
                    }
                    window = currentWindow
                    if (currentWindow != null) {
                        currentWindow.setLayout(
                            WindowManager.LayoutParams.MATCH_PARENT,
                            WindowManager.LayoutParams.MATCH_PARENT
                        )
                        WindowCompat.setDecorFitsSystemWindows(currentWindow, false)
                        WindowInsetsControllerCompat(currentWindow, currentWindow.decorView).hide(
                            WindowInsetsCompat.Type.systemBars()
                        )
                        break
                    }
                    ctx = if (ctx is android.content.ContextWrapper) ctx.baseContext else null
                }
                onDispose {
                    window?.let {
                        WindowCompat.setDecorFitsSystemWindows(it, true)
                        WindowInsetsControllerCompat(it, it.decorView).show(
                            WindowInsetsCompat.Type.systemBars()
                        )
                    }
                }
            }
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.surface,
            ) {
                SkinModelStage(
                    skinFileName = account.skinFileName,
                    skinVariant = account.skinVariant,
                    capeFileName = account.capeFileName,
                    media = media,
                    isFullscreen = true,
                    onFullscreenToggle = { isFullscreen = false },
                    onEmoteToggle = { showEmotes = !showEmotes },
                    showEmotes = showEmotes,
                    selectedEmote = selectedEmote,
                    onEmoteSelect = { selectedEmote = it },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    } else {
        BasicAlertDialog(onDismissRequest = onDismiss) {
            Surface(
                shape = RoundedCornerShape(EclipseRadius.dialog),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
            ) {
                Column(
                    modifier = Modifier
                        .width(340.dp)
                        .padding(horizontal = 14.dp, vertical = 16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.skin_section),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.action_close),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    SkinModelStage(
                        skinFileName = account.skinFileName,
                        skinVariant = account.skinVariant,
                        capeFileName = account.capeFileName,
                        media = media,
                        isFullscreen = false,
                        onFullscreenToggle = { isFullscreen = true },
                        onEmoteToggle = { showEmotes = !showEmotes },
                        showEmotes = showEmotes,
                        selectedEmote = selectedEmote,
                        onEmoteSelect = { selectedEmote = it },
                        modifier = Modifier.fillMaxWidth().height(240.dp),
                    )

                    Spacer(modifier = Modifier.height(14.dp))


                    if (canCustomize) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DialogActionButton(
                                icon = Icons.Filled.Checkroom,
                                text = stringResource(R.string.action_pick_skin),
                                modifier = Modifier.weight(1f),
                                primary = true,
                                onClick = { pickSkin.launch(arrayOf("image/png")) },
                            )
                            DialogActionButton(
                                icon = Icons.Filled.Delete,
                                text = stringResource(R.string.action_clear_skin),
                                modifier = Modifier.weight(1f),
                                enabled = account.skinFileName != null,
                                destructive = true,
                                onClick = { onUpdate(account.copy(skinFileName = null)) },
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            DialogActionButton(
                                icon = Icons.Filled.Checkroom,
                                text = stringResource(R.string.action_pick_cape),
                                modifier = Modifier.weight(1f),
                                primary = true,
                                onClick = { pickCape.launch(arrayOf("image/png")) },
                            )
                            DialogActionButton(
                                icon = Icons.Filled.Delete,
                                text = stringResource(R.string.action_clear_cape),
                                modifier = Modifier.weight(1f),
                                enabled = account.capeFileName != null,
                                destructive = true,
                                onClick = { onUpdate(account.copy(capeFileName = null)) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SkinModelStage(
    skinFileName: String?,
    skinVariant: String? = null,
    capeFileName: String? = null,
    media: MediaStorage,
    isFullscreen: Boolean,
    onFullscreenToggle: () -> Unit,
    onEmoteToggle: () -> Unit,
    showEmotes: Boolean,
    selectedEmote: Player3DAnimation,
    onEmoteSelect: (Player3DAnimation) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lookTarget = remember { PlayerLookTarget() }
    val pageOrigin = remember { floatArrayOf(0f, 0f) }

    Box(
        modifier = modifier
            .clipToBounds()
            .onGloballyPositioned { coordinates ->
                val origin = coordinates.localToRoot(Offset.Zero)
                pageOrigin[0] = origin.x
                pageOrigin[1] = origin.y
            }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.pressed }
                        lookTarget.rootPosition = change?.let {
                            Offset(it.position.x + pageOrigin[0], it.position.y + pageOrigin[1])
                        }
                    }
                }
            }
            .then(
                if (isFullscreen) {
                    Modifier
                } else {
                    Modifier.clip(RoundedCornerShape(EclipseRadius.panel))
                },
            )
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
    ) {
        val preview = loadSkinPreview(media, skinFileName, skinVariant)
        val cape by produceState<android.graphics.Bitmap?>(null, media, capeFileName) {
            value = loadCape(media, capeFileName)
        }

        var showEmotePicker by remember { mutableStateOf(false) }
        SkinWalkerPlayer(
            bitmap = preview.bitmap,
            modifier = Modifier
                .fillMaxSize()
                .testTag(SKIN_MODEL_CANVAS_TAG),
            slim = preview.isSlim,
            capeBitmap = cape,
            animation = selectedEmote,
            lookTarget = lookTarget,
            modelHeightFraction = if (isFullscreen) {
                FULLSCREEN_MODEL_HEIGHT_FRACTION
            } else {
                NORMAL_MODEL_HEIGHT_FRACTION
            },
        )

        // Emote picker: one leading toggle followed by the eight pose buttons.
        val emoteListState = androidx.compose.foundation.lazy.rememberLazyListState()
        LaunchedEffect(showEmotePicker, selectedEmote) {
            if (showEmotePicker) {
                val selectedIndex = Player3DAnimation.values().indexOf(selectedEmote)
                emoteListState.scrollToItem(selectedIndex.coerceAtLeast(0))
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 16.dp),
        ) {
            val emotePickerWidth = if (showEmotePicker) 288.dp else 56.dp
            val emotePickerHeight = if (showEmotePicker) 64.dp else 56.dp
            val cornerRadius = if (showEmotePicker) 32.dp else 28.dp

            Box(
                modifier = Modifier
                    .width(emotePickerWidth)
                    .height(emotePickerHeight)
                    .animateContentSize(animationSpec = motionSpec<IntSize>(MotionRole.EXPAND))
                    .shadow(elevation = 6.dp, shape = RoundedCornerShape(cornerRadius))
                    .clip(RoundedCornerShape(cornerRadius))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { showEmotePicker = !showEmotePicker },
                        modifier = Modifier.size(48.dp).testTag(EMOTE_BUTTON_TAG),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = Color.Transparent,
                            contentColor = if (showEmotePicker) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        ),
                    ) {
                        Icon(
                            painter = painterResource(
                                if (showEmotePicker) R.drawable.ic_close_24 else SkinWalkerR.drawable.ic_mc_emote,
                            ),
                            contentDescription = stringResource(
                                if (showEmotePicker) R.string.action_close else R.string.emotes_section,
                            ),
                            tint = if (showEmotePicker) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                            modifier = Modifier.size(if (showEmotePicker) 24.dp else 22.dp),
                        )
                    }

                    if (showEmotePicker) {
                        LazyRow(
                            state = emoteListState,
                            modifier = Modifier
                                .weight(1f)
                                .testTag(EMOTE_PICKER_LIST_TAG),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
                            userScrollEnabled = true,
                        ) {
                            items(Player3DAnimation.values().size) { index ->
                                val emote = Player3DAnimation.values()[index]
                                val isSelected = (selectedEmote == emote)
                                val buttonShape = RoundedCornerShape(12.dp)
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(buttonShape)
                                        .background(
                                            if (isSelected) {
                                                MaterialTheme.colorScheme.primaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                                            },
                                        )
                                        .border(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                                            },
                                            shape = buttonShape,
                                        )
                                        .semantics { contentDescription = emoteName(emote) }
                                        .clickable {
                                            onEmoteSelect(emote)
                                            showEmotePicker = false
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    EmotePoseIcon(
                                        animation = emote,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp),
        ) {
            androidx.compose.material3.FilledTonalIconButton(
                onClick = onFullscreenToggle,
                modifier = Modifier.size(48.dp).testTag(FULLSCREEN_BUTTON_TAG),
                colors = androidx.compose.material3.IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                ),
            ) {
                androidx.compose.material3.Icon(
                    painter = painterResource(
                        if (isFullscreen) {
                            R.drawable.ic_fullscreen_exit_24
                        } else {
                            R.drawable.ic_fullscreen_24
                        },
                    ),
                    contentDescription = stringResource(
                        if (isFullscreen) {
                            R.string.cd_exit_fullscreen
                        } else {
                            R.string.cd_enter_fullscreen
                        },
                    ),
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Composable
internal fun loadSkinPreview(
    media: MediaStorage,
    skinFileName: String?,
    skinVariant: String?,
): SkinPreview {
    val context = LocalContext.current
    val decoded = media.resolve(skinFileName)?.let { file ->
        FileInputStream(file).use { inputStream ->
            android.graphics.BitmapFactory.decodeStream(inputStream)
        }
    }

    if (decoded != null) {
        // Detect before legacy conversion: 64x32 textures stay classic.
        val slim = shouldUseSlimModel(skinVariant, SkinManager.isSlimSkin(decoded))
        return SkinPreview(SkinManager.ensureModernSkin(decoded), slim)
    }

    val slim = shouldUseSlimModel(skinVariant, detectedSlim = false)
    return SkinPreview(
        SkinManager.ensureModernSkin(defaultSkinForVariant(context, slim)),
        slim,
    )
}

@Composable
fun EmotePickerGrid(
    selectedEmote: Player3DAnimation,
    onEmoteSelect: (Player3DAnimation) -> Unit,
    animationTime: Float,
) {
    val emotes = Player3DAnimation.values()

    androidx.compose.foundation.lazy.LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp),
    ) {
        items(emotes.size) { index ->
            val emote = emotes[index]
            val selected = selectedEmote == emote
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(EclipseRadius.tile))
                    .background(
                        if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        },
                    )
                    .clickable { onEmoteSelect(emote) },
                contentAlignment = Alignment.Center,
            ) {
                EmotePoseIcon(
                    animation = emote,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun DialogActionButton(
    icon: ImageVector,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    destructive: Boolean = false,
    enabled: Boolean = true,
) {
    val container = when {
        destructive -> MaterialTheme.colorScheme.errorContainer
        primary -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val content = when {
        destructive -> MaterialTheme.colorScheme.onErrorContainer
        primary -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Button(
        onClick = onClick,
        modifier = modifier.height(46.dp),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = container,
            contentColor = content,
        ),
        shape = RoundedCornerShape(EclipseRadius.tile),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(17.dp),
            )
            Spacer(modifier = Modifier.size(7.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
            )
        }
    }
}

private fun emoteName(animation: Player3DAnimation): String = animation.displayName
