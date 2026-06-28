package com.hpe.cms4g.cmb;

import java.io.IOException;
import java.io.PrintStream;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.sun.nio.sctp.AbstractNotificationHandler;
import com.sun.nio.sctp.AssociationChangeNotification;
import com.sun.nio.sctp.AssociationChangeNotification.AssocChangeEvent;
import com.sun.nio.sctp.HandlerResult;
import com.sun.nio.sctp.MessageInfo;
import com.sun.nio.sctp.SctpChannel;
import com.sun.nio.sctp.ShutdownNotification;



public class DaytimeClient {
    private static final Logger logger = Logger.getLogger(DaytimeClient.class.getName());

    static int SERVER_PORT = 3456;
    static int US_STREAM = 0;
    static int FR_STREAM = 1;

    public static void main(String[] args) {
        InetSocketAddress serverAddr = new InetSocketAddress("localhost",
                                                             SERVER_PORT);
        ByteBuffer buf = ByteBuffer.allocateDirect(60);
        Charset charset = Charset.forName("ISO-8859-1");
        CharsetDecoder decoder = charset.newDecoder();

        try (SctpChannel sc = SctpChannel.open(serverAddr, 0, 0)) {
            /* handler to keep track of association setup and termination */
            AssociationHandler assocHandler = new AssociationHandler();

            /* expect two messages and two notifications */
            MessageInfo messageInfo;
            while ((messageInfo = sc.receive(buf, System.out, assocHandler)) != null) {
                buf.flip();

                if (buf.remaining() > 0 &&
                    messageInfo.streamNumber() == US_STREAM) {

                    System.out.println("(US) " + decoder.decode(buf).toString());
                } else if (buf.remaining() > 0 &&
                           messageInfo.streamNumber() == FR_STREAM) {

                    System.out.println("(FR) " +  decoder.decode(buf).toString());
                }
                buf.clear();
            }
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Failed to communicate with server", e);
        }
    }

    static class AssociationHandler
        extends AbstractNotificationHandler<PrintStream>
    {
        public HandlerResult handleNotification(AssociationChangeNotification not,
                                                PrintStream stream) {
            if (not.event().equals(AssocChangeEvent.COMM_UP)) {
                int outbound = not.association().maxOutboundStreams();
                int inbound = not.association().maxInboundStreams();
                stream.printf("New association setup with %d outbound streams" +
                              ", and %d inbound streams.\n", outbound, inbound);
            }

            return HandlerResult.CONTINUE;
        }

        public HandlerResult handleNotification(ShutdownNotification not,
                                                PrintStream stream) {
            stream.printf("The association has been shutdown.\n");
            return HandlerResult.RETURN;
        }
    }
}
