/*
 * Copyright 2026 Shadow
 * SPDX-License-Identifier: Apache-2.0
 */
package me.shadow.eclipselauncher.data

import me.shadow.eclipselauncher.data.room.AccountDao
import me.shadow.eclipselauncher.data.room.AccountEntity
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface AccountRefreshResult {
    data object Success : AccountRefreshResult
    data object Offline : AccountRefreshResult
    data object SignInRequired : AccountRefreshResult
    data object Failed : AccountRefreshResult
}

@Singleton
class AccountStore @Inject constructor(
    private val dao: AccountDao,
    private val microsoftAuth: ProfileFetcher,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val state: StateFlow<AccountState> = dao.getAll()
        .map { accounts ->
            val selected = accounts.firstOrNull { it.selected } ?: accounts.firstOrNull()
            AccountState(
                accounts = accounts.map { it.toModel() },
                selectedId = selected?.id,
            )
        }
        .distinctUntilChanged()
        .stateIn(scope, SharingStarted.Eagerly, AccountState())

    suspend fun add(account: Account, select: Boolean = true): Account {
        val resolved = if (account.id.isBlank()) account.copy(id = newId()) else account
        val entity = AccountEntity.fromModel(resolved, select)
        if (select) dao.addAndSelect(entity) else dao.insert(entity)
        return resolved
    }

    suspend fun update(account: Account) {
        dao.getById(account.id)?.let { existing ->
            dao.update(AccountEntity.fromModel(account, existing.selected))
        }
    }

    suspend fun select(id: String) = dao.select(id)

    suspend fun remove(id: String) = dao.delete(id)

    suspend fun setMedia(id: String, skin: String?, cape: String?) {
        dao.getById(id)?.let { entity ->
            dao.update(entity.copy(skinFileName = skin, capeFileName = cape))
        }
    }

    /**
     * Refreshes Microsoft account profiles from the Minecraft services API.
     * For each Microsoft account with a refresh token, fetches the latest profile
     * and updates the stored skin/cape URLs and variant if they changed.
     * Call on app start and when the access token expires.
     */
    suspend fun refreshMicrosoftProfiles(media: MediaStorage) {
        val accounts = dao.getAll().first()
        val microsoftAccounts = accounts.filter { it.kind == AccountKind.MICROSOFT && it.refreshToken != null }
        for (entity in microsoftAccounts) {
            refreshSingleAccount(entity.id, media)
        }
    }

    /** Refreshes one account and reports why it could not be refreshed. */
    suspend fun refreshSingleAccount(accountId: String, media: MediaStorage): AccountRefreshResult = try {
        val entity = dao.getById(accountId) ?: return AccountRefreshResult.Failed
        when (entity.kind) {
            AccountKind.MICROSOFT -> refreshMicrosoftAccount(entity, media)
            AccountKind.LOCAL -> refreshLocalAccount(entity, media)
        }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        AccountRefreshResult.Failed
    }

    private suspend fun refreshMicrosoftAccount(
        entity: AccountEntity,
        media: MediaStorage,
    ): AccountRefreshResult {
        val refreshToken = entity.refreshToken ?: return AccountRefreshResult.SignInRequired
        return when (val result = microsoftAuth.fetchProfileResult(refreshToken)) {
            is ProfileFetchResult.Success -> storeMicrosoftProfile(entity, result.profile, media)
            ProfileFetchResult.Offline -> AccountRefreshResult.Offline
            ProfileFetchResult.SignInRequired -> AccountRefreshResult.SignInRequired
            ProfileFetchResult.Failed -> AccountRefreshResult.Failed
        }
    }

    private suspend fun storeMicrosoftProfile(
        entity: AccountEntity,
        profile: MinecraftProfile,
        media: MediaStorage,
    ): AccountRefreshResult {
        val newSkinUrl = profile.activeSkin?.url
        val newCapeUrl = profile.activeCape?.url
        val newVariant = profile.activeSkin?.variant
        val skinChanged = newSkinUrl != null && newSkinUrl != entity.skinFileName
        val capeChanged = newCapeUrl != null && newCapeUrl != entity.capeFileName
        val variantChanged = newVariant != null && newVariant != entity.skinVariant
        if (!skinChanged && !capeChanged && !variantChanged) return AccountRefreshResult.Success

        val skinFileName = if (skinChanged) {
            media.importImageFromUrl(newSkinUrl, ImportKind.SKIN) ?: return AccountRefreshResult.Failed
        } else {
            entity.skinFileName
        }
        val capeFileName = if (capeChanged) {
            media.importImageFromUrl(newCapeUrl, ImportKind.CAPE) ?: return AccountRefreshResult.Failed
        } else {
            entity.capeFileName
        }
        dao.update(
            entity.copy(
                skinFileName = skinFileName,
                capeFileName = capeFileName,
                skinVariant = newVariant ?: entity.skinVariant,
            ),
        )
        return AccountRefreshResult.Success
    }

    private suspend fun refreshLocalAccount(
        entity: AccountEntity,
        media: MediaStorage,
    ): AccountRefreshResult {
        val skinFileName = entity.skinFileName?.takeIf { media.resolve(it) != null }
        val capeFileName = entity.capeFileName?.takeIf { media.resolve(it) != null }
        if (skinFileName != entity.skinFileName || capeFileName != entity.capeFileName) {
            dao.update(entity.copy(skinFileName = skinFileName, capeFileName = capeFileName))
        }
        return AccountRefreshResult.Success
    }
}
