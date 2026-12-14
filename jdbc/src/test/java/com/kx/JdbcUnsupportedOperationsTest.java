package com.kx;

import java.io.InputStream;
import java.io.Reader;
import java.sql.Blob;
import java.sql.CallableStatement;
import java.sql.Clob;
import java.sql.Connection;
import java.sql.NClob;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Statement;
import java.sql.Types;
import java.util.Collections;

import org.junit.Test;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class JdbcUnsupportedOperationsTest {
    @Test
    public void connectionRejectsUnsupportedOperations() throws Exception {
        try (JdbcLoopback session = JdbcLoopback.idle()) {
            Connection api = session.connection;
            assertThrows(SQLException.class, () -> api.setCatalog("id"));
            assertThrows(SQLException.class, () -> api.getCatalog());
            assertThrows(SQLException.class, () -> api.setSavepoint());
            assertThrows(SQLException.class, () -> api.setSavepoint("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.createClob());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.createBlob());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.createNClob());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.createSQLXML());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.createArrayOf("id", new Object[0]));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.createStruct("id", new Object[0]));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.unwrap(Object.class));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.isWrapperFor(Object.class));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getNetworkTimeout());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setNetworkTimeout(Runnable::run, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.abort(Runnable::run));
        }
    }

    @Test
    public void statementReportsDefaults() throws Exception {
        try (Statement api = new jdbc().new st(null)) {
            assertEquals(-1, api.getUpdateCount());
            assertEquals(0, api.getMaxFieldSize());
            assertNull(api.getWarnings());
            assertFalse(api.getMoreResults());
            assertEquals(ResultSet.CONCUR_READ_ONLY, api.getResultSetConcurrency());
            assertEquals(ResultSet.TYPE_SCROLL_INSENSITIVE, api.getResultSetType());
            assertArrayEquals(new int[0], api.executeBatch());
            assertFalse(api.getMoreResults(1));
            assertNull(api.getGeneratedKeys());
            assertEquals(ResultSet.HOLD_CURSORS_OVER_COMMIT, api.getResultSetHoldability());
        }
    }

    @Test
    public void statementRejectsUnsupportedOperations() throws Exception {
        try (Statement api = new jdbc().new st(null)) {
            assertThrows(SQLException.class, () -> api.setCursorName("id"));
            assertThrows(SQLException.class, () -> api.setFetchDirection(1));
            assertThrows(SQLException.class, () -> api.addBatch("id"));
            assertThrows(SQLException.class, () -> api.executeUpdate("id", 1));
            assertThrows(SQLException.class, () -> api.executeUpdate("id", new int[0]));
            assertThrows(SQLException.class, () -> api.executeUpdate("id", new String[0]));
            assertThrows(SQLException.class, () -> api.execute("id", 1));
            assertThrows(SQLException.class, () -> api.execute("id", new int[0]));
            assertThrows(SQLException.class, () -> api.execute("id", new String[0]));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.unwrap(Object.class));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.isWrapperFor(Object.class));
        }
    }

    @Test
    @SuppressWarnings("deprecation")
    public void preparedStatementRejectsUnsupportedOperations() throws Exception {
        try (PreparedStatement api = new jdbc().new ps(null, "{x}")) {
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setBytes(1, new byte[0]));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setBigDecimal(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setAsciiStream(1, (InputStream) null, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setUnicodeStream(1, (InputStream) null, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setBinaryStream(1, (InputStream) null, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setCharacterStream(1, (Reader) null, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setRef(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setBlob(1, (Blob) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setClob(1, (Clob) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setArray(1, null));
            assertThrows(SQLException.class, () -> api.getMetaData());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setDate(1, null, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setTime(1, null, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setTimestamp(1, null, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setNull(1, Types.INTEGER, "id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setURL(1, null));
            assertThrows(SQLException.class, () -> api.getParameterMetaData());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setRowId(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setNString(1, "id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setNCharacterStream(1, (Reader) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setNClob(1, (NClob) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setClob(1, (Reader) null, 1L));
        }
    }

    @Test
    public void preparedStatementRejectsUnsupportedOperationsPart2() throws Exception {
        try (PreparedStatement api = new jdbc().new ps(null, "{x}")) {
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setBlob(1, (InputStream) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setNClob(1, (Reader) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setSQLXML(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setAsciiStream(1, (InputStream) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setBinaryStream(1, (InputStream) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setCharacterStream(1, (Reader) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setAsciiStream(1, (InputStream) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setBinaryStream(1, (InputStream) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setCharacterStream(1, (Reader) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setNCharacterStream(1, (Reader) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setClob(1, (Reader) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setBlob(1, (InputStream) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setNClob(1, (Reader) null));
        }
    }

    @Test
    @SuppressWarnings("deprecation")
    public void callableStatementReturnsDefaultsForLegacyOutParameters() throws Exception {
        try (CallableStatement api = new jdbc().new cs(null, "{x}")) {
            assertFalse(api.wasNull());
            assertNull(api.getString(1));
            assertFalse(api.getBoolean(1));
            assertEquals(0, api.getByte(1));
            assertEquals(0, api.getShort(1));
            assertEquals(0, api.getInt(1));
            assertEquals(0, api.getLong(1));
            assertEquals(0.0, api.getFloat(1), 0.0);
            assertEquals(0.0, api.getDouble(1), 0.0);
            assertNull(api.getBigDecimal(1, 1));
            assertNull(api.getDate(1));
            assertNull(api.getTime(1));
            assertNull(api.getTimestamp(1));
            assertArrayEquals(new byte[0], api.getBytes(1));
            assertNull(api.getObject(1));
            assertNull(api.getString("id"));
            assertFalse(api.getBoolean("id"));
            assertEquals(0, api.getByte("id"));
            assertEquals(0, api.getShort("id"));
            assertEquals(0, api.getInt("id"));
            assertEquals(0, api.getLong("id"));
            assertEquals(0.0, api.getFloat("id"), 0.0);
        }
    }

    @Test
    @SuppressWarnings("deprecation")
    public void callableStatementReturnsDefaultsForLegacyOutParametersPart2() throws Exception {
        try (CallableStatement api = new jdbc().new cs(null, "{x}")) {
            assertEquals(0.0, api.getDouble("id"), 0.0);
            assertArrayEquals(new byte[0], api.getBytes("id"));
            assertNull(api.getDate("id"));
            assertNull(api.getTime("id"));
            assertNull(api.getTimestamp("id"));
            assertNull(api.getObject("id"));
            assertNull(api.getBigDecimal("id"));
            assertNull(api.getObject("id", Collections.emptyMap()));
            assertNull(api.getRef("id"));
            assertNull(api.getBlob("id"));
            assertNull(api.getClob("id"));
            assertNull(api.getArray("id"));
            assertNull(api.getDate("id", null));
            assertNull(api.getTime("id", null));
            assertNull(api.getTimestamp("id", null));
            assertNull(api.getURL("id"));
        }
    }

    @Test
    @SuppressWarnings("deprecation")
    public void callableStatementRejectsUnsupportedIndexedParameterOperations() throws Exception {
        try (CallableStatement api = new jdbc().new cs(null, "{x}")) {
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getBigDecimal(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getObject(1, Collections.emptyMap()));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getRef(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getBlob(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getClob(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getArray(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getDate(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getTime(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getTimestamp(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.registerOutParameter(1, Types.INTEGER, "id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getURL(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getRowId(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getNClob(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getSQLXML(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getNString(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getNCharacterStream(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getCharacterStream(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getObject(1, Object.class));
        }
    }

    @Test
    public void callableStatementRejectsUnsupportedNamedParameterOperations() throws Exception {
        try (CallableStatement api = new jdbc().new cs(null, "{x}")) {
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.registerOutParameter("id", Types.INTEGER));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.registerOutParameter("id", Types.INTEGER, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.registerOutParameter("id", Types.INTEGER, "id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setURL("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setNull("id", Types.INTEGER));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setBoolean("id", true));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setByte("id", (byte) 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setShort("id", (short) 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setInt("id", 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setLong("id", 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setFloat("id", 1.0f));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setDouble("id", 1.0));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setBigDecimal("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setString("id", "id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setBytes("id", new byte[0]));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setDate("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setTime("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setTimestamp("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setAsciiStream("id", (InputStream) null, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setBinaryStream("id", (InputStream) null, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setObject("id", null, Types.INTEGER, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setObject("id", null, Types.INTEGER));
        }
    }

    @Test
    public void callableStatementRejectsUnsupportedNamedParameterOperationsPart2() throws Exception {
        try (CallableStatement api = new jdbc().new cs(null, "{x}")) {
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setObject("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setCharacterStream("id", (Reader) null, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setDate("id", null, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setTime("id", null, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setTimestamp("id", null, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setNull("id", Types.INTEGER, "id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getRowId("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setRowId("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setNString("id", "id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setNCharacterStream("id", (Reader) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setNClob("id", (NClob) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setClob("id", (Reader) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setBlob("id", (InputStream) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setNClob("id", (Reader) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getNClob("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setSQLXML("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getSQLXML("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getNString("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getNCharacterStream("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getCharacterStream("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setBlob("id", (Blob) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setClob("id", (Clob) null));
        }
    }

    @Test
    public void callableStatementRejectsUnsupportedNamedParameterOperationsPart3() throws Exception {
        try (CallableStatement api = new jdbc().new cs(null, "{x}")) {
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setAsciiStream("id", (InputStream) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setBinaryStream("id", (InputStream) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setCharacterStream("id", (Reader) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setAsciiStream("id", (InputStream) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setBinaryStream("id", (InputStream) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setCharacterStream("id", (Reader) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setNCharacterStream("id", (Reader) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setClob("id", (Reader) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setBlob("id", (InputStream) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.setNClob("id", (Reader) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getObject("id", Object.class));
        }
    }

    @Test
    @SuppressWarnings("deprecation")
    public void resultSetRejectsUnsupportedGetters() throws Exception {
        try (ResultSet api = new jdbc().new rs(null, new Object[]{false, JdbcLoopback.table(7)})) {
            assertTrue(api.next());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getBytes(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getBigDecimal(1, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getAsciiStream(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getUnicodeStream(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getBinaryStream(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getBytes("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getBigDecimal("id", 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getAsciiStream("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getUnicodeStream("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getBinaryStream("id"));
            assertThrows(SQLException.class, () -> api.getCursorName());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getCharacterStream(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getCharacterStream("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getBigDecimal(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getBigDecimal("id"));
            assertThrows(SQLException.class, () -> api.setFetchDirection(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getObject(1, Collections.emptyMap()));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getRef(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getBlob(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getClob(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getArray(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getObject("id", Collections.emptyMap()));
        }
    }

    @Test
    public void resultSetRejectsUnsupportedGettersPart2() throws Exception {
        try (ResultSet api = new jdbc().new rs(null, new Object[]{false, JdbcLoopback.table(7)})) {
            assertTrue(api.next());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getRef("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getBlob("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getClob("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getArray("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getDate(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getDate("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getTime(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getTime("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getTimestamp(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getTimestamp("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getURL(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getURL("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getRowId(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getRowId("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getHoldability());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getNClob(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getNClob("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getSQLXML(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getSQLXML("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getNString(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getNString("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getNCharacterStream(1));
        }
    }

    @Test
    public void resultSetRejectsUnsupportedGettersPart3() throws Exception {
        try (ResultSet api = new jdbc().new rs(null, new Object[]{false, JdbcLoopback.table(7)})) {
            assertTrue(api.next());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getNCharacterStream("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.unwrap(Object.class));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.isWrapperFor(Object.class));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getObject("id", Object.class));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.getObject(1, Object.class));
        }
    }

    @Test
    public void resultSetRejectsReadOnlyRowUpdatesByIndex() throws Exception {
        try (ResultSet api = new jdbc().new rs(null, new Object[]{false, JdbcLoopback.table(7)})) {
            assertTrue(api.next());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.rowUpdated());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.rowInserted());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.rowDeleted());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateNull(1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBoolean(1, true));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateByte(1, (byte) 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateShort(1, (short) 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateInt(1, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateLong(1, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateFloat(1, 1.0f));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateDouble(1, 1.0));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBigDecimal(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateString(1, "id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBytes(1, new byte[0]));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateDate(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateTime(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateTimestamp(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateAsciiStream(1, (InputStream) null, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBinaryStream(1, (InputStream) null, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateCharacterStream(1, (Reader) null, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateObject(1, null, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateObject(1, null));
        }
    }

    @Test
    public void resultSetRejectsReadOnlyRowUpdatesByIndexPart2() throws Exception {
        try (ResultSet api = new jdbc().new rs(null, new Object[]{false, JdbcLoopback.table(7)})) {
            assertTrue(api.next());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.insertRow());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateRow());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.deleteRow());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.refreshRow());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.cancelRowUpdates());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.moveToInsertRow());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.moveToCurrentRow());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateRef(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBlob(1, (Blob) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateClob(1, (Clob) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateArray(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateRowId(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateNString(1, "id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateNClob(1, (NClob) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateSQLXML(1, null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateNCharacterStream(1, (Reader) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateAsciiStream(1, (InputStream) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBinaryStream(1, (InputStream) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateCharacterStream(1, (Reader) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBlob(1, (InputStream) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateClob(1, (Reader) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateNClob(1, (Reader) null, 1L));
        }
    }

    @Test
    public void resultSetRejectsReadOnlyRowUpdatesByIndexPart3() throws Exception {
        try (ResultSet api = new jdbc().new rs(null, new Object[]{false, JdbcLoopback.table(7)})) {
            assertTrue(api.next());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateNCharacterStream(1, (Reader) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateAsciiStream(1, (InputStream) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBinaryStream(1, (InputStream) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateCharacterStream(1, (Reader) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBlob(1, (InputStream) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateClob(1, (Reader) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateNClob(1, (Reader) null));
        }
    }

    @Test
    public void resultSetRejectsReadOnlyRowUpdatesByLabel() throws Exception {
        try (ResultSet api = new jdbc().new rs(null, new Object[]{false, JdbcLoopback.table(7)})) {
            assertTrue(api.next());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateNull("id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBoolean("id", true));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateByte("id", (byte) 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateShort("id", (short) 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateInt("id", 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateLong("id", 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateFloat("id", 1.0f));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateDouble("id", 1.0));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBigDecimal("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateString("id", "id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBytes("id", new byte[0]));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateDate("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateTime("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateTimestamp("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateAsciiStream("id", (InputStream) null, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBinaryStream("id", (InputStream) null, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateCharacterStream("id", (Reader) null, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateObject("id", null, 1));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateObject("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateRef("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBlob("id", (Blob) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateClob("id", (Clob) null));
        }
    }

    @Test
    public void resultSetRejectsReadOnlyRowUpdatesByLabelPart2() throws Exception {
        try (ResultSet api = new jdbc().new rs(null, new Object[]{false, JdbcLoopback.table(7)})) {
            assertTrue(api.next());
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateArray("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateRowId("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateNString("id", "id"));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateNClob("id", (NClob) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateSQLXML("id", null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateNCharacterStream("id", (Reader) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateAsciiStream("id", (InputStream) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBinaryStream("id", (InputStream) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateCharacterStream("id", (Reader) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBlob("id", (InputStream) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateClob("id", (Reader) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateNClob("id", (Reader) null, 1L));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateNCharacterStream("id", (Reader) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateAsciiStream("id", (InputStream) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBinaryStream("id", (InputStream) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateCharacterStream("id", (Reader) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateBlob("id", (InputStream) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateClob("id", (Reader) null));
            assertThrows(SQLFeatureNotSupportedException.class, () -> api.updateNClob("id", (Reader) null));
        }
    }
}
