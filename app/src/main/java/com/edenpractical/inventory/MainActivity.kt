package com.edenpractical.inventory

import android.app.Activity
import android.content.Intent
import android.net.Uri
import java.io.OutputStreamWriter
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Typeface
import android.os.Build
import android.view.WindowInsets
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.AutoCompleteTextView
import android.widget.ArrayAdapter
import android.widget.Filter
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var store: InventoryDatabase
    private lateinit var page: LinearLayout
    private var activeInventoryId = 1L
    private var activeShoppingListId = 1L
    private var tab = 0
    private var activePlanId: Long? = null
    private var planOutputs = 1
    private val exportRequestCode = 601
    private val importRequestCode = 602

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Make system status icons legible against the light app surface.
        window.decorView.systemUiVisibility = window.decorView.systemUiVisibility or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        window.statusBarColor = InventoryVisuals.background
        store = InventoryDatabase(this)
        activeInventoryId = savedInstanceState?.getLong("inventory") ?: store.inventories().first().id
        tab = savedInstanceState?.getInt("tab") ?: 0
        activePlanId = savedInstanceState?.getLong("plan", 0L)?.takeIf { it > 0 }
        planOutputs = (savedInstanceState?.getInt("planOutputs", 1) ?: 1).coerceAtLeast(1)
        activeShoppingListId = savedInstanceState?.getLong("shoppingList") ?: store.shoppingLists().first().id
        draw()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putLong("inventory", activeInventoryId)
        outState.putInt("tab", tab)
        outState.putLong("plan", activePlanId ?: 0L)
        outState.putInt("planOutputs", planOutputs)
        outState.putLong("shoppingList", activeShoppingListId)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        store.close()
        super.onDestroy()
    }

    // Track only the currently presented menu for deterministic native UI verification.
    internal var activeMenuDialog: AlertDialog? = null
        private set

    private fun presentMenu(builder: AlertDialog.Builder) {
        val dialog = builder.create()
        dialog.setOnDismissListener { if (activeMenuDialog === dialog) activeMenuDialog = null }
        activeMenuDialog = dialog
        dialog.show()
    }

    private fun showAppMenu() {
        presentMenu(AlertDialog.Builder(this).setTitle("Eden Inventory")
            .setItems(arrayOf("Personal library", "Data & backup")) { _, which ->
                if (which == 0) showLibraryCategories() else showDataBackupMenu()
            }.setNegativeButton("Close", null))
    }

    private fun showLibraryCategories() {
        presentMenu(AlertDialog.Builder(this).setTitle("Personal library")
            .setItems(arrayOf("Item names", "Suppliers", "Products")) { _, which ->
                when (which) { 0 -> showLibrary(); 1 -> showSuppliers(); 2 -> showProducts() }
            }.setNegativeButton("Close", null))
    }

    private fun showSuppliers() {
        val suppliers = SavedSuppliers(store.readableDatabase).all()
        val builder = AlertDialog.Builder(this).setTitle("Suppliers")
            .setPositiveButton("Add supplier") { _, _ -> promptSupplier() }
            .setNegativeButton("Back") { _, _ -> showLibraryCategories() }
        if (suppliers.isEmpty()) {
            builder.setMessage("Save stores and suppliers you use. Websites are optional.")
        } else {
            builder.setItems(suppliers.map { it.reference.name }.toTypedArray()) { _, index ->
                showSupplierOptions(suppliers[index])
            }
        }
        presentMenu(builder)
    }

    private fun showSupplierOptions(supplier: SavedSupplier) {
        val choices = mutableListOf("Edit supplier")
        if (supplier.reference.website != null) choices.add("Open website")
        choices.add("Remove supplier")
        presentMenu(AlertDialog.Builder(this).setTitle(supplier.reference.name)
            .setItems(choices.toTypedArray()) { _, index ->
                when (choices[index]) {
                    "Edit supplier" -> promptSupplier(supplier)
                    "Open website" -> {
                        try {
                            val url = checkNotNull(ReferenceUrl.optional(supplier.reference.website))
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE))
                        } catch (_: Exception) {
                            Toast.makeText(this, "Could not open website.", Toast.LENGTH_SHORT).show()
                        }
                        showSuppliers()
                    }
                    "Remove supplier" -> AlertDialog.Builder(this).setTitle("Remove supplier?")
                        .setMessage("Remove ${supplier.reference.name} from your supplier library? Associated products will remain, but their supplier link will be removed. Inventory and shopping records will not change.")
                        .setNegativeButton("Cancel") { _, _ -> showSuppliers() }
                        .setPositiveButton("Remove") { _, _ ->
                            try {
                                SavedSuppliers(store.writableDatabase).remove(supplier.id)
                            } catch (_: Exception) {
                                Toast.makeText(this, "Could not remove supplier.", Toast.LENGTH_SHORT).show()
                            }
                            showSuppliers()
                        }.show()
                }
            }.setNegativeButton("Back") { _, _ -> showSuppliers() })
    }

    private fun promptSupplier(existing: SavedSupplier? = null) {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad(), 0, pad(), 0)
        }
        val name = EditText(this).apply {
            isSingleLine = true
            setText(existing?.reference?.name.orEmpty())
        }
        val website = EditText(this).apply {
            hint = "https://example.com"
            inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI
            isSingleLine = true
            setText(existing?.reference?.website.orEmpty())
        }
        addField(container, "Supplier name", name)
        addField(container, "Website (optional)", website)
        val dialog = AlertDialog.Builder(this).setTitle(if (existing == null) "Add supplier" else "Edit supplier")
            .setView(scrollFields(container))
            .setNegativeButton("Cancel") { _, _ -> showSuppliers() }
            .setPositiveButton("Save", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val title = try { LibraryName.display(name.text.toString()) } catch (_: IllegalArgumentException) {
                    name.error = "Enter a valid name of 1–100 characters."
                    return@setOnClickListener
                }
                val url = try { ReferenceUrl.optional(website.text.toString()) } catch (_: IllegalArgumentException) {
                    website.error = "Enter a valid HTTP or HTTPS address, or leave blank."
                    return@setOnClickListener
                }
                try {
                    val suppliers = SavedSuppliers(store.writableDatabase)
                    if (existing == null) suppliers.add(title, url)
                    else check(suppliers.update(existing.id, title, url))
                    dialog.dismiss()
                    showSuppliers()
                } catch (_: android.database.sqlite.SQLiteConstraintException) {
                    name.error = "A supplier with this name already exists."
                } catch (_: Exception) {
                    Toast.makeText(this, "Could not save supplier.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialog.show()
    }

    private fun showProducts(query: String = "") {
        val preferences = ProductPreferences(store.readableDatabase).all()
        val all = SavedProducts(store.readableDatabase).all()
        val products = LibraryRanking.products(all, preferences, query)
        val suppliers = SavedSuppliers(store.readableDatabase).all().associate { it.id to it.reference.name }
        val builder = AlertDialog.Builder(this).setTitle(if (query.isBlank()) "Products" else "Products · ${products.size} matches")
            .setPositiveButton("Add product") { _, _ -> promptProduct() }
            .setNeutralButton(if (query.isBlank()) "Search" else "Clear search") { _, _ ->
                if (query.isNotBlank()) showProducts() else promptProductSearch()
            }
            .setNegativeButton("Back") { _, _ -> showLibraryCategories() }
        if (products.isEmpty()) builder.setMessage(if (all.isEmpty()) "Save specific products for future use. Only a name is required." else "No matching products. Clear search to see all saved products.")
        else builder.setItems(products.map { product ->
            val ref = product.reference
            (if (preferences[product.id]?.favorite == true) "★ " else "") +
                listOfNotNull(ref.name, suppliers[ref.supplierId], ref.sku, ref.specifications, "#${product.id}").joinToString(" · ")
        }.toTypedArray()) { _, index -> showProductOptions(products[index], query) }
        presentMenu(builder)
    }

    private fun showProductOptions(product: SavedProduct, query: String = "") {
        val ref = product.reference
        val favorite = ProductPreferences(store.readableDatabase).all()[product.id]?.favorite == true
        val favoriteAction = if (favorite) "Remove favorite" else "Add favorite"
        val choices = mutableListOf("Edit product", favoriteAction)
        if (ref.url != null) choices.add("Open product link")
        choices.add("Remove product")
        presentMenu(AlertDialog.Builder(this).setTitle(ref.name)
            .setItems(choices.toTypedArray()) { _, index ->
                when (choices[index]) {
                    "Edit product" -> promptProduct(product)
                    favoriteAction -> {
                        try { ProductPreferences(store.writableDatabase).setFavorite(product.id, !favorite) }
                        catch (_: Exception) { Toast.makeText(this, "Could not update favorite.", Toast.LENGTH_SHORT).show() }
                        showProducts(query)
                    }
                    "Open product link" -> {
                        try {
                            val url = checkNotNull(ReferenceUrl.optional(ref.url))
                            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE))
                        } catch (_: Exception) {
                            Toast.makeText(this, "Could not open product link.", Toast.LENGTH_SHORT).show()
                        }
                        showProducts(query)
                    }
                    "Remove product" -> AlertDialog.Builder(this).setTitle("Remove product?")
                        .setMessage("Remove ${ref.name} from the library? Existing inventory, shopping and plan records will not change.")
                        .setNegativeButton("Cancel") { _, _ -> showProducts(query) }
                        .setPositiveButton("Remove") { _, _ ->
                            try { SavedProducts(store.writableDatabase).remove(product.id) }
                            catch (_: Exception) { Toast.makeText(this, "Could not remove product.", Toast.LENGTH_SHORT).show() }
                            showProducts(query)
                        }.show()
                }
            }.setNegativeButton("Back") { _, _ -> showProducts(query) })
    }

    private fun promptProductSearch() {
        val input = EditText(this).apply {
            hint = "Name, SKU or specifications"
            isSingleLine = true
        }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad(), 0, pad(), 0)
        }
        addField(container, "Search saved products", input)
        AlertDialog.Builder(this).setTitle("Search products")
            .setView(scrollFields(container))
            .setPositiveButton("Search") { _, _ -> showProducts(input.text.toString().trim()) }
            .setNegativeButton("Cancel") { _, _ -> showProducts() }.show()
    }

    private fun promptProduct(existing: SavedProduct? = null) {
        val ref = existing?.reference
        val suppliers = SavedSuppliers(store.readableDatabase).all()
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad(), 0, pad(), 0)
        }
        fun field(title: String, initial: String?): EditText = EditText(this).apply {
            isSingleLine = true
            setText(initial.orEmpty())
            addField(container, title, this)
        }
        val name = field("Product name", ref?.name)
        container.addView(label("Supplier (optional)"))
        val supplier = android.widget.Spinner(this)
        supplier.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item,
            listOf("No supplier") + suppliers.map { it.reference.name }).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        supplier.setSelection((suppliers.indexOfFirst { it.id == ref?.supplierId } + 1).coerceAtLeast(0))
        container.addView(supplier)
        val url = field("Product URL (optional)", ref?.url)
        url.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI
        val sku = field("SKU / Model (optional)", ref?.sku)
        val specs = field("Specifications (optional)", ref?.specifications)
        val dialog = AlertDialog.Builder(this).setTitle(if (existing == null) "Add product" else "Edit product")
            .setView(scrollFields(container))
            .setNegativeButton("Cancel") { _, _ -> showProducts() }
            .setPositiveButton("Save", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val title = try { LibraryName.display(name.text.toString()) } catch (_: IllegalArgumentException) {
                    name.error = "Enter a valid name of 1–100 characters."
                    return@setOnClickListener
                }
                val link = try { ReferenceUrl.optional(url.text.toString()) } catch (_: IllegalArgumentException) {
                    url.error = "Enter a valid HTTP or HTTPS address, or leave blank."
                    return@setOnClickListener
                }
                val candidate = try {
                    ProductReference.validated(title, suppliers.getOrNull(supplier.selectedItemPosition - 1)?.id,
                        link, sku.text.toString(), specs.text.toString())
                } catch (_: IllegalArgumentException) {
                    Toast.makeText(this, "Check SKU (100 characters) and specifications (500 characters).", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
                try {
                    val products = SavedProducts(store.writableDatabase)
                    if (existing == null) products.add(candidate) else check(products.update(existing.id, candidate))
                    dialog.dismiss()
                    showProducts()
                } catch (_: Exception) {
                    Toast.makeText(this, "Could not save product.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialog.show()
    }

    private fun showLibrary(query: String = "") {
        val library = PersonalLibrary(store.writableDatabase)
        val names = library.names()
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad(), 0, pad(), 0)
        }
        val search = EditText(this).apply {
            hint = "Search saved names"
            isSingleLine = true
            setText(query)
        }
        addField(container, "Search library", search)
        val status = label("")
        container.addView(status)
        val list = android.widget.ListView(this)
        container.addView(list, LinearLayout.LayoutParams(-1, dp(240)))
        val adapter = ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, mutableListOf<String>())
        list.adapter = adapter
        fun refresh() {
            val matches = LibraryName.search(search.text.toString(), names)
            adapter.setNotifyOnChange(false)
            adapter.clear()
            adapter.addAll(matches)
            adapter.notifyDataSetChanged()
            status.text = when {
                names.isEmpty() -> "Save frequently used names to reuse them later."
                matches.isEmpty() -> "No matching names."
                else -> "${matches.size} of ${names.size} saved names"
            }
        }
        val dialog = AlertDialog.Builder(this).setTitle("Personal library")
            .setView(container)
            .setPositiveButton("Add name") { _, _ -> promptLibraryName() }
            .setNegativeButton("Back") { _, _ -> showLibraryCategories() }.create()
        list.setOnItemClickListener { _, _, position, _ ->
            val name = adapter.getItem(position) ?: return@setOnItemClickListener
            val currentQuery = search.text.toString()
            AlertDialog.Builder(this).setTitle(name)
                .setMessage("Remove this saved suggestion? Existing inventory, shopping and plan records will not change.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Remove") { _, _ ->
                    library.remove(name)
                    dialog.dismiss()
                    showLibrary(currentQuery)
                }.show()
        }
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { refresh() }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        refresh()
        dialog.window?.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
        dialog.show()
    }

    private fun promptLibraryName() {
        val input = EditText(this).apply { hint = "Item or material name"; isSingleLine = true }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad(), 0, pad(), 0)
        }
        addField(container, "Reusable name", input)
        val dialog = AlertDialog.Builder(this).setTitle("Save reusable name")
            .setView(scrollFields(container))
            .setNegativeButton("Cancel") { _, _ -> showLibrary() }
            .setPositiveButton("Save", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                try {
                    val added = PersonalLibrary(store.writableDatabase).save(input.text.toString())
                    if (!added) {
                        input.error = "This name is already saved."
                    } else {
                        dialog.dismiss()
                        showLibrary()
                    }
                } catch (_: IllegalArgumentException) {
                    input.error = "Enter a valid name of 1–100 characters."
                } catch (_: Exception) {
                    input.error = "Could not save this name."
                }
            }
        }
        dialog.show()
    }

    private fun showDataBackupMenu() {
        presentMenu(AlertDialog.Builder(this)
            .setTitle("Data & backup")
            .setItems(arrayOf("Export data", "Restore data")) { _, which ->
                if (which == 0) beginExport() else beginRestore()
            }
            .setNegativeButton("Close", null))
    }

    private fun beginExport() {
        AlertDialog.Builder(this)
            .setTitle("Export a copy of your data?")
            .setMessage("The JSON file includes inventory, shopping entries, saved plans, reusable library names, suppliers and products in readable, unencrypted text. Choose a safe destination. Export is available; restoring this file requires using the separate Restore option and replacing current data.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Choose location") { _, _ ->
                val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "application/json"
                    putExtra(Intent.EXTRA_TITLE, "eden-inventory-backup.json")
                }
                startActivityForResult(intent, exportRequestCode)
            }.show()
    }

    @Deprecated("Uses the standard Android document picker for the provisional export UI.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode != RESULT_OK) return
        if (requestCode == importRequestCode) {
            data?.data?.let { readRestorePreview(it) }
            return
        }
        if (requestCode != exportRequestCode) return
        val destination: Uri = data?.data ?: return
        try {
            val snapshot = InventoryExport.create(store.readableDatabase)
            contentResolver.openOutputStream(destination, "w")?.use { output ->
                OutputStreamWriter(output, Charsets.UTF_8).use { writer -> writer.write(snapshot) }
            } ?: throw IllegalStateException("Document provider did not open output stream")
            Toast.makeText(this, "Export saved. Keep the file somewhere safe.", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(this, "Export failed. Do not rely on this file.", Toast.LENGTH_LONG).show()
        }
    }

    private fun beginRestore() {
        AlertDialog.Builder(this)
            .setTitle("Restore saved data?")
            .setMessage("Choose an Eden Inventory JSON export. After validation you can confirm replacement of ALL current inventories, shopping lists, saved plans, reusable library names, suppliers and products. Older backups without these sections will clear them, including product favorites and recent-use history. This cannot be undone. Export your current data first.")
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Choose file") { _, _ ->
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "application/json"
                }
                startActivityForResult(intent, importRequestCode)
            }.show()
    }

    private fun readRestorePreview(uri: Uri) {
        try {
            val text = contentResolver.openInputStream(uri)?.use { stream ->
                // Bound input BEFORE decoding; an arbitrary document provider may return large files.
                val bytes = java.io.ByteArrayOutputStream()
                val chunk = ByteArray(8192)
                while (true) {
                    val read = stream.read(chunk)
                    if (read < 0) break
                    bytes.write(chunk, 0, read)
                    require(bytes.size() <= InventoryRestore.MAX_CHARS) { "File too large" }
                }
                val decoder = Charsets.UTF_8.newDecoder()
                    .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
                    .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT)
                decoder.decode(java.nio.ByteBuffer.wrap(bytes.toByteArray())).toString()
            } ?: throw IllegalStateException("Unable to open file")
            val preview = InventoryRestore.preview(text)
            AlertDialog.Builder(this)
                .setTitle("Replace current data?")
                .setMessage("Validated export contains ${preview.inventories} inventories, ${preview.items} items, ${preview.lists} shopping lists, ${preview.entries} shopping entries, ${preview.plans} plans and ${preview.materials} plan materials and ${preview.libraryNames} reusable names and ${preview.suppliers} suppliers and ${preview.products} products. Older backups without library, supplier or product sections will clear those records. Backups without preference history clear favorites and recent use. ALL current app data will be replaced. Existing inventory links and quantities will change. This cannot be undone.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Replace everything") { _, _ ->
                    try {
                        InventoryRestore.restore(store.writableDatabase, text)
                        activePlanId = null
                        activeInventoryId = store.inventories().first().id
                        activeShoppingListId = store.shoppingLists().first().id
                        draw()
                        Toast.makeText(this, "Restore completed.", Toast.LENGTH_LONG).show()
                    } catch (e: Exception) {
                        Toast.makeText(this, "Restore failed; no replacement was committed.", Toast.LENGTH_LONG).show()
                    }
                }.show()
        } catch (e: Exception) {
            Toast.makeText(this, "Invalid or unsupported backup file. No data changed.", Toast.LENGTH_LONG).show()
        }
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density + 0.5f).toInt()
    private fun pad() = dp(16)

    private fun draw() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad(), pad(), pad(), pad())
            setBackgroundColor(InventoryVisuals.background)
        }
        // Android 15 draws target-35 app content edge-to-edge.
        // Reserve status/navigation insets while preserving the app layout.
        if (Build.VERSION.SDK_INT >= 35) {
            root.setOnApplyWindowInsetsListener { view, insets ->
                val bars = insets.getInsets(WindowInsets.Type.systemBars())
                view.setPadding(pad(), pad() + bars.top, pad(), pad() + bars.bottom)
                insets
            }
        }
        val heading = TextView(this).apply {
            text = "Eden Inventory"
            textSize = 26f
            setTypeface(null, Typeface.BOLD)
            setTextColor(InventoryVisuals.ink)
        }
        root.addView(row(heading, action("Menu") { showAppMenu() }.apply {
            isAllCaps = false
            textSize = 12f
            minWidth = 0
            minimumWidth = 0
        }))
        root.addView(TextView(this).apply { text = "Your supplies, your way. Offline."; textSize = 14f; setTextColor(InventoryVisuals.muted) })
        // Keep backups discoverable without making uncommon/destructive actions
        // compete with Inventory and Shopping for the primary screen space.
        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("Inventory", "Shopping", "Plans").forEachIndexed { index, name ->
            tabs.addView(Button(this).apply {
                text = name
                isAllCaps = false
                minWidth = 0
                minimumWidth = 0
                setPadding(dp(4), dp(4), dp(4), dp(4))
                setSingleLine(true)
                setAutoSizeTextTypeUniformWithConfiguration(10, 16, 1, android.util.TypedValue.COMPLEX_UNIT_SP)
                // Show active tab via contrast, not disabled-button styling.
                val selected = index == tab
                isSelected = selected
                styleAction(this, primary = selected)
                setPadding(dp(4), dp(4), dp(4), dp(4))
                contentDescription = "$name tab" + if (selected) ", selected" else ""
                setOnClickListener { if (tab != index) { tab = index; draw() } }
            }, LinearLayout.LayoutParams(0, dp(52), 1f).apply { setMargins(dp(2), dp(4), dp(2), dp(8)) })
        }
        root.addView(tabs)
        val scroll = ScrollView(this).apply { isFillViewport = true }
        page = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(page)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        when (tab) {
            0 -> drawInventory()
            1 -> drawShopping()
            else -> drawPlans()
        }
    }

    private fun label(text: String, big: Boolean = false): TextView = TextView(this).apply {
        this.text = text
        textSize = if (big) 19f else 16f
        setTextColor(InventoryVisuals.ink)
        setPadding(0, pad() / 2, 0, pad() / 2)
        if (big) setTypeface(null, Typeface.BOLD)
    }

    private fun styleAction(button: Button, primary: Boolean = false) {
        button.backgroundTintList = null
        button.background = InventoryVisuals.button(
            if (primary) InventoryVisuals.primary else InventoryVisuals.secondary,
            dp(InventoryVisuals.radiusDp).toFloat(), primary)
        button.setTextColor(if (primary) InventoryVisuals.onPrimary else InventoryVisuals.ink)
        button.stateListAnimator = null
        button.elevation = 0f
        button.minHeight = dp(InventoryVisuals.touchDp)
        button.minimumHeight = dp(InventoryVisuals.touchDp)
        button.setPadding(dp(12), dp(8), dp(12), dp(8))
    }

    private fun action(text: String, onClick: () -> Unit): Button = Button(this).apply {
        this.text = text
        isAllCaps = false
        styleAction(this, primary = text.startsWith("+ "))
        setOnClickListener { onClick() }
    }

    private fun row(vararg views: View): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        views.forEach { view ->
            addView(view, if (view is TextView && view !is Button) {
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            } else LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                marginStart = dp(4)
                marginEnd = dp(4)
            })
        }
    }

    private fun drawInventory() {
        val choices = store.inventories()
        if (choices.none { it.id == activeInventoryId }) activeInventoryId = choices.first().id
        val current = choices.first { it.id == activeInventoryId }
        page.addView(row(label(current.name, true), action("Manage") {
            val names = choices.map { it.name }.toTypedArray()
            AlertDialog.Builder(this).setTitle("Choose inventory")
                .setSingleChoiceItems(names, choices.indexOfFirst { it.id == current.id }) { dialog, index ->
                    activeInventoryId = choices[index].id; dialog.dismiss(); draw()
                }
                .setNeutralButton("Options") { _, _ -> inventoryOptions(current) }
                .setPositiveButton("New inventory") { _, _ -> prompt("New inventory", "Inventory name") { name ->
                    activeInventoryId = store.addInventory(name); draw()
                } }.setNegativeButton("Cancel", null).show()
        }))
        page.addView(action("+ Add item") { promptItem() })
        val items = store.items(activeInventoryId)
        page.addView(label(if (items.isEmpty()) "No items yet. Add your first item." else "${items.size} tracked ${if (items.size == 1) "item" else "items"}"))
        val productReferences = SavedProducts(store.readableDatabase).all().associateBy { it.id }
        items.forEach { item ->
            val low = QuantityRules.isLow(item.quantity, item.minimum)
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = InventoryVisuals.shape(InventoryVisuals.surface, dp(12).toFloat(), dp(1))
                setPadding(dp(12), dp(8), dp(12), dp(12))
            }
            card.addView(label("${item.name} · ${item.quantity} on hand" + if (low) " · LOW" else "", true))
            if (low) card.addView(label("Low stock · threshold ${item.minimum}").apply {
                setTextColor(InventoryVisuals.warningInk)
                background = InventoryVisuals.shape(InventoryVisuals.warningSurface, dp(8).toFloat())
                setPadding(dp(8), dp(6), dp(8), dp(6))
            })
            val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            listOf(
                action("−") { adjust(item.id, -1) }.apply { contentDescription = "Decrease ${item.name} quantity" },
                action("+") { adjust(item.id, 1) }.apply { contentDescription = "Increase ${item.name} quantity" },
                action("Options") { inventoryItemOptions(item, productReferences[item.productId]) }.apply { contentDescription = "Options for ${item.name}" }
            ).forEachIndexed { index, button ->
                button.minWidth = 0
                button.minimumWidth = 0
                controls.addView(button, LinearLayout.LayoutParams(0, -2, 1f).apply {
                    if (index > 0) marginStart = dp(8)
                })
            }
            card.addView(controls, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
            card.addView(action(if (low) "Replenish — add to shopping list" else "Add to shopping list") {
                chooseReplenishmentList(item)
            }.apply { styleAction(this, primary = low) }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
            productReferences[item.productId]?.let { product ->
                card.addView(label("Product: ${product.reference.name}").apply {
                    textSize = 14f
                    setTextColor(InventoryVisuals.muted)
                })
            }
            page.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
        }
    }

    private fun inventoryItemOptions(item: StockItem, product: SavedProduct?) {
        val options = listOf("Edit item") + if (product != null) listOf("Product: ${product.reference.name}") else emptyList()
        presentMenu(AlertDialog.Builder(this).setTitle(item.name)
            .setItems(options.toTypedArray()) { _, index ->
                if (index == 0) promptItem(item)
                else if (product != null) showMaterialProductDetails(product)
            }.setNegativeButton("Cancel", null))
    }

    private fun chooseReplenishmentList(item: StockItem) {
        val lists = store.shoppingLists()
        AlertDialog.Builder(this).setTitle("Add ${item.name} to shopping list")
            .setItems(lists.map { it.name }.toTypedArray()) { _, index ->
                promptReplenishment(item, lists[index])
            }.setPositiveButton("New list") { _, _ ->
                promptReplenishment(item, null)
            }.setNegativeButton("Cancel", null).show()
    }

    private fun promptReplenishment(item: StockItem, destination: ShoppingList?) {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad(), 0, pad(), 0)
        }
        container.addView(label("${item.name} · ${item.quantity} on hand"))
        container.addView(label("Linked to inventory. Stock changes only after explicit restock."))
        val newName = if (destination == null) EditText(this).apply {
            hint = "List name"
            addField(container, "New shopping list", this)
        } else null
        val pending = destination?.let { list ->
            store.shopping(list.id).filter { !it.checked && it.itemId == item.id }
        }.orEmpty()
        var replaceId: Long? = null
        val suggested = (item.minimum.toLong() - item.quantity.toLong() + 1L)
            .coerceIn(1L, Int.MAX_VALUE.toLong()).toInt()
        val amount = EditText(this).apply {
            inputType = 2
            setText(suggested.toString())
        }
        if (pending.isNotEmpty()) {
            container.addView(label("Already pending: ${pending.sumOf { it.amount.toLong() }}"))
            val options = android.widget.Spinner(this)
            val choices = listOf("Add separate entry") + pending.map {
                "Replace quantity: ${it.name} × ${it.amount} (#${it.id})"
            }
            options.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, choices)
            options.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) { replaceId = null }
                override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                    replaceId = pending.getOrNull(position - 1)?.id
                }
            }
            container.addView(options)
        }
        addField(container, "Quantity to buy (new total when replacing)", amount)
        val dialog = AlertDialog.Builder(this)
            .setTitle(destination?.let { "Add to ${it.name}" } ?: "Create list and add item")
            .setView(scrollFields(container)).setNegativeButton("Cancel", null)
            .setPositiveButton("Confirm", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val count = amount.text.toString().toIntOrNull()
                val listName = newName?.text?.toString()?.trim()
                if (count == null || count <= 0 || (newName != null && (listName.isNullOrEmpty() || listName.length > 100))) {
                    Toast.makeText(this, "Enter a positive quantity and valid list name.", Toast.LENGTH_SHORT).show()
                } else {
                    try {
                        store.transferStockToShopping(item.id, destination?.id ?: 0L, count, replaceId, listName)
                    } catch (_: Exception) {
                        Toast.makeText(this, "Could not add to shopping list.", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    recordProductUseAfterSave(item.productId)
                    dialog.dismiss()
                    Toast.makeText(this, "Shopping list updated.", Toast.LENGTH_SHORT).show()
                    draw()
                }
            }
        }
        dialog.show()
    }

    private fun inventoryOptions(current: Inventory) {
        AlertDialog.Builder(this).setTitle(current.name)
            .setItems(arrayOf("Rename inventory", "Delete empty inventory")) { _, index ->
                if (index == 0) {
                    prompt("Rename inventory", current.name) { name ->
                        check(store.renameInventory(current.id, name)); draw()
                    }
                } else if (store.inventories().size <= 1) {
                    Toast.makeText(this, "Keep at least one inventory.", Toast.LENGTH_SHORT).show()
                } else if (store.items(current.id).isNotEmpty()) {
                    AlertDialog.Builder(this).setTitle("Inventory contains items")
                        .setMessage("Only empty inventories can be deleted. This protects your stock and linked plans.")
                        .setPositiveButton("OK", null).show()
                } else {
                    AlertDialog.Builder(this).setTitle("Delete ${current.name}?")
                        .setMessage("This removes only this empty inventory. It cannot be undone.")
                        .setNegativeButton("Cancel", null)
                        .setPositiveButton("Delete") { _, _ ->
                            if (store.deleteEmptyInventory(current.id)) {
                                activeInventoryId = store.inventories().first().id; draw()
                            } else Toast.makeText(this, "Inventory could not be deleted.", Toast.LENGTH_SHORT).show()
                        }.show()
                }
            }.setNegativeButton("Cancel", null).show()
    }

    private fun adjust(id: Long, delta: Int) {
        if (store.adjustItem(id, delta)) draw()
        else Toast.makeText(this, "Quantity cannot go below zero or exceed the allowed range.", Toast.LENGTH_SHORT).show()
    }

    private fun rememberNameOption(container: LinearLayout) = android.widget.CheckBox(this).apply {
        text = "Remember this name"
        isChecked = false
        container.addView(this)
    }

    // Run only after the primary record has saved. A failed optional library write
    // must not invite the user to retry an already successful stock/list insertion.
    private fun recordProductUseAfterSave(productId: Long?) {
        if (productId == null) return
        try { ProductPreferences(store.writableDatabase).markUsed(productId) }
        catch (_: Exception) {
            Toast.makeText(this, "Record saved, but recent product history could not be updated.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun rememberAfterSave(option: android.widget.CheckBox, name: String) {
        if (!option.isChecked) return
        try {
            PersonalLibrary(store.writableDatabase).save(name)
        } catch (_: Exception) {
            Toast.makeText(this, "Record saved, but the reusable name could not be saved.", Toast.LENGTH_LONG).show()
        }
    }

    private fun reusableNameField(): AutoCompleteTextView {
        val names = PersonalLibrary(store.readableDatabase).names()
        return AutoCompleteTextView(this).apply {
            threshold = 1
            setAdapter(object : ArrayAdapter<String>(this@MainActivity, android.R.layout.simple_dropdown_item_1line) {
                private val nameFilter = object : Filter() {
                    override fun performFiltering(constraint: CharSequence?): FilterResults {
                        val matches = LibraryName.suggestions(constraint?.toString().orEmpty(), names)
                        return FilterResults().apply { values = matches; count = matches.size }
                    }
                    override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                        @Suppress("UNCHECKED_CAST")
                        val matches = results?.values as? List<String> ?: emptyList()
                        setNotifyOnChange(false)
                        clear()
                        addAll(matches)
                        notifyDataSetChanged()
                    }
                }
                override fun getFilter(): Filter = nameFilter
            })
        }
    }

    /** Keep field purpose visible even after a value replaces the hint. */
    private fun addField(container: LinearLayout, title: String, field: EditText) {
        field.id = View.generateViewId()
        field.isSingleLine = true
        container.addView(TextView(this).apply {
            text = title
            textSize = 14f
            setTextColor(InventoryVisuals.ink)
            setPadding(dp(4), dp(8), dp(4), 0)
            labelFor = field.id
        })
        container.addView(field, LinearLayout.LayoutParams(-1, -2))
    }

    private fun scrollFields(container: LinearLayout) = ScrollView(this).apply {
        isFillViewport = false
        addView(container)
    }

    private fun promptItem(existing: StockItem? = null) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad(), 0, pad(), 0)
        }
        val name = reusableNameField().apply {
            hint = "Item name"; inputType = 1; isSingleLine = true
            setText(existing?.name ?: "")
        }
        val quantity = EditText(this).apply {
            hint = "Quantity (default 0)"; inputType = 2
            if (existing != null) setText(existing.quantity.toString())
        }
        val minimum = EditText(this).apply {
            hint = "Low stock at (default 0)"; inputType = 2
            if (existing != null) setText(existing.minimum.toString())
        }
        addField(layout, "Item name", name)
        addField(layout, "Quantity on hand", quantity)
        addField(layout, "Low-stock threshold", minimum)
        val selectedProductId = addProductPicker(layout, name, existing?.productId)
        val remember = rememberNameOption(layout)
        val builder = AlertDialog.Builder(this).setTitle(if (existing == null) "Add item" else "Edit item")
            .setView(scrollFields(layout)).setNegativeButton("Cancel", null).setPositiveButton("Save", null)
        if (existing != null) builder.setNeutralButton("Delete", null)
        val dialog = builder.create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val q = quantity.text.toString().toIntOrNull() ?: if (quantity.text.isBlank()) 0 else -1
                val min = minimum.text.toString().toIntOrNull() ?: if (minimum.text.isBlank()) 0 else -1
                if (name.text.isBlank() || q < 0 || min < 0) {
                    Toast.makeText(this, "Enter a name and valid nonnegative quantities.", Toast.LENGTH_SHORT).show()
                } else try {
                    if (existing == null) {
                        store.addItem(activeInventoryId, name.text.toString(), q, min, selectedProductId())
                    } else {
                        check(store.updateItem(existing.id, activeInventoryId, name.text.toString(), q, min, selectedProductId()))
                    }
                    recordProductUseAfterSave(selectedProductId())
                    rememberAfterSave(remember, name.text.toString())
                    dialog.dismiss(); draw()
                } catch (e: Exception) {
                    Toast.makeText(this, "Could not save item.", Toast.LENGTH_SHORT).show()
                }
            }
            if (existing != null) {
                dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener {
                    AlertDialog.Builder(this).setTitle("Delete ${existing.name}?")
                        .setMessage("This removes the item from this inventory. It cannot be undone.")
                        .setPositiveButton("Delete") { _, _ ->
                            if (store.deleteItem(existing.id, activeInventoryId)) {
                                dialog.dismiss(); draw()
                            } else Toast.makeText(this, "Item no longer exists.", Toast.LENGTH_SHORT).show()
                        }.setNegativeButton("Cancel", null).show()
                }
            }
        }
        dialog.show()
    }

    private fun drawShopping() {
        val lists = store.shoppingLists()
        if (lists.none { it.id == activeShoppingListId }) activeShoppingListId = lists.first().id
        val selected = lists.first { it.id == activeShoppingListId }
        page.addView(row(label(selected.name, true), action("Manage") {
            AlertDialog.Builder(this).setTitle("Choose shopping list")
                .setSingleChoiceItems(lists.map { it.name }.toTypedArray(), lists.indexOfFirst { it.id == selected.id }) { dialog, index ->
                    activeShoppingListId = lists[index].id; dialog.dismiss(); draw()
                }
                .setNeutralButton("Options") { _, _ -> shoppingListOptions(selected) }
                .setPositiveButton("New list") { _, _ ->
                    prompt("Create shopping list", "List name") { name ->
                        activeShoppingListId = store.addShoppingList(name); draw()
                    }
                }.setNegativeButton("Cancel", null).show()
        }))
        page.addView(action("+ Add to list") { promptShoppingEntry() })
        page.addView(action("Add stock item to list") {
            val all = store.inventories().flatMap { inv ->
                store.items(inv.id).map { item -> inv.name to item }
            }
            if (all.isEmpty()) {
                Toast.makeText(this, "Add an inventory item first.", Toast.LENGTH_SHORT).show()
            } else {
                val labels = all.map { (inventory, item) -> "$inventory · ${item.name}" }.toTypedArray()
                AlertDialog.Builder(this).setTitle("Select stock item")
                    .setItems(labels) { _, index ->
                        val selectedItem = all[index].second
                        promptShoppingEntry(selectedItem)
                    }.setNegativeButton("Cancel", null).show()
            }
        })
        val entries = store.shopping(activeShoppingListId)
        page.addView(label(if (entries.isEmpty()) "Your list is empty. Add milk, bread, or anything else." else
            "${entries.count { !it.checked }} still to get · ${entries.count { it.checked }} completed"))
        val productReferences = SavedProducts(store.readableDatabase).all().associateBy { it.id }
        val inventoryNames = store.inventories().flatMap { inventory ->
            store.items(inventory.id).map { it.id to inventory.name }
        }.toMap()
        var previousChecked: Boolean? = null
        entries.forEach { entry ->
            if (previousChecked != entry.checked) {
                page.addView(label(if (entry.checked) "Completed" else "To get", true))
                previousChecked = entry.checked
            }
            val entryCard = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = InventoryVisuals.shape(InventoryVisuals.surface, dp(12).toFloat(), dp(1))
                setPadding(dp(12), dp(8), dp(12), dp(12))
            }
            entryCard.addView(label((if (entry.checked) "✓ " else "○ ") + entry.name + " × " + entry.amount, true).apply {
                if (entry.checked) {
                    paintFlags = paintFlags or android.graphics.Paint.STRIKE_THRU_TEXT_FLAG
                    setTextColor(InventoryVisuals.muted)
                }
            })
            entryCard.addView(label(if (entry.itemId == null) "No inventory link" else
                "Linked to ${inventoryNames[entry.itemId] ?: "inventory"}").apply {
                textSize = 14f
                setTextColor(InventoryVisuals.muted)
            })
            val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            listOf(
                action(if (entry.checked) "Undo" else "Got it") {
                    store.setShoppingChecked(entry.id, !entry.checked); draw()
                }.apply { styleAction(this, primary = !entry.checked); contentDescription = if (entry.checked) "Undo ${entry.name}" else "Got it: ${entry.name}" },
                action("Options") { shoppingEntryOptions(entry) }.apply { contentDescription = "Options for ${entry.name}" }
            ).forEachIndexed { index, button ->
                button.minWidth = 0
                button.minimumWidth = 0
                controls.addView(button, LinearLayout.LayoutParams(0, -2, 1f).apply {
                    if (index > 0) marginStart = dp(8)
                })
            }
            entryCard.addView(controls, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(4) })
            if (entry.itemId != null && entry.checked) {
                entryCard.addView(action("Restock inventory") {
                    AlertDialog.Builder(this).setTitle("Add ${entry.amount} to stock?")
                        .setMessage("This updates the linked inventory item once. Unchecking alone never changes stock.")
                        .setPositiveButton("Confirm") { _, _ ->
                            if (store.confirmRestock(entry.id, entry.listId)) draw()
                            else Toast.makeText(this, "Unable to restock. Check the item and quantity.", Toast.LENGTH_SHORT).show()
                        }.setNegativeButton("Cancel", null).show()
                }.apply { styleAction(this, primary = true) }, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
            }
            productReferences[entry.productId]?.let { product ->
                entryCard.addView(action("Product: ${product.reference.name}") { showMaterialProductDetails(product) },
                    LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(8) })
            }
            page.addView(entryCard, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
        }
    }

    private fun shoppingEntryOptions(entry: ShoppingEntry) {
        presentMenu(AlertDialog.Builder(this).setTitle(entry.name)
            .setItems(arrayOf("Edit", "Remove")) { _, index ->
                if (index == 0) promptShoppingEntryEdit(entry)
                else AlertDialog.Builder(this).setTitle("Remove ${entry.name}?")
                    .setPositiveButton("Remove") { _, _ -> store.deleteShopping(entry.id); draw() }
                    .setNegativeButton("Cancel", null).show()
            }.setNegativeButton("Cancel", null))
    }

    private fun shoppingListOptions(selected: ShoppingList) {
        AlertDialog.Builder(this).setTitle(selected.name)
            .setItems(arrayOf("Reuse list", "Rename list")) { _, index ->
                if (index == 0) {
                    prompt("Name for new list", selected.name + " — New") { name ->
                        activeShoppingListId = store.copyShoppingList(selected.id, name)
                        draw()
                    }
                } else {
                    prompt("Rename list", selected.name) { name ->
                        if (store.renameShoppingList(selected.id, name)) draw()
                        else Toast.makeText(this, "List not found.", Toast.LENGTH_SHORT).show()
                    }
                }
            }.setNegativeButton("Cancel", null).show()
    }

    private fun promptShoppingEntryEdit(entry: ShoppingEntry) {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad(), 0, pad(), 0)
        }
        val name = reusableNameField().apply {
            hint = "Item name"; isSingleLine = true; setText(entry.name)
        }
        val amount = EditText(this).apply {
            hint = "Amount"; inputType = 2; setText(entry.amount.toString())
        }
        addField(container, "Item name", name)
        addField(container, "Quantity to buy", amount)
        val selectedProductId = addProductPicker(container, name, entry.productId)
        val remember = rememberNameOption(container)
        val dialog = AlertDialog.Builder(this).setTitle("Edit shopping item")
            .setView(scrollFields(container)).setNegativeButton("Cancel", null)
            .setPositiveButton("Save", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val title = name.text.toString().trim()
                val count = amount.text.toString().toIntOrNull()
                if (title.isEmpty() || title.length > 100 || count == null || count <= 0) {
                    Toast.makeText(this, "Enter a name and positive whole-number amount.", Toast.LENGTH_SHORT).show()
                } else try {
                    if (store.updateShoppingEntry(entry.id, entry.listId, title, count, selectedProductId())) {
                        recordProductUseAfterSave(selectedProductId())
                    rememberAfterSave(remember, name.text.toString())
                        dialog.dismiss(); draw()
                    } else Toast.makeText(this, "Item no longer exists.", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "Could not update item.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialog.show()
    }

    private fun promptShoppingEntry(linked: StockItem? = null) {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad(), 0, pad(), 0)
        }
        val name = reusableNameField().apply {
            hint = "What do you need?"
            isSingleLine = true
            setText(linked?.name ?: "")
        }
        val amount = EditText(this).apply {
            hint = "Amount (default 1)"
            inputType = 2
            setText("1")
        }
        addField(container, "Item name", name)
        addField(container, "Quantity to buy", amount)
        val selectedProductId = addProductPicker(container, name, linked?.productId)
        val remember = rememberNameOption(container)
        val dialog = AlertDialog.Builder(this).setTitle("Add to shopping list")
            .setView(scrollFields(container)).setNegativeButton("Cancel", null)
            .setPositiveButton("Add", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val count = amount.text.toString().toIntOrNull()
                val title = name.text.toString().trim()
                if (title.isEmpty() || title.length > 100 || count == null || count <= 0) {
                    Toast.makeText(this, "Enter a name and positive whole-number amount.", Toast.LENGTH_SHORT).show()
                } else try {
                    store.addShopping(activeShoppingListId, title, count, linked?.id, selectedProductId())
                    recordProductUseAfterSave(selectedProductId())
                    rememberAfterSave(remember, name.text.toString())
                    dialog.dismiss(); draw()
                } catch (e: Exception) {
                    Toast.makeText(this, "Could not add this entry.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialog.show()
    }

    private fun plans() = SavedPlans(store.writableDatabase)

    private fun drawPlans() {
        val repository = plans()
        val saved = repository.list()
        val selected = saved.firstOrNull { it.id == activePlanId }
        if (selected == null) {
            activePlanId = null
            page.addView(label("My plans", true))
            page.addView(action("+ New plan") {
                prompt("New plan", "Plan name") { name ->
                    activePlanId = repository.create(name); planOutputs = 1; draw()
                }
            })
            if (saved.isEmpty()) page.addView(label("Save a recipe, project or kit. Add materials whenever you're ready."))
            saved.forEach { plan ->
                page.addView(action(plan.name) { activePlanId = plan.id; planOutputs = 1; draw() })
            }
            return
        }
        page.addView(row(action("All plans") { activePlanId = null; draw() },
            action("Options") {
                AlertDialog.Builder(this).setTitle(selected.name)
                    .setItems(arrayOf("Rename plan", "Delete plan")) { _, index ->
                        if (index == 0) prompt("Rename plan", selected.name) { name ->
                            check(repository.rename(selected.id, name)); draw()
                        } else AlertDialog.Builder(this).setTitle("Delete plan?")
                            .setMessage("This removes the plan and its materials only. Inventory and shopping lists stay unchanged.")
                            .setPositiveButton("Delete") { _, _ ->
                                if (repository.delete(selected.id)) { activePlanId = null; draw() }
                            }.setNegativeButton("Cancel", null).show()
                    }.setNegativeButton("Cancel", null).show()
            }))
        page.addView(label(selected.name, true))
        page.addView(action("+ Add material") {
            AlertDialog.Builder(this).setTitle("Add material")
                .setItems(arrayOf("Enter manually", "Choose from inventory")) { _, index ->
                    if (index == 0) promptPlanMaterial(selected.id) else choosePlanStock(selected.id)
                }.setNegativeButton("Cancel", null).show()
        })
        val materials = repository.materials(selected.id)
        if (materials.isEmpty()) page.addView(label("No materials yet. Add anything you need for this plan."))
        if (materials.isNotEmpty()) {
            page.addView(label("Availability", true))
            page.addView(row(label("Outputs: $planOutputs"), action("−") {
                if (planOutputs > 1) { planOutputs--; draw() }
            }, action("+") {
                if (planOutputs < Int.MAX_VALUE) { planOutputs++; draw() }
            }))
            val stock = store.inventories().flatMap { store.items(it.id) }.associate { it.id to it.quantity }
            try {
                val comparison = PlanStockComparison.compare(materials, stock, planOutputs)
                page.addView(label(when (comparison.assessment.status) {
                    AvailabilityState.READY -> "Ready for requested outputs"
                    AvailabilityState.ALMOST -> "Some supplies missing"
                    AvailabilityState.NEEDS_SUPPLIES -> "Supplies needed"
                    AvailabilityState.UNKNOWN -> "Some availability is unknown"
                }))
                if (comparison.assessment.shortages.isNotEmpty()) {
                    page.addView(action("Add shortages to shopping") {
                        val lists = store.shoppingLists()
                        AlertDialog.Builder(this).setTitle("Choose shopping list")
                            .setItems(lists.map { it.name }.toTypedArray()) { _, index ->
                                val target = lists[index]
                                AlertDialog.Builder(this).setTitle("Add confirmed shortages?")
                                    .setMessage("Add missing quantities for the requested outputs to ${target.name}. Existing unchecked linked entries count toward the shortage. Unknown quantities are excluded. Stock will not change.")
                                    .setNegativeButton("Cancel", null)
                                    .setPositiveButton("Add") { _, _ ->
                                        try {
                                            val added = PlanShopping(store.writableDatabase).addMissing(target.id, selected.id, planOutputs)
                                            Toast.makeText(this, if (added == 0) "Shortages already covered by this list." else "$added shopping entries added.", Toast.LENGTH_SHORT).show()
                                            draw()
                                        } catch (_: Exception) {
                                            Toast.makeText(this, "Could not transfer shortages. No changes committed.", Toast.LENGTH_SHORT).show()
                                        }
                                    }.show()
                            }.setNegativeButton("Cancel", null).show()
                    })
                }
                comparison.assessment.possibleBuilds?.let { page.addView(label("Complete outputs supported: $it")) }
                val ready = comparison.materials.count { it.missing == 0 }
                val missing = comparison.materials.count { (it.missing ?: 0) > 0 }
                val unknown = comparison.materials.count { it.missing == null }
                page.addView(label("$ready ready · $missing short · $unknown unknown"))
                page.addView(action("Availability details") {
                    val details = comparison.materials.joinToString("\n\n") { material ->
                        val available = material.available?.toString() ?: "Unknown"
                        val status = material.missing?.let { if (it == 0) "Ready" else "$it missing" } ?: "Not confirmed"
                        "${material.name}: ${material.required} required · $available on hand · $status"
                    }
                    AlertDialog.Builder(this).setTitle("Availability details").setMessage(details)
                        .setPositiveButton("Close", null).show()
                })
            } catch (_: IllegalArgumentException) {
                page.addView(label("Required quantities exceed supported range. Reduce outputs or material quantities."))
            }
            page.addView(label("Materials per output", true))
        }
        val productReferences = SavedProducts(store.readableDatabase).all().associateBy { it.id }
        materials.forEach { material ->
            val link = if (material.itemId == null) "Not linked to stock" else "Linked to inventory"
            val product = productReferences[material.productId]
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = InventoryVisuals.shape(InventoryVisuals.surface, dp(12).toFloat(), dp(1))
                setPadding(dp(12), dp(8), dp(12), dp(12))
            }
            card.addView(label("${material.name} × ${material.amount}", true))
            card.addView(label(link).apply { textSize = 14f; setTextColor(InventoryVisuals.muted) })
            if (product != null) card.addView(label("Product: ${product.reference.name}").apply {
                textSize = 14f; setTextColor(InventoryVisuals.muted)
            })
            card.addView(action("Material options") {
                val options = listOf("Edit material", "Remove material") +
                    if (product != null) listOf("Product: ${product.reference.name}") else emptyList()
                presentMenu(AlertDialog.Builder(this).setTitle(material.name)
                    .setItems(options.toTypedArray()) { _, index ->
                        when (index) {
                            0 -> promptPlanMaterial(selected.id, material)
                            1 -> AlertDialog.Builder(this).setTitle("Remove material?")
                                .setMessage("Inventory quantities will not change.")
                                .setPositiveButton("Remove") { _, _ ->
                                    if (repository.removeMaterial(selected.id, material.id)) draw()
                                }.setNegativeButton("Cancel", null).show()
                            2 -> if (product != null) showMaterialProductDetails(product)
                        }
                    }.setNegativeButton("Cancel", null))
            }.apply { contentDescription = "Options for ${material.name}" })
            page.addView(card, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) })
        }
    }

    private fun choosePlanStock(planId: Long) {

            val all = store.inventories().flatMap { inv -> store.items(inv.id).map { inv.name to it } }
            if (all.isEmpty()) Toast.makeText(this, "No inventory items yet.", Toast.LENGTH_SHORT).show()
            else AlertDialog.Builder(this).setTitle("Choose inventory item")
                .setItems(all.map { (inv, item) -> "$inv · ${item.name}" }.toTypedArray()) { _, index ->
                    promptPlanMaterial(planId, linked = all[index].second)
                }.setNegativeButton("Cancel", null).show()
    }

    private fun productChoiceLabel(product: SavedProduct): String {
        val ref = product.reference
        val supplier = SavedSuppliers(store.readableDatabase).all().firstOrNull { it.id == ref.supplierId }
        return listOfNotNull(ref.name, supplier?.reference?.name, ref.sku, ref.specifications, "#${product.id}").joinToString(" · ")
    }

    private fun showMaterialProductDetails(product: SavedProduct) {
        val builder = AlertDialog.Builder(this).setTitle("Product details")
            .setMessage(productChoiceLabel(product) + (product.reference.url?.let { "\n\n$it" } ?: ""))
            .setNegativeButton("Close", null)
        if (product.reference.url != null) builder.setPositiveButton("Open link") { _, _ ->
            try {
                val url = checkNotNull(ReferenceUrl.optional(product.reference.url))
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE))
            } catch (_: Exception) {
                Toast.makeText(this, "Could not open product link.", Toast.LENGTH_SHORT).show()
            }
        }
        builder.show()
    }

    private fun showSearchableProductPicker(products: List<SavedProduct>, onSelect: (SavedProduct) -> Unit) {
        val preferences = ProductPreferences(store.readableDatabase).all()
        val suppliers = SavedSuppliers(store.readableDatabase).all().associate { it.id to it.reference.name }
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad(), 0, pad(), 0)
        }
        val search = EditText(this).apply {
            hint = "Name, SKU or specifications"
            isSingleLine = true
        }
        addField(container, "Search products", search)
        val status = label("")
        container.addView(status)
        val list = android.widget.ListView(this)
        container.addView(list, LinearLayout.LayoutParams(-1, dp(240)))
        val adapter = ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, mutableListOf<String>())
        list.adapter = adapter
        var matches = emptyList<SavedProduct>()
        fun refresh() {
            matches = LibraryRanking.products(products, preferences, search.text.toString())
            adapter.setNotifyOnChange(false)
            adapter.clear()
            adapter.addAll(matches.map { product ->
                val ref = product.reference
                val pref = preferences[product.id]
                val prefix = when {
                    pref?.favorite == true -> "★ Favorite · "
                    pref?.recentOrder != null -> "Recent · "
                    else -> ""
                }
                prefix + listOfNotNull(ref.name, suppliers[ref.supplierId], ref.sku, ref.specifications,
                    "#${product.id}").joinToString(" · ")
            })
            adapter.notifyDataSetChanged()
            status.text = if (matches.isEmpty()) "No matching products."
                else "${matches.size} of ${products.size} saved products"
        }
        val dialog = AlertDialog.Builder(this).setTitle("Choose saved product")
            .setView(container).setNegativeButton("Cancel", null).create()
        list.setOnItemClickListener { _, _, position, _ ->
            val selected = matches.getOrNull(position) ?: return@setOnItemClickListener
            dialog.dismiss()
            onSelect(selected)
        }
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { refresh() }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        refresh()
        dialog.show()
        dialog.window?.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
    }

    /** Shared form-local picker. Its result is read only on explicit record save. */
    private fun addProductPicker(container: LinearLayout, name: EditText, initialProductId: Long?): () -> Long? {
        var productId = initialProductId
        val productStatus = label("")
        fun refreshProduct() {
            val product = SavedProducts(store.readableDatabase).all().firstOrNull { it.id == productId }
            productStatus.text = product?.let { "Product: " + productChoiceLabel(it) } ?: "No product selected"
        }
        container.addView(productStatus)
        container.addView(action("Choose product") {
            val products = SavedProducts(store.readableDatabase).all()
            if (products.isEmpty()) {
                Toast.makeText(this, "Save a product in Personal library first.", Toast.LENGTH_SHORT).show()
            } else showSearchableProductPicker(products) { product ->
                val selection = ProductSelection(name.text.toString(), productId).select(product)
                productId = selection.productId
                if (name.text.toString() != selection.name) name.setText(selection.name)
                refreshProduct()
            }
        })
        container.addView(action("Unlink product") {
            productId = ProductSelection(name.text.toString(), productId).unlink().productId
            refreshProduct()
        })
        refreshProduct()
        return { productId }
    }

    private fun promptPlanMaterial(planId: Long, existing: PlanMaterial? = null, linked: StockItem? = null) {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad(), 0, pad(), 0)
        }
        val name = reusableNameField().apply {
            hint = "Material name"; isSingleLine = true
            setText(existing?.name ?: linked?.name ?: "")
        }
        val quantity = EditText(this).apply {
            hint = "Required quantity"; inputType = 2
            setText((existing?.amount ?: 1).toString())
        }
        addField(container, "Material name", name)
        addField(container, "Quantity per output", quantity)
        val selectedProductId = addProductPicker(container, name, existing?.productId)
        val remember = rememberNameOption(container)
        val dialog = AlertDialog.Builder(this).setTitle(if (existing == null) "Add material" else "Edit material")
            .setView(scrollFields(container)).setNegativeButton("Cancel", null).setPositiveButton("Save", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val title = name.text.toString().trim()
                val amount = quantity.text.toString().toIntOrNull()
                if (title.isEmpty() || title.length > 100 || amount == null || amount <= 0) {
                    Toast.makeText(this, "Enter a name and positive whole-number quantity.", Toast.LENGTH_SHORT).show()
                } else try {
                    val input = MaterialInput(title, amount, existing?.itemId ?: linked?.id, selectedProductId())
                    if (existing == null) plans().addMaterial(planId, input)
                    else check(plans().updateMaterial(planId, existing.id, input))
                    recordProductUseAfterSave(selectedProductId())
                    rememberAfterSave(remember, name.text.toString())
                    dialog.dismiss(); draw()
                } catch (e: Exception) {
                    Toast.makeText(this, "Could not save material.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialog.show()
    }

    private fun prompt(title: String, hint: String, save: (String) -> Unit) {
        val input = EditText(this).apply { this.hint = hint; isSingleLine = true; setPadding(pad(), pad(), pad(), pad()) }
        val dialog = AlertDialog.Builder(this).setTitle(title).setView(input)
            .setNegativeButton("Cancel", null).setPositiveButton("Save", null).create()
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                if (input.text.isBlank()) {
                    Toast.makeText(this, "Enter a name first.", Toast.LENGTH_SHORT).show()
                } else try {
                    save(input.text.toString()); dialog.dismiss()
                } catch (e: Exception) {
                    Toast.makeText(this, "Could not save. Check the name and try again.", Toast.LENGTH_SHORT).show()
                }
            }
        }
        dialog.show()
    }
}
