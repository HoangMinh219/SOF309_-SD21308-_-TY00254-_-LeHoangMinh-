package com.polycoffee.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.polycoffee.Util.PasswordUtil;

/** TC_UTIL_04: PasswordUtil.hash / matches dùng SHA-256 hex, khớp dữ liệu mẫu trong database/polycoffee.sql. */
class TC_UTIL_04_PasswordHashingTest {

    private static final String HASH_123456 =
            "8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92";
    private static final String HASH_EMPTY =
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855";

    @Test
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    @DisplayName("TC_UTIL_04: hash(\"123456\") đúng SHA-256 hex 64 ký tự như dữ liệu mẫu")
    void hashMatchesSampleData() {
        String hash = PasswordUtil.hash("123456");

        assertEquals(HASH_123456, hash);
        assertEquals(64, hash.length());
    }

    @Test
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    @DisplayName("TC_UTIL_04: hash(\"\") là SHA-256 của chuỗi rỗng")
    void hashOfEmptyString() {
        assertEquals(HASH_EMPTY, PasswordUtil.hash(""));
    }

    @ParameterizedTest
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    @DisplayName("TC_UTIL_04: hash ổn định giữa các lần gọi, luôn 64 ký tự hex chữ thường")
    @CsvSource({ "'123456'", "''", "'Mật khẩu'", "'  spaces  '" })
    void hashIsStableAndHex(String raw) {
        String first = PasswordUtil.hash(raw);
        String second = PasswordUtil.hash(raw);

        assertEquals(first, second);
        assertTrue(first.matches("[0-9a-f]{64}"), first);
    }

    @Test
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    @DisplayName("TC_UTIL_04: hash(\"Mật khẩu\") băm theo UTF-8, đúng giá trị SHA-256 mẫu")
    void vietnameseHashedAsUtf8() {
        assertEquals("3803f86ee0e4542c2228934aecd5d8d16dec617c19c49e0666ab16434037611b",
                PasswordUtil.hash("Mật khẩu"));
    }

    @Test
    @DisplayName("TC_UTIL_04: hash tiếng Việt khác hash chuỗi không dấu")
    void vietnameseDiffersFromAscii() {
        assertNotEquals(PasswordUtil.hash("Mật khẩu"), PasswordUtil.hash("Mat khau"));
    }

    @ParameterizedTest
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    @DisplayName("TC_UTIL_04: matches(raw, hash(raw)) = true với mọi chuỗi mẫu")
    @CsvSource({ "'123456'", "''", "'Mật khẩu'" })
    void matchesCorrectPassword(String raw) {
        assertTrue(PasswordUtil.matches(raw, PasswordUtil.hash(raw)));
    }

    @Test
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    @DisplayName("TC_UTIL_04: matches đúng với hash mẫu, không phân biệt hoa thường của hex")
    void matchesSampleHashCaseInsensitive() {
        assertTrue(PasswordUtil.matches("123456", HASH_123456));
        assertTrue(PasswordUtil.matches("123456", HASH_123456.toUpperCase()));
    }

    @Test
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    @DisplayName("TC_UTIL_04: matches sai mật khẩu -> false")
    void matchesWrongPassword() {
        assertFalse(PasswordUtil.matches("654321", HASH_123456));
        assertFalse(PasswordUtil.matches("Mật khẩu", PasswordUtil.hash("Mat khau")));
        assertFalse(PasswordUtil.matches("", HASH_123456));
    }

    @Test
    @Timeout(value = 1, unit = TimeUnit.SECONDS)
    @DisplayName("TC_UTIL_04: matches(null, hash) = false và matches(raw, null) = false, không ném lỗi")
    void matchesNullIsFalse() {
        assertFalse(PasswordUtil.matches(null, HASH_123456));
        assertFalse(PasswordUtil.matches("123456", null));
        assertFalse(PasswordUtil.matches(null, null));
    }
}
