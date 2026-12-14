package com.kx;

import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.Date;
import java.util.Properties;

import kx.c;
import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class JdbcTest {
    private final jdbc driver = new jdbc();

    @Test
    public void driverManagerRecognizesQUrls() throws SQLException {
        String url = "jdbc:q:localhost:5000";
        assertTrue(driver.acceptsURL(url));
        assertTrue(DriverManager.getDriver(url) instanceof jdbc);
    }

    @Test
    public void driverDeclinesOtherJdbcUrls() throws SQLException {
        String url = "jdbc:other:localhost:5000";
        assertFalse(driver.acceptsURL(url));
        assertNull(driver.connect(url, new Properties()));
    }

    @Test
    public void malformedPortProducesSqlException() {
        assertThrows(SQLException.class,
                () -> driver.connect("jdbc:q:localhost:not-a-port", new Properties()));
    }

    @Test
    public void readsRowsByColumnIndexAndLabel() throws SQLException {
        c.Flip table = table(new String[]{"id", "symbol"},
                new int[]{10, 20}, new String[]{"AAPL", "MSFT"});

        try (ResultSet rows = resultSet(table)) {
            assertEquals(2, rows.findColumn("symbol"));
            assertTrue(rows.next());
            assertEquals(10, rows.getInt(1));
            assertEquals("AAPL", rows.getString("symbol"));
            assertTrue(rows.next());
            assertEquals(20, rows.getInt("id"));
            assertEquals("MSFT", rows.getString(2));
            assertFalse(rows.next());
        }
    }

    @Test
    public void mapsQNullsAndUpdatesWasNullAfterEachRead() throws SQLException {
        c.Flip table = table(new String[]{"quantity", "symbol"},
                new int[]{Integer.MIN_VALUE, 0}, new String[]{"AAPL", ""});

        try (ResultSet rows = resultSet(table)) {
            assertTrue(rows.next());
            assertEquals(0, rows.getInt("quantity"));
            assertTrue(rows.wasNull());
            assertEquals("AAPL", rows.getString("symbol"));
            assertFalse(rows.wasNull());

            assertTrue(rows.next());
            assertEquals(0, rows.getInt("quantity"));
            assertFalse(rows.wasNull());
            assertNull(rows.getString("symbol"));
            assertTrue(rows.wasNull());
        }
    }

    @Test
    public void materializesNestedCharVectorsAsStrings() throws SQLException {
        c.Flip table = table(new String[]{"message"},
                (Object) new char[][]{"hello".toCharArray(), new char[0]});

        try (ResultSet rows = resultSet(table)) {
            assertTrue(rows.next());
            assertEquals("hello", rows.getObject("message"));
            assertTrue(rows.next());
            assertEquals("", rows.getString("message"));
            assertFalse(rows.wasNull());
        }
    }

    @Test
    public void mapsColumnTypesAndConvertsQDatetime() throws SQLException {
        Date datetime = new Date(1_700_000_000_123L);
        c.Flip table = table(new String[]{"size", "price", "created"},
                new long[]{42}, new double[]{12.5}, new Date[]{datetime});

        try (ResultSet rows = resultSet(table)) {
            ResultSetMetaData metadata = rows.getMetaData();
            assertEquals(3, metadata.getColumnCount());
            assertEquals("size", metadata.getColumnName(1));
            assertEquals(Types.BIGINT, metadata.getColumnType(1));
            assertEquals("price", metadata.getColumnLabel(2));
            assertEquals(Types.DOUBLE, metadata.getColumnType(2));
            assertEquals("timestamp", metadata.getColumnTypeName(3));
            assertEquals(Types.TIMESTAMP, metadata.getColumnType(3));
            assertTrue(rows.next());
            assertEquals(new Timestamp(datetime.getTime()), rows.getTimestamp("created"));
        }
    }

    @Test
    public void reportsJdbcTimestampTypeForQTimestampColumn() throws SQLException {
        c.Flip table = table(new String[]{"created"}, (Object) new Timestamp[0]);

        try (ResultSet rows = resultSet(table)) {
            ResultSetMetaData metadata = rows.getMetaData();
            assertEquals(Types.TIMESTAMP, metadata.getColumnType(1));
            assertEquals("timestamp", metadata.getColumnTypeName(1));
        }
    }

    @Test
    public void getTimestampPreservesQTimestampPrecision() throws SQLException {
        Timestamp timestamp = new Timestamp(1_700_000_000_000L);
        timestamp.setNanos(123_456_789);
        c.Flip table = table(new String[]{"created"}, (Object) new Timestamp[]{timestamp});

        try (ResultSet rows = resultSet(table)) {
            assertTrue(rows.next());
            Timestamp byIndex = rows.getTimestamp(1);
            assertEquals(timestamp, byIndex);
            assertEquals(123_456_789, byIndex.getNanos());
            byIndex.setNanos(0);
            assertEquals(123_456_789, rows.getTimestamp("created").getNanos());
            assertEquals(timestamp, rows.getObject("created"));
        }
    }

    @Test
    public void getTimestampReturnsNullForQTimestampNull() throws SQLException {
        c.Flip table = table(new String[]{"created"}, (Object) new Timestamp[]{new Timestamp(Long.MIN_VALUE)});

        try (ResultSet rows = resultSet(table)) {
            assertTrue(rows.next());
            assertNull(rows.getTimestamp("created"));
            assertTrue(rows.wasNull());
        }
    }

    @Test
    public void readsKeyAndValueColumnsFromKeyedTable() throws SQLException {
        c.Flip keys = table(new String[]{"id"}, new int[]{7});
        c.Flip values = table(new String[]{"symbol"}, (Object) new String[]{"AAPL"});

        try (ResultSet rows = resultSet(new c.Dict(keys, values))) {
            assertEquals(2, rows.getMetaData().getColumnCount());
            assertTrue(rows.next());
            assertEquals(7, rows.getInt("id"));
            assertEquals("AAPL", rows.getString("symbol"));
            assertFalse(rows.next());
        }
    }

    @Test
    public void scrollsWithinBufferedResults() throws SQLException {
        c.Flip table = table(new String[]{"id"}, new int[]{10, 20, 30});

        try (ResultSet rows = resultSet(table)) {
            assertTrue(rows.isBeforeFirst());
            assertTrue(rows.last());
            assertEquals(3, rows.getRow());
            assertEquals(30, rows.getInt(1));
            assertTrue(rows.previous());
            assertEquals(20, rows.getInt(1));
            assertTrue(rows.absolute(1));
            assertTrue(rows.isFirst());
            assertEquals(10, rows.getInt(1));
            rows.beforeFirst();
            assertTrue(rows.next());
            assertEquals(1, rows.getRow());
        }
    }

    @Test
    public void statementValidatesMaxRowsAndStoresFetchSize() throws SQLException {
        try (Statement statement = driver.new st(null)) {
            assertEquals(0, statement.getMaxRows());
            statement.setMaxRows(25);
            assertThrows(SQLException.class, () -> statement.setMaxRows(-1));
            assertEquals(25, statement.getMaxRows());
            statement.setMaxRows(0);
            assertEquals(0, statement.getMaxRows());

            statement.setFetchSize(10);
            assertEquals(10, statement.getFetchSize());
            statement.setFetchSize(0);
            assertEquals(0, statement.getFetchSize());
        }
    }

    @Test
    public void preparedStatementBindsAndClearsParameters() throws SQLException {
        try (jdbc.ps statement = driver.new ps(null, "{[id;quantity;symbol] (id;quantity;symbol)}")) {
            statement.setString(3, "AAPL");
            statement.setInt(1, 42);
            statement.setNull(2, Types.INTEGER);
            assertArrayEquals(new Object[]{42, Integer.MIN_VALUE, "AAPL"}, statement.p);
            assertThrows(SQLFeatureNotSupportedException.class,
                    () -> statement.setBytes(1, new byte[]{1}));
            statement.clearParameters();
            assertArrayEquals(new Object[]{null, null, null}, statement.p);
        }
    }

    @Test
    public void preparedStatementKeepsExistingDatetimeNullBinding() throws SQLException {
        try (jdbc.ps statement = driver.new ps(null, "{[value] value}")) {
            statement.setNull(1, Types.TIMESTAMP);
            assertEquals(Date.class, statement.p[0].getClass());
            assertEquals(new Date(Long.MIN_VALUE), statement.p[0]);
        }
    }

    private ResultSet resultSet(Object table) throws SQLException {
        return driver.new rs(null, new Object[]{Boolean.FALSE, table});
    }

    private static c.Flip table(String[] columnNames, Object... columns) {
        return new c.Flip(new c.Dict(columnNames, columns));
    }
}
