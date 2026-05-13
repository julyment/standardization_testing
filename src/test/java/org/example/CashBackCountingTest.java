package org.example;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CashBackCountingTest {

    @Test
    public void shouldCalculateForAmount900() {
        CashBackCounting service = new CashBackCounting();

        int actual = service.remain(900);
        int expected = 100;

        assertEquals(expected, actual);
    }

    @Test
    public void shouldCalculateForAmount500() {
        CashBackCounting service = new CashBackCounting();

        int actual = service.remain(500);
        int expected = 500;

        assertEquals(expected, actual);
    }

    @Test
    public void shouldCalculateForAmount1000() {
        CashBackCounting service = new CashBackCounting();

        int actual = service.remain(1000);
        int expected = 0;

        assertEquals(expected, actual);
    }
}