/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.cloudevents.service.persistence;

import com.liferay.cloudevents.model.CloudEventEntry;
import com.liferay.portal.kernel.dao.orm.DynamicQuery;
import com.liferay.portal.kernel.service.ServiceContext;
import com.liferay.portal.kernel.util.OrderByComparator;

import java.io.Serializable;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The persistence utility for the cloud event entry service. This utility wraps <code>com.liferay.cloudevents.service.persistence.impl.CloudEventEntryPersistenceImpl</code> and provides direct access to the database for CRUD operations. This utility should only be used by the service layer, as it must operate within a transaction. Never access this utility in a JSP, controller, model, or other front-end class.
 *
 * <p>
 * Caching information and settings can be found in <code>portal.properties</code>
 * </p>
 *
 * @author Gregory Amerson
 * @see CloudEventEntryPersistence
 * @generated
 */
public class CloudEventEntryUtil {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify this class directly. Modify <code>service.xml</code> and rerun ServiceBuilder to regenerate this class.
	 */

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#cacheResult(List)
	 */
	public static void cacheResult(List<CloudEventEntry> cloudEventEntries) {
		getPersistence().cacheResult(cloudEventEntries);
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#cacheResult(com.liferay.portal.kernel.model.BaseModel)
	 */
	public static void cacheResult(CloudEventEntry cloudEventEntry) {
		getPersistence().cacheResult(cloudEventEntry);
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#clearCache()
	 */
	public static void clearCache() {
		getPersistence().clearCache();
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#clearCache(com.liferay.portal.kernel.model.BaseModel)
	 */
	public static void clearCache(CloudEventEntry cloudEventEntry) {
		getPersistence().clearCache(cloudEventEntry);
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#countWithDynamicQuery(DynamicQuery)
	 */
	public static long countWithDynamicQuery(DynamicQuery dynamicQuery) {
		return getPersistence().countWithDynamicQuery(dynamicQuery);
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#fetchByPrimaryKeys(Set)
	 */
	public static Map<Serializable, CloudEventEntry> fetchByPrimaryKeys(
		Set<Serializable> primaryKeys) {

		return getPersistence().fetchByPrimaryKeys(primaryKeys);
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#findWithDynamicQuery(DynamicQuery)
	 */
	public static List<CloudEventEntry> findWithDynamicQuery(
		DynamicQuery dynamicQuery) {

		return getPersistence().findWithDynamicQuery(dynamicQuery);
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#findWithDynamicQuery(DynamicQuery, int, int)
	 */
	public static List<CloudEventEntry> findWithDynamicQuery(
		DynamicQuery dynamicQuery, int start, int end) {

		return getPersistence().findWithDynamicQuery(dynamicQuery, start, end);
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#findWithDynamicQuery(DynamicQuery, int, int, OrderByComparator)
	 */
	public static List<CloudEventEntry> findWithDynamicQuery(
		DynamicQuery dynamicQuery, int start, int end,
		OrderByComparator<CloudEventEntry> orderByComparator) {

		return getPersistence().findWithDynamicQuery(
			dynamicQuery, start, end, orderByComparator);
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#update(com.liferay.portal.kernel.model.BaseModel)
	 */
	public static CloudEventEntry update(CloudEventEntry cloudEventEntry) {
		return getPersistence().update(cloudEventEntry);
	}

	/**
	 * @see com.liferay.portal.kernel.service.persistence.BasePersistence#update(com.liferay.portal.kernel.model.BaseModel, ServiceContext)
	 */
	public static CloudEventEntry update(
		CloudEventEntry cloudEventEntry, ServiceContext serviceContext) {

		return getPersistence().update(cloudEventEntry, serviceContext);
	}

	/**
	 * Creates a new cloud event entry with the primary key. Does not add the cloud event entry to the database.
	 *
	 * @param cloudEventEntryId the primary key for the new cloud event entry
	 * @return the new cloud event entry
	 */
	public static CloudEventEntry create(long cloudEventEntryId) {
		return getPersistence().create(cloudEventEntryId);
	}

	/**
	 * Removes the cloud event entry with the primary key from the database. Also notifies the appropriate model listeners.
	 *
	 * @param cloudEventEntryId the primary key of the cloud event entry
	 * @return the cloud event entry that was removed
	 * @throws NoSuchCloudEventEntryException if a cloud event entry with the primary key could not be found
	 */
	public static CloudEventEntry remove(long cloudEventEntryId)
		throws com.liferay.cloudevents.exception.
			NoSuchCloudEventEntryException {

		return getPersistence().remove(cloudEventEntryId);
	}

	public static CloudEventEntry updateImpl(CloudEventEntry cloudEventEntry) {
		return getPersistence().updateImpl(cloudEventEntry);
	}

	/**
	 * Returns the cloud event entry with the primary key or throws a <code>NoSuchCloudEventEntryException</code> if it could not be found.
	 *
	 * @param cloudEventEntryId the primary key of the cloud event entry
	 * @return the cloud event entry
	 * @throws NoSuchCloudEventEntryException if a cloud event entry with the primary key could not be found
	 */
	public static CloudEventEntry findByPrimaryKey(long cloudEventEntryId)
		throws com.liferay.cloudevents.exception.
			NoSuchCloudEventEntryException {

		return getPersistence().findByPrimaryKey(cloudEventEntryId);
	}

	/**
	 * Returns the cloud event entry with the primary key or returns <code>null</code> if it could not be found.
	 *
	 * @param cloudEventEntryId the primary key of the cloud event entry
	 * @return the cloud event entry, or <code>null</code> if a cloud event entry with the primary key could not be found
	 */
	public static CloudEventEntry fetchByPrimaryKey(long cloudEventEntryId) {
		return getPersistence().fetchByPrimaryKey(cloudEventEntryId);
	}

	public static CloudEventEntryPersistence getPersistence() {
		return _persistence;
	}

	public static void setPersistence(CloudEventEntryPersistence persistence) {
		_persistence = persistence;
	}

	private static volatile CloudEventEntryPersistence _persistence;

}
// LIFERAY-SERVICE-BUILDER-HASH:56046344