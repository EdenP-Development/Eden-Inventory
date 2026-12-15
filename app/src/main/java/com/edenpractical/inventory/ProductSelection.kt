package com.edenpractical.inventory

/** Form-local sourcing selection, independent of stock identity and quantities.
 * Cancel leaves the draft untouched; saving a record is a separate explicit action.
 */
data class ProductSelection(val name: String, val productId: Long? = null) {
    init { require(productId == null || productId > 0) }

    fun select(product: SavedProduct, replaceName: Boolean = false): ProductSelection {
        require(product.id > 0)
        val selectedName = LibraryName.display(product.reference.name)
        return copy(name = if (name.isBlank() || replaceName) selectedName else name,
            productId = product.id)
    }

    fun unlink(): ProductSelection = copy(productId = null)
}
