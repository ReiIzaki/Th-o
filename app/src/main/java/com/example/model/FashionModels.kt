package com.example.model

enum class GarmentSlot(val displayName: String, val shortLabel: String) {
    TOP("Áo mặc trong", "Áo"),
    OUTERWEAR("Áo khoác ngoài", "Khoác"),
    BOTTOM("Quần / Chân váy", "Quần/Váy"),
    FOOTWEAR("Giày dép", "Giày"),
    ACCESSORY("Phụ kiện điểm nhấn", "Phụ kiện")
}

enum class GarmentSilhouette {
    // Tops
    CREW_TEE,
    POLO,
    DRESS_SHIRT,
    HOODIE,
    KNIT_SWEATER,
    CROP_BLOUSE,
    // Outerwear
    BLAZER,
    DENIM_JACKET,
    BOMBER_JACKET,
    CARDIGAN,
    // Bottoms
    TROUSERS,
    STRAIGHT_JEANS,
    CHINOS,
    PLEATED_SKIRT,
    MIDI_SKIRT,
    TAILORED_SHORTS,
    JOGGERS,
    // Footwear
    SNEAKERS,
    CHUNKY_SNEAKERS,
    LOAFERS,
    CHELSEA_BOOTS,
    HEELS,
    // Accessories
    CROSSBODY_BAG,
    TOTE_BAG,
    BASEBALL_CAP,
    LEATHER_BELT,
    SUNGLASSES
}

enum class GarmentPattern {
    SOLID,
    BRETON_STRIPE,
    PLAID_CHECK,
    DENIM_WASH,
    RIBBED_KNIT,
    COLOR_BLOCK
}

enum class BodyType(val label: String) {
    FEMALE("Dáng Nữ"),
    MALE("Dáng Nam")
}

enum class StyleCategory(val label: String) {
    ALL("Tất cả"),
    CASUAL("Dạo phố"),
    OFFICE("Công sở"),
    MINIMAL("Tối giản"),
    STREET("Streetwear"),
    SPORT("Năng động")
}

data class BrandSuggestion(
    val brandName: String,
    val priceRange: String,
    val tierTag: String,
    val reason: String,
    val shoppingHint: String
)

data class GarmentItem(
    val id: String,
    val name: String,
    val slot: GarmentSlot,
    val silhouette: GarmentSilhouette,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val colorName: String,
    val pattern: GarmentPattern = GarmentPattern.SOLID,
    val priceVnd: Long,
    val material: String,
    val fitNote: String,
    val stylingTip: String,
    val bodyPreference: BodyType?, // null = Unisex
    val recommendedBrands: List<BrandSuggestion>,
    val alternativeIds: List<String>
)

data class OutfitLook(
    val id: String,
    val title: String,
    val subtitle: String,
    val occasion: String,
    val styleCategory: StyleCategory,
    val recommendedBodyType: BodyType,
    val items: Map<GarmentSlot, GarmentItem>,
    val isBudgetAdapted: Boolean = false
) {
    val orderedItems: List<GarmentItem>
        get() = listOfNotNull(
            items[GarmentSlot.OUTERWEAR],
            items[GarmentSlot.TOP],
            items[GarmentSlot.BOTTOM],
            items[GarmentSlot.FOOTWEAR],
            items[GarmentSlot.ACCESSORY]
        )

    val totalPriceVnd: Long
        get() = items.values.sumOf { it.priceVnd }
}

fun formatVnd(amount: Long): String {
    val absStr = kotlin.math.abs(amount).toString()
    val sb = StringBuilder()
    var count = 0
    for (i in absStr.length - 1 downTo 0) {
        sb.append(absStr[i])
        count++
        if (count % 3 == 0 && i != 0) {
            sb.append('.')
        }
    }
    val formatted = sb.reverse().toString()
    return if (amount < 0) "-${formatted}đ" else "${formatted}đ"
}

fun formatCompactVnd(amount: Long): String {
    return when {
        amount >= 1_000_000L -> {
            val millions = amount / 1_000_000.0
            if (amount % 1_000_000L == 0L) "${amount / 1_000_000}tr"
            else String.format(java.util.Locale.US, "%.1ftr", millions).replace(".0tr", "tr")
        }
        amount >= 1_000L -> "${amount / 1_000}k"
        else -> "${amount}đ"
    }
}
