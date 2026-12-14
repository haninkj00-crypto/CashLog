package com.example.cashlog.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.cashlog.model.CashWallet
import com.example.cashlog.model.Denomination
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.util.Locale

private val Context.dataStore by preferencesDataStore(name = "eurolog_settings")

class SettingsRepository(private val context: Context) {

    val defaultAdjustmentPresets: Flow<Map<CashWallet, Map<Denomination, Int>>> = context.dataStore.data
        .map { preferences ->
            CashWallet.values().associateWith { wallet ->
                val key = stringPreferencesKey("default_adjustment_preset_${wallet.name.lowercase(Locale.ROOT)}")
                parseJsonToMap(preferences[key] ?: "{}", wallet)
            }
        }

    val defaultAdjustmentPreset: Flow<Map<Denomination, Int>> = defaultAdjustmentPresets.map { presets ->
        presets[CashWallet.BILLS] ?: emptyMap()
    }

    suspend fun saveDefaultAdjustmentPreset(wallet: CashWallet, preset: Map<Denomination, Int>) {
        val jsonString = mapToJson(preset)
        context.dataStore.edit { preferences ->
            val key = stringPreferencesKey("default_adjustment_preset_${wallet.name.lowercase(Locale.ROOT)}")
            preferences[key] = jsonString
        }
    }

    suspend fun saveDefaultAdjustmentPreset(preset: Map<Denomination, Int>) {
        saveDefaultAdjustmentPreset(CashWallet.BILLS, preset)
    }

    private fun parseJsonToMap(jsonString: String, wallet: CashWallet): Map<Denomination, Int> {
        val map = Denomination.forWallet(wallet).associateWith { 0 }.toMutableMap()
        try {
            val json = JSONObject(jsonString)
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val denomination = Denomination.valueOf(key)
                if (denomination.wallet == wallet) {
                    map[denomination] = json.getInt(key)
                }
            }
        } catch (e: Exception) {
            // Keep the all-zero defaults if parsing fails.
        }
        return map
    }

    private fun mapToJson(map: Map<Denomination, Int>): String {
        val json = JSONObject()
        map.forEach { (denom, count) ->
            json.put(denom.name, count)
        }
        return json.toString()
    }
}
