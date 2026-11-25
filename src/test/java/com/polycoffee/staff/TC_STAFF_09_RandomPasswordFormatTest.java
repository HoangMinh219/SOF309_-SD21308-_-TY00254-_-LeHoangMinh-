package com.polycoffee.staff;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.Util.PasswordUtil;

/** TC_STAFF_09: PasswordUtil.randomPassword đúng độ dài, chỉ chữ và số (bỏ ký tự dễ nhầm), không trùng lặp, nhanh. */
class TC_STAFF_09_RandomPasswordFormatTest {

    private static final Pattern ALNUM = Pattern.compile("[A-Za-z0-9]+");
    private static final Pattern CONFUSING = Pattern.compile("[0O1lI]");

    private static void assertValid(String password, int length) {
        assertEquals(length, password.length());
        assertTrue(ALNUM.matcher(password).matches(), "Chỉ gồm chữ và số: " + password);
        assertFalse(CONFUSING.matcher(password).find(), "Không có ký tự dễ nhầm 0/O/1/l/I: " + password);
    }

    @RepeatedTest(50)
    @Timeout(1)
    @DisplayName("TC_STAFF_09: length=8 lặp 50 lần -> đúng 8 ký tự, chỉ chữ/số, không 0/O/1/l/I, dưới 1 giây")
    void eightCharPassword() {
        assertValid(PasswordUtil.randomPassword(8), 8);
    }

    @Test
    @Timeout(1)
    @DisplayName("TC_STAFF_09: 50 lần gọi cho 50 giá trị khác nhau")
    void fiftyCallsGiveDistinctValues() {
        Set<String> values = new HashSet<>();
        for (int i = 0; i < 50; i++) {
            values.add(PasswordUtil.randomPassword(8));
        }
        assertEquals(50, values.size());
    }

    @ParameterizedTest(name = "length={0}")
    @CsvSource({"1", "64"})
    @Timeout(1)
    @DisplayName("TC_STAFF_09: giá trị biên length=1 và length=64 -> đúng độ dài, đúng ký tự")
    void boundaryLengths(int length) {
        assertValid(PasswordUtil.randomPassword(length), length);
    }
}
