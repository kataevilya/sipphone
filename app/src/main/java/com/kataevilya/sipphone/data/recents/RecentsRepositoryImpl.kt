package com.kataevilya.sipphone.data.recents

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kataevilya.sipphone.domain.model.CallRecord
import com.kataevilya.sipphone.domain.model.CallRecordType
import com.kataevilya.sipphone.domain.repository.CallHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.recentsDataStore: DataStore<Preferences> by preferencesDataStore(name = "call_history")

class RecentsRepositoryImpl(private val context: Context) : CallHistoryRepository {

    private val historyKey = stringPreferencesKey("history_json")

    private val data = context.recentsDataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }

    override val recents: Flow<List<CallRecord>> = data
        .map { prefs -> decode(prefs[historyKey].orEmpty()) }
        .distinctUntilChanged()

    override suspend fun add(record: CallRecord) {
        context.recentsDataStore.edit { prefs ->
            val current = decode(prefs[historyKey].orEmpty())
            prefs[historyKey] = encode((listOf(record) + current).take(MAX_RECORDS))
        }
    }

    override suspend fun clear() {
        context.recentsDataStore.edit { prefs -> prefs.remove(historyKey) }
    }

    private fun encode(records: List<CallRecord>): String {
        val array = JSONArray()
        records.forEach { record ->
            array.put(
                JSONObject()
                    .put("id", record.id)
                    .put("number", record.number)
                    .put("displayName", record.displayName.orEmpty())
                    .put("type", record.type.name)
                    .put("timestamp", record.timestamp)
                    .put("durationSeconds", record.durationSeconds),
            )
        }
        return array.toString()
    }

    private fun decode(raw: String): List<CallRecord> {
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    val type = runCatching { CallRecordType.valueOf(item.optString("type")) }
                        .getOrDefault(CallRecordType.Incoming)
                    add(
                        CallRecord(
                            id = item.optString("id"),
                            number = item.optString("number"),
                            displayName = item.optString("displayName").takeIf { it.isNotBlank() },
                            type = type,
                            timestamp = item.optLong("timestamp"),
                            durationSeconds = item.optInt("durationSeconds"),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private companion object {
        const val MAX_RECORDS = 100
    }
}
