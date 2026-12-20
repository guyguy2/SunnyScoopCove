package com.happypuppy.sunnyscoopcove.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SundaeBuildTest {
    @Test
    fun capsScoopsAtThreeAndToppingsAtTwo() {
        val build = SundaeBuild()
            .withVessel("vessel_waffle_cone")
            .addScoop("flavor_vanilla_pearl")
            .addScoop("flavor_strawberry_wave")
            .addScoop("flavor_mint_seafoam")
            .addScoop("flavor_mango_sunshine")
            .toggleTopping("topping_cherry")
            .toggleTopping("topping_umbrella")
            .toggleTopping("topping_wafer_roll")

        assertEquals(3, build.scoopFlavorIds.size)
        assertEquals(2, build.toppingIds.size)
        assertFalse("topping_wafer_roll" in build.toppingIds)

        val popped = build.popScoop()
        assertEquals(2, popped.scoopFlavorIds.size)

        val untoggled = build.toggleTopping("topping_cherry")
        assertEquals(listOf("topping_umbrella"), untoggled.toppingIds)
    }

    @Test
    fun canServeRequiresVesselAndAtLeastOneScoop() {
        assertFalse(SundaeBuild().canServe)
        assertFalse(SundaeBuild().withVessel("vessel_waffle_cone").canServe)
        assertFalse(SundaeBuild().addScoop("flavor_vanilla_pearl").canServe)
        assertTrue(
            SundaeBuild()
                .withVessel("vessel_waffle_cone")
                .addScoop("flavor_vanilla_pearl")
                .canServe
        )
    }
}
