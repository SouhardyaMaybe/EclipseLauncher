# Explicitly keep all public API classes for the motion library
-keep public class me.shadow.eclipselauncher.motion.** { *; }
-keep public interface me.shadow.eclipselauncher.motion.** { *; }
-keep public enum me.shadow.eclipselauncher.motion.** { *; }
-keep public @interface me.shadow.eclipselauncher.motion.** { *; }

# Keep generated Kotlin classes for top-level functions (e.g., MotionTooltipKt, MotionExpandKt, etc.)
-keep public class me.shadow.eclipselauncher.motion.*Kt { *; }

# Keep annotations
-keep @interface * { *; }

# Keep public classes and their members
-keepclassmembers public class me.shadow.eclipselauncher.motion.** { *; }