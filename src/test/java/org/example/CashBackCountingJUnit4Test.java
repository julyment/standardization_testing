package org.example;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CashBackCountingJUnit4Test {

    @Test
    public void shouldCalculateForAmount900WithJUnit4() {
        CashBackCounting service = new CashBackCounting();

        int actual = service.remain(900);
        int expected = 100;

        assertEquals(expected, actual);
    }

    @Test
    public void shouldCalculateForAmount500WithJUnit4() {
        CashBackCounting service = new CashBackCounting();

        int actual = service.remain(500);
        int expected = 500;

        assertEquals(expected, actual);
    }

    @Test
    public void shouldCalculateForAmount1000WithJUnit4() {
        CashBackCounting service = new CashBackCounting();

        int actual = service.remain(1000);
        int expected = 0;

        assertEquals(expected, actual);
    }
}