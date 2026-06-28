package com.hpe.cms4g.cmb;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TestSCTP
{
    private static final Logger logger = Logger.getLogger(TestSCTP.class.getName());

    public static void main(String[] args) {
        try (com.sun.nio.sctp.SctpChannel sc = com.sun.nio.sctp.SctpChannel.open()) {
            logger.info("SCTP channel opened successfully");
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to open SCTP channel", e);
        } catch (UnsupportedOperationException e) {
            logger.log(Level.SEVERE, "SCTP is not supported on this platform", e);
        }
    }
}
