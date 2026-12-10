package com.company.tests.db;

import com.company.db.DBUtils;
import com.company.listeners.TestListener;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * Plain JDBC tests (no Selenium): connect -> insert -> select -> update -> delete.
 * Database: embedded H2 from config (db.url), so this runs anywhere with no DB server.
 */
@Listeners(TestListener.class)
public class DbJdbcTest {

    @BeforeClass
    public void setup() {
        DBUtils.initSchema();
        DBUtils.clearBookings();
    }

    @Test(priority = 1, groups = "db")
    public void insertBooking() {
        int rows = DBUtils.insertBooking("Sarat", "QA", 150);
        Assert.assertEquals(rows, 1, "INSERT should affect exactly one row");
    }

    @Test(priority = 2, groups = "db", dependsOnMethods = "insertBooking")
    public void selectSavedBooking() {
        Object price = DBUtils.querySingle("SELECT totalprice FROM bookings WHERE firstname = ?", "Sarat");
        Assert.assertEquals(((Number) price).intValue(), 150);
        Object name = DBUtils.querySingle("SELECT firstname FROM bookings WHERE totalprice = ?", 150);
        Assert.assertEquals(name, "Sarat");
    }

    @Test(priority = 3, groups = "db", dependsOnMethods = "insertBooking")
    public void updateBookingPrice() {
        int rows = DBUtils.executeUpdate(
                "UPDATE bookings SET totalprice = ? WHERE firstname = ?", 300, "Sarat");
        Assert.assertEquals(rows, 1);
        Object price = DBUtils.querySingle("SELECT totalprice FROM bookings WHERE firstname = ?", "Sarat");
        Assert.assertEquals(((Number) price).intValue(), 300);
    }

    @Test(priority = 4, groups = "db", dependsOnMethods = "updateBookingPrice")
    public void deleteBooking() {
        int rows = DBUtils.executeUpdate("DELETE FROM bookings WHERE firstname = ?", "Sarat");
        Assert.assertEquals(rows, 1);
        Assert.assertEquals(DBUtils.count("SELECT id FROM bookings WHERE firstname = ?", "Sarat"), 0);
    }
}
