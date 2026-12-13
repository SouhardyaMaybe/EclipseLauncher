# Concept list (deduplicated)

Source: `docs/ICON_AUDIT.md` reconciled against every `Icons.*` reference in
`app/src/main/java`. 78 distinct Material symbol names are in use; many are the
Filled/Outlined/AutoMirrored form of one concept. The set below is **75 unique
concepts**, each drawn once in our own style.

| # | Concept | Icon name | Material symbol(s) it replaces | Where it is used |
|---|---------|-----------|-------------------------------|------------------|
| 1 | Add | `add` | `Filled.Add` | Accounts, AccountSwitcher, Home |
| 2 | Cancel | `cancel` | `Outlined.Cancel` | TasksDialog |
| 3 | Clear | `clear` | `Filled.Clear` | LoaderPicker, InstanceEditor |
| 4 | Close | `close` | `Filled.Close` | SkinCustomization, ModpackBrowser, ContentManager |
| 5 | Check | `check` | `Filled.Check` | CreateInstance, InstanceEditor, SelectField, ContentManager |
| 6 | Check circle | `check-circle` | `Filled.CheckCircle` | Accounts, Settings (verify files) |
| 7 | Delete | `delete` | `Filled.Delete` | Accounts, InstanceEditor, SkinCustomization, ContentManager, Utils, Settings |
| 8 | Duplicate | `duplicate` | `Filled.ContentCopy` | InstanceEditor (duplicate instance) |
| 9 | Edit | `edit` | `Filled.Create`, `Outlined.Edit` | Home, InstanceEditor, Settings (edit controls) |
| 10 | Refresh | `refresh` | `Filled.Refresh` | Accounts, ContentManager, Settings (force vsync) |
| 11 | Cached | `cached` | `Filled.Cached` | Settings (clear metadata) |
| 12 | Rotate | `rotate` | `Filled.RotateRight` | Settings (enable gyro) |
| 13 | Restore | `restore` | `Filled.Restore` | Settings (controller reset) |
| 14 | Search | `search` | `Filled.Search` | ContentManager, ModpackBrowser, Market |
| 15 | Filter | `filter` | `Filled.FilterList` | Settings (resolution scaler) |
| 16 | Zoom in | `zoom-in` | `Filled.ZoomIn` | Settings (button scale) |
| 17 | Play | `play` | `Outlined.PlayArrow` | Home (launch), TasksDialog (resume) |
| 18 | Pause | `pause` | `Outlined.Pause` | TasksDialog |
| 19 | Swap horizontal | `swap-horizontal` | `Filled.SwapHoriz` | Settings (invert X) |
| 20 | Swap vertical | `swap-vertical` | `Filled.SwapVert` | Settings (invert Y) |
| 21 | Block | `block` | `Filled.Block` | Settings (disable gestures) |
| 22 | Touch | `touch` | `Filled.TouchApp` | Settings (disable double tap) |
| 23 | Arrow back | `arrow-back` | `AutoMirrored.Filled.ArrowBack`, `Filled.ArrowBack` | Accounts, CreateInstance, InstanceEditor, LoaderPicker, ModpackBrowser, ContentManager, Settings, MicrosoftAuth, Utils |
| 24 | Caret down | `caret-down` | `Filled.ArrowDropDown` | Home (instance selector) |
| 25 | Chevron down | `chevron-down` | `Filled.KeyboardArrowDown` | LoaderPicker, ModpackBrowser, VersionSelector |
| 26 | Chevron up | `chevron-up` | `Filled.KeyboardArrowUp` | VersionSelector |
| 27 | Chevron left | `chevron-left` | `Filled.ChevronLeft` | ContentManager, ModpackBrowser (pagination) |
| 28 | Chevron right | `chevron-right` | `Filled.ChevronRight`, `AutoMirrored.Filled.KeyboardArrowRight` | ContentManager, ModpackBrowser, CreateInstance |
| 29 | Expand more | `expand-more` | `Filled.ExpandMore`, `Outlined.ExpandMore` | ContentManager, ModpackBrowser, TasksDialog |
| 30 | Expand less | `expand-less` | `Filled.ExpandLess`, `Outlined.ExpandLess` | ContentManager, TasksDialog |
| 31 | Task list | `task-list` | `Filled.ListAlt` | Home (tasks) |
| 32 | Dashboard | `dashboard` | `Filled.Dashboard` | Home (content manager) |
| 33 | File | `file` | `AutoMirrored.Filled.InsertDriveFile` | Utils (file type fallback) |
| 34 | Document | `document` | `Filled.Description` | Settings (JVM args) |
| 35 | Article | `article` | `Filled.Article`, `Outlined.Article` | Home (logs), Utils (file type) |
| 36 | Folder | `folder` | `Filled.Folder`, `Outlined.Folder` | Home, ContentManager (data packs), Settings, Utils |
| 37 | Folder zip | `folder-zip` | `Outlined.FolderZip` | CreateInstance (modpack browser) |
| 38 | File download | `file-download` | `Filled.FileDownload` | ContentManager (import), ModpackBrowser |
| 39 | Download | `download` | `Filled.Download` | ContentManager |
| 40 | Cloud download | `cloud-download` | `Filled.CloudDownload` | ContentManager, ModpackBrowser |
| 41 | Package | `package` | `Outlined.Inventory2` | Utils (inventory) |
| 42 | Texture | `texture` | `Filled.Texture` | Settings (texture) |
| 43 | Image | `image` | `Filled.Image` | ContentManager (resource packs) |
| 44 | Map | `map` | `Outlined.Map` | Utils (map) |
| 45 | Layers | `layers` | `Filled.Layers` | ContentManager (mods), Settings (alternate surface) |
| 46 | Shader | `shader` | `Filled.WbSunny` | ContentManager (shaders) |
| 47 | Globe | `globe` | `Filled.Public` | ContentManager (worlds) |
| 48 | Skin | `skin` | `Filled.Checkroom` | Accounts, SkinCustomization |
| 49 | JavaScript | `javascript` | `Outlined.Javascript` | Utils (file type) |
| 50 | Code | `code` | `Filled.Code` | Settings (java category) |
| 51 | Flask | `flask` | `Filled.Science` | Settings (experimental category) |
| 52 | Palette | `palette` | `Filled.ColorLens` | Settings (theme) |
| 53 | Settings | `settings` | `Filled.Settings` | Home, Settings categories |
| 54 | Gamepad | `gamepad` | `Filled.Games`, `Filled.SportsEsports` | Settings (control category, deadzone, controller bindings) |
| 55 | Keyboard | `keyboard` | `Filled.Keyboard`, `Outlined.Keyboard` | Settings (keyboard autopan), Utils |
| 56 | Mouse | `mouse` | `Filled.Mouse` | Settings (mouse scale) |
| 57 | Microphone | `microphone` | `Filled.Mic` | Settings (microphone permission) |
| 58 | Notifications | `notifications` | `Filled.Notifications` | Settings (notification permission) |
| 59 | Video | `video` | `Filled.Videocam` | Settings (renderer) |
| 60 | Phone | `phone` | `Filled.PhoneAndroid` | Settings (ignore notch) |
| 61 | Android | `android` | `Filled.Android` | Settings (system vulkan) |
| 62 | Memory | `memory` | `Filled.Memory` | Settings (ANGLE, RAM allocation) |
| 63 | Storage | `storage` | `Filled.Storage` | Settings (misc category), Settings (storage) |
| 64 | SD card | `sd-card` | `Filled.SdStorage` | Settings (vulkan driver) |
| 65 | Timer | `timer` | `Filled.Timer` | Settings (long press, gyro sample rate) |
| 66 | Clock | `clock` | `Filled.Schedule` | ContentManager (version updated date) |
| 67 | Gauge | `gauge` | `Filled.Speed` | Settings (sustained performance, mouse speed, gyro sensitivity) |
| 68 | Opacity | `opacity` | `Filled.Opacity` | Settings (button transparency) |
| 69 | Text | `text` | `Filled.TextFields` | Settings (button all caps) |
| 70 | Desktop | `desktop` | `Filled.DesktopWindows` | Settings (mouse start) |
| 71 | Waves | `waves` | `Filled.Waves` | Settings (gyro smoothing) |
| 72 | Verified | `verified` | `Filled.Verified` | Settings (verify manifest) |
| 73 | Rules | `rules` | `Filled.Gavel` | Settings (memory warning) |
| 74 | Key | `key` | `Filled.VpnKey` | Settings (CurseForge key) |
| 75 | Flash | `flash` | `Filled.FlashOn` | Settings (fast startup) |

## Concept notes

- **`edit`** absorbs both `Filled.Create` and `Outlined.Edit`: Material draws the
  same pencil in two weights, and the app uses them for the same job (edit).
- **`gamepad`** absorbs `Filled.Games` and `Filled.SportsEsports`: Material's
  two gamepad glyphs differ only in detail; one well-drawn controller serves
  both the "control" category row and the "controller bindings" row.
- **`chevron-right`** absorbs `AutoMirrored.Filled.KeyboardArrowRight` and
  `Filled.ChevronRight`: the same disclosure chevron, mirrored for RTL.
- **`arrow-back`** is drawn as a left-pointing arrow rather than Material's
  arrow-with-tail, so the family keeps one arrowhead shape.
- **`cancel`** and **`clear`** stay separate because they are different jobs:
  cancelling a running task versus wiping a text field.
- **`code`** and **`javascript`** stay separate because Utils shows a
  JavaScript file type and Settings shows a Java category.

## Out of scope (raster / third-party)

`alex.png`, `steve.png`, `grassblock.png`, `forge.png`, `fabric.png`,
`neoforge.png`, `quilt.png`, `optifine.png` — loader brand marks and Minecraft
skins stay as raster assets; they are not redrawn.
