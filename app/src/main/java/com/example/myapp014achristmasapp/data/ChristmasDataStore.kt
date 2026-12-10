package com.example.myapp014achristmasapp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

// Vytvoří jednu instanci DataStore pro celou aplikaci (soubor "vanoce")
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "vanoce")

// Třída pro práci s DataStore – ukládá seznam přání, ozdoby a stav světýlek.
// Seznamy se ukládají jako JSON text pod jedním klíčem.
class ChristmasDataStore(private val context: Context) {

    // Klíče, pod kterými jsou data v DataStore uložena
    companion object {
        private val WISHES_KEY = stringPreferencesKey("wishes")
        private val ORNAMENTS_KEY = stringPreferencesKey("ornaments")
        private val LIGHTS_KEY = booleanPreferencesKey("lights_on")
    }

    // ---------- PŘÁNÍ ----------

    // Flow – při každé změně v DataStore pošle nový seznam přání
    val wishesFlow: Flow<List<Wish>> = context.dataStore.data.map { prefs ->
        jsonToWishes(prefs[WISHES_KEY])
    }

    // Uloží celý seznam přání
    suspend fun saveWishes(wishes: List<Wish>) {
        context.dataStore.edit { prefs ->
            prefs[WISHES_KEY] = wishesToJson(wishes)
        }
    }

    // Jednorázově načte aktuální seznam přání
    suspend fun getWishes(): List<Wish> = wishesFlow.first()

    suspend fun addWish(wish: Wish) {
        saveWishes(getWishes() + wish)
    }

    suspend fun updateWish(wish: Wish) {
        // Najde přání se stejným id a nahradí ho novou verzí
        saveWishes(getWishes().map { if (it.id == wish.id) wish else it })
    }

    suspend fun deleteWish(wish: Wish) {
        saveWishes(getWishes().filter { it.id != wish.id })
    }

    // ---------- OZDOBY ----------

    val ornamentsFlow: Flow<List<Ornament>> = context.dataStore.data.map { prefs ->
        jsonToOrnaments(prefs[ORNAMENTS_KEY])
    }

    suspend fun saveOrnaments(ornaments: List<Ornament>) {
        context.dataStore.edit { prefs ->
            prefs[ORNAMENTS_KEY] = ornamentsToJson(ornaments)
        }
    }

    // ---------- SVĚTÝLKA ----------

    // Pokud hodnota ještě není uložená, světýlka svítí (true)
    val lightsFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[LIGHTS_KEY] ?: true
    }

    suspend fun saveLights(on: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[LIGHTS_KEY] = on
        }
    }

    // ---------- Převod na JSON a zpět ----------

    private fun wishesToJson(wishes: List<Wish>): String {
        val array = JSONArray()
        for (wish in wishes) {
            val obj = JSONObject()
            obj.put("id", wish.id)
            obj.put("title", wish.title)
            obj.put("forWhom", wish.forWhom)
            obj.put("price", wish.price)
            obj.put("bought", wish.bought)
            array.put(obj)
        }
        return array.toString()
    }

    private fun jsonToWishes(json: String?): List<Wish> {
        if (json.isNullOrEmpty()) return emptyList()
        val array = JSONArray(json)
        val list = mutableListOf<Wish>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(
                Wish(
                    id = obj.getLong("id"),
                    title = obj.getString("title"),
                    forWhom = obj.optString("forWhom"),
                    price = obj.optInt("price"),
                    bought = obj.optBoolean("bought")
                )
            )
        }
        return list
    }

    private fun ornamentsToJson(ornaments: List<Ornament>): String {
        val array = JSONArray()
        for (ornament in ornaments) {
            val obj = JSONObject()
            obj.put("emoji", ornament.emoji)
            obj.put("x", ornament.x.toDouble())
            obj.put("y", ornament.y.toDouble())
            array.put(obj)
        }
        return array.toString()
    }

    private fun jsonToOrnaments(json: String?): List<Ornament> {
        if (json.isNullOrEmpty()) return emptyList()
        val array = JSONArray(json)
        val list = mutableListOf<Ornament>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(
                Ornament(
                    emoji = obj.getString("emoji"),
                    x = obj.getDouble("x").toFloat(),
                    y = obj.getDouble("y").toFloat()
                )
            )
        }
        return list
    }
}
