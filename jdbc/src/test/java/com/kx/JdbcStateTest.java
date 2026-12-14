package com.kx;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Properties;

import kx.c;
import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class JdbcStateTest {
    @Test
    public void driverAndMetadataReportTheSameVersion() throws Exception {
        jdbc driver = new jdbc();
        DatabaseMetaData metadata = driver.new dm(null);
        assertEquals(driver.getMajorVersion(), metadata.getDriverMajorVersion());
        assertEquals(driver.getMinorVersion(), metadata.getDriverMinorVersion());
        assertEquals(driver.getMajorVersion() + "." + driver.getMinorVersion(), metadata.getDriverVersion());
        assertFalse(driver.jdbcCompliant());
        assertEquals(0, driver.getPropertyInfo("jdbc:q:localhost:5000", new Properties()).length);
        assertThrows(SQLFeatureNotSupportedException.class, driver::getParentLogger);
    }

    @Test
    public void connectionTracksLocalSettingsAndClientInfo() throws Exception {
        try (JdbcLoopback session = JdbcLoopback.idle()) {
            Connection connection = session.connection;
            assertFalse(connection.isClosed());
            assertTrue(connection.isValid(1));
            assertThrows(SQLException.class, () -> connection.isValid(-1));
            assertTrue(connection.getAutoCommit());
            connection.setAutoCommit(false);
            assertFalse(connection.getAutoCommit());

            assertFalse(connection.isReadOnly());
            connection.setReadOnly(true);
            assertTrue(connection.isReadOnly());
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            assertEquals(Connection.TRANSACTION_READ_COMMITTED, connection.getTransactionIsolation());
            connection.setHoldability(ResultSet.CLOSE_CURSORS_AT_COMMIT);
            assertEquals(ResultSet.CLOSE_CURSORS_AT_COMMIT, connection.getHoldability());

            connection.setClientInfo("ApplicationName", "jdbc-test");
            assertEquals("jdbc-test", connection.getClientInfo("ApplicationName"));
            Properties clientInfo = new Properties();
            clientInfo.setProperty("ApplicationName", "another-client");
            connection.setClientInfo(clientInfo);
            assertEquals(clientInfo, connection.getClientInfo());
            assertEquals("another-client", connection.getClientInfo("ApplicationName"));
            assertNull(connection.getClientInfo("missing"));

            assertTrue(connection.getTypeMap().isEmpty());
            assertEquals("select id from trades", connection.nativeSQL("select id from trades"));
            connection.clearWarnings();
            assertNull(connection.getWarnings());
            connection.close();
            assertTrue(connection.isClosed());
            assertFalse(connection.isValid(1));
        }
    }

    @Test
    public void statementStateFollowsStatementAndConnectionClosure() throws Exception {
        try (JdbcLoopback session = JdbcLoopback.idle();
             Statement first = session.connection.createStatement();
             Statement second = session.connection.createStatement()) {
            assertSame(session.connection, first.getConnection());
            assertFalse(first.isClosed());
            assertFalse(first.isPoolable());
            first.setPoolable(true);
            assertTrue(first.isPoolable());
            assertFalse(second.isPoolable());
            assertFalse(first.isCloseOnCompletion());
            first.closeOnCompletion();
            assertTrue(first.isCloseOnCompletion());
            first.setQueryTimeout(3);
            assertEquals(3, first.getQueryTimeout());

            first.close();
            assertTrue(first.isClosed());
            assertThrows(SQLException.class, () -> first.setPoolable(false));
            assertThrows(SQLException.class, first::isPoolable);

            session.connection.close();
            assertTrue(second.isClosed());
        }
    }

    @Test
    public void statementFactoryOverloadsAttachToTheSameConnection() throws Exception {
        try (JdbcLoopback session = JdbcLoopback.idle()) {
            Connection connection = session.connection;
            int type = ResultSet.TYPE_SCROLL_INSENSITIVE;
            int concurrency = ResultSet.CONCUR_READ_ONLY;
            int holdability = ResultSet.HOLD_CURSORS_OVER_COMMIT;
            String sql = "select id from trades";
            try (Statement statement = connection.createStatement(type, concurrency);
                 Statement held = connection.createStatement(type, concurrency, holdability);
                 PreparedStatement prepared = connection.prepareStatement(sql, type, concurrency);
                 PreparedStatement preparedHeld = connection.prepareStatement(sql, type, concurrency, holdability);
                 PreparedStatement keys = connection.prepareStatement(sql, Statement.NO_GENERATED_KEYS);
                 PreparedStatement indexes = connection.prepareStatement(sql, new int[]{1});
                 PreparedStatement names = connection.prepareStatement(sql, new String[]{"id"});
                 CallableStatement call = connection.prepareCall(sql);
                 CallableStatement typedCall = connection.prepareCall(sql, type, concurrency);
                 CallableStatement heldCall = connection.prepareCall(sql, type, concurrency, holdability)) {
                for (Statement resource : new Statement[]{statement, held, prepared, preparedHeld, keys,
                        indexes, names, call, typedCall, heldCall}) {
                    assertSame(connection, resource.getConnection());
                    assertFalse(resource.isClosed());
                }
            }
        }
    }

    @Test
    public void exposesSupportedResultSetCapabilities() throws SQLException {
        DatabaseMetaData metadata = new jdbc().new dm(null);
        assertTrue(metadata.supportsResultSetType(ResultSet.TYPE_FORWARD_ONLY));
        assertTrue(metadata.supportsResultSetType(ResultSet.TYPE_SCROLL_INSENSITIVE));
        assertFalse(metadata.supportsResultSetType(ResultSet.TYPE_SCROLL_SENSITIVE));
        assertFalse(metadata.supportsResultSetConcurrency(ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_UPDATABLE));
    }

    @Test
    public void bindsJavaValuesWithTheirExpectedQTypes() throws Exception {
        Date date = new Date(172_800_000);
        Time time = new Time(12_345);
        Timestamp timestamp = new Timestamp(1_700_000_000_123L);
        try (jdbc.ps statement = new jdbc().new ps(null, "{[a;b;c;d;e;f;g;h;i] (a;b;c;d;e;f;g;h;i)}")) {
            statement.setBoolean(1, true);
            statement.setByte(2, (byte) 7);
            statement.setShort(3, (short) 8);
            statement.setLong(4, 9L);
            statement.setFloat(5, 1.25f);
            statement.setDouble(6, 2.5);
            statement.setDate(7, date);
            statement.setTime(8, time);
            statement.setTimestamp(9, timestamp);

            assertArrayEquals(new Object[]{true, (byte) 7, (short) 8, 9L, 1.25f, 2.5, date, time, timestamp},
                    statement.p);
        }
    }

    @Test
    public void readsPrimitiveAndTemporalValuesByIndexAndLabel() throws SQLException {
        Date date = new Date(172_800_000);
        Time time = new Time(12_345);
        c.Flip table = new c.Flip(new c.Dict(
                new String[]{"flag", "byteValue", "shortValue", "longValue", "realValue", "floatValue", "date", "time"},
                new Object[]{new boolean[]{true, false}, new byte[]{7, 0}, new short[]{8, Short.MIN_VALUE},
                        new long[]{9, Long.MIN_VALUE}, new float[]{1.25f, Float.NaN},
                        new double[]{2.5, Double.NaN}, new Date[]{date, new Date(Long.MIN_VALUE)},
                        new Time[]{time, new Time(Long.MIN_VALUE)}}));
        try (ResultSet rows = resultSet(table)) {
            assertTrue(rows.next());
            assertTrue(rows.getBoolean("flag"));
            assertEquals(7, rows.getByte("byteValue"));
            assertEquals(8, rows.getShort("shortValue"));
            assertEquals(8, rows.getInt("shortValue"));
            assertEquals(9L, rows.getLong("longValue"));
            assertEquals(1.25f, rows.getFloat("realValue"), 0.0f);
            assertEquals(2.5, rows.getDouble("floatValue"), 0.0);
            assertEquals(date, rows.getDate("date"));
            assertEquals(time, rows.getTime("time"));
            assertFalse(rows.wasNull());

            assertTrue(rows.next());
            assertFalse(rows.getBoolean(1));
            assertEquals(0, rows.getByte(2));
            assertFalse(rows.wasNull());
            assertEquals(0, rows.getShort(3));
            assertTrue(rows.wasNull());
            assertEquals(0L, rows.getLong(4));
            assertTrue(rows.wasNull());
            assertEquals(0.0f, rows.getFloat(5), 0.0f);
            assertTrue(rows.wasNull());
            assertEquals(0.0, rows.getDouble(6), 0.0);
            assertTrue(rows.wasNull());
            assertNull(rows.getDate(7));
            assertTrue(rows.wasNull());
            assertNull(rows.getTime(8));
            assertTrue(rows.wasNull());
        }
    }

    @Test
    public void navigatesBufferedRowsUsingFirstRelativeAndAfterLast() throws SQLException {
        try (ResultSet rows = resultSet(JdbcLoopback.table(10, 20))) {
            assertFalse(rows.isAfterLast());
            assertTrue(rows.first());
            assertTrue(rows.isFirst());
            assertFalse(rows.isBeforeFirst());
            assertFalse(rows.isLast());
            assertTrue(rows.relative(1));
            assertTrue(rows.isLast());
            assertFalse(rows.isFirst());
            assertEquals(20, rows.getInt(1));
            assertTrue(rows.relative(-1));
            assertFalse(rows.previous());
            assertTrue(rows.isBeforeFirst());
            assertFalse(rows.relative(-1));
            assertFalse(rows.absolute(3));
            assertFalse(rows.relative(1));

            rows.afterLast();
            assertTrue(rows.isAfterLast());
            assertTrue(rows.previous());
            assertEquals(20, rows.getInt(1));
            assertEquals(ResultSet.TYPE_SCROLL_SENSITIVE, rows.getType());
            assertEquals(ResultSet.CONCUR_READ_ONLY, rows.getConcurrency());
            assertEquals(ResultSet.FETCH_FORWARD, rows.getFetchDirection());
            assertEquals(0, rows.getFetchSize());
            rows.clearWarnings();
            assertNull(rows.getWarnings());
        }
    }

    @Test
    public void emptyBufferedResultHasNoFirstOrLastRow() throws SQLException {
        try (ResultSet rows = resultSet(JdbcLoopback.table())) {
            assertFalse(rows.next());
            assertFalse(rows.first());
            assertFalse(rows.last());
        }
    }

    private static ResultSet resultSet(c.Flip table) throws SQLException {
        return new jdbc().new rs(null, new Object[]{false, table});
    }
}
