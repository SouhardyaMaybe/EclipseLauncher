package me.shadow.eclipselauncher

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StartupMaintenanceTest {
    @Test
    fun applicationDoesNotBlockTheFirstFrameOnMaintenance() {
        val source = File("src/main/java/me/shadow/eclipselauncher/EclipseLauncherApplication.kt").readText()
        assertFalse("startup must not use runBlocking", source.contains("runBlocking"))
        assertTrue(source.contains("applicationScope.launch"))
        assertTrue(source.contains("Dispatchers.IO"))
        assertTrue(source.contains("recoverInterruptedTasks"))
    }

    @Test
    fun noOpWarmUpMethodsStayDeleted() {
        val tasks = File("src/main/java/me/shadow/eclipselauncher/data/TaskStore.kt").readText()
        val accounts = File("src/main/java/me/shadow/eclipselauncher/data/AccountStore.kt").readText()
        val instances = File("src/main/java/me/shadow/eclipselauncher/data/InstanceStore.kt").readText()
        assertTrue(tasks.contains("suspend fun recoverInterruptedTasks()"))
        assertFalse(accounts.contains("suspend fun load()"))
        assertFalse(instances.contains("suspend fun load()"))
    }
}
