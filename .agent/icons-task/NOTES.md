# Noticed but NOT touched

- The app's Kotlin still uses Material `Icons.*` everywhere. Swapping them in was not
  asked for and no app source was modified.
- Loader brand PNGs (`forge.png`, `fabric.png`, `neoforge.png`, `quilt.png`,
  `optifine.png`, `grassblock.png`) and Steve/Alex skins are third-party raster marks;
  they are outside this icon set by design.
- `aapt2` under `/usr/lib/android-sdk/build-tools` is an x86-64 ELF binary and cannot be
  executed on this aarch64 host, so the VectorDrawables were not compiled by aapt. They
  were validated by parsing them back to SVG and rasterizing.
- `app/src/main/res/values/themes.xml` uses `android:Theme.Material.NoActionBar` rather
  than a Material3 XML theme; unrelated to this task, left alone.
- The repo already had uncommitted changes from an unrelated "motion design" task
  (`ui/motion/LivelyInteraction.kt`, `ui/motion/MotionTokens.kt`,
  `ui/motion/MotionControls.kt`, `ui/screens/ContentManagerScreen.kt`,
  `ui/motion/MotionSegmentedControlTest.kt`) and pre-existing `.agent/*` edits. Those
  were **not** touched by this task; `git diff -- app/` contains no icon-related line.
  Only `.agent/icons-task/` and `.icon-work/` were added here.
