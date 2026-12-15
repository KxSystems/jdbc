package com.kx;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Properties;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import kx.c;
import org.junit.Test;

import static com.kx.JdbcLoopback.request;
import static com.kx.JdbcLoopback.table;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class JdbcIpcTest {
    @Test
    public void sendsCredentialsAndExecutesSqlWithLimits() throws Exception {
        Properties properties = new Properties();
        properties.setProperty("user", "driver");
        properties.setProperty("password", "test-password");
        properties.setProperty("ssl", "false");
        try (JdbcLoopback session = new JdbcLoopback(properties, "driver:test-password", peer -> {
            Object[] query = (Object[]) request(peer);
            assertEquals(3, query.length);
            assertTrue(text(query[0]).endsWith("[25;10]"));
            assertEquals(".o.ex", text(query[1]));
            assertEquals("select id from trades", text(query[2]));
            peer.kr(table(7));
        }); Statement statement = session.connection.createStatement()) {
            statement.setMaxRows(25);
            statement.setFetchSize(10);
            try (ResultSet rows = statement.executeQuery("select id from trades")) {
                assertSame(rows, statement.getResultSet());
                assertSame(statement, rows.getStatement());
                assertEquals(10, rows.getFetchSize());
                assertSingleId(7, rows);
            }
        }
    }

    @Test
    public void sslPropertyUsesTlsAndRejectsAnIncompleteHandshake() throws Exception {
        try (ServerSocket listener = new ServerSocket(0, 1, InetAddress.getByName("127.0.0.1"))) {
            listener.setSoTimeout(5_000);
            FutureTask<Integer> firstByte = new FutureTask<>(() -> {
                try (Socket socket = listener.accept()) {
                    socket.setSoTimeout(5_000);
                    return socket.getInputStream().read();
                }
            });
            Thread thread = new Thread(firstByte, "jdbc-test-tls-peer");
            thread.setDaemon(true);
            thread.start();

            Properties properties = new Properties();
            properties.setProperty("ssl", "true");
            String url = "jdbc:q:127.0.0.1:" + listener.getLocalPort();
            assertThrows(SQLException.class, () -> new jdbc().connect(url, properties));
            assertEquals("TLS handshake record type", 22, firstByte.get(6, TimeUnit.SECONDS).intValue());
        }
    }

    @Test
    public void readsMultipleChunksAndReleasesConnectionAfterLastChunk() throws Exception {
        try (JdbcLoopback session = new JdbcLoopback(peer -> {
            request(peer);
            peer.ks((Object) table(1, 2));
            peer.ks((Object) table(3));
            peer.kr(table(4));
            request(peer);
            peer.kr(table(5));
        }); Statement statement = session.connection.createStatement();
             Statement other = session.connection.createStatement()) {
            try (ResultSet rows = statement.executeQuery("select id from trades")) {
                assertEquals(ResultSet.TYPE_FORWARD_ONLY, rows.getType());
                assertThrows(SQLException.class, () -> other.executeQuery("select id from trades"));
                assertForwardOnlyNavigation(rows);
                for (int id = 1; id <= 4; id++) {
                    assertTrue(rows.next());
                    assertEquals(id, rows.getInt(1));
                    assertEquals(id, rows.getRow());
                }
                assertFalse(rows.next());
                assertFalse(rows.next());
            }

            try (ResultSet rows = other.executeQuery("select id from trades")) {
                assertSingleId(5, rows);
            }
        }
    }

    @Test
    public void closingStatementDrainsUnconsumedChunks() throws Exception {
        try (JdbcLoopback session = new JdbcLoopback(peer -> {
            request(peer);
            peer.ks((Object) table(1));
            peer.ks((Object) table(2));
            peer.kr(table(3));
            request(peer);
            peer.kr(table(4));
        })) {
            ResultSet abandoned;
            try (Statement statement = session.connection.createStatement()) {
                abandoned = statement.executeQuery("select id from trades");
                assertFalse(abandoned.isClosed());
            }
            assertTrue(abandoned.isClosed());
            try (ResultSet rows = session.connection.qx("([]id:enlist 4i)")) {
                assertSingleId(4, rows);
            }
        }
    }

    @Test
    public void preparedExecutionSendsFunctionAndBoundArguments() throws Exception {
        String query = "{[id] ([] id:enlist id)}";
        try (JdbcLoopback session = new JdbcLoopback(peer -> {
            for (int expected : new int[]{17, 18, 19}) {
                Object[] message = (Object[]) request(peer);
                assertEquals(3, message.length);
                assertTrue(text(message[0]).endsWith("[2147483647;2147483647]"));
                assertEquals(query, text(message[1]));
                assertArrayEquals(new Object[]{expected}, (Object[]) message[2]);
                peer.kr(expected == 19 ? Integer.valueOf(1) : table(expected));
            }
        }); PreparedStatement statement = session.connection.prepareStatement(query)) {
            statement.setInt(1, 17);
            ResultSet first = statement.executeQuery();
            assertSingleId(17, first);

            statement.setObject(1, 18, Types.INTEGER);
            assertTrue(statement.execute());
            assertTrue(first.isClosed());
            ResultSet second = statement.getResultSet();
            assertSingleId(18, second);

            statement.setObject(1, 19, Types.INTEGER, 0);
            assertEquals(0, statement.executeUpdate());
            assertTrue(second.isClosed());
            assertNull(statement.getResultSet());
        }
    }

    @Test
    public void rejectsResultsOfWrongShapeAndKeepsConnectionUsable() throws Exception {
        try (JdbcLoopback session = new JdbcLoopback(peer -> {
            request(peer);
            peer.kr(42);
            request(peer);
            peer.kr(table(42));
            request(peer);
            peer.kr(42);
        }); Statement statement = session.connection.createStatement()) {
            assertThrows(SQLException.class, () -> statement.executeQuery("42"));
            assertThrows(SQLException.class, () -> statement.executeUpdate("select id from trades"));
            assertFalse(statement.execute("42"));
            assertNull(statement.getResultSet());
        }
    }

    @Test
    public void forwardsMetadataRequestsAndTableTypeFilters() throws Exception {
        String[] types = {"TABLE", "VIEW"};
        try (JdbcLoopback session = new JdbcLoopback(peer -> {
            respondToText(peer, "TABLE_CAT:", 1);
            respondToText(peer, "TABLE_SCHEM:", 2);
            respondToText(peer, "TABLE_TYPE:", 3);

            Object[] tables = (Object[]) request(peer);
            assertTrue(text(tables[0]).contains("TABLE_NAME:$[x=`VIEW;system\"b\""));
            assertArrayEquals(types, (String[]) tables[1]);
            peer.kr(table(4));

            respondToText(peer, "TYPE_NAME:", 5);
            assertTrue(text(request(peer)).endsWith(".Q.nct`trades"));
            peer.kr(table(6));
            assertTrue(text(request(peer)).contains("raze .Q.nct each t"));
            peer.kr(table(7));
        })) {
            DatabaseMetaData metadata = session.connection.getMetaData();
            assertSame(session.connection, metadata.getConnection());
            try (ResultSet rows = metadata.getCatalogs()) {
                assertSingleId(1, rows);
            }
            try (ResultSet rows = metadata.getSchemas()) {
                assertSingleId(2, rows);
            }
            try (ResultSet rows = metadata.getTableTypes()) {
                assertSingleId(3, rows);
            }
            try (ResultSet rows = metadata.getTables(null, null, "%", types)) {
                assertSingleId(4, rows);
            }
            try (ResultSet rows = metadata.getTypeInfo()) {
                assertSingleId(5, rows);
            }
            try (ResultSet rows = metadata.getColumns(null, null, "trades", "%")) {
                assertSingleId(6, rows);
            }
            try (ResultSet rows = metadata.getColumns(null, null, "%", "%")) {
                assertSingleId(7, rows);
            }
        }
    }

    @Test
    public void serverErrorsSurfaceAsSqlExceptionsWithoutClosingConnection() throws Exception {
        try (JdbcLoopback session = new JdbcLoopback(peer -> {
            for (String error : new String[]{"sql error", "q error", "q argument error"}) {
                request(peer);
                peer.ke(error);
            }
        }); Statement statement = session.connection.createStatement()) {
            assertServerError("sql error", () -> statement.execute("bad SQL"));
            assertServerError("q error", () -> session.connection.qx("bad q"));
            assertServerError("q argument error", () -> session.connection.qx("{x}", 7));
            assertFalse(session.connection.isClosed());
        }
    }

    @Test
    public void disconnectedPeerClosesConnectionForEachQueryEntryPoint() throws Exception {
        Query[] queries = {
            connection -> connection.ex("select id from trades", new Object[0], 0, 0),
            connection -> connection.qx("([]id:1 2 3)"),
            connection -> connection.qx("{x}", 7)
        };
        for (Query query : queries) {
            try (JdbcLoopback session = new JdbcLoopback(JdbcLoopback::request)) {
                assertThrows(SQLException.class, () -> query.run(session.connection));
                assertTrue(session.connection.isClosed());
                assertThrows(SQLException.class, () -> query.run(session.connection));
            }
        }
    }

    @Test
    public void disconnectionDuringStreamingClosesConnection() throws Exception {
        try (JdbcLoopback session = new JdbcLoopback(peer -> {
            request(peer);
            peer.ks((Object) table(1));
        })) {
            assertTrue((boolean) session.connection.ex("select id from trades", new Object[0], 0, 0)[0]);
            assertThrows(SQLException.class, session.connection::getMoreRows);
            assertTrue(session.connection.isClosed());
            assertThrows(SQLException.class, session.connection::getMoreRows);
        }
    }

    @Test
    public void serverErrorDuringStreamingSurfacesAsSqlException() throws Exception {
        try (JdbcLoopback session = new JdbcLoopback(peer -> {
            request(peer);
            peer.ks((Object) table(1));
            peer.ke("stream error");
        })) {
            assertTrue((boolean) session.connection.ex("select id from trades", new Object[0], 0, 0)[0]);
            assertServerError("stream error", session.connection::getMoreRows);
        }
    }

    private static void assertForwardOnlyNavigation(ResultSet rows) {
        assertThrows(SQLException.class, rows::isAfterLast);
        assertThrows(SQLException.class, rows::isLast);
        assertThrows(SQLException.class, rows::beforeFirst);
        assertThrows(SQLException.class, rows::afterLast);
        assertThrows(SQLException.class, rows::first);
        assertThrows(SQLException.class, rows::last);
        assertThrows(SQLException.class, () -> rows.absolute(1));
        assertThrows(SQLException.class, () -> rows.relative(1));
        assertThrows(SQLException.class, rows::previous);
    }

    private static void assertSingleId(int expected, ResultSet rows) throws SQLException {
        assertTrue(rows.next());
        assertEquals(expected, rows.getInt("id"));
        assertFalse(rows.next());
    }

    private static void respondToText(c peer, String fragment, int id) throws Exception {
        assertTrue(text(request(peer)).contains(fragment));
        peer.kr(table(id));
    }

    private static String text(Object value) {
        return new String((char[]) value);
    }

    private static void assertServerError(String message, org.junit.function.ThrowingRunnable query) {
        assertEquals(message, assertThrows(SQLException.class, query).getMessage());
    }

    @FunctionalInterface
    private interface Query {
        void run(jdbc.co connection) throws SQLException;
    }
}
