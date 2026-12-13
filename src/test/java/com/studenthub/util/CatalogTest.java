package com.studenthub.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Properties;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.studenthub.model.Location;
import com.studenthub.model.Pack;

/** The fixed prices, lists and statuses agree with the SRS. */
class CatalogTest {

    @AfterEach
    void resetSettings() {
        AppConfig.set(new Properties());
    }

    @Test
    @DisplayName("Delivery fees are RM1.50 to RM5.00, plus RM2.00 in Tapah town (FR-07.2)")
    void deliveryFees() {
        for (Location l : Catalog.LOCS)
            assertTrue(l.getFee() >= 1.5 && l.getFee() <= 5.0, l.getName());
        assertEquals(2.0, Catalog.TAPAH_EXTRA);
    }

    @Test
    @DisplayName("Off-campus delivery places need an address (FR-06.3)")
    void offCampusNeedsAddress() {
        for (Location l : Catalog.LOCS)
            assertEquals(l.getGroup().startsWith("Off campus"), l.isNeedAddress(), l.getName());
    }

    @Test
    void locationLookupFallsBackToTheFirst() {
        assertTrue(Catalog.hasLoc(0));
        assertFalse(Catalog.hasLoc(-1));
        assertFalse(Catalog.hasLoc(Catalog.LOCS.size()));
        assertEquals(Catalog.LOCS.get(0), Catalog.loc(99));
        assertEquals(Catalog.LOCS.get(3), Catalog.loc(3));
    }

    @Test
    @DisplayName("Driver listing fees: RM5 for 7 days, RM15 for 30 days, RM40 for a 14-week semester (FR-20.1)")
    void driverPacks() {
        assertPack(Catalog.DRIVER_PACKS.get(0), 7, 5);
        assertPack(Catalog.DRIVER_PACKS.get(1), 30, 15);
        assertPack(Catalog.DRIVER_PACKS.get(2), 98, 40);
    }

    @Test
    @DisplayName("Vendor plans: RM15 for 30 days, RM40 for a 14-week semester (FR-21.2)")
    void vendorPacks() {
        assertEquals(2, Catalog.VENDOR_PACKS.size());
        assertPack(Catalog.VENDOR_PACKS.get(0), 30, 15);
        assertPack(Catalog.VENDOR_PACKS.get(1), 98, 40);
    }

    private static void assertPack(Pack p, int days, double fee) {
        assertEquals(days, p.getDays(), p.getName());
        assertEquals(fee, p.getFee(), p.getName());
    }

    @Test
    @DisplayName("Order statuses follow the timeline in FR-09.1")
    void orderTimelines() {
        assertEquals(List.of("Placed", "Accepted", "Preparing", "Ready", "Picked Up", "On the Way", "Delivered", "Completed"),
                Catalog.STEPS_DELIVERY);
        assertEquals(List.of("Placed", "Accepted", "Preparing", "Ready", "Completed"), Catalog.STEPS_PICKUP);
    }

    @Test
    @DisplayName("Required documents per role (FR-03.1, FR-03.2, FR-25.1)")
    void requiredDocuments() {
        assertEquals(2, Catalog.DOCS.get("Runner").size());
        assertEquals(4, Catalog.DOCS.get("Driver").size());
        assertEquals(4, Catalog.DOCS.get("Vendor Hygiene").size());
    }

    @Test
    @DisplayName("Spot checks have 4 questions and food reports 5 categories (FR-30.1, FR-28.1)")
    void hubSafeLists() {
        assertEquals(4, Catalog.HYGIENE_QUESTIONS.size());
        assertEquals(List.of("Food poisoning", "Foreign object", "Spoiled food", "Unhygienic handling", "Other"),
                Catalog.FOOD_REPORT_CATS);
    }

    @Test
    void everyMenuCategoryHasPlateColours() {
        for (String c : Catalog.MENU_CATS)
            assertTrue(Catalog.ARTS.containsKey(c), c);
    }

    @Test
    @DisplayName("Commission defaults to 5% of the delivery fee and 3% of the food (FR-07.3)")
    void defaultCommission() {
        AppConfig.set(new Properties());
        assertEquals(0.05, Catalog.runnerRate());
        assertEquals(0.03, Catalog.vendorRate());
    }

    @Test
    @DisplayName("Commission rates can be changed in the settings file (FR-07.3)")
    void configurableCommission() {
        Properties p = new Properties();
        p.setProperty("runner_commission", "0.1");
        p.setProperty("vendor_commission", "0.02");
        AppConfig.set(p);
        assertEquals(0.1, Catalog.runnerRate());
        assertEquals(0.02, Catalog.vendorRate());
    }

    @Test
    void allHasEveryList() {
        assertEquals(13, Catalog.all().size());
    }
}
