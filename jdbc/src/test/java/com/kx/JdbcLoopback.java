package com.kx;

import java.io.EOFException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.Properties;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import kx.c;

import static org.junit.Assert.assertEquals;

final class JdbcLoopback implements AutoCloseable {
    private static final int TIMEOUT_MILLIS = 5_000;

    @FunctionalInterface
    interface Script {
        void run(c peer) throws Exception;
    }

    final jdbc.co connection;
    private final FutureTask<Void> server;

    static JdbcLoopback idle() throws Exception {
        return new JdbcLoopback(peer -> {
            try {
                peer.readMsg();
                throw new AssertionError("Idle connection sent an unexpected IPC request");
            } catch (EOFException expected) {
                // Closing the client ends the idle session.
            }
        });
    }

    JdbcLoopback(Script script) throws Exception {
        this(new Properties(), "", script);
    }

    JdbcLoopback(Properties properties, String credentials, Script script) throws Exception {
        try (ServerSocket listener = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            listener.setSoTimeout(TIMEOUT_MILLIS);
            server = new FutureTask<>(() -> {
                c peer = new c(listener, credentials::equals);
                try {
                    peer.s.setSoTimeout(TIMEOUT_MILLIS);
                    script.run(peer);
                } finally {
                    peer.close();
                }
                return null;
            });
            Thread thread = new Thread(server, "jdbc-test-ipc-peer");
            thread.setDaemon(true);
            thread.start();

            String url = "jdbc:q:127.0.0.1:" + listener.getLocalPort();
            connection = (jdbc.co) new jdbc().connect(url, properties);
        }
    }

    static Object request(c peer) throws Exception {
        Object[] message = peer.readMsg();
        assertEquals((byte) 1, message[0]);
        return message[1];
    }

    static c.Flip table(int... ids) {
        return new c.Flip(new c.Dict(new String[]{"id"}, new Object[]{ids}));
    }

    @Override
    public void close() throws Exception {
        try {
            connection.close();
        } finally {
            server.get(TIMEOUT_MILLIS + 1_000L, TimeUnit.MILLISECONDS);
        }
    }
}
