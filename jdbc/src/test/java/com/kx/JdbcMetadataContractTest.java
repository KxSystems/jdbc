package com.kx;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.SQLFeatureNotSupportedException;
import java.sql.Types;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class JdbcMetadataContractTest {
    @Test
    public void databaseMetaDataReportsCapabilities() throws Exception {
        DatabaseMetaData api = new jdbc().new dm(null);
        assertTrue(api.allProceduresAreCallable());
        assertTrue(api.allTablesAreSelectable());
        assertFalse(api.dataDefinitionCausesTransactionCommit());
        assertFalse(api.dataDefinitionIgnoredInTransactions());
        assertTrue(api.doesMaxRowSizeIncludeBlobs());
        assertTrue(api.isCatalogAtStart());
        assertFalse(api.nullsAreSortedHigh());
        assertTrue(api.nullsAreSortedLow());
        assertFalse(api.nullsAreSortedAtStart());
        assertFalse(api.nullsAreSortedAtEnd());
        assertFalse(api.supportsMixedCaseIdentifiers());
        assertFalse(api.storesUpperCaseIdentifiers());
        assertFalse(api.storesLowerCaseIdentifiers());
        assertTrue(api.storesMixedCaseIdentifiers());
        assertTrue(api.supportsMixedCaseQuotedIdentifiers());
        assertFalse(api.storesUpperCaseQuotedIdentifiers());
        assertFalse(api.storesLowerCaseQuotedIdentifiers());
        assertTrue(api.storesMixedCaseQuotedIdentifiers());
        assertTrue(api.supportsAlterTableWithAddColumn());
        assertTrue(api.supportsAlterTableWithDropColumn());
        assertTrue(api.supportsTableCorrelationNames());
        assertTrue(api.supportsDifferentTableCorrelationNames());
    }

    @Test
    public void databaseMetaDataReportsCapabilitiesPart2() throws Exception {
        DatabaseMetaData api = new jdbc().new dm(null);
        assertTrue(api.supportsColumnAliasing());
        assertTrue(api.nullPlusNonNullIsNull());
        assertTrue(api.supportsExpressionsInOrderBy());
        assertFalse(api.supportsOrderByUnrelated());
        assertTrue(api.supportsGroupBy());
        assertFalse(api.supportsGroupByUnrelated());
        assertFalse(api.supportsGroupByBeyondSelect());
        assertFalse(api.supportsLikeEscapeClause());
        assertFalse(api.supportsMultipleResultSets());
        assertFalse(api.supportsMultipleTransactions());
        assertTrue(api.supportsNonNullableColumns());
        assertTrue(api.supportsMinimumSQLGrammar());
        assertTrue(api.supportsCoreSQLGrammar());
        assertFalse(api.supportsExtendedSQLGrammar());
        assertTrue(api.supportsANSI92EntryLevelSQL());
        assertFalse(api.supportsANSI92IntermediateSQL());
        assertFalse(api.supportsANSI92FullSQL());
        assertFalse(api.supportsIntegrityEnhancementFacility());
        assertFalse(api.supportsOuterJoins());
        assertFalse(api.supportsFullOuterJoins());
        assertFalse(api.supportsLimitedOuterJoins());
        assertFalse(api.supportsConvert());
    }

    @Test
    public void databaseMetaDataReportsCapabilitiesPart3() throws Exception {
        DatabaseMetaData api = new jdbc().new dm(null);
        assertFalse(api.supportsConvert(Types.INTEGER, Types.INTEGER));
        assertFalse(api.supportsSchemasInDataManipulation());
        assertFalse(api.supportsSchemasInProcedureCalls());
        assertFalse(api.supportsSchemasInTableDefinitions());
        assertFalse(api.supportsSchemasInIndexDefinitions());
        assertFalse(api.supportsSchemasInPrivilegeDefinitions());
        assertFalse(api.supportsCatalogsInDataManipulation());
        assertFalse(api.supportsCatalogsInProcedureCalls());
        assertFalse(api.supportsCatalogsInTableDefinitions());
        assertFalse(api.supportsCatalogsInIndexDefinitions());
        assertFalse(api.supportsCatalogsInPrivilegeDefinitions());
        assertFalse(api.supportsSelectForUpdate());
        assertFalse(api.supportsPositionedDelete());
        assertFalse(api.supportsPositionedUpdate());
        assertTrue(api.supportsOpenCursorsAcrossCommit());
        assertTrue(api.supportsOpenCursorsAcrossRollback());
        assertTrue(api.supportsOpenStatementsAcrossCommit());
        assertTrue(api.supportsOpenStatementsAcrossRollback());
        assertFalse(api.supportsStoredProcedures());
        assertTrue(api.supportsSubqueriesInComparisons());
        assertTrue(api.supportsSubqueriesInExists());
        assertTrue(api.supportsSubqueriesInIns());
    }

    @Test
    public void databaseMetaDataReportsCapabilitiesPart4() throws Exception {
        DatabaseMetaData api = new jdbc().new dm(null);
        assertTrue(api.supportsSubqueriesInQuantifieds());
        assertTrue(api.supportsCorrelatedSubqueries());
        assertTrue(api.supportsUnion());
        assertTrue(api.supportsUnionAll());
        assertFalse(api.supportsDataManipulationTransactionsOnly());
        assertFalse(api.usesLocalFiles());
        assertFalse(api.usesLocalFilePerTable());
        assertFalse(api.ownUpdatesAreVisible(1));
        assertFalse(api.ownDeletesAreVisible(1));
        assertFalse(api.ownInsertsAreVisible(1));
        assertFalse(api.othersUpdatesAreVisible(1));
        assertFalse(api.othersDeletesAreVisible(1));
        assertFalse(api.othersInsertsAreVisible(1));
        assertFalse(api.updatesAreDetected(1));
        assertFalse(api.deletesAreDetected(1));
        assertFalse(api.insertsAreDetected(1));
        assertFalse(api.supportsBatchUpdates());
        assertFalse(api.supportsSavepoints());
        assertFalse(api.supportsNamedParameters());
        assertFalse(api.supportsMultipleOpenResults());
        assertFalse(api.supportsGetGeneratedKeys());
        assertFalse(api.supportsResultSetHoldability(1));
    }

    @Test
    public void databaseMetaDataReportsCapabilitiesPart5() throws Exception {
        DatabaseMetaData api = new jdbc().new dm(null);
        assertFalse(api.locatorsUpdateCopy());
        assertFalse(api.supportsStatementPooling());
        assertFalse(api.generatedKeyAlwaysReturned());
    }

    @Test
    public void databaseMetaDataReportsDriverInformation() throws Exception {
        DatabaseMetaData api = new jdbc().new dm(null);
        assertEquals("schema", api.getSchemaTerm());
        assertEquals("procedure", api.getProcedureTerm());
        assertEquals("catalog", api.getCatalogTerm());
        assertEquals(".", api.getCatalogSeparator());
        assertEquals(Connection.TRANSACTION_SERIALIZABLE, api.getDefaultTransactionIsolation());
        assertEquals("show,meta,load,save", api.getSQLKeywords());
        assertEquals("", api.getNumericFunctions());
        assertEquals("", api.getStringFunctions());
        assertEquals("", api.getSystemFunctions());
        assertEquals("", api.getTimeDateFunctions());
        assertEquals("", api.getSearchStringEscape());
        assertEquals("", api.getExtraNameCharacters());
        assertEquals("", api.getIdentifierQuoteString());
        assertNull(api.getURL());
        assertEquals("", api.getUserName());
        assertEquals("kdb", api.getDatabaseProductName());
        assertEquals("2.0", api.getDatabaseProductVersion());
        assertEquals("jdbc", api.getDriverName());
        assertFalse(api.isReadOnly());
        assertNull(api.getUDTs("id", "id", "id", new int[0]));
        assertNull(api.getSuperTypes("id", "id", "id"));
        assertNull(api.getSuperTables("id", "id", "id"));
    }

    @Test
    public void databaseMetaDataReportsDriverInformationPart2() throws Exception {
        DatabaseMetaData api = new jdbc().new dm(null);
        assertNull(api.getAttributes("id", "id", "id", "id"));
        assertEquals(0, api.getResultSetHoldability());
        assertEquals(0, api.getDatabaseMajorVersion());
        assertEquals(0, api.getDatabaseMinorVersion());
        assertEquals(0, api.getJDBCMajorVersion());
        assertEquals(0, api.getJDBCMinorVersion());
        assertEquals(0, api.getSQLStateType());
    }

    @Test
    public void databaseMetaDataReportsLimits() throws Exception {
        DatabaseMetaData api = new jdbc().new dm(null);
        assertEquals(0, api.getMaxBinaryLiteralLength());
        assertEquals(0, api.getMaxCharLiteralLength());
        assertEquals(0, api.getMaxColumnNameLength());
        assertEquals(0, api.getMaxColumnsInGroupBy());
        assertEquals(0, api.getMaxColumnsInIndex());
        assertEquals(0, api.getMaxColumnsInOrderBy());
        assertEquals(0, api.getMaxColumnsInSelect());
        assertEquals(0, api.getMaxColumnsInTable());
        assertEquals(0, api.getMaxConnections());
        assertEquals(0, api.getMaxCursorNameLength());
        assertEquals(0, api.getMaxIndexLength());
        assertEquals(0, api.getMaxSchemaNameLength());
        assertEquals(0, api.getMaxProcedureNameLength());
        assertEquals(0, api.getMaxCatalogNameLength());
        assertEquals(0, api.getMaxRowSize());
        assertEquals(0, api.getMaxStatementLength());
        assertEquals(0, api.getMaxStatements());
        assertEquals(0, api.getMaxTableNameLength());
        assertEquals(0, api.getMaxTablesInSelect());
        assertEquals(0, api.getMaxUserNameLength());
    }

    @Test
    public void databaseMetaDataRejectsUnsupportedOperations() throws Exception {
        DatabaseMetaData api = new jdbc().new dm(null);
        assertThrows(SQLFeatureNotSupportedException.class, () -> api.getRowIdLifetime());
        assertThrows(SQLFeatureNotSupportedException.class, () -> api.getSchemas("id", "id"));
        assertThrows(SQLFeatureNotSupportedException.class, () -> api.supportsStoredFunctionsUsingCallSyntax());
        assertThrows(SQLFeatureNotSupportedException.class, () -> api.autoCommitFailureClosesAllResultSets());
        assertThrows(SQLFeatureNotSupportedException.class, () -> api.getClientInfoProperties());
        assertThrows(SQLFeatureNotSupportedException.class, () -> api.getFunctions("id", "id", "id"));
        assertThrows(SQLFeatureNotSupportedException.class, () -> api.getFunctionColumns("id", "id", "id", "id"));
        assertThrows(SQLFeatureNotSupportedException.class, () -> api.unwrap(Object.class));
        assertThrows(SQLFeatureNotSupportedException.class, () -> api.isWrapperFor(Object.class));
        assertThrows(SQLFeatureNotSupportedException.class, () -> api.getPseudoColumns("id", "id", "id", "id"));
    }

    @Test
    public void databaseMetadataRejectsUnsupportedCatalogQueriesLocally() {
        DatabaseMetaData metadata = new jdbc().new dm(null);
        assertThrows(SQLException.class, () -> metadata.getPrimaryKeys(null, null, "trades"));
        assertThrows(SQLException.class, () -> metadata.getImportedKeys(null, null, "trades"));
        assertThrows(SQLException.class, () -> metadata.getExportedKeys(null, null, "trades"));
        assertThrows(SQLException.class, () -> metadata.getCrossReference(null, null, "trades", null, null, "orders"));
        assertThrows(SQLException.class, () -> metadata.getProcedures(null, null, "%"));
        assertThrows(SQLException.class, () -> metadata.getProcedureColumns(null, null, "%", "%"));
        assertThrows(SQLException.class, () -> metadata.getIndexInfo(null, null, "trades", false, false));
        assertThrows(SQLException.class, () -> metadata.getColumnPrivileges(null, null, "trades", "%"));
        assertThrows(SQLException.class, () -> metadata.getTablePrivileges(null, null, "trades"));
        assertThrows(SQLException.class,
                () -> metadata.getBestRowIdentifier(null, null, "trades", DatabaseMetaData.bestRowSession, false));
        assertThrows(SQLException.class, () -> metadata.getVersionColumns(null, null, "trades"));
    }

    @Test
    public void resultSetMetaDataReportsDefaults() throws Exception {
        ResultSetMetaData api = new jdbc().new rm(new String[]{"id"}, new Object[]{new int[]{7}});
        assertEquals(11, api.getColumnDisplaySize(1));
        assertEquals(2, api.getScale(1));
        assertEquals(ResultSetMetaData.columnNullable, api.isNullable(1));
        assertTrue(api.isSigned(1));
        assertEquals("", api.getTableName(1));
        assertEquals("", api.getSchemaName(1));
        assertEquals("", api.getCatalogName(1));
        assertFalse(api.isReadOnly(1));
        assertFalse(api.isWritable(1));
        assertFalse(api.isDefinitelyWritable(1));
        assertFalse(api.isAutoIncrement(1));
        assertTrue(api.isCaseSensitive(1));
        assertTrue(api.isSearchable(1));
        assertFalse(api.isCurrency(1));
    }

    @Test
    public void resultSetMetaDataRejectsUnsupportedOperations() throws Exception {
        ResultSetMetaData api = new jdbc().new rm(new String[]{"id"}, new Object[]{new int[]{7}});
        assertThrows(SQLException.class, () -> api.getColumnClassName(1));
        assertThrows(SQLFeatureNotSupportedException.class, () -> api.unwrap(Object.class));
        assertThrows(SQLFeatureNotSupportedException.class, () -> api.isWrapperFor(Object.class));
    }
}
