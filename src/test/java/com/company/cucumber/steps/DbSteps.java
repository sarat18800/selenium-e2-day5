package com.company.cucumber.steps;

import com.company.db.DBUtils;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import org.testng.Assert;

/** DB steps: store bookings with JDBC, then validate with a SELECT (UI + DB end-to-end). */
public class DbSteps {

    @Given("the bookings table is ready")
    public void tableReady() {
        DBUtils.initSchema();
        DBUtils.clearBookings();
    }

    @Given("a booking is stored in the database for {string} with total price {int}")
    public void storeBooking(String firstName, int price) {
        DBUtils.initSchema();
        DBUtils.insertBooking(firstName, "Tester", price);
    }

    @Then("the database has a booking for {string} with total price {int}")
    public void verifyBooking(String firstName, int price) {
        int rows = DBUtils.count(
                "SELECT id FROM bookings WHERE firstname = ? AND totalprice = ?", firstName, price);
        Assert.assertTrue(rows >= 1,
                "No booking in DB for " + firstName + " / " + price + " (rows=" + rows + ")");
    }
}
