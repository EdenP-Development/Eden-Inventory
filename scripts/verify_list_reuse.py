#!/usr/bin/env python3
"""Rehearse the Kotlin list-copy INSERT statement in SQLite.
This does not replace Android API or device tests.
"""
from pathlib import Path
import re
import sqlite3

source = (Path(__file__).resolve().parents[1] / "app/src/main/java/com/edenpractical/inventory/InventoryDatabase.kt").read_text()
function = source.split("fun copyShoppingList(", 1)[1].split("    fun renameShoppingList(", 1)[0]
match = re.search(r'db\.execSQL\(\s*"([^"]+)" \+\s*"([^"]+)"', function)
assert match, "Could not locate list-copy SQL in Kotlin"
copy_sql = "".join(match.groups())

db = sqlite3.connect(":memory:")
db.execute("PRAGMA foreign_keys=ON")
db.executescript("""
CREATE TABLE inventories (id INTEGER PRIMARY KEY, name TEXT NOT NULL);
CREATE TABLE items (id INTEGER PRIMARY KEY, inventory_id INTEGER REFERENCES inventories(id), name TEXT NOT NULL, quantity INTEGER NOT NULL);
CREATE TABLE shopping_lists (id INTEGER PRIMARY KEY, name TEXT NOT NULL);
CREATE TABLE products (id INTEGER PRIMARY KEY, name TEXT NOT NULL);
CREATE TABLE shopping (id INTEGER PRIMARY KEY, list_id INTEGER NOT NULL REFERENCES shopping_lists(id), name TEXT NOT NULL, checked INTEGER NOT NULL, amount INTEGER NOT NULL CHECK(amount > 0), item_id INTEGER REFERENCES items(id) ON DELETE SET NULL, product_id INTEGER REFERENCES products(id) ON DELETE SET NULL);
INSERT INTO inventories VALUES (1,'Household');
INSERT INTO items VALUES (1,1,'Milk',2);
INSERT INTO shopping_lists VALUES (1,'Weekly Essentials');
INSERT INTO products VALUES (7,'Milk product');
INSERT INTO shopping VALUES (1,1,'Milk',1,2,1,7);
INSERT INTO shopping VALUES (2,1,'Bread',0,3,NULL,NULL);
""")
with db:
    db.execute("INSERT INTO shopping_lists(id,name) VALUES (2,'Next Week')")
    db.execute(copy_sql, (2,1))
original = db.execute("SELECT name,checked,amount,item_id,product_id FROM shopping WHERE list_id=1 ORDER BY id").fetchall()
copied = db.execute("SELECT name,checked,amount,item_id,product_id FROM shopping WHERE list_id=2 ORDER BY id").fetchall()
assert original == [("Milk",1,2,1,7),("Bread",0,3,None,None)], original
assert copied == [("Milk",0,2,None,7),("Bread",0,3,None,None)], copied
assert db.execute("SELECT quantity FROM items WHERE id=1").fetchone()[0] == 2
assert db.execute("PRAGMA foreign_key_check").fetchall() == []
print("PASS: source untouched, copied entries unchecked, amounts preserved, inventory links omitted, product links preserved")
