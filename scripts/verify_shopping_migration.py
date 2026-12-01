#!/usr/bin/env python3
"""Validate the SQL in InventoryDatabase.onUpgrade against a v1 shopping fixture.
This is a SQLite logic check, not an Android runtime / SQLiteOpenHelper instrumentation test.
"""
from pathlib import Path
import re
import sqlite3

source = (Path(__file__).resolve().parents[1] / "app/src/main/java/com/edenpractical/inventory/InventoryDatabase.kt").read_text()
upgrade = source.split("override fun onUpgrade(", 1)[1].split("    fun inventories():", 1)[0]
statements = re.findall(r'db\.execSQL\("([^"]+)"\)', upgrade)
assert len(statements) == 6, f"Expected exactly six v1-v2 migration SQL statements, found {len(statements)}"

db = sqlite3.connect(":memory:")
db.execute("PRAGMA foreign_keys=ON")
db.execute("CREATE TABLE shopping (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL CHECK(length(trim(name)) > 0), checked INTEGER NOT NULL DEFAULT 0 CHECK(checked IN (0,1)))")
db.executemany("INSERT INTO shopping(name,checked) VALUES (?,?)", [("milk", 0), ("bread", 1), ("eggs", 0)])
db.commit()
with db:
    for sql in statements:
        db.execute(sql)

rows = db.execute("SELECT id,list_id,name,checked FROM shopping ORDER BY id").fetchall()
assert rows == [(1,1,"milk",0),(2,1,"bread",1),(3,1,"eggs",0)], rows
assert db.execute("PRAGMA foreign_key_check").fetchall() == []
db.execute("INSERT INTO shopping_lists(name) VALUES ('Workshop')")
new_id = db.execute("SELECT last_insert_rowid()").fetchone()[0]
db.execute("INSERT INTO shopping(list_id,name,checked) VALUES (?,?,?)", (new_id, "screws", 0))
assert db.execute("SELECT count(*) FROM shopping WHERE list_id=1").fetchone()[0] == 3
assert db.execute("SELECT count(*) FROM shopping WHERE list_id=?", (new_id,)).fetchone()[0] == 1
print("PASS: v1 shopping rows, flags and IDs preserved; named lists isolated; foreign keys valid")
