package com.edenpractical.inventory

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

/** Explicitly saved names only. No links to stock or automatic quantity changes. */
class PersonalLibrary(private val db: SQLiteDatabase) {
    fun save(raw: String): Boolean {
        val name = LibraryName.display(raw)
        return db.insertWithOnConflict("library_names", null, ContentValues().apply {
            put("name_key", LibraryName.key(name)); put("name", name)
        }, SQLiteDatabase.CONFLICT_IGNORE) != -1L
    }

    fun names(): List<String> = db.rawQuery("SELECT name FROM library_names ORDER BY name_key", null).use {
        buildList { while (it.moveToNext()) add(it.getString(0)) }
    }

    fun suggestions(prefix: String): List<String> = LibraryName.suggestions(prefix, names())

    fun remove(raw: String): Boolean =
        db.delete("library_names", "name_key=?", arrayOf(LibraryName.key(raw))) == 1
}
