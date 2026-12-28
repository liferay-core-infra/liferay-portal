/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.cloudevents.model.impl;

import com.liferay.cloudevents.model.CloudEventEntry;
import com.liferay.petra.lang.HashUtil;
import com.liferay.petra.string.StringBundler;
import com.liferay.portal.kernel.model.CacheModel;
import com.liferay.portal.kernel.model.MVCCModel;

import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;

import java.util.Date;

/**
 * The cache model class for representing CloudEventEntry in entity cache.
 *
 * @author Gregory Amerson
 * @generated
 */
public class CloudEventEntryCacheModel
	implements CacheModel<CloudEventEntry>, Externalizable, MVCCModel {

	@Override
	public boolean equals(Object object) {
		if (this == object) {
			return true;
		}

		if (!(object instanceof CloudEventEntryCacheModel)) {
			return false;
		}

		CloudEventEntryCacheModel cloudEventEntryCacheModel =
			(CloudEventEntryCacheModel)object;

		if ((cloudEventEntryId ==
				cloudEventEntryCacheModel.cloudEventEntryId) &&
			(mvccVersion == cloudEventEntryCacheModel.mvccVersion)) {

			return true;
		}

		return false;
	}

	@Override
	public int hashCode() {
		int hashCode = HashUtil.hash(0, cloudEventEntryId);

		return HashUtil.hash(hashCode, mvccVersion);
	}

	@Override
	public long getMvccVersion() {
		return mvccVersion;
	}

	@Override
	public void setMvccVersion(long mvccVersion) {
		this.mvccVersion = mvccVersion;
	}

	@Override
	public String toString() {
		StringBundler sb = new StringBundler(33);

		sb.append("{mvccVersion=");
		sb.append(mvccVersion);
		sb.append(", cloudEventEntryId=");
		sb.append(cloudEventEntryId);
		sb.append(", companyId=");
		sb.append(companyId);
		sb.append(", userId=");
		sb.append(userId);
		sb.append(", createDate=");
		sb.append(createDate);
		sb.append(", modifiedDate=");
		sb.append(modifiedDate);
		sb.append(", attempts=");
		sb.append(attempts);
		sb.append(", cloudEventJSON=");
		sb.append(cloudEventJSON);
		sb.append(", eventId=");
		sb.append(eventId);
		sb.append(", failureReason=");
		sb.append(failureReason);
		sb.append(", leaseExpirationDate=");
		sb.append(leaseExpirationDate);
		sb.append(", leaseId=");
		sb.append(leaseId);
		sb.append(", nextAttemptDate=");
		sb.append(nextAttemptDate);
		sb.append(", subject=");
		sb.append(subject);
		sb.append(", type=");
		sb.append(type);
		sb.append(", status=");
		sb.append(status);
		sb.append("}");

		return sb.toString();
	}

	@Override
	public CloudEventEntry toEntityModel() {
		CloudEventEntryImpl cloudEventEntryImpl = new CloudEventEntryImpl();

		cloudEventEntryImpl.setMvccVersion(mvccVersion);
		cloudEventEntryImpl.setCloudEventEntryId(cloudEventEntryId);
		cloudEventEntryImpl.setCompanyId(companyId);
		cloudEventEntryImpl.setUserId(userId);

		if (createDate == Long.MIN_VALUE) {
			cloudEventEntryImpl.setCreateDate(null);
		}
		else {
			cloudEventEntryImpl.setCreateDate(new Date(createDate));
		}

		if (modifiedDate == Long.MIN_VALUE) {
			cloudEventEntryImpl.setModifiedDate(null);
		}
		else {
			cloudEventEntryImpl.setModifiedDate(new Date(modifiedDate));
		}

		cloudEventEntryImpl.setAttempts(attempts);

		if (cloudEventJSON == null) {
			cloudEventEntryImpl.setCloudEventJSON("");
		}
		else {
			cloudEventEntryImpl.setCloudEventJSON(cloudEventJSON);
		}

		if (eventId == null) {
			cloudEventEntryImpl.setEventId("");
		}
		else {
			cloudEventEntryImpl.setEventId(eventId);
		}

		if (failureReason == null) {
			cloudEventEntryImpl.setFailureReason("");
		}
		else {
			cloudEventEntryImpl.setFailureReason(failureReason);
		}

		if (leaseExpirationDate == Long.MIN_VALUE) {
			cloudEventEntryImpl.setLeaseExpirationDate(null);
		}
		else {
			cloudEventEntryImpl.setLeaseExpirationDate(
				new Date(leaseExpirationDate));
		}

		if (leaseId == null) {
			cloudEventEntryImpl.setLeaseId("");
		}
		else {
			cloudEventEntryImpl.setLeaseId(leaseId);
		}

		if (nextAttemptDate == Long.MIN_VALUE) {
			cloudEventEntryImpl.setNextAttemptDate(null);
		}
		else {
			cloudEventEntryImpl.setNextAttemptDate(new Date(nextAttemptDate));
		}

		if (subject == null) {
			cloudEventEntryImpl.setSubject("");
		}
		else {
			cloudEventEntryImpl.setSubject(subject);
		}

		if (type == null) {
			cloudEventEntryImpl.setType("");
		}
		else {
			cloudEventEntryImpl.setType(type);
		}

		cloudEventEntryImpl.setStatus(status);

		cloudEventEntryImpl.resetOriginalValues();

		return cloudEventEntryImpl;
	}

	@Override
	public void readExternal(ObjectInput objectInput)
		throws ClassNotFoundException, IOException {

		mvccVersion = objectInput.readLong();

		cloudEventEntryId = objectInput.readLong();

		companyId = objectInput.readLong();

		userId = objectInput.readLong();
		createDate = objectInput.readLong();
		modifiedDate = objectInput.readLong();

		attempts = objectInput.readInt();
		cloudEventJSON = (String)objectInput.readObject();
		eventId = objectInput.readUTF();
		failureReason = (String)objectInput.readObject();
		leaseExpirationDate = objectInput.readLong();
		leaseId = objectInput.readUTF();
		nextAttemptDate = objectInput.readLong();
		subject = objectInput.readUTF();
		type = objectInput.readUTF();

		status = objectInput.readInt();
	}

	@Override
	public void writeExternal(ObjectOutput objectOutput) throws IOException {
		objectOutput.writeLong(mvccVersion);

		objectOutput.writeLong(cloudEventEntryId);

		objectOutput.writeLong(companyId);

		objectOutput.writeLong(userId);
		objectOutput.writeLong(createDate);
		objectOutput.writeLong(modifiedDate);

		objectOutput.writeInt(attempts);

		if (cloudEventJSON == null) {
			objectOutput.writeObject("");
		}
		else {
			objectOutput.writeObject(cloudEventJSON);
		}

		if (eventId == null) {
			objectOutput.writeUTF("");
		}
		else {
			objectOutput.writeUTF(eventId);
		}

		if (failureReason == null) {
			objectOutput.writeObject("");
		}
		else {
			objectOutput.writeObject(failureReason);
		}

		objectOutput.writeLong(leaseExpirationDate);

		if (leaseId == null) {
			objectOutput.writeUTF("");
		}
		else {
			objectOutput.writeUTF(leaseId);
		}

		objectOutput.writeLong(nextAttemptDate);

		if (subject == null) {
			objectOutput.writeUTF("");
		}
		else {
			objectOutput.writeUTF(subject);
		}

		if (type == null) {
			objectOutput.writeUTF("");
		}
		else {
			objectOutput.writeUTF(type);
		}

		objectOutput.writeInt(status);
	}

	public long mvccVersion;
	public long cloudEventEntryId;
	public long companyId;
	public long userId;
	public long createDate;
	public long modifiedDate;
	public int attempts;
	public String cloudEventJSON;
	public String eventId;
	public String failureReason;
	public long leaseExpirationDate;
	public String leaseId;
	public long nextAttemptDate;
	public String subject;
	public String type;
	public int status;

}
// LIFERAY-SERVICE-BUILDER-HASH:-866991757