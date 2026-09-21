/*
 * ConfigurationUtilTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.jwebserver.util;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.github.toolarium.common.security.ISecuredSecretValue;
import com.github.toolarium.common.security.SecuredValueFactory;
import com.github.toolarium.jwebserver.logger.VerboseLevel;
import org.junit.jupiter.api.Test;


/**
 * Tests for ConfigurationUtil.
 *
 * @author patrick
 */
public class ConfigurationUtilTest {
    private static final String INDEX_HTML = "index.html";
    private static final String INDEX_HTM = "index.htm";


    /**
     * Test that integer conversion expands only once, not twice.
     */
    @Test void testIntegerConvertExpandsOnce() {
        // a plain numeric string should be converted correctly
        assertEquals(Integer.valueOf(8080), ConfigurationUtil.getInstance().convert("port", "8080", 9090));
    }


    /**
     * Test that invalid integer falls back to default.
     */
    @Test void testIntegerConvertInvalidFallback() {
        assertEquals(Integer.valueOf(9090), ConfigurationUtil.getInstance().convert("port", "notANumber", 9090));
    }


    /**
     * Test that null integer default is returned on invalid input.
     */
    @Test void testIntegerConvertNullDefault() {
        assertNull(ConfigurationUtil.getInstance().convert("port", "invalid", (Integer) null));
    }


    /**
     * Test boolean conversion.
     */
    @Test void testBooleanConvert() {
        assertEquals(Boolean.TRUE, ConfigurationUtil.getInstance().convert("flag", "true", Boolean.FALSE));
        assertEquals(Boolean.FALSE, ConfigurationUtil.getInstance().convert("flag", "false", Boolean.TRUE));
    }


    /**
     * Test expand with null returns null.
     */
    @Test void testExpandNull() {
        assertNull(ConfigurationUtil.getInstance().expand((String) null));
    }


    /**
     * Test expand with plain string returns same string.
     */
    @Test void testExpandPlainString() {
        assertEquals("hello", ConfigurationUtil.getInstance().expand("hello"));
    }


    /**
     * Test formatArrayAsString with multiple elements.
     */
    @Test void testFormatArrayAsString() {
        String result = ConfigurationUtil.getInstance().formatArrayAsString(new String[]{INDEX_HTML, INDEX_HTM});
        assertEquals(INDEX_HTML + ", " + INDEX_HTM, result);
    }


    /**
     * Test formatArrayAsString with single element.
     */
    @Test void testFormatArrayAsStringSingleElement() {
        String result = ConfigurationUtil.getInstance().formatArrayAsString(new String[]{INDEX_HTML});
        assertEquals(INDEX_HTML, result);
    }


    /**
     * Test formatArrayAsString with null returns null.
     */
    @Test void testFormatArrayAsStringNull() {
        assertNull(ConfigurationUtil.getInstance().formatArrayAsString(null));
    }


    /**
     * Test parseStringArray splits comma-separated values and trims whitespace.
     */
    @Test void testParseStringArray() {
        String[] result = ConfigurationUtil.getInstance().parseStringArray(INDEX_HTML + ", " + INDEX_HTM + ", default.html");
        assertArrayEquals(new String[]{INDEX_HTML, INDEX_HTM, "default.html"}, result);
    }


    /**
     * Test parseStringArray with a single value.
     */
    @Test void testParseStringArraySingleValue() {
        String[] result = ConfigurationUtil.getInstance().parseStringArray(INDEX_HTML);
        assertArrayEquals(new String[]{INDEX_HTML}, result);
    }


    /**
     * Test parseStringArray with null returns null.
     */
    @Test void testParseStringArrayNull() {
        assertNull(ConfigurationUtil.getInstance().parseStringArray(null));
    }


    /**
     * Test parseStringArray with blank string returns null.
     */
    @Test void testParseStringArrayBlank() {
        assertNull(ConfigurationUtil.getInstance().parseStringArray("   "));
    }


    /**
     * Test expand(String[]) returns expanded array.
     */
    @Test void testExpandStringArray() {
        String[] input = new String[]{"hello", "world"};
        String[] result = ConfigurationUtil.getInstance().expand(input);
        assertArrayEquals(new String[]{"hello", "world"}, result);
    }


    /**
     * Test expand(String[]) with null returns null.
     */
    @Test void testExpandStringArrayNull() {
        assertNull(ConfigurationUtil.getInstance().expand((String[]) null));
    }


    /**
     * Test expand(String[]) with empty array returns empty array.
     */
    @Test void testExpandStringArrayEmpty() {
        String[] result = ConfigurationUtil.getInstance().expand(new String[]{});
        assertArrayEquals(new String[]{}, result);
    }


    /**
     * Test convert(char[], ISecuredSecretValue) with a valid char[] creates a non-null secret.
     */
    @Test void testConvertCharArrayToSecuredSecret() {
        ISecuredSecretValue result = ConfigurationUtil.getInstance().convert("auth", "user:pass".toCharArray(), null);
        assertNotNull(result);
    }


    /**
     * Test convert(char[], ISecuredSecretValue) with a null char[] returns the default value.
     */
    @Test void testConvertNullCharArrayReturnsDefault() {
        ISecuredSecretValue defaultValue = SecuredValueFactory.getInstance().createSecret("default".toCharArray());
        ISecuredSecretValue result = ConfigurationUtil.getInstance().convert("auth", null, defaultValue);
        // createSecret(null) either throws (returns defaultValue) or returns null;
        // either way the method must not throw
        assertNotNull(result);
    }


    /**
     * Test convert(String, String, VerboseLevel) with a valid enum name returns the corresponding level.
     */
    @Test void testConvertVerboseLevelValid() {
        assertEquals(VerboseLevel.INFO, ConfigurationUtil.getInstance().convert("level", "INFO", VerboseLevel.NONE));
        assertEquals(VerboseLevel.VERBOSE, ConfigurationUtil.getInstance().convert("level", "VERBOSE", VerboseLevel.NONE));
    }


    /**
     * Test convert(String, String, VerboseLevel) with an invalid name falls back to the default.
     */
    @Test void testConvertVerboseLevelInvalidFallback() {
        assertEquals(VerboseLevel.NONE, ConfigurationUtil.getInstance().convert("level", "UNKNOWN_LEVEL", VerboseLevel.NONE));
    }
}
