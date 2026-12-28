/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.search.elasticsearch8.internal.sidecar;

import com.liferay.portal.kernel.test.util.RandomTestUtil;
import com.liferay.portal.kernel.util.Time;
import com.liferay.portal.search.test.util.IdempotentRetryAssert;
import com.liferay.portal.test.log.LogCapture;
import com.liferay.portal.test.log.LogEntry;
import com.liferay.portal.test.log.LoggerTestUtil;
import com.liferay.portal.test.rule.LiferayUnitTestRule;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.ClassRule;
import org.junit.Rule;
import org.junit.Test;

/**
 * @author Rodrigo Guedes de Souza
 */
public class SidecarClassDataSharingArchiveTest {

	@ClassRule
	@Rule
	public static final LiferayUnitTestRule liferayUnitTestRule =
		LiferayUnitTestRule.INSTANCE;

	@Before
	public void setUp() throws Exception {
		_sidecarHomePath = Files.createTempDirectory(null);

		_classListPath = _sidecarHomePath.resolve("sidecar.classlist");
		_dumpClassListPath = _sidecarHomePath.resolve("sidecar.classlist.tmp");
		_dumpSharedArchivePath = _sidecarHomePath.resolve("sidecar.jsa.tmp");

		Path sidecarLibPath = Files.createDirectory(
			_sidecarHomePath.resolve("lib"));

		_jarPath = Files.createFile(
			sidecarLibPath.resolve(RandomTestUtil.randomString() + ".jar"));

		_sharedArchiveFingerprintPath = _sidecarHomePath.resolve(
			"sidecar.jsa.fingerprint");
		_sharedArchivePath = _sidecarHomePath.resolve("sidecar.jsa");
		_sidecarClassDataSharingArchive = new SidecarClassDataSharingArchive(
			_sidecarHomePath);
	}

	@After
	public void tearDown() {
		PathUtil.deleteDir(_sidecarHomePath);
	}

	@Test
	public void testCancelDump() throws Exception {
		Files.write(
			_classListPath, List.of("java/lang/Object", "java/lang/String"));

		_sidecarClassDataSharingArchive.dumpIfNeeded(
			_jarPath.toString(), Collections.emptyList(),
			Collections.emptyList());

		Assert.assertTrue(Files.exists(_dumpClassListPath));

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				SidecarClassDataSharingArchive.class.getName(),
				LoggerTestUtil.WARN)) {

			_sidecarClassDataSharingArchive.cancelDump();

			Assert.assertFalse(Files.exists(_dumpClassListPath));

			List<LogEntry> logEntries = logCapture.getLogEntries();

			Assert.assertTrue(logEntries.isEmpty());
		}
	}

	@Test
	public void testDumpIfNeededWhenClassListIsInvalid() throws Exception {
		Files.write(
			_classListPath,
			List.of(
				"java/lang/Object", "java/util/ArrayList id:",
				"java/lang/String", "java/util/HashMap"));

		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				SidecarClassDataSharingArchive.class.getName(),
				LoggerTestUtil.WARN)) {

			_sidecarClassDataSharingArchive.dumpIfNeeded(
				_jarPath.toString(), Collections.emptyList(),
				Collections.emptyList());

			IdempotentRetryAssert.retryAssert(
				30, TimeUnit.SECONDS, 100, TimeUnit.MILLISECONDS,
				() -> {
					Assert.assertFalse(Files.exists(_dumpClassListPath));

					return null;
				});

			List<LogEntry> logEntries = logCapture.getLogEntries();

			LogEntry logEntry = logEntries.get(0);

			String message = logEntry.getMessage();

			Assert.assertTrue(
				message.startsWith(
					"Unable to create the sidecar Elasticsearch class data " +
						"sharing archive"));

			Assert.assertEquals(logEntries.toString(), 1, logEntries.size());
		}

		Assert.assertFalse(Files.exists(_dumpSharedArchivePath));
		Assert.assertFalse(Files.exists(_sharedArchiveFingerprintPath));
		Assert.assertFalse(Files.exists(_sharedArchivePath));
	}

	@Test
	public void testDumpIfNeededWhenClassListIsMissing() throws Exception {
		try (LogCapture logCapture = LoggerTestUtil.configureLog4JLogger(
				SidecarClassDataSharingArchive.class.getName(),
				LoggerTestUtil.WARN)) {

			_sidecarClassDataSharingArchive.dumpIfNeeded(
				_jarPath.toString(), Collections.emptyList(),
				Collections.emptyList());

			List<LogEntry> logEntries = logCapture.getLogEntries();

			Assert.assertTrue(logEntries.isEmpty());
		}
	}

	@Test
	public void testDumpIfNeededWhenClassListLinesAreRejected()
		throws Exception {

		Files.write(
			_classListPath,
			List.of(
				"java/lang/Object", RandomTestUtil.randomString(4096),
				"java/lang/String", "java/util/ArrayList id:"));

		_dumpIfNeeded(Collections.emptyList());

		Assert.assertTrue(Files.exists(_sharedArchivePath));
	}

	@Test
	public void testDumpIfNeededWhenJVMOptionsChange() throws Exception {
		_writeClassList();

		_dumpIfNeeded(Collections.emptyList());

		String fingerprint = Files.readString(_sharedArchiveFingerprintPath);

		_dumpIfNeeded(List.of("-Xmx64m"));

		Assert.assertNotEquals(
			fingerprint, Files.readString(_sharedArchiveFingerprintPath));
	}

	@Test
	public void testDumpIfNeededWhenSharedArchiveIsCurrent() throws Exception {
		_writeClassList();

		_dumpIfNeeded(Collections.emptyList());

		_sidecarClassDataSharingArchive.dumpIfNeeded(
			_jarPath.toString(), Collections.emptyList(),
			Collections.emptyList());

		Assert.assertFalse(Files.exists(_dumpClassListPath));
	}

	@Test
	public void testDumpIfNeededWhenSharedArchiveIsMissing() throws Exception {
		_writeClassList();

		_dumpIfNeeded(Collections.emptyList());

		Assert.assertFalse(Files.exists(_dumpSharedArchivePath));
		Assert.assertTrue(Files.exists(_sharedArchivePath));
	}

	@Test
	public void testDumpIfNeededWhenSharedArchiveIsStale() throws Exception {
		_writeClassList();

		_dumpIfNeeded(Collections.emptyList());

		String fingerprint = Files.readString(_sharedArchiveFingerprintPath);

		FileTime fileTime = Files.getLastModifiedTime(_jarPath);

		Files.setLastModifiedTime(
			_jarPath, FileTime.fromMillis(fileTime.toMillis() - Time.DAY));

		_dumpIfNeeded(Collections.emptyList());

		Assert.assertNotEquals(
			fingerprint, Files.readString(_sharedArchiveFingerprintPath));
	}

	private void _dumpIfNeeded(List<String> jvmOptions) throws Exception {
		_sidecarClassDataSharingArchive.dumpIfNeeded(
			_jarPath.toString(), jvmOptions, Collections.emptyList());

		IdempotentRetryAssert.retryAssert(
			30, TimeUnit.SECONDS, 100, TimeUnit.MILLISECONDS,
			() -> {
				Assert.assertFalse(Files.exists(_dumpClassListPath));
				Assert.assertTrue(Files.exists(_sharedArchiveFingerprintPath));

				return null;
			});
	}

	private void _writeClassList() throws Exception {
		Files.write(
			_classListPath,
			List.of(
				"java/lang/Object", "java/lang/String", "java/util/ArrayList"));
	}

	private Path _classListPath;
	private Path _dumpClassListPath;
	private Path _dumpSharedArchivePath;
	private Path _jarPath;
	private Path _sharedArchiveFingerprintPath;
	private Path _sharedArchivePath;
	private SidecarClassDataSharingArchive _sidecarClassDataSharingArchive;
	private Path _sidecarHomePath;

}