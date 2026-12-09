package com.example.data

import com.example.model.BodyType
import com.example.model.GarmentItem
import com.example.model.GarmentSlot
import com.example.model.OutfitLook
import com.example.model.StyleCategory

object OutfitEngine {

    /**
     * Generates and ranks outfit suggestions tailored to the user's budget and optional filters.
     * If a curated look exceeds the budget, an automatic budget-optimized variant is synthesized
     * by swapping to cheaper compatible items or removing optional outer/accessory layers.
     */
    fun recommendOutfits(
        budgetVnd: Long,
        styleCategory: StyleCategory = StyleCategory.ALL,
        bodyFilter: BodyType? = null
    ): List<OutfitLook> {
        val safeBudget = budgetVnd.coerceAtLeast(100_000L)

        val candidates = FashionCatalog.curatedLooks.filter { look ->
            val matchesStyle = styleCategory == StyleCategory.ALL || look.styleCategory == styleCategory
            val matchesBody = bodyFilter == null || look.recommendedBodyType == bodyFilter
            matchesStyle && matchesBody
        }.ifEmpty {
            FashionCatalog.curatedLooks.filter { look ->
                bodyFilter == null || look.recommendedBodyType == bodyFilter
            }
        }

        val processed = candidates.map { look ->
            if (look.totalPriceVnd <= safeBudget) {
                look
            } else {
                adaptLookToBudget(look, safeBudget)
            }
        }

        // Deduplicate outfits that collapsed to identical item sets
        val distinct = processed.distinctBy { look ->
            look.items.entries
                .sortedBy { it.key.ordinal }
                .joinToString("|") { "${it.key.name}:${it.value.id}" }
        }

        return distinct.sortedWith(
            compareByDescending<OutfitLook> { it.totalPriceVnd <= safeBudget }
                .thenBy { look ->
                    if (look.totalPriceVnd <= safeBudget) {
                        // Prefer outfits that make the best use of the user's budget (closest below budget)
                        safeBudget - look.totalPriceVnd
                    } else {
                        // Otherwise closest over budget
                        look.totalPriceVnd - safeBudget
                    }
                }
                .thenByDescending { it.items.size }
        )
    }

    private fun adaptLookToBudget(look: OutfitLook, budgetVnd: Long): OutfitLook {
        val working = look.items.toMutableMap()
        var currentTotal = working.values.sumOf { it.priceVnd }

        // Step 1: Try swapping expensive pieces with cheaper alternatives in the same slot
        val swapPriority = listOf(
            GarmentSlot.OUTERWEAR,
            GarmentSlot.FOOTWEAR,
            GarmentSlot.BOTTOM,
            GarmentSlot.TOP,
            GarmentSlot.ACCESSORY
        )

        for (slot in swapPriority) {
            if (currentTotal <= budgetVnd) break
            val currentItem = working[slot] ?: continue
            val cheaperOptions = getAlternativesFor(currentItem, look.recommendedBodyType)
                .filter { it.priceVnd < currentItem.priceVnd }
                .sortedBy { it.priceVnd }

            for (candidate in cheaperOptions) {
                val savings = currentItem.priceVnd - candidate.priceVnd
                if (savings > 0) {
                    working[slot] = candidate
                    currentTotal -= savings
                    if (currentTotal <= budgetVnd) break
                }
            }
        }

        // Step 2: If still above budget, remove optional layers (Accessory first, then Outerwear)
        if (currentTotal > budgetVnd && working.containsKey(GarmentSlot.ACCESSORY)) {
            working.remove(GarmentSlot.ACCESSORY)
            currentTotal = working.values.sumOf { it.priceVnd }
        }
        if (currentTotal > budgetVnd && working.containsKey(GarmentSlot.OUTERWEAR)) {
            working.remove(GarmentSlot.OUTERWEAR)
        }

        return look.copy(
            id = "${look.id}_opt",
            items = working,
            isBudgetAdapted = working != look.items
        )
    }

    fun getAlternativesFor(item: GarmentItem, bodyType: BodyType): List<GarmentItem> {
        val direct = item.alternativeIds.mapNotNull { id ->
            runCatching { FashionCatalog.getItem(id) }.getOrNull()
        }
        val extraInSlot = FashionCatalog.getAllInSlot(item.slot)
            .filter { it.id != item.id && it !in direct }
            .filter { it.bodyPreference == null || it.bodyPreference == bodyType }
            .sortedBy { kotlin.math.abs(it.priceVnd - item.priceVnd) }

        return (direct + extraInSlot)
            .distinctBy { it.id }
            .filter { it.id != item.id }
            .take(5)
    }
}
