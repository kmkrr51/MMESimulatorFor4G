package com.hpe.cms4g.cmb;

import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CharsetEncoder;

/**
 * Shared SCTP utility methods for buffer and charset creation.
 */
public final class SctpUtils {

    private SctpUtils() {}

    public static Charset createCharset() {
        return Charset.forName(SctpConfig.CHARSET_NAME);
    }

    public static CharsetDecoder createDecoder() {
        return createCharset().newDecoder();
    }

    public static CharsetEncoder createEncoder() {
        return createCharset().newEncoder();
    }

    public static ByteBuffer createByteBuffer() {
        return ByteBuffer.allocateDirect(SctpConfig.BUFFER_CAPACITY);
    }

    public static CharBuffer createCharBuffer() {
        return CharBuffer.allocate(SctpConfig.BUFFER_CAPACITY);
    }

    public static InetSocketAddress createServerAddress() {
        return new InetSocketAddress(SctpConfig.SERVER_PORT);
    }

    public static InetSocketAddress createServerAddress(String host) {
        return new InetSocketAddress(host, SctpConfig.SERVER_PORT);
    }
}
