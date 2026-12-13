package me.shadow.eclipselauncher.data

import android.app.Application
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import me.shadow.eclipselauncher.data.room.AccountDao
import me.shadow.eclipselauncher.data.room.AccountEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class AccountStoreRefreshTest {
    private val context = RuntimeEnvironment.getApplication()
    private val media = MediaStorage(context)
    private val microsoft = AccountEntity(
        id = "ms-1",
        kind = AccountKind.MICROSOFT,
        username = "User",
        refreshToken = "token",
    )

    @Test
    fun offlineProfileResultReachesTheStoreCaller() = runTest {
        val store = AccountStore(FakeAccountDao(microsoft), ProfileFetcher { ProfileFetchResult.Offline })
        assertEquals(AccountRefreshResult.Offline, store.refreshSingleAccount("ms-1", media))
    }

    @Test
    fun rejectedTokenRequiresSignIn() = runTest {
        val store = AccountStore(FakeAccountDao(microsoft), ProfileFetcher { ProfileFetchResult.SignInRequired })
        assertEquals(AccountRefreshResult.SignInRequired, store.refreshSingleAccount("ms-1", media))
    }

    @Test
    fun missingTokenAlsoRequiresSignIn() = runTest {
        val store = AccountStore(
            FakeAccountDao(microsoft.copy(refreshToken = null)),
            ProfileFetcher { ProfileFetchResult.Failed },
        )
        assertEquals(AccountRefreshResult.SignInRequired, store.refreshSingleAccount("ms-1", media))
    }

    @Test
    fun localRefreshClearsMissingMediaReferences() = runTest {
        val local = AccountEntity(
            id = "local-1",
            kind = AccountKind.LOCAL,
            username = "Local",
            skinFileName = "missing-skin.png",
            capeFileName = "missing-cape.png",
        )
        val dao = FakeAccountDao(local)
        val store = AccountStore(dao, ProfileFetcher { ProfileFetchResult.Failed })
        assertEquals(AccountRefreshResult.Success, store.refreshSingleAccount("local-1", media))
        assertNull(dao.current.skinFileName)
        assertNull(dao.current.capeFileName)
    }

    private class FakeAccountDao(initial: AccountEntity) : AccountDao {
        var current = initial
        private val flow = MutableStateFlow(listOf(initial))

        override suspend fun insert(account: AccountEntity) = update(account)
        override suspend fun update(account: AccountEntity) {
            current = account
            flow.value = listOf(account)
        }
        override suspend fun delete(id: String) = Unit
        override fun getAll(): Flow<List<AccountEntity>> = flow
        override suspend fun getById(id: String): AccountEntity = current
        override suspend fun clearSelection() {
            current = current.copy(selected = false)
        }
        override suspend fun setSelected(id: String) {
            current = current.copy(selected = true)
        }
    }
}
