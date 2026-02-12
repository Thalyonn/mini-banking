package com.htd.banking.utility;

import java.security.SecureRandom;

public final class AccountNumberGenerator {

    private static final SecureRandom random = new SecureRandom();

    private AccountNumberGenerator() {
    }

    public static String generateAccountNumber(Long userId) {
        //generate a random 6-digit int
        int randomInt = 100000 + random.nextInt(900000);
        return String.format("AC-%d-%06d", userId, randomInt);
    }
}
