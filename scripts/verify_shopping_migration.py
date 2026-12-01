#!/usr/bin/env python3
"""SQLite rehearsal of Kotlin migration SQL from v1 and v2 to v3.
Does not replace Android SQLiteOpenHelper instrumentation or real-device upgrade tests.
"""
from pathlib import Path
import re
import sqlite3

source = (Path(__file__).resolve().parents[1] / "app/src/main/java/com/edenpractical/inventory/InventoryDatabase.kt").read_text()
upgrade = source.split("override fun onUpgrade(", 1)[1].split("    fun inventories():", 1)[0]
statements = re.findall(r'db\.execSQL\("([^"]+)"\)', upgrade)
assert len(statements) == 8, f"Expected 8 migration statements, found {len(statements)}"

def create_old(version):
    db = sqlite3.connect(":memory:")
    db.execute("PRAGMA foreign_keys=ON")
    db.execute("CREATE TABLE inventories (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)")
    db.execute("CREATE TABLE items (id INTEGER PRIMARY KEY AUTOINCREMENT, inventory_id INTEGER NOT NULL REFERENCES inventories(id), name TEXT NOT NULL, quantity INTEGER NOT NULL)")
    db.execute("INSERT INTO inventories(name) VALUES ('Household')")
    db.execute("INSERT INTO items(inventory_id,name,quantity) VALUES (1,'milk',2)")
    if version == 2:
        db.execute("CREATE TABLE shopping_lists (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)")
        db.execute("INSERT INTO shopping_lists(id,name) VALUES (1,'Shopping List')")
        db.execute("CREATE TABLE shopping (id INTEGER PRIMARY KEY AUTOINCREMENT, list_id INTEGER NOT NULL REFERENCES shopping_lists(id), name TEXT NOT NULL, checked INTEGER NOT NULL)")
        db.execute("INSERT INTO shopping(list_id,name,checked) VALUES (1,'milk',1)")
    else:
        db.execute("CREATE TABLE shopping (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, checked INTEGER NOT NULL)")
        db.execute("INSERT INTO shopping(name,checked) VALUES ('milk',1)")
    db.commit()
    return db

for version in (1, 2):
    db = create_old(version)
    with db:
        for stmt in (statements if version == 1 else statements[-2:]):
            db.execute(stmt)
    assert db.execute("SELECT id,list_id,name,checked,amount,item_id FROM shopping").fetchall() == [(1,1,'milk',1,1,None)]
    assert db.execute("SELECT quantity FROM items WHERE id=1").fetchone() == (2,)
    db.execute("INSERT INTO shopping(list_id,name,checked,amount,item_id) VALUES (1,'more milk',0,3,1)")
    assert db.execute("PRAGMA foreign_key_check").fetchall() == []
    db.execute("DELETE FROM items WHERE id=1")
    assert db.execute("SELECT item_id FROM shopping WHERE name='more milk'").fetchone() == (None,)
    db.close()
print("PASS: v1 and v2 shopping rows, stock, checked states preserved in v3, link SET NULL works")
