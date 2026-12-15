#!/usr/bin/env python3
"""SQLite rehearsal of Kotlin migration SQL from v1 through v5 to v6.
Does not replace Android SQLiteOpenHelper instrumentation or real-device upgrade tests.
"""
from pathlib import Path
import re
import sqlite3

source = (Path(__file__).resolve().parents[1] / "app/src/main/java/com/edenpractical/inventory/InventoryDatabase.kt").read_text()
upgrade = source.split("override fun onUpgrade(", 1)[1].split("    private fun createPlanTables(", 1)[0]
statements = re.findall(r'db\.execSQL\("([^"]+)"\)', upgrade)
assert len(statements) == 8, f"Expected 8 migration statements, found {len(statements)}"

plan_sql = source.split("private fun createPlanTables(", 1)[1].split("    private fun createLibraryTable(", 1)[0]
plan_statements = re.findall(r'db\.execSQL\("([^"]+)"\)', plan_sql)
assert len(plan_statements) == 3
library_sql = source.split('private fun createLibraryTable(', 1)[1].split('    private fun createSupplierTable(', 1)[0]
library_statements = re.findall(r'db\.execSQL\("([^"]+)"\)', library_sql)
assert len(library_statements) == 1
supplier_sql = source.split('private fun createSupplierTable(', 1)[1].split('    fun inventories():', 1)[0]
supplier_statements = re.findall(r'db\.execSQL\("([^"]+)"\)', supplier_sql)
assert len(supplier_statements) == 1
assert re.search(r"^\s*createSupplierTable\(db\)\s*$", upgrade, re.M), "v6 upgrade must invoke supplier table creation"

def create_old(version):
    db = sqlite3.connect(":memory:")
    db.execute("PRAGMA foreign_keys=ON")
    db.execute("CREATE TABLE inventories (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)")
    db.execute("CREATE TABLE items (id INTEGER PRIMARY KEY AUTOINCREMENT, inventory_id INTEGER NOT NULL REFERENCES inventories(id), name TEXT NOT NULL, quantity INTEGER NOT NULL)")
    db.execute("INSERT INTO inventories(name) VALUES ('Household')")
    db.execute("INSERT INTO items(inventory_id,name,quantity) VALUES (1,'milk',2)")
    if version >= 2:
        db.execute("CREATE TABLE shopping_lists (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)")
        db.execute("INSERT INTO shopping_lists(id,name) VALUES (1,'Shopping List')")
        db.execute("CREATE TABLE shopping (id INTEGER PRIMARY KEY AUTOINCREMENT, list_id INTEGER NOT NULL REFERENCES shopping_lists(id), name TEXT NOT NULL, checked INTEGER NOT NULL)")
        db.execute("INSERT INTO shopping(list_id,name,checked) VALUES (1,'milk',1)")
    else:
        db.execute("CREATE TABLE shopping (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, checked INTEGER NOT NULL)")
        db.execute("INSERT INTO shopping(name,checked) VALUES ('milk',1)")
    if version >= 3:
        for stmt in statements[-2:]:
            db.execute(stmt)
    if version >= 4:
        for stmt in plan_statements:
            db.execute(stmt)
        db.execute("INSERT INTO plans(name) VALUES ('Existing plan')")
        db.execute("INSERT INTO plan_requirements(plan_id,item_id,name,amount) VALUES (1,1,'milk',2)")
    if version == 5:
        for stmt in library_statements:
            db.execute(stmt)
        db.execute("INSERT INTO library_names(name_key,name) VALUES ('posts','Posts')")
    db.commit()
    return db

for version in (1, 2, 3, 4, 5):
    db = create_old(version)
    with db:
        for stmt in (statements if version == 1 else statements[-2:] if version == 2 else []) + (plan_statements if version < 4 else []) + (library_statements if version < 5 else []) + supplier_statements:
            db.execute(stmt)
    assert db.execute("SELECT id,list_id,name,checked,amount,item_id FROM shopping").fetchall() == [(1,1,'milk',1,1,None)]
    assert db.execute("SELECT quantity FROM items WHERE id=1").fetchone() == (2,)
    db.execute("INSERT INTO shopping(list_id,name,checked,amount,item_id) VALUES (1,'more milk',0,3,1)")
    assert db.execute("PRAGMA foreign_key_check").fetchall() == []
    if version >= 4:
        assert db.execute("SELECT name FROM plans").fetchall() == [("Existing plan",)]
        assert db.execute("SELECT item_id,amount FROM plan_requirements").fetchall() == [(1,2)]
        db.execute("DELETE FROM plans")
    if version == 5:
        assert db.execute("SELECT name FROM library_names").fetchall() == [("Posts",)]
    db.execute("INSERT INTO suppliers(name_key,name,website) VALUES ('hardware','Hardware',NULL)")
    assert db.execute("SELECT id,name,website FROM suppliers").fetchall() == [(1,"Hardware",None)]
    db.execute("INSERT INTO library_names(name_key,name) VALUES ('milk','Milk')")
    assert db.execute("SELECT name FROM library_names ORDER BY name_key").fetchall() == ([("Milk",), ("Posts",)] if version == 5 else [("Milk",)])
    db.execute("INSERT INTO plans(id,name) VALUES (1,'Project')")
    db.execute("INSERT INTO plan_requirements(plan_id,item_id,name,amount) VALUES (1,1,'milk',4)")
    db.execute("DELETE FROM items WHERE id=1")
    assert db.execute("SELECT item_id,name,amount FROM plan_requirements").fetchall() == [(None,'milk',4)]
    db.execute("DELETE FROM plans WHERE id=1")
    assert db.execute("SELECT count(*) FROM plan_requirements").fetchone() == (0,)
    assert db.execute("PRAGMA foreign_key_check").fetchall() == []
    assert db.execute("SELECT item_id FROM shopping WHERE name='more milk'").fetchone() == (None,)
    db.close()
print("PASS: v1 through v5 shopping, stock, plans and reusable names preserved in v6; detached plan materials and cascade tested")
