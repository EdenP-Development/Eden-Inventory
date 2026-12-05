#!/usr/bin/env python3
"""SQLite rehearsal of Kotlin v1/v2/v3 -> v4 migration SQL.

This complements Android SQLiteOpenHelper instrumentation; it is not phone
upgrade acceptance. Fail if migration statements unexpectedly drift.
"""
from pathlib import Path
import re
import sqlite3

source = (Path(__file__).resolve().parents[1] / "app/src/main/java/com/edenpractical/inventory/InventoryDatabase.kt").read_text()
upgrade = source.split("override fun onUpgrade(", 1)[1].split("    fun plans(", 1)[0]
statements = re.findall(r'db\.execSQL\("([^"]+)"\)', upgrade)
assert len(statements) == 10, f"Expected 10 v1-v4 migration statements, found {len(statements)}"
assert "CREATE TABLE plans " in statements[-2]
assert "CREATE TABLE plan_requirements " in statements[-1]


def create_old(version):
    db = sqlite3.connect(":memory:")
    db.execute("PRAGMA foreign_keys=ON")
    db.execute("CREATE TABLE inventories (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)")
    db.execute("CREATE TABLE items (id INTEGER PRIMARY KEY AUTOINCREMENT, inventory_id INTEGER NOT NULL REFERENCES inventories(id), name TEXT NOT NULL, quantity INTEGER NOT NULL)")
    db.execute("INSERT INTO inventories(name) VALUES ('Household')")
    db.execute("INSERT INTO items(inventory_id,name,quantity) VALUES (1,'milk',2)")
    if version == 1:
        db.execute("CREATE TABLE shopping (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, checked INTEGER NOT NULL)")
        db.execute("INSERT INTO shopping(name,checked) VALUES ('milk',1)")
    else:
        db.execute("CREATE TABLE shopping_lists (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)")
        db.execute("INSERT INTO shopping_lists(id,name) VALUES (1,'Shopping List')")
        if version == 2:
            db.execute("CREATE TABLE shopping (id INTEGER PRIMARY KEY AUTOINCREMENT, list_id INTEGER NOT NULL REFERENCES shopping_lists(id), name TEXT NOT NULL, checked INTEGER NOT NULL)")
            db.execute("INSERT INTO shopping(list_id,name,checked) VALUES (1,'milk',1)")
        else:
            db.execute("CREATE TABLE shopping (id INTEGER PRIMARY KEY AUTOINCREMENT, list_id INTEGER NOT NULL REFERENCES shopping_lists(id), name TEXT NOT NULL, checked INTEGER NOT NULL, amount INTEGER NOT NULL, item_id INTEGER REFERENCES items(id) ON DELETE SET NULL)")
            db.execute("INSERT INTO shopping(list_id,name,checked,amount,item_id) VALUES (1,'milk',1,1,NULL)")
    db.commit()
    return db


for version, applicable in ((1, statements), (2, statements[-4:]), (3, statements[-2:])):
    db = create_old(version)
    with db:
        for stmt in applicable:
            db.execute(stmt)
    assert db.execute("SELECT id,list_id,name,checked,amount,item_id FROM shopping").fetchall() == [(1, 1, 'milk', 1, 1, None)]
    assert db.execute("SELECT quantity FROM items WHERE id=1").fetchone() == (2,)
    assert db.execute("SELECT name FROM inventories WHERE id=1").fetchone() == ('Household',)
    db.execute("INSERT INTO shopping(list_id,name,checked,amount,item_id) VALUES (1,'more milk',0,3,1)")
    db.execute("INSERT INTO plans(inventory_id,name,kind) VALUES (1,'Milk plan','recipe')")
    db.execute("INSERT INTO plan_requirements(plan_id,item_id,name,amount,unit) VALUES (1,1,'Milk',2,'each')")
    assert db.execute("PRAGMA foreign_key_check").fetchall() == []
    db.execute("DELETE FROM items WHERE id=1")
    assert db.execute("SELECT item_id FROM shopping WHERE name='more milk'").fetchone() == (None,)
    assert db.execute("SELECT item_id FROM plan_requirements WHERE name='Milk'").fetchone() == (None,)
    db.close()
print("PASS: v1, v2 and v3 stock/shopping preserved into v4; new plans and FK SET NULL valid")
