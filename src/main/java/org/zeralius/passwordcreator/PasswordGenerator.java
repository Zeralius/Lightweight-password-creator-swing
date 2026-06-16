package org.zeralius.passwordcreator;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public final class PasswordGenerator {

    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SPECIAL = "!@#$%^&*()_+~[]{}:;?,./-";

    private final SecureRandom random;

    public PasswordGenerator() {
        this.random = new SecureRandom();
    }

    /**
     * Generates a cryptographically strong password.
     *
     * @param length   desired password length (must be >= number of selected sets)
     * @param upper    include uppercase letters
     * @param lower    include lowercase letters
     * @param digits   include digits
     * @param special  include special characters
     * @return the generated password
     * @throws IllegalArgumentException if no character set is selected
     *                                  or length is insufficient
     */
    public String generate(int length, boolean upper, boolean lower,
                           boolean digits, boolean special) {
        // Collect active character pools and their one-letter guarantees
        List<CharacterPool> pools = new ArrayList<>(4);

        if (upper)  pools.add(new CharacterPool(UPPERCASE, pickRandomChar(UPPERCASE)));
        if (lower)  pools.add(new CharacterPool(LOWERCASE, pickRandomChar(LOWERCASE)));
        if (digits) pools.add(new CharacterPool(DIGITS, pickRandomChar(DIGITS)));
        if (special) pools.add(new CharacterPool(SPECIAL, pickRandomChar(SPECIAL)));

        if (pools.isEmpty()) {
            throw new IllegalArgumentException("At least one character set must be selected.");
        }

        int mandatory = pools.size();
        if (length < mandatory) {
            throw new IllegalArgumentException(
                    "Password length must be at least " + mandatory + " (one per selected set).");
        }

        // Step 1 - build the pool of ALL allowed characters
        StringBuilder allChars = new StringBuilder();
        for (CharacterPool pool : pools) {
            allChars.append(pool.chars());
        }

        // Step 2 - start with the guaranteed characters
        List<Character> result = new ArrayList<>(length);
        for (CharacterPool pool : pools) {
            result.add(pool.guaranteed());
        }

        // Step 3 - fill the rest randomly
        for (int i = mandatory; i < length; i++) {
            result.add(allChars.charAt(random.nextInt(allChars.length())));
        }

        // Step 4 - shuffle to avoid a predictable prefix of guaranteed chars
        Collections.shuffle(result, random);

        // Build final string
        StringBuilder sb = new StringBuilder(length);
        for (char c : result) sb.append(c);
        return sb.toString();
    }

    private char pickRandomChar(String pool) {
        return pool.charAt(random.nextInt(pool.length()));
    }

    private record CharacterPool(String chars, char guaranteed) {}

    public static String getUppercaseChars()  { return UPPERCASE; }
    public static String getLowercaseChars()  { return LOWERCASE; }
    public static String getDigitChars()      { return DIGITS; }
    public static String getSpecialChars()    { return SPECIAL; }
}
