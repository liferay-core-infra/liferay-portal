/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.portal.search.elasticsearch8.internal.sidecar;

import com.liferay.petra.concurrent.NoticeableFuture;
import com.liferay.petra.function.transform.TransformUtil;
import com.liferay.petra.process.LoggingOutputProcessor;
import com.liferay.petra.process.ProcessException;
import com.liferay.petra.process.ProcessUtil;
import com.liferay.petra.string.StringBundler;
import com.liferay.petra.string.StringPool;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import com.liferay.portal.kernel.util.OSDetector;
import com.liferay.portal.kernel.util.StringUtil;

import java.io.File;
import java.io.IOException;

import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileTime;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

/**
 * @author Selena Aungst
 */
public class SidecarClassDataSharingArchive {

	public SidecarClassDataSharingArchive(Path sidecarHomePath) {
		_classListPath = sidecarHomePath.resolve("sidecar.classlist");
		_dumpClassListPath = sidecarHomePath.resolve("sidecar.classlist.tmp");
		_dumpSharedArchivePath = sidecarHomePath.resolve("sidecar.jsa.tmp");
		_sharedArchiveFingerprintPath = sidecarHomePath.resolve(
			"sidecar.jsa.fingerprint");
		_sharedArchivePath = sidecarHomePath.resolve("sidecar.jsa");
		_sidecarLibPath = sidecarHomePath.resolve("lib");
	}

	public void cancelDump() {
		if (_dumpNoticeableFuture != null) {
			_dumpNoticeableFuture.cancel(true);

			_dumpNoticeableFuture = null;
		}
	}

	public void dumpIfNeeded(
		String bootstrapClassPath, List<String> jvmOptions,
		List<String> moduleArguments) {

		if (!Files.exists(_classListPath)) {
			return;
		}

		try {
			List<String> arguments = _getDumpArguments(
				bootstrapClassPath, jvmOptions, moduleArguments);

			String fingerprint = _getFingerprint(arguments, bootstrapClassPath);

			if (!_isStale(fingerprint)) {
				return;
			}

			_writeDumpClassList();

			Queue<String> outputLines = new ConcurrentLinkedQueue<>();

			_dumpNoticeableFuture = ProcessUtil.execute(
				new LoggingOutputProcessor(
					(stdErr, line) -> outputLines.add(line)),
				arguments);

			_dumpNoticeableFuture.addFutureListener(
				future -> _completeDump(fingerprint, future, outputLines));
		}
		catch (IOException | ProcessException exception) {
			if (_log.isWarnEnabled()) {
				_log.warn(
					"Unable to create the sidecar Elasticsearch class data " +
						"sharing archive " + _sharedArchivePath,
					exception);
			}

			_deleteDumpFiles();
		}
	}

	public List<String> getJVMArguments() {
		return List.of(
			"-XX:DumpLoadedClassList=" + _classListPath,
			"-XX:SharedArchiveFile=" + _sharedArchivePath);
	}

	private void _completeDump(
		String fingerprint, Future<Map.Entry<Void, Void>> future,
		Queue<String> outputLines) {

		try {
			if (future.isCancelled()) {
				return;
			}

			future.get();

			File sharedArchiveFile = _sharedArchivePath.toFile();

			// The JVM creates the archive as read only, and Windows does not
			// allow Files.move to replace a read only file

			sharedArchiveFile.setWritable(true);

			Files.move(
				_dumpSharedArchivePath, _sharedArchivePath,
				StandardCopyOption.REPLACE_EXISTING);

			Files.writeString(_sharedArchiveFingerprintPath, fingerprint);

			if (_log.isInfoEnabled()) {
				_log.info(
					"Sidecar Elasticsearch class data sharing archive was " +
						"created at " + _sharedArchivePath);
			}
		}
		catch (ExecutionException executionException) {
			if (_log.isWarnEnabled()) {
				_log.warn(
					StringBundler.concat(
						"Unable to create the sidecar Elasticsearch class ",
						"data sharing archive ", _sharedArchivePath, ": ",
						StringUtil.merge(outputLines, StringPool.NEW_LINE)),
					executionException);
			}
		}
		catch (Exception exception) {
			if (_log.isWarnEnabled()) {
				_log.warn(
					"Unable to move the sidecar Elasticsearch class data " +
						"sharing archive to " + _sharedArchivePath,
					exception);
			}
		}
		finally {
			_deleteDumpFiles();
		}
	}

	private void _deleteDumpFiles() {
		try {
			Files.deleteIfExists(_dumpClassListPath);
			Files.deleteIfExists(_dumpSharedArchivePath);
		}
		catch (IOException ioException) {
			if (_log.isDebugEnabled()) {
				_log.debug(ioException);
			}
		}
	}

	private List<String> _getDumpArguments(
		String bootstrapClassPath, List<String> jvmOptions,
		List<String> moduleArguments) {

		List<String> arguments = new ArrayList<>();

		if (!OSDetector.isWindows()) {
			Collections.addAll(arguments, "nice", "-n", "19");
		}

		Collections.addAll(
			arguments, System.getProperty("java.home") + "/bin/java", "-cp",
			bootstrapClassPath);

		arguments.addAll(jvmOptions);
		arguments.add("-XX:-AlwaysPreTouch");
		arguments.addAll(moduleArguments);

		Collections.addAll(
			arguments, "-Xshare:dump",
			"-XX:SharedArchiveFile=" + _dumpSharedArchivePath,
			"-XX:SharedClassListFile=" + _dumpClassListPath);

		return arguments;
	}

	private String _getFingerprint(
			List<String> arguments, String bootstrapClassPath)
		throws IOException {

		List<Path> paths = TransformUtil.transformToList(
			StringUtil.split(bootstrapClassPath, File.pathSeparatorChar),
			pathString -> Path.of(pathString));

		paths.add(Path.of(System.getProperty("java.home"), "lib", "modules"));

		try (DirectoryStream<Path> directoryStream = Files.newDirectoryStream(
				_sidecarLibPath)) {

			directoryStream.forEach(paths::add);
		}

		Collections.sort(paths);

		StringBundler sb = new StringBundler((paths.size() * 6) + 4);

		sb.append(System.getProperty("java.vm.version"));
		sb.append(StringPool.NEW_LINE);
		sb.append(StringUtil.merge(arguments, StringPool.SPACE));
		sb.append(StringPool.NEW_LINE);

		for (Path path : paths) {
			if (!Files.exists(path)) {
				continue;
			}

			FileTime fileTime = Files.getLastModifiedTime(path);

			sb.append(path);
			sb.append(StringPool.SPACE);
			sb.append(Files.size(path));
			sb.append(StringPool.SPACE);
			sb.append(fileTime.toMillis());
			sb.append(StringPool.NEW_LINE);
		}

		return sb.toString();
	}

	private boolean _isStale(String fingerprint) throws IOException {
		if (!Files.exists(_sharedArchivePath) ||
			!Files.exists(_sharedArchiveFingerprintPath)) {

			return true;
		}

		return !fingerprint.equals(
			Files.readString(_sharedArchiveFingerprintPath));
	}

	private void _writeDumpClassList() throws IOException {
		List<String> lines = new ArrayList<>(
			Files.readAllLines(_classListPath));

		if (!lines.isEmpty()) {
			lines.removeLast();
		}

		lines.removeIf(line -> line.length() >= _CLASS_LIST_LINE_LENGTH_LIMIT);

		Files.write(_dumpClassListPath, lines);
	}

	private static final int _CLASS_LIST_LINE_LENGTH_LIMIT = 4096;

	private static final Log _log = LogFactoryUtil.getLog(
		SidecarClassDataSharingArchive.class);

	private final Path _classListPath;
	private final Path _dumpClassListPath;
	private NoticeableFuture<Map.Entry<Void, Void>> _dumpNoticeableFuture;
	private final Path _dumpSharedArchivePath;
	private final Path _sharedArchiveFingerprintPath;
	private final Path _sharedArchivePath;
	private final Path _sidecarLibPath;

}