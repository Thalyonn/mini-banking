package com.htd.banking.utility;

import java.security.SecureRandom;

/**
 * The type Account number generator.
 */
public final class AccountNumberGenerator {

    private static final SecureRandom random = new SecureRandom();

    private AccountNumberGenerator() {
    }

    /**
     * Generate account number.
     *
     * @param userId the user id to use in account number
     * @return the string
     */
    public static String generateAccountNumber(Long userId) {
        //generate a random 6-digit int
        int randomInt = 100000 + random.nextInt(900000);
        return String.format("AC-%d-%06d", userId, randomInt);
    }
}
