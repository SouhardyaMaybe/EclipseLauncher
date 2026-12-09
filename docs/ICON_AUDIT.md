# Icon source audit

## Direct answer: the Modpack top-right icon

The Modpack browser button on **Create instance → version selection** uses **`Icons.Outlined.FolderZip`** from the existing `androidx.compose.material:material-icons-extended` dependency.

Evidence:
- `app/src/main/java/me/shadow/eclipselauncher/ui/screens/CreateInstanceScreen.kt:50` imports `androidx.compose.material.icons.outlined.FolderZip`.
- `CreateInstanceScreen.kt:164-168` uses it for the Modpack `IconButton`.
- `gradle/libs.versions.toml:49` declares the existing Material Icons Extended artifact.

It was **not downloaded, drawn, or added during this motion work**; it already existed in the app.

## Icon sources used by the app

| Source | What uses it | Notes |
|---|---|---|
| **Material Icons Extended** (`androidx.compose.material.icons`) | Most UI icons: `FolderZip`, `Add`, `Check`, `ArrowBack`, `ArrowDropDown`, `Dashboard`, `Folder`, `Article`, `Settings`, `Edit`, `PlayArrow`, `Search`, `Delete`, `Refresh`, `ExpandMore`, `ChevronLeft/Right`, and settings/category icons | Filled, Outlined, and AutoMirrored variants. No new icon dependency was introduced. |
| **Bundled loader PNGs** | Vanilla, Fabric, Forge, NeoForge, OptiFine, Quilt | Loaded by `LoaderIcon.kt:27-34` from `app/src/main/res/drawable-nodpi/` (`grassblock.png`, `fabric.png`, `forge.png`, `neoforge.png`, `optifine.png`, `quilt.png`). These were already in the repository. |
| **Bundled default skins** | Alex and Steve previews | `app/src/main/assets/skins/alex.png` and `steve.png`, plus the existing `drawable-nodpi/steve.png`. |
| **Existing local vector XML** | Emotes and a few controls | `app/src/main/res/drawable/ic_emote_*.xml`, `ic_close_24.xml`, `ic_fullscreen_24.xml`, `ic_fullscreen_exit_24.xml`, `ic_emoji_24.xml`, and `skinwalker/src/main/res/drawable/ic_mc_emote.xml`. These are local vector assets, not Material icon-library additions. |

## What was added during motion work

**No new icon packs, downloaded icons, or vector/PNG assets were added.** Motion work uses the existing Material icon set and existing bundled assets.

The new success checkmark is **drawn programmatically** in `ui/motion/MotionFeedback.kt` using Canvas lines, so it does not require an icon file. The press bloom and hold-to-hover highlight are also drawn with Compose shapes, not new icons.

The Modpack button, Home icons, loader icons, and all other iconography mentioned above predate this motion implementation.
