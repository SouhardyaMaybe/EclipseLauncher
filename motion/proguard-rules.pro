# ProGuard rules for the motion library
# This file is used when minifyEnabled is true (release builds)

# Keep all public API classes
-keep public class me.shadow.eclipselauncher.motion.** { *; }
-keep public interface me.shadow.eclipselauncher.motion.** { *; }
-keep public enum me.shadow.eclipselauncher.motion.** { *; }
-keep public @interface me.shadow.eclipselauncher.motion.** { *; }

# Keep annotations
-keep @interface * { *; }

# Keep public classes and their members
-keepclassmembers public class me.shadow.eclipselauncher.motion.** { *; }