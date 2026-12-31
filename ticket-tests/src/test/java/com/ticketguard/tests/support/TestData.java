package com.ticketguard.tests.support;

import java.util.UUID;

public final class TestData {

    private TestData() {
    }

    public static String uniqueEmail() {
        return "buyer-" + UUID.randomUUID().toString().substring(0, 8) + "@test.com";
    }
}