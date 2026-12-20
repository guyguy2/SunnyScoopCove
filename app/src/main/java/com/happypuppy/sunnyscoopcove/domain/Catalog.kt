package com.happypuppy.sunnyscoopcove.domain

object Catalog {
    const val DEFAULT_AWNING_ID = "awning_coral_sunset"

    val vessels: List<CatalogItem> = listOf(
        CatalogItem("vessel_waffle_cone", "Waffle Cone", ItemCategory.VESSEL, 0, true, 0xFFE8B97E),
        CatalogItem("vessel_beach_cup", "Striped Beach Cup", ItemCategory.VESSEL, 0, true, 0xFF7EC8E3, 0xFFFFFFFF),
        CatalogItem("vessel_seashell_bowl", "Giant Seashell Bowl", ItemCategory.VESSEL, 40, false, 0xFFFFD8CC, 0xFFFFB7A5)
    )

    val flavors: List<CatalogItem> = listOf(
        CatalogItem("flavor_vanilla_pearl", "Vanilla Pearl", ItemCategory.FLAVOR, 0, true, 0xFFFFF6E5),
        CatalogItem("flavor_strawberry_wave", "Strawberry Wave", ItemCategory.FLAVOR, 0, true, 0xFFFF9EB5),
        CatalogItem("flavor_mint_seafoam", "Mint Seafoam", ItemCategory.FLAVOR, 0, true, 0xFF8EE0CF),
        CatalogItem("flavor_mango_sunshine", "Mango Sunshine", ItemCategory.FLAVOR, 30, false, 0xFFFFC95C),
        CatalogItem("flavor_blueberry_splash", "Blueberry Splash", ItemCategory.FLAVOR, 45, false, 0xFF8AA8FF),
        CatalogItem("flavor_matcha_kelp", "Matcha Kelp", ItemCategory.FLAVOR, 60, false, 0xFF9AC97E)
    )

    val syrups: List<CatalogItem> = listOf(
        CatalogItem("syrup_chocolate_drift", "Chocolate Drift", ItemCategory.SYRUP, 0, true, 0xFF6B4226),
        CatalogItem("syrup_berry_swirl", "Berry Swirl", ItemCategory.SYRUP, 0, true, 0xFFD94A76),
        CatalogItem("syrup_caramel_sand", "Caramel Sand", ItemCategory.SYRUP, 35, false, 0xFFD68D45),
        CatalogItem("syrup_tropical_pineapple", "Tropical Pineapple Glaze", ItemCategory.SYRUP, 55, false, 0xFFF4C542)
    )

    val toppings: List<CatalogItem> = listOf(
        CatalogItem("topping_cherry", "Maraschino Cherry", ItemCategory.TOPPING, 0, true, 0xFFE84A5F),
        CatalogItem("topping_umbrella", "Mini Paper Umbrella", ItemCategory.TOPPING, 0, true, 0xFF58C4B0),
        CatalogItem("topping_wafer_roll", "Wafer Roll", ItemCategory.TOPPING, 30, false, 0xFFD7A86E),
        CatalogItem("topping_gummy_starfish", "Gummy Starfish", ItemCategory.TOPPING, 45, false, 0xFFFF8F66),
        CatalogItem("topping_whipped_cloud", "Whipped Cloud Puff", ItemCategory.TOPPING, 50, false, 0xFFFFFCF7),
        CatalogItem("topping_chocolate_shell", "Chocolate Sea Shell", ItemCategory.TOPPING, 70, false, 0xFF5C3A21)
    )

    val sprinkles: List<CatalogItem> = listOf(
        CatalogItem("sprinkle_rainbow_confetti", "Rainbow Confetti", ItemCategory.SPRINKLE, 0, true, 0xFFFF7B89, 0xFF58C4B0),
        CatalogItem("sprinkle_pastel_stars", "Pastel Sugar Stars", ItemCategory.SPRINKLE, 35, false, 0xFFFFD166, 0xFFC8B6FF),
        CatalogItem("sprinkle_shimmer_pearls", "Shimmer Pearls", ItemCategory.SPRINKLE, 60, false, 0xFFFFF8EE, 0xFFA8E0F0)
    )

    val awnings: List<CatalogItem> = listOf(
        CatalogItem(DEFAULT_AWNING_ID, "Coral Sunset", ItemCategory.AWNING, 0, true, 0xFFFF7B89, 0xFFFFF8EE),
        CatalogItem("awning_mint_lagoon", "Mint Lagoon", ItemCategory.AWNING, 50, false, 0xFF58C4B0, 0xFFFFF8EE),
        CatalogItem("awning_lavender_sky", "Lavender Sky", ItemCategory.AWNING, 80, false, 0xFFB8A1E3, 0xFFFFF8EE)
    )

    val decorProps: List<CatalogItem> = listOf(
        CatalogItem("decor_string_lights", "Warm String Lights", ItemCategory.DECOR, 65, false, 0xFFFFD166),
        CatalogItem("decor_surfboard_sign", "Mini Surfboard Sign", ItemCategory.DECOR, 75, false, 0xFF7EC8E3),
        CatalogItem("decor_palm_garland", "Potted Palm & Starfish Garland", ItemCategory.DECOR, 90, false, 0xFF78C272)
    )

    val allItems: List<CatalogItem> =
        vessels + flavors + syrups + toppings + sprinkles + awnings + decorProps

    val itemsById: Map<String, CatalogItem> = allItems.associateBy { it.id }

    val starterItemIds: Set<String> = allItems.filter { it.isStarter }.map { it.id }.toSet()

    val paidItems: List<CatalogItem> = allItems.filter { !it.isStarter }

    val totalPaidShellCost: Int = paidItems.sumOf { it.shellCost }

    val postcards: List<CustomerPostcard> = listOf(
        CustomerPostcard(
            id = "postcard_capy_sunhat",
            species = AnimalSpecies.CAPYBARA,
            displayName = "Sunhat Capybara",
            shortBio = "Loves napping in sunny coves with a cold cone.",
            unlockAfterOrders = 0
        ),
        CustomerPostcard(
            id = "postcard_penguin_scarf",
            species = AnimalSpecies.PENGUIN,
            displayName = "Scarf Penguin",
            shortBio = "Traveled from a snowy bay just for berry swirls.",
            unlockAfterOrders = 0
        ),
        CustomerPostcard(
            id = "postcard_otter_shell",
            species = AnimalSpecies.SEA_OTTER,
            displayName = "Shell Otter",
            shortBio = "Always keeps a favorite shiny shell for tips.",
            unlockAfterOrders = 0
        ),
        CustomerPostcard(
            id = "postcard_turtle_hat",
            species = AnimalSpecies.SEA_TURTLE,
            displayName = "Tiny Hat Turtle",
            shortBio = "Takes the scenic drift straight to the sundae stand.",
            unlockAfterOrders = 0
        ),
        CustomerPostcard(
            id = "postcard_capy_tube",
            species = AnimalSpecies.CAPYBARA,
            displayName = "Inner-Tube Capybara",
            shortBio = "Floats in on a pastel ring every afternoon.",
            unlockAfterOrders = 5
        ),
        CustomerPostcard(
            id = "postcard_penguin_shades",
            species = AnimalSpecies.PENGUIN,
            displayName = "Sunglasses Penguin",
            shortBio = "Knows the coolest spots along the boardwalk.",
            unlockAfterOrders = 10
        ),
        CustomerPostcard(
            id = "postcard_otter_hibiscus",
            species = AnimalSpecies.SEA_OTTER,
            displayName = "Hibiscus Otter",
            shortBio = "Collects tropical flowers and sweet mango scoops.",
            unlockAfterOrders = 15
        ),
        CustomerPostcard(
            id = "postcard_turtle_snorkel",
            species = AnimalSpecies.SEA_TURTLE,
            displayName = "Snorkel Turtle",
            shortBio = "Spots sunken sugar pearls out in the lagoon.",
            unlockAfterOrders = 20
        )
    )

    val postcardsById: Map<String, CustomerPostcard> = postcards.associateBy { it.id }

    fun itemsInCategory(category: ItemCategory): List<CatalogItem> =
        allItems.filter { it.category == category }

    fun unlockedItemsInCategory(state: SaveState, category: ItemCategory): List<CatalogItem> =
        allItems.filter { it.category == category && it.id in state.unlockedItemIds }

    fun eligiblePostcards(totalOrdersServed: Int): List<CustomerPostcard> =
        postcards.filter { totalOrdersServed >= it.unlockAfterOrders }
}
