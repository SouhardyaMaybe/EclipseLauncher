package me.shadow.eclipselauncher.ui.components

import androidx.compose.ui.graphics.luminance
import me.shadow.eclipselauncher.data.TaskStatus
import me.shadow.eclipselauncher.ui.theme.EclipseLightColorScheme
import me.shadow.eclipselauncher.ui.theme.UrbanDarkColorScheme
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskStatusColorTest {
    @Test
    fun statusDotsRemainVisibleInBothThemes() {
        listOf(EclipseLightColorScheme, UrbanDarkColorScheme).forEach { scheme ->
            TaskStatus.entries.forEach { status ->
                val foreground = taskStatusColor(status, scheme).luminance()
                val background = scheme.surface.luminance()
                val ratio = (maxOf(foreground, background) + 0.05f) /
                    (minOf(foreground, background) + 0.05f)
                assertTrue("$status contrast was $ratio:1", ratio >= 3.0f)
            }
        }
    }
}
