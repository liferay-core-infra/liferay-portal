/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.cloudevents.model;

import com.liferay.petra.sql.dsl.Column;
import com.liferay.petra.sql.dsl.base.BaseTable;

import java.sql.Clob;
import java.sql.Types;

import java.util.Date;

/**
 * The table class for the &quot;CloudEventEntry&quot; database table.
 *
 * @author Gregory Amerson
 * @see CloudEventEntry
 * @generated
 */
public class CloudEventEntryTable extends BaseTable<CloudEventEntryTable> {

	public static final CloudEventEntryTable INSTANCE =
		new CloudEventEntryTable();

	public final Column<CloudEventEntryTable, Long> mvccVersion = createColumn(
		"mvccVersion", Long.class, Types.BIGINT, Column.FLAG_NULLITY);
	public final Column<CloudEventEntryTable, Long> cloudEventEntryId =
		createColumn(
			"cloudEventEntryId", Long.class, Types.BIGINT, Column.FLAG_PRIMARY);
	public final Column<CloudEventEntryTable, Long> companyId = createColumn(
		"companyId", Long.class, Types.BIGINT, Column.FLAG_DEFAULT);
	public final Column<CloudEventEntryTable, Long> userId = createColumn(
		"userId", Long.class, Types.BIGINT, Column.FLAG_DEFAULT);
	public final Column<CloudEventEntryTable, Date> createDate = createColumn(
		"createDate", Date.class, Types.TIMESTAMP, Column.FLAG_DEFAULT);
	public final Column<CloudEventEntryTable, Date> modifiedDate = createColumn(
		"modifiedDate", Date.class, Types.TIMESTAMP, Column.FLAG_DEFAULT);
	public final Column<CloudEventEntryTable, Integer> attempts = createColumn(
		"attempts", Integer.class, Types.INTEGER, Column.FLAG_DEFAULT);
	public final Column<CloudEventEntryTable, Clob> cloudEventJSON =
		createColumn(
			"cloudEventJSON", Clob.class, Types.CLOB, Column.FLAG_DEFAULT);
	public final Column<CloudEventEntryTable, String> eventId = createColumn(
		"eventId", String.class, Types.VARCHAR, Column.FLAG_DEFAULT);
	public final Column<CloudEventEntryTable, Clob> failureReason =
		createColumn(
			"failureReason", Clob.class, Types.CLOB, Column.FLAG_DEFAULT);
	public final Column<CloudEventEntryTable, Date> leaseExpirationDate =
		createColumn(
			"leaseExpirationDate", Date.class, Types.TIMESTAMP,
			Column.FLAG_DEFAULT);
	public final Column<CloudEventEntryTable, String> leaseId = createColumn(
		"leaseId", String.class, Types.VARCHAR, Column.FLAG_DEFAULT);
	public final Column<CloudEventEntryTable, Date> nextAttemptDate =
		createColumn(
			"nextAttemptDate", Date.class, Types.TIMESTAMP,
			Column.FLAG_DEFAULT);
	public final Column<CloudEventEntryTable, String> subject = createColumn(
		"subject", String.class, Types.VARCHAR, Column.FLAG_DEFAULT);
	public final Column<CloudEventEntryTable, String> type = createColumn(
		"type_", String.class, Types.VARCHAR, Column.FLAG_DEFAULT);
	public final Column<CloudEventEntryTable, Integer> status = createColumn(
		"status", Integer.class, Types.INTEGER, Column.FLAG_DEFAULT);

	private CloudEventEntryTable() {
		super("CloudEventEntry", CloudEventEntryTable::new);
	}

}
// LIFERAY-SERVICE-BUILDER-HASH:-1168457047