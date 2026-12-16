#!/usr/bin/env python3
"""SQLite rehearsal of Kotlin migration SQL from v1 through v10 to v11.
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
supplier_sql = source.split('private fun createSupplierTable(', 1)[1].split('    private fun createProductTable(', 1)[0]
supplier_statements = re.findall(r'db\.execSQL\("([^"]+)"\)', supplier_sql)
assert len(supplier_statements) == 1
assert "if (oldVersion <= 5) createSupplierTable(db)" in upgrade
product_sql = source.split('private fun createProductTable(', 1)[1].split('    private fun addPlanProductLink(', 1)[0]
product_statements = re.findall(r'db\.execSQL\("([^"]+)"\)', product_sql)
assert len(product_statements) == 2
assert "if (oldVersion <= 6) createProductTable(db)" in upgrade
link_sql = source.split('private fun addPlanProductLink(', 1)[1].split('    private fun addInventoryProductLink(', 1)[0]
link_statements = re.findall(r'db\.execSQL\("([^"]+)"\)', link_sql)
assert len(link_statements) == 2
assert "if (oldVersion <= 7) addPlanProductLink(db)" in upgrade
inventory_link_sql = source.split('private fun addInventoryProductLink(', 1)[1].split('    private fun addShoppingProductLink(', 1)[0]
inventory_link_statements = re.findall(r'db\.execSQL\("([^"]+)"\)', inventory_link_sql)
assert len(inventory_link_statements) == 2
assert "if (oldVersion <= 8) addInventoryProductLink(db)" in upgrade
shopping_link_sql = source.split('private fun addShoppingProductLink(', 1)[1].split('    private fun createProductPreferences(', 1)[0]
shopping_link_statements = re.findall(r'db\.execSQL\("([^"]+)"\)', shopping_link_sql)
assert len(shopping_link_statements) == 2
assert "if (oldVersion <= 9) addShoppingProductLink(db)" in upgrade
preference_sql = source.split('private fun createProductPreferences(', 1)[1].split('    fun inventories():', 1)[0]
preference_statements = re.findall(r'db\.execSQL\("([^"]+)"\)', preference_sql)
assert len(preference_statements) == 1
assert re.search(r"^\s*createProductPreferences\(db\)\s*$", upgrade, re.M)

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
    if version >= 5:
        for stmt in library_statements:
            db.execute(stmt)
        db.execute("INSERT INTO library_names(name_key,name) VALUES ('posts','Posts')")
    if version >= 6:
        for stmt in supplier_statements:
            db.execute(stmt)
        db.execute("INSERT INTO suppliers(id,name_key,name) VALUES (7,'existing','Existing supplier')")
    if version >= 7:
        for stmt in product_statements:
            db.execute(stmt)
        db.execute("INSERT INTO products(id,name,supplier_id) VALUES (9,'Existing product',7)")
    if version >= 8:
        for stmt in link_statements:
            db.execute(stmt)
        db.execute("UPDATE plan_requirements SET product_id=9")
    if version >= 9:
        for stmt in inventory_link_statements:
            db.execute(stmt)
        db.execute("UPDATE items SET product_id=9")
    if version == 10:
        for stmt in shopping_link_statements:
            db.execute(stmt)
        db.execute("UPDATE shopping SET product_id=9")
    db.commit()
    return db

for version in range(1, 11):
    db = create_old(version)
    with db:
        for stmt in (statements if version == 1 else statements[-2:] if version == 2 else []) + (plan_statements if version < 4 else []) + (library_statements if version < 5 else []) + (supplier_statements if version < 6 else []) + (product_statements if version < 7 else []) + (link_statements if version < 8 else []) + (inventory_link_statements if version < 9 else []) + (shopping_link_statements if version < 10 else []) + preference_statements:
            db.execute(stmt)
    assert db.execute("SELECT id,list_id,name,checked,amount,item_id FROM shopping").fetchall() == [(1,1,'milk',1,1,None)]
    assert db.execute("SELECT quantity FROM items WHERE id=1").fetchone() == (2,)
    db.execute("INSERT INTO shopping(list_id,name,checked,amount,item_id) VALUES (1,'more milk',0,3,1)")
    assert db.execute("PRAGMA foreign_key_check").fetchall() == []
    if version >= 4:
        assert db.execute("SELECT name FROM plans").fetchall() == [("Existing plan",)]
        assert db.execute("SELECT item_id,amount FROM plan_requirements").fetchall() == [(1,2)]
        assert db.execute("SELECT product_id FROM plan_requirements").fetchone() == ((9,) if version >= 8 else (None,))
        db.execute("DELETE FROM plans")
    if version >= 5:
        assert db.execute("SELECT name FROM library_names").fetchall() == [("Posts",)]
    if version >= 6:
        assert db.execute("SELECT id,name FROM suppliers").fetchall() == [(7,"Existing supplier")]
    if version >= 7:
        assert db.execute("SELECT id,name,supplier_id FROM products").fetchall() == [(9,"Existing product",7)]
    supplier_id = db.execute("INSERT INTO suppliers(name_key,name,website) VALUES ('hardware','Hardware',NULL)").lastrowid
    product_id = db.execute("INSERT INTO products(name,supplier_id,sku) VALUES ('Post',?,'A')", (supplier_id,)).lastrowid
    db.execute("DELETE FROM suppliers WHERE id=?", (supplier_id,))
    assert db.execute("SELECT supplier_id,sku FROM products WHERE id=?", (product_id,)).fetchone() == (None,"A")
    db.execute("INSERT INTO library_names(name_key,name) VALUES ('milk','Milk')")
    assert db.execute("SELECT name FROM library_names ORDER BY name_key").fetchall() == ([("Milk",), ("Posts",)] if version >= 5 else [("Milk",)])
    db.execute("INSERT INTO plans(id,name) VALUES (1,'Project')")
    db.execute("INSERT INTO plan_requirements(plan_id,item_id,name,amount,product_id) VALUES (1,1,'milk',4,?)", (product_id,))
    assert db.execute("SELECT product_id FROM items WHERE id=1").fetchone() == ((9,) if version >= 9 else (None,))
    assert db.execute("SELECT product_id FROM shopping WHERE id=1").fetchone() == ((9,) if version == 10 else (None,))
    assert db.execute("SELECT count(*) FROM product_preferences").fetchone() == (0,)
    db.execute("INSERT INTO product_preferences(product_id,favorite,recent_order) VALUES (?,1,1)", (product_id,))
    db.execute("UPDATE shopping SET product_id=? WHERE id=1", (product_id,))
    db.execute("UPDATE items SET product_id=? WHERE id=1", (product_id,))
    db.execute("DELETE FROM products WHERE id=?", (product_id,))
    assert db.execute("SELECT count(*) FROM product_preferences").fetchone() == (0,)
    assert db.execute("SELECT quantity,product_id FROM items WHERE id=1").fetchone() == (2,None)
    assert db.execute("SELECT checked,amount,product_id FROM shopping WHERE id=1").fetchone() == (1,1,None)
    assert db.execute("SELECT item_id,amount,product_id FROM plan_requirements").fetchall() == [(1,4,None)]
    db.execute("DELETE FROM items WHERE id=1")
    assert db.execute("SELECT item_id,name,amount FROM plan_requirements").fetchall() == [(None,'milk',4)]
    db.execute("DELETE FROM plans WHERE id=1")
    assert db.execute("SELECT count(*) FROM plan_requirements").fetchone() == (0,)
    assert db.execute("PRAGMA foreign_key_check").fetchall() == []
    assert db.execute("SELECT item_id FROM shopping WHERE name='more milk'").fetchone() == (None,)
    db.close()
print("PASS: v1 through v10 records preserved in v11; product supplier detachment tested; detached plan materials and cascade tested")
