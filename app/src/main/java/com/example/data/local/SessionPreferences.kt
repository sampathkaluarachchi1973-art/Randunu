package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "influencer_session")

class SessionPreferences(private val context: Context) {
    private val activeAccountKey = stringPreferencesKey("active_account_id")
    private val currencyKey = stringPreferencesKey("preferred_currency")

    val activeAccountId: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[activeAccountKey]?.takeIf { it.isNotBlank() }
    }

    val preferredCurrency: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[currencyKey] ?: "USD"
    }

    suspend fun setActiveAccountId(accountId: String?) {
        context.dataStore.edit { prefs ->
            if (accountId.isNullOrBlank()) {
                prefs.remove(activeAccountKey)
            } else {
                prefs[activeAccountKey] = accountId
            }
        }
    }

    suspend fun setPreferredCurrency(currency: String) {
        context.dataStore.edit { prefs ->
            prefs[currencyKey] = currency
        }
    }
}
