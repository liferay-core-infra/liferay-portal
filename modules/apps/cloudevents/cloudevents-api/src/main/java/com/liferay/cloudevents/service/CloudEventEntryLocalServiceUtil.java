/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.cloudevents.service;

import com.liferay.cloudevents.model.CloudEventEntry;
import com.liferay.petra.sql.dsl.query.DSLQuery;
import com.liferay.portal.kernel.dao.orm.DynamicQuery;
import com.liferay.portal.kernel.exception.PortalException;
import com.liferay.portal.kernel.model.PersistedModel;
import com.liferay.portal.kernel.module.service.Snapshot;
import com.liferay.portal.kernel.util.OrderByComparator;

import java.io.Serializable;

import java.util.List;

/**
 * Provides the local service utility for CloudEventEntry. This utility wraps
 * <code>com.liferay.cloudevents.service.impl.CloudEventEntryLocalServiceImpl</code> and
 * is an access point for service operations in application layer code running
 * on the local server. Methods of this service will not have security checks
 * based on the propagated JAAS credentials because this service can only be
 * accessed from within the same VM.
 *
 * @author Gregory Amerson
 * @see CloudEventEntryLocalService
 * @generated
 */
public class CloudEventEntryLocalServiceUtil {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify this class directly. Add custom service methods to <code>com.liferay.cloudevents.service.impl.CloudEventEntryLocalServiceImpl</code> and rerun ServiceBuilder to regenerate this class.
	 */

	/**
	 * Adds the cloud event entry to the database. Also notifies the appropriate model listeners.
	 *
	 * <p>
	 * <strong>Important:</strong> Inspect CloudEventEntryLocalServiceImpl for overloaded versions of the method. If provided, use these entry points to the API, as the implementation logic may require the additional parameters defined there.
	 * </p>
	 *
	 * @param cloudEventEntry the cloud event entry
	 * @return the cloud event entry that was added
	 */
	public static CloudEventEntry addCloudEventEntry(
		CloudEventEntry cloudEventEntry) {

		return getService().addCloudEventEntry(cloudEventEntry);
	}

	public static CloudEventEntry addCloudEventEntry(
			long userId, String cloudEventJSON, String eventId, String subject,
			String type)
		throws PortalException {

		return getService().addCloudEventEntry(
			userId, cloudEventJSON, eventId, subject, type);
	}

	/**
	 * Creates a new cloud event entry with the primary key. Does not add the cloud event entry to the database.
	 *
	 * @param cloudEventEntryId the primary key for the new cloud event entry
	 * @return the new cloud event entry
	 */
	public static CloudEventEntry createCloudEventEntry(
		long cloudEventEntryId) {

		return getService().createCloudEventEntry(cloudEventEntryId);
	}

	/**
	 * @throws PortalException
	 */
	public static PersistedModel createPersistedModel(
			Serializable primaryKeyObj)
		throws PortalException {

		return getService().createPersistedModel(primaryKeyObj);
	}

	/**
	 * Deletes the cloud event entry from the database. Also notifies the appropriate model listeners.
	 *
	 * <p>
	 * <strong>Important:</strong> Inspect CloudEventEntryLocalServiceImpl for overloaded versions of the method. If provided, use these entry points to the API, as the implementation logic may require the additional parameters defined there.
	 * </p>
	 *
	 * @param cloudEventEntry the cloud event entry
	 * @return the cloud event entry that was removed
	 */
	public static CloudEventEntry deleteCloudEventEntry(
		CloudEventEntry cloudEventEntry) {

		return getService().deleteCloudEventEntry(cloudEventEntry);
	}

	/**
	 * Deletes the cloud event entry with the primary key from the database. Also notifies the appropriate model listeners.
	 *
	 * <p>
	 * <strong>Important:</strong> Inspect CloudEventEntryLocalServiceImpl for overloaded versions of the method. If provided, use these entry points to the API, as the implementation logic may require the additional parameters defined there.
	 * </p>
	 *
	 * @param cloudEventEntryId the primary key of the cloud event entry
	 * @return the cloud event entry that was removed
	 * @throws PortalException if a cloud event entry with the primary key could not be found
	 */
	public static CloudEventEntry deleteCloudEventEntry(long cloudEventEntryId)
		throws PortalException {

		return getService().deleteCloudEventEntry(cloudEventEntryId);
	}

	/**
	 * @throws PortalException
	 */
	public static PersistedModel deletePersistedModel(
			PersistedModel persistedModel)
		throws PortalException {

		return getService().deletePersistedModel(persistedModel);
	}

	public static <T> T dslQuery(DSLQuery dslQuery) {
		return getService().dslQuery(dslQuery);
	}

	public static int dslQueryCount(DSLQuery dslQuery) {
		return getService().dslQueryCount(dslQuery);
	}

	public static DynamicQuery dynamicQuery() {
		return getService().dynamicQuery();
	}

	/**
	 * Performs a dynamic query on the database and returns the matching rows.
	 *
	 * @param dynamicQuery the dynamic query
	 * @return the matching rows
	 */
	public static <T> List<T> dynamicQuery(DynamicQuery dynamicQuery) {
		return getService().dynamicQuery(dynamicQuery);
	}

	/**
	 * Performs a dynamic query on the database and returns a range of the matching rows.
	 *
	 * <p>
	 * Useful when paginating results. Returns a maximum of <code>end - start</code> instances. <code>start</code> and <code>end</code> are not primary keys, they are indexes in the result set. Thus, <code>0</code> refers to the first result in the set. Setting both <code>start</code> and <code>end</code> to <code>com.liferay.portal.kernel.dao.orm.QueryUtil#ALL_POS</code> will return the full result set. If <code>orderByComparator</code> is specified, then the query will include the given ORDER BY logic. If <code>orderByComparator</code> is absent, then the query will include the default ORDER BY logic from <code>com.liferay.cloudevents.model.impl.CloudEventEntryModelImpl</code>.
	 * </p>
	 *
	 * @param dynamicQuery the dynamic query
	 * @param start the lower bound of the range of model instances
	 * @param end the upper bound of the range of model instances (not inclusive)
	 * @return the range of matching rows
	 */
	public static <T> List<T> dynamicQuery(
		DynamicQuery dynamicQuery, int start, int end) {

		return getService().dynamicQuery(dynamicQuery, start, end);
	}

	/**
	 * Performs a dynamic query on the database and returns an ordered range of the matching rows.
	 *
	 * <p>
	 * Useful when paginating results. Returns a maximum of <code>end - start</code> instances. <code>start</code> and <code>end</code> are not primary keys, they are indexes in the result set. Thus, <code>0</code> refers to the first result in the set. Setting both <code>start</code> and <code>end</code> to <code>com.liferay.portal.kernel.dao.orm.QueryUtil#ALL_POS</code> will return the full result set. If <code>orderByComparator</code> is specified, then the query will include the given ORDER BY logic. If <code>orderByComparator</code> is absent, then the query will include the default ORDER BY logic from <code>com.liferay.cloudevents.model.impl.CloudEventEntryModelImpl</code>.
	 * </p>
	 *
	 * @param dynamicQuery the dynamic query
	 * @param start the lower bound of the range of model instances
	 * @param end the upper bound of the range of model instances (not inclusive)
	 * @param orderByComparator the comparator to order the results by (optionally <code>null</code>)
	 * @return the ordered range of matching rows
	 */
	public static <T> List<T> dynamicQuery(
		DynamicQuery dynamicQuery, int start, int end,
		OrderByComparator<T> orderByComparator) {

		return getService().dynamicQuery(
			dynamicQuery, start, end, orderByComparator);
	}

	/**
	 * Returns the number of rows matching the dynamic query.
	 *
	 * @param dynamicQuery the dynamic query
	 * @return the number of rows matching the dynamic query
	 */
	public static long dynamicQueryCount(DynamicQuery dynamicQuery) {
		return getService().dynamicQueryCount(dynamicQuery);
	}

	/**
	 * Returns the number of rows matching the dynamic query.
	 *
	 * @param dynamicQuery the dynamic query
	 * @param projection the projection to apply to the query
	 * @return the number of rows matching the dynamic query
	 */
	public static long dynamicQueryCount(
		DynamicQuery dynamicQuery,
		com.liferay.portal.kernel.dao.orm.Projection projection) {

		return getService().dynamicQueryCount(dynamicQuery, projection);
	}

	public static CloudEventEntry fetchCloudEventEntry(long cloudEventEntryId) {
		return getService().fetchCloudEventEntry(cloudEventEntryId);
	}

	public static com.liferay.portal.kernel.dao.orm.ActionableDynamicQuery
		getActionableDynamicQuery() {

		return getService().getActionableDynamicQuery();
	}

	/**
	 * Returns a range of all the cloud event entries.
	 *
	 * <p>
	 * Useful when paginating results. Returns a maximum of <code>end - start</code> instances. <code>start</code> and <code>end</code> are not primary keys, they are indexes in the result set. Thus, <code>0</code> refers to the first result in the set. Setting both <code>start</code> and <code>end</code> to <code>com.liferay.portal.kernel.dao.orm.QueryUtil#ALL_POS</code> will return the full result set. If <code>orderByComparator</code> is specified, then the query will include the given ORDER BY logic. If <code>orderByComparator</code> is absent, then the query will include the default ORDER BY logic from <code>com.liferay.cloudevents.model.impl.CloudEventEntryModelImpl</code>.
	 * </p>
	 *
	 * @param start the lower bound of the range of cloud event entries
	 * @param end the upper bound of the range of cloud event entries (not inclusive)
	 * @return the range of cloud event entries
	 */
	public static List<CloudEventEntry> getCloudEventEntries(
		int start, int end) {

		return getService().getCloudEventEntries(start, end);
	}

	/**
	 * Returns the number of cloud event entries.
	 *
	 * @return the number of cloud event entries
	 */
	public static int getCloudEventEntriesCount() {
		return getService().getCloudEventEntriesCount();
	}

	/**
	 * Returns the cloud event entry with the primary key.
	 *
	 * @param cloudEventEntryId the primary key of the cloud event entry
	 * @return the cloud event entry
	 * @throws PortalException if a cloud event entry with the primary key could not be found
	 */
	public static CloudEventEntry getCloudEventEntry(long cloudEventEntryId)
		throws PortalException {

		return getService().getCloudEventEntry(cloudEventEntryId);
	}

	public static
		com.liferay.portal.kernel.dao.orm.IndexableActionableDynamicQuery
			getIndexableActionableDynamicQuery() {

		return getService().getIndexableActionableDynamicQuery();
	}

	/**
	 * Returns the OSGi service identifier.
	 *
	 * @return the OSGi service identifier
	 */
	public static String getOSGiServiceIdentifier() {
		return getService().getOSGiServiceIdentifier();
	}

	/**
	 * @throws PortalException
	 */
	public static PersistedModel getPersistedModel(Serializable primaryKeyObj)
		throws PortalException {

		return getService().getPersistedModel(primaryKeyObj);
	}

	/**
	 * Updates the cloud event entry in the database or adds it if it does not yet exist. Also notifies the appropriate model listeners.
	 *
	 * <p>
	 * <strong>Important:</strong> Inspect CloudEventEntryLocalServiceImpl for overloaded versions of the method. If provided, use these entry points to the API, as the implementation logic may require the additional parameters defined there.
	 * </p>
	 *
	 * @param cloudEventEntry the cloud event entry
	 * @return the cloud event entry that was updated
	 */
	public static CloudEventEntry updateCloudEventEntry(
		CloudEventEntry cloudEventEntry) {

		return getService().updateCloudEventEntry(cloudEventEntry);
	}

	public static CloudEventEntryLocalService getService() {
		return _serviceSnapshot.get();
	}

	private static final Snapshot<CloudEventEntryLocalService>
		_serviceSnapshot = new Snapshot<>(
			CloudEventEntryLocalServiceUtil.class,
			CloudEventEntryLocalService.class);

}
// LIFERAY-SERVICE-BUILDER-HASH:1075617891