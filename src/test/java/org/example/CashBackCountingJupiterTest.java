package org.example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CashBackCountingJupiterTest {

    @Test
    void shouldCalculateForAmount900WithJupiter() {
        CashBackCounting service = new CashBackCounting();

        int actual = service.remain(900);
        int expected = 100;

        assertEquals(expected, actual);
    }

    @Test
    void shouldCalculateForAmount500WithJupiter() {
        CashBackCounting service = new CashBackCounting();

        int actual = service.remain(500);
        int expected = 500;

        assertEquals(expected, actual);
    }

    @Test
    void shouldCalculateForAmount1000WithJupiter() {
        CashBackCounting service = new CashBackCounting();

        int actual = service.remain(1000);
        int expected = 0;

        assertEquals(expected, actual);
    }
}