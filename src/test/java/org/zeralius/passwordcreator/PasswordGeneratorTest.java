package org.zeralius.passwordcreator;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("PasswordGenerator")
class PasswordGeneratorTest {

    private final PasswordGenerator generator = new PasswordGenerator();

    @Test
    @DisplayName("generated password has the requested length (all sets)")
    void lengthWithAllSets() {
        String pw = generator.generate(16, true, true, true, true);
        assertEquals(16, pw.length());
    }

    @ParameterizedTest(name = "length={0}, upper={1}, lower={2}, digits={3}, special={4}")
    @MethodSource("lengthCombinations")
    @DisplayName("generated password has the requested length for various combinations")
    void lengthWithVariousCombinations(int length, boolean upper, boolean lower,
                                       boolean digits, boolean special) {
        String pw = generator.generate(length, upper, lower, digits, special);
        assertEquals(length, pw.length());
    }

    static Stream<Arguments> lengthCombinations() {
        return Stream.of(
                Arguments.of(6,  true, true,  true,  true),   // minimum length / all sets
                Arguments.of(7,  true, false, true,  false),  // odd length, two sets
                Arguments.of(12, true, true,  true,  true),   // default length
                Arguments.of(32, true, true,  true,  true),   // maximum length
                Arguments.of(10, true, false, false, false),  // single set
                Arguments.of(10, false, true, false, false),
                Arguments.of(10, false, false, true, false),
                Arguments.of(10, false, false, false, true),
                Arguments.of(15, true, true,  false, false),  // two sets
                Arguments.of(20, true, false, true,  true)    // three sets
        );
    }

    @Test
    @DisplayName("password contains at least one uppercase letter when selected")
    void containsUppercase() {
        String pw = generator.generate(20, true, false, false, false);
        assertTrue(containsAny(pw, PasswordGenerator.getUppercaseChars()),
                "Password should contain at least one uppercase letter");
    }

    @Test
    @DisplayName("password contains at least one lowercase letter when selected")
    void containsLowercase() {
        String pw = generator.generate(20, false, true, false, false);
        assertTrue(containsAny(pw, PasswordGenerator.getLowercaseChars()),
                "Password should contain at least one lowercase letter");
    }

    @Test
    @DisplayName("password contains at least one digit when selected")
    void containsDigits() {
        String pw = generator.generate(20, false, false, true, false);
        assertTrue(containsAny(pw, PasswordGenerator.getDigitChars()),
                "Password should contain at least one digit");
    }

    @Test
    @DisplayName("password contains at least one special character when selected")
    void containsSpecial() {
        String pw = generator.generate(20, false, false, false, true);
        assertTrue(containsAny(pw, PasswordGenerator.getSpecialChars()),
                "Password should contain at least one special character");
    }

    @Test
    @DisplayName("password contains chars from all four selected sets")
    void containsAllFourSets() {
        String pw = generator.generate(20, true, true, true, true);
        assertTrue(containsAny(pw, PasswordGenerator.getUppercaseChars()), "missing uppercase");
        assertTrue(containsAny(pw, PasswordGenerator.getLowercaseChars()), "missing lowercase");
        assertTrue(containsAny(pw, PasswordGenerator.getDigitChars()),     "missing digit");
        assertTrue(containsAny(pw, PasswordGenerator.getSpecialChars()),   "missing special");
    }

    @Test
    @DisplayName("password contains chars from three selected sets")
    void containsThreeSets() {
        String pw = generator.generate(16, true, false, true, true);
        assertTrue(containsAny(pw, PasswordGenerator.getUppercaseChars()), "missing uppercase");
        assertTrue(containsAny(pw, PasswordGenerator.getDigitChars()),     "missing digit");
        assertTrue(containsAny(pw, PasswordGenerator.getSpecialChars()),   "missing special");
    }

    @Test
    @DisplayName("password contains chars from two selected sets")
    void containsTwoSets() {
        String pw = generator.generate(12, false, true, true, false);
        assertTrue(containsAny(pw, PasswordGenerator.getLowercaseChars()), "missing lowercase");
        assertTrue(containsAny(pw, PasswordGenerator.getDigitChars()),     "missing digit");
    }

    @Test
    @DisplayName("password only contains uppercase letters when that is the only set")
    void onlyUppercase() {
        String pw = generator.generate(20, true, false, false, false);
        assertTrue(charsOnlyFrom(pw, PasswordGenerator.getUppercaseChars()));
    }

    @Test
    @DisplayName("password only contains lowercase letters when that is the only set")
    void onlyLowercase() {
        String pw = generator.generate(20, false, true, false, false);
        assertTrue(charsOnlyFrom(pw, PasswordGenerator.getLowercaseChars()));
    }

    @Test
    @DisplayName("password only contains digits when that is the only set")
    void onlyDigits() {
        String pw = generator.generate(20, false, false, true, false);
        assertTrue(charsOnlyFrom(pw, PasswordGenerator.getDigitChars()));
    }

    @Test
    @DisplayName("password only contains special characters when that is the only set")
    void onlySpecial() {
        String pw = generator.generate(20, false, false, false, true);
        assertTrue(charsOnlyFrom(pw, PasswordGenerator.getSpecialChars()));
    }

    @Test
    @DisplayName("password length equals the number of selected sets (one char each)")
    void lengthEqualsMandatoryCount() {
        // 4 sets, length=4 → exactly one char per set
        String pw = generator.generate(4, true, true, true, true);
        assertEquals(4, pw.length());
        assertTrue(containsAny(pw, PasswordGenerator.getUppercaseChars()), "missing uppercase");
        assertTrue(containsAny(pw, PasswordGenerator.getLowercaseChars()), "missing lowercase");
        assertTrue(containsAny(pw, PasswordGenerator.getDigitChars()),     "missing digit");
        assertTrue(containsAny(pw, PasswordGenerator.getSpecialChars()),   "missing special");
    }

    @Test
    @DisplayName("throws when no character set is selected")
    void throwsWhenNoSetSelected() {
        assertThrows(IllegalArgumentException.class,
                () -> generator.generate(12, false, false, false, false));
    }

    @Test
    @DisplayName("throws when length is less than number of selected sets")
    void throwsWhenLengthTooShort() {
        // 3 sets selected but length=2
        assertThrows(IllegalArgumentException.class,
                () -> generator.generate(2, true, true, false, true));
    }

    @Test
    @DisplayName("throws when length is less than 1 for single set")
    void throwsWhenLengthZeroWithSingleSet() {
        assertThrows(IllegalArgumentException.class,
                () -> generator.generate(0, true, false, false, false));
    }


    @Test
    @DisplayName("multiple generations produce varying results (not constant)")
    void statisticalVariance() {
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 50; i++) {
            String pw = generator.generate(16, true, true, true, true);
            seen.add(pw);
        }
        // Extremely unlikely that all 50 are identical
        assertTrue(seen.size() > 1,
                "Expected varying passwords across 50 generations, but got " + seen.size() + " unique");
    }

    @Test
    @DisplayName("guaranteed inclusion holds over 100 generations")
    void guaranteedInclusionHoldsRepeatedly() {
        for (int i = 0; i < 100; i++) {
            String pw = generator.generate(20, true, true, true, true);
            assertTrue(containsAny(pw, PasswordGenerator.getUppercaseChars()), "iteration " + i + " missing uppercase");
            assertTrue(containsAny(pw, PasswordGenerator.getLowercaseChars()), "iteration " + i + " missing lowercase");
            assertTrue(containsAny(pw, PasswordGenerator.getDigitChars()),     "iteration " + i + " missing digit");
            assertTrue(containsAny(pw, PasswordGenerator.getSpecialChars()),   "iteration " + i + " missing special");
        }
    }


    private static boolean containsAny(String password, String pool) {
        for (int i = 0; i < password.length(); i++) {
            if (pool.indexOf(password.charAt(i)) >= 0) return true;
        }
        return false;
    }

    private static boolean charsOnlyFrom(String password, String allowed) {
        for (int i = 0; i < password.length(); i++) {
            if (allowed.indexOf(password.charAt(i)) < 0) return false;
        }
        return true;
    }
}
