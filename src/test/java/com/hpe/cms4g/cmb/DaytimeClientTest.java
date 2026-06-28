package com.hpe.cms4g.cmb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;

import com.sun.nio.sctp.Association;
import com.sun.nio.sctp.AssociationChangeNotification;
import com.sun.nio.sctp.AssociationChangeNotification.AssocChangeEvent;
import com.sun.nio.sctp.HandlerResult;
import com.sun.nio.sctp.ShutdownNotification;

import org.junit.Before;
import org.junit.Test;

public class DaytimeClientTest {

    private DaytimeClient.AssociationHandler handler;
    private ByteArrayOutputStream outputCapture;
    private PrintStream testStream;

    @Before
    public void setUp() {
        handler = new DaytimeClient.AssociationHandler();
        outputCapture = new ByteArrayOutputStream();
        testStream = new PrintStream(outputCapture);
    }

    @Test
    public void testServerPortConstant() {
        assertEquals(3456, DaytimeClient.SERVER_PORT);
    }

    @Test
    public void testUsStreamConstant() {
        assertEquals(0, DaytimeClient.US_STREAM);
    }

    @Test
    public void testFrStreamConstant() {
        assertEquals(1, DaytimeClient.FR_STREAM);
    }

    @Test
    public void testClientAndServerShareSamePort() {
        assertEquals(DaytimeServer.SERVER_PORT, DaytimeClient.SERVER_PORT);
    }

    @Test
    public void testClientAndServerShareSameStreamNumbers() {
        assertEquals(DaytimeServer.US_STREAM, DaytimeClient.US_STREAM);
        assertEquals(DaytimeServer.FR_STREAM, DaytimeClient.FR_STREAM);
    }

    @Test
    public void testAssociationHandlerNotNull() {
        assertNotNull(handler);
    }

    @Test
    public void testHandleShutdownNotificationReturnsReturn() {
        ShutdownNotification shutdownNot = new ShutdownNotification() {
            @Override
            public Association association() {
                return null;
            }
        };
        HandlerResult result = handler.handleNotification(shutdownNot, testStream);
        assertEquals(HandlerResult.RETURN, result);
    }

    @Test
    public void testHandleShutdownNotificationPrintsMessage() {
        ShutdownNotification shutdownNot = new ShutdownNotification() {
            @Override
            public Association association() {
                return null;
            }
        };
        handler.handleNotification(shutdownNot, testStream);
        testStream.flush();
        String output = outputCapture.toString();
        assertTrue(output.contains("The association has been shutdown."));
    }

    @Test
    public void testHandleAssociationChangeReturnsContinue() {
        Association assoc = new Association(1, 10, 10) {};
        AssociationChangeNotification changeNot = new AssociationChangeNotification() {
            @Override
            public AssocChangeEvent event() {
                return AssocChangeEvent.COMM_UP;
            }

            @Override
            public Association association() {
                return assoc;
            }
        };

        HandlerResult result = handler.handleNotification(changeNot, testStream);
        assertEquals(HandlerResult.CONTINUE, result);
    }

    @Test
    public void testHandleAssociationChangeWithShutdownEvent() {
        AssociationChangeNotification changeNot = new AssociationChangeNotification() {
            @Override
            public AssocChangeEvent event() {
                return AssocChangeEvent.SHUTDOWN;
            }

            @Override
            public Association association() {
                return null;
            }
        };

        HandlerResult result = handler.handleNotification(changeNot, testStream);
        assertEquals(HandlerResult.CONTINUE, result);
    }

    @Test
    public void testHandleAssociationChangeWithShutdownDoesNotPrintStreams() {
        AssociationChangeNotification changeNot = new AssociationChangeNotification() {
            @Override
            public AssocChangeEvent event() {
                return AssocChangeEvent.SHUTDOWN;
            }

            @Override
            public Association association() {
                return null;
            }
        };

        handler.handleNotification(changeNot, testStream);
        testStream.flush();
        String output = outputCapture.toString();
        assertFalse(output.contains("outbound streams"));
    }

    @Test
    public void testHandleAssociationChangeWithCommLost() {
        AssociationChangeNotification changeNot = new AssociationChangeNotification() {
            @Override
            public AssocChangeEvent event() {
                return AssocChangeEvent.COMM_LOST;
            }

            @Override
            public Association association() {
                return null;
            }
        };

        HandlerResult result = handler.handleNotification(changeNot, testStream);
        assertEquals(HandlerResult.CONTINUE, result);
    }

    @Test
    public void testCharsetDecoderForISO88591() {
        Charset charset = Charset.forName("ISO-8859-1");
        CharsetDecoder decoder = charset.newDecoder();
        assertNotNull(decoder);
    }

    @Test
    public void testByteBufferDecoding() throws Exception {
        Charset charset = Charset.forName("ISO-8859-1");
        CharsetDecoder decoder = charset.newDecoder();
        String testMessage = "12:00:00 PM Fri 1 Jan 21";
        ByteBuffer buf = ByteBuffer.wrap(testMessage.getBytes("ISO-8859-1"));
        String decoded = decoder.decode(buf).toString();
        assertEquals(testMessage, decoded);
    }

    @Test
    public void testByteBufferFlipAndRead() {
        ByteBuffer buf = ByteBuffer.allocateDirect(60);
        String testData = "test data";
        buf.put(testData.getBytes());
        buf.flip();
        assertTrue(buf.remaining() > 0);
        assertEquals(testData.length(), buf.remaining());
    }

    @Test
    public void testEmptyBufferHasNoRemaining() {
        ByteBuffer buf = ByteBuffer.allocateDirect(60);
        buf.flip();
        assertEquals(0, buf.remaining());
    }
}
