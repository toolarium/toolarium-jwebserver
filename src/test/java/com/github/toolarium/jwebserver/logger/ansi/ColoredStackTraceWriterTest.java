/*
 * ColoredStackTraceWriterTest.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.jwebserver.logger.ansi;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import picocli.CommandLine.Help;


/**
 * Tests for ColoredStackTraceWriter.
 *
 * @author patrick
 */
public class ColoredStackTraceWriterTest {

    /**
     * Test that writing a plain (non-tab) string produces non-blank output.
     */
    @Test void testWriteErrorLineProducesOutput() {
        Help.ColorScheme colorScheme = new Help.ColorScheme.Builder().build();
        ColoredStackTraceWriter writer = new ColoredStackTraceWriter(colorScheme);
        writer.write("java.lang.RuntimeException: test", 0, "java.lang.RuntimeException: test".length());
        assertFalse(writer.toString().isBlank());
    }


    /**
     * Test that writing a tab-prefixed string (stack trace line) produces output containing the method reference.
     */
    @Test void testWriteStackTraceLineContainsAtKeyword() {
        Help.ColorScheme colorScheme = new Help.ColorScheme.Builder().build();
        ColoredStackTraceWriter writer = new ColoredStackTraceWriter(colorScheme);
        String line = "\tat com.example.Foo.bar(Foo.java:42)";
        writer.write(line, 0, line.length());
        assertTrue(writer.toString().contains("at"));
    }


    /**
     * Test that a non-zero offset and length correctly extracts the substring.
     * This covers the fixed bug where str.substring(off, len) was used instead of
     * str.substring(off, off + len).
     */
    @Test void testWriteWithNonZeroOffsetExtractsCorrectSubstring() {
        Help.ColorScheme colorScheme = new Help.ColorScheme.Builder().build();
        ColoredStackTraceWriter writer = new ColoredStackTraceWriter(colorScheme);
        // "abcdef": offset 2, length 3 → should produce "cde"
        writer.write("abcdef", 2, 3);
        assertEquals("cde", writer.toString());
    }


    /**
     * Test that multiple writes accumulate in the buffer.
     */
    @Test void testMultipleWritesAccumulate() {
        Help.ColorScheme colorScheme = new Help.ColorScheme.Builder().build();
        ColoredStackTraceWriter writer = new ColoredStackTraceWriter(colorScheme);
        writer.write("line1", 0, 5);
        writer.write("line2", 0, 5);
        assertTrue(writer.toString().contains("line1"));
        assertTrue(writer.toString().contains("line2"));
    }
}
