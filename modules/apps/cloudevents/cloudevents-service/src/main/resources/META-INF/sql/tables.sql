create table CloudEventEntry (
	mvccVersion LONG default 0 not null,
	cloudEventEntryId LONG not null primary key,
	companyId LONG,
	userId LONG,
	createDate DATE null,
	modifiedDate DATE null,
	attempts INTEGER,
	cloudEventJSON TEXT null,
	eventId VARCHAR(75) null,
	failureReason TEXT null,
	leaseExpirationDate DATE null,
	leaseId VARCHAR(75) null,
	nextAttemptDate DATE null,
	subject VARCHAR(75) null,
	type_ VARCHAR(75) null,
	status INTEGER
);