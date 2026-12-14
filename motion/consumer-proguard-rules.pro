# Explicitly keep all public API classes for the motion library
-keep public class me.shadow.eclipselauncher.motion.** { *; }
-keep public interface me.shadow.eclipselauncher.motion.** { *; }
-keep public enum me.shadow.eclipselauncher.motion.** { *; }
-keep public @interface me.shadow.eclipselauncher.motion.** { *; }

# Keep annotations
-keep @interface * { *; }

# Keep public classes and their members
-keepclassmembers public class me.shadow.eclipselauncher.motion.** { *; }