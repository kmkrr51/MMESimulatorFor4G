package com.hpe.cms4g.cmb;

/**
 * Shared SCTP configuration constants used by both client and server.
 */
public final class SctpConfig {
    public static final int SERVER_PORT = 3456;
    public static final int US_STREAM = 0;
    public static final int FR_STREAM = 1;
    public static final String CHARSET_NAME = "ISO-8859-1";
    public static final int BUFFER_CAPACITY = 60;
    public static final String DEFAULT_HOST = "localhost";

    private SctpConfig() {}
}
