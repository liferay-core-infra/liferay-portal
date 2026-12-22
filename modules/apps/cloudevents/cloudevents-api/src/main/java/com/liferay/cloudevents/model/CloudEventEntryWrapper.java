/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.cloudevents.model;

import com.liferay.portal.kernel.model.ModelWrapper;
import com.liferay.portal.kernel.model.wrapper.BaseModelWrapper;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 * This class is a wrapper for {@link CloudEventEntry}.
 * </p>
 *
 * @author Gregory Amerson
 * @see CloudEventEntry
 * @generated
 */
public class CloudEventEntryWrapper
	extends BaseModelWrapper<CloudEventEntry>
	implements CloudEventEntry, ModelWrapper<CloudEventEntry> {

	public CloudEventEntryWrapper(CloudEventEntry cloudEventEntry) {
		super(cloudEventEntry);
	}

	@Override
	public Map<String, Object> getModelAttributes() {
		Map<String, Object> attributes = new HashMap<String, Object>();

		attributes.put("mvccVersion", getMvccVersion());
		attributes.put("cloudEventEntryId", getCloudEventEntryId());
		attributes.put("companyId", getCompanyId());
		attributes.put("userId", getUserId());
		attributes.put("createDate", getCreateDate());
		attributes.put("modifiedDate", getModifiedDate());
		attributes.put("attempts", getAttempts());
		attributes.put("cloudEventJSON", getCloudEventJSON());
		attributes.put("eventId", getEventId());
		attributes.put("failureReason", getFailureReason());
		attributes.put("leaseExpirationDate", getLeaseExpirationDate());
		attributes.put("leaseId", getLeaseId());
		attributes.put("nextAttemptDate", getNextAttemptDate());
		attributes.put("subject", getSubject());
		attributes.put("type", getType());
		attributes.put("status", getStatus());

		return attributes;
	}

	@Override
	public void setModelAttributes(Map<String, Object> attributes) {
		Long mvccVersion = (Long)attributes.get("mvccVersion");

		if (mvccVersion != null) {
			setMvccVersion(mvccVersion);
		}

		Long cloudEventEntryId = (Long)attributes.get("cloudEventEntryId");

		if (cloudEventEntryId != null) {
			setCloudEventEntryId(cloudEventEntryId);
		}

		Long companyId = (Long)attributes.get("companyId");

		if (companyId != null) {
			setCompanyId(companyId);
		}

		Long userId = (Long)attributes.get("userId");

		if (userId != null) {
			setUserId(userId);
		}

		Date createDate = (Date)attributes.get("createDate");

		if (createDate != null) {
			setCreateDate(createDate);
		}

		Date modifiedDate = (Date)attributes.get("modifiedDate");

		if (modifiedDate != null) {
			setModifiedDate(modifiedDate);
		}

		Integer attempts = (Integer)attributes.get("attempts");

		if (attempts != null) {
			setAttempts(attempts);
		}

		String cloudEventJSON = (String)attributes.get("cloudEventJSON");

		if (cloudEventJSON != null) {
			setCloudEventJSON(cloudEventJSON);
		}

		String eventId = (String)attributes.get("eventId");

		if (eventId != null) {
			setEventId(eventId);
		}

		String failureReason = (String)attributes.get("failureReason");

		if (failureReason != null) {
			setFailureReason(failureReason);
		}

		Date leaseExpirationDate = (Date)attributes.get("leaseExpirationDate");

		if (leaseExpirationDate != null) {
			setLeaseExpirationDate(leaseExpirationDate);
		}

		String leaseId = (String)attributes.get("leaseId");

		if (leaseId != null) {
			setLeaseId(leaseId);
		}

		Date nextAttemptDate = (Date)attributes.get("nextAttemptDate");

		if (nextAttemptDate != null) {
			setNextAttemptDate(nextAttemptDate);
		}

		String subject = (String)attributes.get("subject");

		if (subject != null) {
			setSubject(subject);
		}

		String type = (String)attributes.get("type");

		if (type != null) {
			setType(type);
		}

		Integer status = (Integer)attributes.get("status");

		if (status != null) {
			setStatus(status);
		}
	}

	@Override
	public CloudEventEntry cloneWithOriginalValues() {
		return wrap(model.cloneWithOriginalValues());
	}

	/**
	 * Returns the attempts of this cloud event entry.
	 *
	 * @return the attempts of this cloud event entry
	 */
	@Override
	public int getAttempts() {
		return model.getAttempts();
	}

	/**
	 * Returns the cloud event entry ID of this cloud event entry.
	 *
	 * @return the cloud event entry ID of this cloud event entry
	 */
	@Override
	public long getCloudEventEntryId() {
		return model.getCloudEventEntryId();
	}

	/**
	 * Returns the cloud event json of this cloud event entry.
	 *
	 * @return the cloud event json of this cloud event entry
	 */
	@Override
	public String getCloudEventJSON() {
		return model.getCloudEventJSON();
	}

	/**
	 * Returns the company ID of this cloud event entry.
	 *
	 * @return the company ID of this cloud event entry
	 */
	@Override
	public long getCompanyId() {
		return model.getCompanyId();
	}

	/**
	 * Returns the create date of this cloud event entry.
	 *
	 * @return the create date of this cloud event entry
	 */
	@Override
	public Date getCreateDate() {
		return model.getCreateDate();
	}

	/**
	 * Returns the event ID of this cloud event entry.
	 *
	 * @return the event ID of this cloud event entry
	 */
	@Override
	public String getEventId() {
		return model.getEventId();
	}

	/**
	 * Returns the failure reason of this cloud event entry.
	 *
	 * @return the failure reason of this cloud event entry
	 */
	@Override
	public String getFailureReason() {
		return model.getFailureReason();
	}

	/**
	 * Returns the lease expiration date of this cloud event entry.
	 *
	 * @return the lease expiration date of this cloud event entry
	 */
	@Override
	public Date getLeaseExpirationDate() {
		return model.getLeaseExpirationDate();
	}

	/**
	 * Returns the lease ID of this cloud event entry.
	 *
	 * @return the lease ID of this cloud event entry
	 */
	@Override
	public String getLeaseId() {
		return model.getLeaseId();
	}

	/**
	 * Returns the modified date of this cloud event entry.
	 *
	 * @return the modified date of this cloud event entry
	 */
	@Override
	public Date getModifiedDate() {
		return model.getModifiedDate();
	}

	/**
	 * Returns the mvcc version of this cloud event entry.
	 *
	 * @return the mvcc version of this cloud event entry
	 */
	@Override
	public long getMvccVersion() {
		return model.getMvccVersion();
	}

	/**
	 * Returns the next attempt date of this cloud event entry.
	 *
	 * @return the next attempt date of this cloud event entry
	 */
	@Override
	public Date getNextAttemptDate() {
		return model.getNextAttemptDate();
	}

	/**
	 * Returns the primary key of this cloud event entry.
	 *
	 * @return the primary key of this cloud event entry
	 */
	@Override
	public long getPrimaryKey() {
		return model.getPrimaryKey();
	}

	/**
	 * Returns the status of this cloud event entry.
	 *
	 * @return the status of this cloud event entry
	 */
	@Override
	public int getStatus() {
		return model.getStatus();
	}

	/**
	 * Returns the subject of this cloud event entry.
	 *
	 * @return the subject of this cloud event entry
	 */
	@Override
	public String getSubject() {
		return model.getSubject();
	}

	/**
	 * Returns the type of this cloud event entry.
	 *
	 * @return the type of this cloud event entry
	 */
	@Override
	public String getType() {
		return model.getType();
	}

	/**
	 * Returns the user ID of this cloud event entry.
	 *
	 * @return the user ID of this cloud event entry
	 */
	@Override
	public long getUserId() {
		return model.getUserId();
	}

	/**
	 * Returns the user uuid of this cloud event entry.
	 *
	 * @return the user uuid of this cloud event entry
	 */
	@Override
	public String getUserUuid() {
		return model.getUserUuid();
	}

	@Override
	public void persist() {
		model.persist();
	}

	/**
	 * Sets the attempts of this cloud event entry.
	 *
	 * @param attempts the attempts of this cloud event entry
	 */
	@Override
	public void setAttempts(int attempts) {
		model.setAttempts(attempts);
	}

	/**
	 * Sets the cloud event entry ID of this cloud event entry.
	 *
	 * @param cloudEventEntryId the cloud event entry ID of this cloud event entry
	 */
	@Override
	public void setCloudEventEntryId(long cloudEventEntryId) {
		model.setCloudEventEntryId(cloudEventEntryId);
	}

	/**
	 * Sets the cloud event json of this cloud event entry.
	 *
	 * @param cloudEventJSON the cloud event json of this cloud event entry
	 */
	@Override
	public void setCloudEventJSON(String cloudEventJSON) {
		model.setCloudEventJSON(cloudEventJSON);
	}

	/**
	 * Sets the company ID of this cloud event entry.
	 *
	 * @param companyId the company ID of this cloud event entry
	 */
	@Override
	public void setCompanyId(long companyId) {
		model.setCompanyId(companyId);
	}

	/**
	 * Sets the create date of this cloud event entry.
	 *
	 * @param createDate the create date of this cloud event entry
	 */
	@Override
	public void setCreateDate(Date createDate) {
		model.setCreateDate(createDate);
	}

	/**
	 * Sets the event ID of this cloud event entry.
	 *
	 * @param eventId the event ID of this cloud event entry
	 */
	@Override
	public void setEventId(String eventId) {
		model.setEventId(eventId);
	}

	/**
	 * Sets the failure reason of this cloud event entry.
	 *
	 * @param failureReason the failure reason of this cloud event entry
	 */
	@Override
	public void setFailureReason(String failureReason) {
		model.setFailureReason(failureReason);
	}

	/**
	 * Sets the lease expiration date of this cloud event entry.
	 *
	 * @param leaseExpirationDate the lease expiration date of this cloud event entry
	 */
	@Override
	public void setLeaseExpirationDate(Date leaseExpirationDate) {
		model.setLeaseExpirationDate(leaseExpirationDate);
	}

	/**
	 * Sets the lease ID of this cloud event entry.
	 *
	 * @param leaseId the lease ID of this cloud event entry
	 */
	@Override
	public void setLeaseId(String leaseId) {
		model.setLeaseId(leaseId);
	}

	/**
	 * Sets the modified date of this cloud event entry.
	 *
	 * @param modifiedDate the modified date of this cloud event entry
	 */
	@Override
	public void setModifiedDate(Date modifiedDate) {
		model.setModifiedDate(modifiedDate);
	}

	/**
	 * Sets the mvcc version of this cloud event entry.
	 *
	 * @param mvccVersion the mvcc version of this cloud event entry
	 */
	@Override
	public void setMvccVersion(long mvccVersion) {
		model.setMvccVersion(mvccVersion);
	}

	/**
	 * Sets the next attempt date of this cloud event entry.
	 *
	 * @param nextAttemptDate the next attempt date of this cloud event entry
	 */
	@Override
	public void setNextAttemptDate(Date nextAttemptDate) {
		model.setNextAttemptDate(nextAttemptDate);
	}

	/**
	 * Sets the primary key of this cloud event entry.
	 *
	 * @param primaryKey the primary key of this cloud event entry
	 */
	@Override
	public void setPrimaryKey(long primaryKey) {
		model.setPrimaryKey(primaryKey);
	}

	/**
	 * Sets the status of this cloud event entry.
	 *
	 * @param status the status of this cloud event entry
	 */
	@Override
	public void setStatus(int status) {
		model.setStatus(status);
	}

	/**
	 * Sets the subject of this cloud event entry.
	 *
	 * @param subject the subject of this cloud event entry
	 */
	@Override
	public void setSubject(String subject) {
		model.setSubject(subject);
	}

	/**
	 * Sets the type of this cloud event entry.
	 *
	 * @param type the type of this cloud event entry
	 */
	@Override
	public void setType(String type) {
		model.setType(type);
	}

	/**
	 * Sets the user ID of this cloud event entry.
	 *
	 * @param userId the user ID of this cloud event entry
	 */
	@Override
	public void setUserId(long userId) {
		model.setUserId(userId);
	}

	/**
	 * Sets the user uuid of this cloud event entry.
	 *
	 * @param userUuid the user uuid of this cloud event entry
	 */
	@Override
	public void setUserUuid(String userUuid) {
		model.setUserUuid(userUuid);
	}

	@Override
	public String toXmlString() {
		return model.toXmlString();
	}

	@Override
	protected CloudEventEntryWrapper wrap(CloudEventEntry cloudEventEntry) {
		return new CloudEventEntryWrapper(cloudEventEntry);
	}

}
// LIFERAY-SERVICE-BUILDER-HASH:52735545