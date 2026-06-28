package com.hpe.cms4g.cmb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetEncoder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import org.junit.Test;

public class DaytimeServerTest {

    @Test
    public void testServerPortConstant() {
        assertEquals(3456, DaytimeServer.SERVER_PORT);
    }

    @Test
    public void testUsStreamConstant() {
        assertEquals(0, DaytimeServer.US_STREAM);
    }

    @Test
    public void testFrStreamConstant() {
        assertEquals(1, DaytimeServer.FR_STREAM);
    }

    @Test
    public void testStreamConstantsAreDifferent() {
        assertTrue(DaytimeServer.US_STREAM != DaytimeServer.FR_STREAM);
    }

    @Test
    public void testUSFormatterNotNull() {
        assertNotNull(DaytimeServer.USformatter);
    }

    @Test
    public void testFRFormatterNotNull() {
        assertNotNull(DaytimeServer.FRformatter);
    }

    @Test
    public void testUSFormatterProducesNonEmptyOutput() {
        String formatted = DaytimeServer.USformatter.format(new Date());
        assertNotNull(formatted);
        assertFalse(formatted.isEmpty());
    }

    @Test
    public void testFRFormatterProducesNonEmptyOutput() {
        String formatted = DaytimeServer.FRformatter.format(new Date());
        assertNotNull(formatted);
        assertFalse(formatted.isEmpty());
    }

    @Test
    public void testUSFormatterUsesUSLocale() {
        SimpleDateFormat expected = new SimpleDateFormat(
                "h:mm:ss a EEE d MMM yy, zzzz", Locale.US);
        Date testDate = new Date(0);
        assertEquals(expected.format(testDate),
                DaytimeServer.USformatter.format(testDate));
    }

    @Test
    public void testFRFormatterUsesFrenchLocale() {
        SimpleDateFormat expected = new SimpleDateFormat(
                "h:mm:ss a EEE d MMM yy, zzzz", Locale.FRENCH);
        Date testDate = new Date(0);
        assertEquals(expected.format(testDate),
                DaytimeServer.FRformatter.format(testDate));
    }

    @Test
    public void testUSFormatterContainsAmPm() {
        Date noon = new Date(1609502400000L); // Jan 1, 2021 12:00 UTC
        String formatted = DaytimeServer.USformatter.format(noon);
        assertTrue(formatted.contains("AM") || formatted.contains("PM"));
    }

    @Test
    public void testFRFormatterPatternMatchesExpected() {
        Date testDate = new Date(1609502400000L);
        String formatted = DaytimeServer.FRformatter.format(testDate);
        assertNotNull(formatted);
        assertTrue(formatted.length() > 10);
    }

    @Test
    public void testUSAndFRFormattersDifferForSameDate() {
        Date testDate = new Date(1609502400000L);
        String usFormatted = DaytimeServer.USformatter.format(testDate);
        String frFormatted = DaytimeServer.FRformatter.format(testDate);
        assertFalse(usFormatted.equals(frFormatted));
    }

    @Test
    public void testDateEncodingToByteBuffer() {
        Charset charset = Charset.forName("ISO-8859-1");
        CharsetEncoder encoder = charset.newEncoder();

        ByteBuffer buf = ByteBuffer.allocateDirect(60);
        CharBuffer cbuf = CharBuffer.allocate(60);

        Date today = new Date();
        String usFormatted = DaytimeServer.USformatter.format(today);
        cbuf.put(usFormatted).flip();
        encoder.encode(cbuf, buf, true);
        buf.flip();

        assertTrue(buf.remaining() > 0);
        assertTrue(buf.remaining() <= 60);
    }

    @Test
    public void testDateEncodingFrenchToByteBuffer() {
        Charset charset = Charset.forName("ISO-8859-1");
        CharsetEncoder encoder = charset.newEncoder();

        ByteBuffer buf = ByteBuffer.allocateDirect(60);
        CharBuffer cbuf = CharBuffer.allocate(60);

        Date today = new Date();
        String frFormatted = DaytimeServer.FRformatter.format(today);
        cbuf.put(frFormatted).flip();
        encoder.encode(cbuf, buf, true);
        buf.flip();

        assertTrue(buf.remaining() > 0);
        assertTrue(buf.remaining() <= 60);
    }

    @Test
    public void testUSFormatterRoundTrip() throws ParseException {
        SimpleDateFormat usFormatter = new SimpleDateFormat(
                "h:mm:ss a EEE d MMM yy, zzzz", Locale.US);
        Date original = new Date(1609502400000L);
        String formatted = usFormatter.format(original);
        Date parsed = usFormatter.parse(formatted);
        assertEquals(formatted, usFormatter.format(parsed));
    }

    @Test
    public void testFRFormatterRoundTrip() throws ParseException {
        SimpleDateFormat frFormatter = new SimpleDateFormat(
                "h:mm:ss a EEE d MMM yy, zzzz", Locale.FRENCH);
        Date original = new Date(1609502400000L);
        String formatted = frFormatter.format(original);
        Date parsed = frFormatter.parse(formatted);
        assertEquals(formatted, frFormatter.format(parsed));
    }

    @Test
    public void testBufferReusableAfterClear() {
        Charset charset = Charset.forName("ISO-8859-1");
        CharsetEncoder encoder = charset.newEncoder();
        ByteBuffer buf = ByteBuffer.allocateDirect(60);
        CharBuffer cbuf = CharBuffer.allocate(60);

        Date today = new Date();

        // First encoding (US)
        cbuf.put(DaytimeServer.USformatter.format(today)).flip();
        encoder.encode(cbuf, buf, true);
        buf.flip();
        int usLength = buf.remaining();

        // Clear and re-encode (FR)
        cbuf.clear();
        buf.clear();
        encoder.reset();
        cbuf.put(DaytimeServer.FRformatter.format(today)).flip();
        encoder.encode(cbuf, buf, true);
        buf.flip();
        int frLength = buf.remaining();

        assertTrue(usLength > 0);
        assertTrue(frLength > 0);
    }
}
