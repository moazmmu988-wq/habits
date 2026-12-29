package com.moaz.habits

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

/** تخزين محلي بحت: SharedPreferences + JSON. مفيش نت، مفيش حساب، مفيش صلاحيات. */
class HabitStore(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences("habits_v1", Context.MODE_PRIVATE)
    private val _habits = MutableStateFlow(load())
    val habits: StateFlow<List<Habit>> = _habits

    private fun load(): List<Habit> {
        val raw = prefs.getString("data", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val daysArr = o.optJSONArray("days") ?: JSONArray()
                val doneArr = o.optJSONArray("done") ?: JSONArray()
                Habit(
                    id = o.optString("id", UUID.randomUUID().toString()),
                    name = o.optString("name", ""),
                    emoji = o.optString("emoji", "✅"),
                    days = (0 until daysArr.length()).map { daysArr.getInt(it) }.toSet(),
                    created = parseDate(o.optString("created", "")) ?: LocalDate.now(),
                    archived = o.optBoolean("archived", false),
                    done = (0 until doneArr.length()).mapNotNull { parseDate(doneArr.optString(it, "")) }.toSet()
                )
            }.filter { it.name.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    private fun parseDate(s: String): LocalDate? =
        runCatching { LocalDate.parse(s) }.getOrNull()

    private fun save(list: List<Habit>) {
        val arr = JSONArray()
        list.forEach { h ->
            val o = JSONObject()
            o.put("id", h.id)
            o.put("name", h.name)
            o.put("emoji", h.emoji)
            o.put("days", JSONArray(h.days.sorted()))
            o.put("created", h.created.toString())
            o.put("archived", h.archived)
            o.put("done", JSONArray(h.done.sorted().map { it.toString() }))
            arr.put(o)
        }
        prefs.edit().putString("data", arr.toString()).apply()
        _habits.value = list
    }

    fun upsert(h: Habit) {
        val list = _habits.value.toMutableList()
        val i = list.indexOfFirst { it.id == h.id }
        if (i >= 0) list[i] = h else list.add(h)
        save(list)
    }

    fun toggle(id: String, date: LocalDate) {
        save(_habits.value.map { h ->
            if (h.id != id) h else {
                val d = h.done.toMutableSet()
                if (!d.add(date)) d.remove(date)
                h.copy(done = d)
            }
        })
    }

    fun setArchived(id: String, value: Boolean) {
        save(_habits.value.map { if (it.id == id) it.copy(archived = value) else it })
    }

    fun delete(id: String) {
        save(_habits.value.filterNot { it.id == id })
    }

    companion object {
        fun newId(): String = UUID.randomUUID().toString()
    }
}
