/**
 * SPDX-FileCopyrightText: (c) 2024 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.db.index.test;

import com.liferay.arquillian.extension.junit.bridge.junit.Arquillian;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.db.index.IndexUpdaterUtil;
import com.liferay.portal.db.partition.util.DBPartitionUtil;
import com.liferay.portal.events.StartupHelperUtil;
import com.liferay.portal.kernel.dao.db.DB;
import com.liferay.portal.kernel.dao.db.DBInspector;
import com.liferay.portal.kernel.dao.db.DBManagerUtil;
import com.liferay.portal.kernel.dao.db.DBType;
import com.liferay.portal.kernel.dao.jdbc.DataAccess;
import com.liferay.portal.kernel.db.DBResourceUtil;
import com.liferay.portal.kernel.test.ReflectionTestUtil;
import com.liferay.portal.kernel.test.rule.AggregateTestRule;
import com.liferay.portal.kernel.util.ArrayUtil;
import com.liferay.portal.kernel.util.StringUtil;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LogEntry;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.LiferayIntegrationTestRule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.osgi.framework.Bundle;
import org.osgi.framework.BundleEvent;
import org.osgi.framework.FrameworkUtil;
import org.osgi.util.tracker.BundleTracker;

/**
 * @author Alberto Chaparro
 */
@RunWith(Arquillian.class)
public class IndexUpdaterUtilTest {

	@ClassRule
	@Rule
	public static final AggregateTestRule aggregateTestRule =
		new LiferayIntegrationTestRule();

	@BeforeClass
	public static void setUpClass() throws Exception {
		Bundle bundle = FrameworkUtil.getBundle(IndexUpdaterUtilTest.class);

		CountDownLatch countDownLatch = new CountDownLatch(1);

		BundleTracker<Bundle> bundleTracker = new BundleTracker<Bundle>(
			bundle.getBundleContext(), Bundle.ACTIVE, null) {

			@Override
			public Bundle addingBundle(Bundle bundle, BundleEvent event) {
				String symbolicName = bundle.getSymbolicName();

				if (symbolicName.equals("com.liferay.portal.lock.service")) {
					_moduleBundle = bundle;

					countDownLatch.countDown();

					close();
				}

				return null;
			}

		};

		bundleTracker.open();

		_connection = DataAccess.getConnection();

		_db = DBManagerUtil.getDB();

		_dbInspector = new DBInspector(_connection);

		countDownLatch.await(10, TimeUnit.SECONDS);

		_initIndexNames();
	}

	@AfterClass
	public static void tearDownClass() throws Exception {
		DataAccess.cleanUp(_connection);

		ReflectionTestUtil.invoke(
			IndexUpdaterUtil.class, "_clearProcessedServletContextNames", null,
			null);
	}

	@Before
	public void setUp() {
		ReflectionTestUtil.invoke(
			IndexUpdaterUtil.class, "_clearProcessedServletContextNames", null,
			null);
	}

	@Test
	public void testUpdateAllIndexes() throws Exception {
		_dropIndex(_moduleTableIndexName, _moduleIndexName);
		_dropIndex(_portalTableIndexName, _portalIndexName);

		IndexUpdaterUtil.updateAllIndexes();

		Assert.assertTrue(
			_dbInspector.hasIndex(_moduleTableIndexName, _moduleIndexName));
		Assert.assertTrue(
			_dbInspector.hasIndex(_portalTableIndexName, _portalIndexName));
	}

	@Test
	public void testUpdateAllIndexesAfterUpdateIndexes() throws Exception {
		IndexUpdaterUtil.updateIndexes(_moduleBundle);

		_dropIndex(_moduleTableIndexName, _moduleIndexName);

		IndexUpdaterUtil.updateAllIndexes();

		Assert.assertFalse(
			_dbInspector.hasIndex(_moduleTableIndexName, _moduleIndexName));

		IndexUpdaterUtil.updateIndexes(_moduleBundle);

		Assert.assertTrue(
			_dbInspector.hasIndex(_moduleTableIndexName, _moduleIndexName));
	}

	@Test
	public void testUpdateAllIndexesAfterUpdatePortalIndexes()
		throws Exception {

		IndexUpdaterUtil.updatePortalIndexes();

		_dropIndex(_portalTableIndexName, _portalIndexName);

		IndexUpdaterUtil.updateAllIndexes();

		Assert.assertFalse(
			_dbInspector.hasIndex(_portalTableIndexName, _portalIndexName));

		IndexUpdaterUtil.updatePortalIndexes();

		Assert.assertTrue(
			_dbInspector.hasIndex(_portalTableIndexName, _portalIndexName));
	}

	@Test
	public void testUpdateAllIndexesUpdatesPrimaryKeys() throws Exception {
		_db.removePrimaryKey(_connection, _moduleTableIndexName);
		_db.removePrimaryKey(_connection, _portalTableIndexName);

		IndexUpdaterUtil.updateAllIndexes();

		Assert.assertTrue(
			ArrayUtil.isNotEmpty(
				_db.getPrimaryKeyColumnNames(
					_connection, _moduleTableIndexName)));
		Assert.assertTrue(
			ArrayUtil.isNotEmpty(
				_db.getPrimaryKeyColumnNames(
					_connection, _portalTableIndexName)));
	}

	@Test
	public void testUpdateIndexDuplicateValues() throws Exception {
		_createTestTable(true);

		try {
			_db.runSQL("insert into TestTable values(1, 2, 3, 4, '5', '6')");
			_db.runSQL("insert into TestTable values(7, 8, 9, 10, '5', '6')");
			_db.runSQL(
				"insert into TestTable values(11, 12, 13, 14, '15', '16')");
			_db.runSQL(
				"insert into TestTable values(17, 18, 19, 20, '15', '16')");
			_db.runSQL(
				"insert into TestTable (id1, id2, column1, column2, column4) " +
					"values(21, 22, 23, 24, '6')");
			_db.runSQL(
				"insert into TestTable (id1, id2, column1, column2, column4) " +
					"values(25, 26, 27, 28, '6')");

			boolean upgrading = StartupHelperUtil.isUpgrading();

			StartupHelperUtil.setUpgrading(true);

			try (AutoCloseable autoCloseable =
					() -> StartupHelperUtil.setUpgrading(upgrading);
				LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
					IndexUpdaterUtil.class.getName(), LoggerTestUtil.ERROR)) {

				_updateIndexes(
					StringBundler.concat(
						"create unique index IX_TestTable1 on TestTable ",
						"(column1, column2)\ncreate unique index ",
						"IX_TestTable2 on TestTable (column3",
						"[$COLUMN_LENGTH:255$], column4",
						"[$COLUMN_LENGTH:255$])"));

				List<LogEntry> logEntries = logCapture.getLogEntries();

				DBType dbType = _db.getDBType();

				int groupsCount = 2;

				if ((dbType == DBType.DB2) || (dbType == DBType.ORACLE) ||
					(dbType == DBType.SQLSERVER)) {

					groupsCount = 3;
				}

				LogEntry logEntry = logEntries.get(0);

				Assert.assertEquals(
					StringBundler.concat(
						"Unable to create unique index IX_TestTable2 on table ",
						"TestTable for columns column3, column4 because it ",
						"has ", groupsCount, " groups of duplicate values"),
					logEntry.getMessage());

				logEntry = logEntries.get(1);

				Assert.assertTrue(
					StringUtil.startsWith(
						logEntry.getMessage(),
						"Unable to update database indexes for TestTable"));

				Assert.assertEquals(
					logEntries.toString(), 2, logEntries.size());
			}

			Assert.assertEquals(6, _getRowsCount());
			Assert.assertTrue(
				_dbInspector.hasIndex("TestTable", "IX_TestTable1"));
			Assert.assertFalse(
				_dbInspector.hasIndex("TestTable", "IX_TestTable2"));
		}
		finally {
			_dropTestTable();
		}
	}

	@Test
	public void testUpdateIndexMissingColumn() throws Exception {
		_createTestTable(true);

		AtomicInteger scopesCount = new AtomicInteger();

		DBPartitionUtil.forEachCompanyId(
			companyId -> scopesCount.incrementAndGet());

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				IndexUpdaterUtil.class.getName(), LoggerTestUtil.ERROR)) {

			_updateIndexes(
				StringBundler.concat(
					"create unique index IX_TestTable on TestTable (column3, ",
					"column5)\ncreate index IX_TestTable2 on TestTable ",
					"(column5)"));

			List<LogEntry> logEntries = logCapture.getLogEntries();

			for (LogEntry logEntry : logEntries) {
				String message = logEntry.getMessage();

				if (StringUtil.startsWith(
						message, "Unable to update database indexes")) {

					continue;
				}

				Assert.assertEquals(
					"Unable to create unique index IX_TestTable on table " +
						"TestTable",
					message);
				Assert.assertNotNull(logEntry.getThrowable());
			}

			Assert.assertEquals(
				logEntries.toString(), scopesCount.get() * 2,
				logEntries.size());
		}
		finally {
			_dropTestTable();
		}
	}

	@Test
	public void testUpdateIndexNoPrimaryKey() throws Exception {
		_createTestTable(false);

		try {
			_db.runSQL("insert into TestTable values(1, 2, 3, 4, '5', '6')");
			_db.runSQL("insert into TestTable values(7, 9, 10, 11, '5', '6')");

			boolean upgrading = StartupHelperUtil.isUpgrading();

			StartupHelperUtil.setUpgrading(true);

			try (AutoCloseable autoCloseable =
					() -> StartupHelperUtil.setUpgrading(upgrading);
				LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
					IndexUpdaterUtil.class.getName(), LoggerTestUtil.ERROR)) {

				_updateIndexes(
					"create unique index IX_TestTable on TestTable (column3" +
						"[$COLUMN_LENGTH:255$], column4[$COLUMN_LENGTH:255$])");

				List<LogEntry> logEntries = logCapture.getLogEntries();

				LogEntry logEntry = logEntries.get(0);

				Assert.assertEquals(
					"Unable to create unique index IX_TestTable on table " +
						"TestTable for columns column3, column4 because it " +
							"has 1 group of duplicate values",
					logEntry.getMessage());

				Assert.assertEquals(
					logEntries.toString(), 2, logEntries.size());
			}

			Assert.assertEquals(2, _getRowsCount());
			Assert.assertFalse(
				_dbInspector.hasIndex("TestTable", "IX_TestTable"));
		}
		finally {
			_dropTestTable();
		}
	}

	@Test
	public void testUpdateIndexUnpopulatedColumn() throws Exception {
		_createTestTable(true);

		try {
			_db.runSQL("insert into TestTable values(1, 2, 3, 4, '', '6')");
			_db.runSQL("insert into TestTable values(7, 9, 10, 11, '', '6')");

			boolean upgrading = StartupHelperUtil.isUpgrading();

			StartupHelperUtil.setUpgrading(true);

			try (AutoCloseable autoCloseable =
					() -> StartupHelperUtil.setUpgrading(upgrading);
				LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
					IndexUpdaterUtil.class.getName(), LoggerTestUtil.ERROR)) {

				_updateIndexes(
					"create unique index IX_TestTable on TestTable (column3" +
						"[$COLUMN_LENGTH:255$], column4[$COLUMN_LENGTH:255$])");

				List<LogEntry> logEntries = logCapture.getLogEntries();

				LogEntry logEntry = logEntries.get(0);

				Assert.assertTrue(
					StringUtil.startsWith(
						logEntry.getMessage(),
						"Unable to create unique index IX_TestTable on table " +
							"TestTable for columns column3, column4"));

				Assert.assertEquals(
					logEntries.toString(), 2, logEntries.size());
			}

			Assert.assertEquals(2, _getRowsCount());
			Assert.assertFalse(
				_dbInspector.hasIndex("TestTable", "IX_TestTable"));
		}
		finally {
			_dropTestTable();
		}
	}

	@Test
	public void testUpdateIndexes() throws Exception {
		_dropIndex(_moduleTableIndexName, _moduleIndexName);

		IndexUpdaterUtil.updateIndexes(_moduleBundle);

		Assert.assertTrue(
			_dbInspector.hasIndex(_moduleTableIndexName, _moduleIndexName));
	}

	@Test
	public void testUpdatePortalIndexes() throws Exception {
		_dropIndex(_portalTableIndexName, _portalIndexName);

		IndexUpdaterUtil.updatePortalIndexes();

		Assert.assertTrue(
			_dbInspector.hasIndex(_portalTableIndexName, _portalIndexName));
	}

	private static String _getIndexName(String indexesSQL) {
		return indexesSQL.substring(
			indexesSQL.indexOf("IX_"), indexesSQL.indexOf(" on"));
	}

	private static String _getTableIndexName(String indexesSQL) {
		return indexesSQL.substring(
			indexesSQL.indexOf("on ") + 3, indexesSQL.indexOf(" ("));
	}

	private static void _initIndexNames() throws Exception {
		String moduleIndexesSQL = DBResourceUtil.getModuleIndexesSQL(
			_moduleBundle);

		String portalIndexesSQL = DBResourceUtil.getPortalIndexesSQL();

		_moduleIndexName = _getIndexName(moduleIndexesSQL);
		_moduleTableIndexName = _getTableIndexName(moduleIndexesSQL);

		_portalIndexName = _getIndexName(portalIndexesSQL);
		_portalTableIndexName = _getTableIndexName(portalIndexesSQL);
	}

	private void _createTestTable(boolean primaryKey) throws Exception {
		DBPartitionUtil.forEachCompanyId(
			companyId -> _db.runSQL(
				StringBundler.concat(
					"create table TestTable (id1 INTEGER not null, id2 ",
					"INTEGER not null, column1 INTEGER, column2 INTEGER, ",
					"column3 VARCHAR(255), column4 VARCHAR(255)",
					primaryKey ? ", primary key (id1, id2)" : StringPool.BLANK,
					")")));
	}

	private void _dropIndex(String tableName, String indexName)
		throws Exception {

		_db.runSQL(
			StringBundler.concat("drop index ", indexName, " on ", tableName));
	}

	private void _dropTestTable() throws Exception {
		DBPartitionUtil.forEachCompanyId(
			companyId -> _db.runSQL("DROP_TABLE_IF_EXISTS(TestTable)"));
	}

	private long _getRowsCount() throws Exception {
		try (Connection connection = DataAccess.getConnection();

			PreparedStatement preparedStatement = connection.prepareStatement(
				"select count(*) as count from TestTable");

			ResultSet resultSet = preparedStatement.executeQuery()) {

			resultSet.next();

			return resultSet.getLong("count");
		}
	}

	private void _updateIndexes(String indexesSQL) {
		ReflectionTestUtil.invoke(
			IndexUpdaterUtil.class, "_updateIndexes",
			new Class<?>[] {String.class, String.class}, "TestTable",
			indexesSQL);
	}

	private static Connection _connection;
	private static DB _db;
	private static DBInspector _dbInspector;
	private static Bundle _moduleBundle;
	private static String _moduleIndexName;
	private static String _moduleTableIndexName;
	private static String _portalIndexName;
	private static String _portalTableIndexName;

}