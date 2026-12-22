/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.cloudevents.service;

import com.liferay.portal.kernel.service.ServiceWrapper;
import com.liferay.portal.kernel.service.persistence.BasePersistence;

/**
 * Provides a wrapper for {@link CloudEventEntryLocalService}.
 *
 * @author Gregory Amerson
 * @see CloudEventEntryLocalService
 * @generated
 */
public class CloudEventEntryLocalServiceWrapper
	implements CloudEventEntryLocalService,
			   ServiceWrapper<CloudEventEntryLocalService> {

	public CloudEventEntryLocalServiceWrapper() {
		this(null);
	}

	public CloudEventEntryLocalServiceWrapper(
		CloudEventEntryLocalService cloudEventEntryLocalService) {

		_cloudEventEntryLocalService = cloudEventEntryLocalService;
	}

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
	@Override
	public com.liferay.cloudevents.model.CloudEventEntry addCloudEventEntry(
		com.liferay.cloudevents.model.CloudEventEntry cloudEventEntry) {

		return _cloudEventEntryLocalService.addCloudEventEntry(cloudEventEntry);
	}

	@Override
	public com.liferay.cloudevents.model.CloudEventEntry addCloudEventEntry(
			long userId, String cloudEventJSON, String eventId, String subject,
			String type)
		throws com.liferay.portal.kernel.exception.PortalException {

		return _cloudEventEntryLocalService.addCloudEventEntry(
			userId, cloudEventJSON, eventId, subject, type);
	}

	/**
	 * Creates a new cloud event entry with the primary key. Does not add the cloud event entry to the database.
	 *
	 * @param cloudEventEntryId the primary key for the new cloud event entry
	 * @return the new cloud event entry
	 */
	@Override
	public com.liferay.cloudevents.model.CloudEventEntry createCloudEventEntry(
		long cloudEventEntryId) {

		return _cloudEventEntryLocalService.createCloudEventEntry(
			cloudEventEntryId);
	}

	/**
	 * @throws PortalException
	 */
	@Override
	public com.liferay.portal.kernel.model.PersistedModel createPersistedModel(
			java.io.Serializable primaryKeyObj)
		throws com.liferay.portal.kernel.exception.PortalException {

		return _cloudEventEntryLocalService.createPersistedModel(primaryKeyObj);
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
	@Override
	public com.liferay.cloudevents.model.CloudEventEntry deleteCloudEventEntry(
		com.liferay.cloudevents.model.CloudEventEntry cloudEventEntry) {

		return _cloudEventEntryLocalService.deleteCloudEventEntry(
			cloudEventEntry);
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
	@Override
	public com.liferay.cloudevents.model.CloudEventEntry deleteCloudEventEntry(
			long cloudEventEntryId)
		throws com.liferay.portal.kernel.exception.PortalException {

		return _cloudEventEntryLocalService.deleteCloudEventEntry(
			cloudEventEntryId);
	}

	/**
	 * @throws PortalException
	 */
	@Override
	public com.liferay.portal.kernel.model.PersistedModel deletePersistedModel(
			com.liferay.portal.kernel.model.PersistedModel persistedModel)
		throws com.liferay.portal.kernel.exception.PortalException {

		return _cloudEventEntryLocalService.deletePersistedModel(
			persistedModel);
	}

	@Override
	public <T> T dslQuery(com.liferay.petra.sql.dsl.query.DSLQuery dslQuery) {
		return _cloudEventEntryLocalService.dslQuery(dslQuery);
	}

	@Override
	public int dslQueryCount(
		com.liferay.petra.sql.dsl.query.DSLQuery dslQuery) {

		return _cloudEventEntryLocalService.dslQueryCount(dslQuery);
	}

	@Override
	public com.liferay.portal.kernel.dao.orm.DynamicQuery dynamicQuery() {
		return _cloudEventEntryLocalService.dynamicQuery();
	}

	/**
	 * Performs a dynamic query on the database and returns the matching rows.
	 *
	 * @param dynamicQuery the dynamic query
	 * @return the matching rows
	 */
	@Override
	public <T> java.util.List<T> dynamicQuery(
		com.liferay.portal.kernel.dao.orm.DynamicQuery dynamicQuery) {

		return _cloudEventEntryLocalService.dynamicQuery(dynamicQuery);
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
	@Override
	public <T> java.util.List<T> dynamicQuery(
		com.liferay.portal.kernel.dao.orm.DynamicQuery dynamicQuery, int start,
		int end) {

		return _cloudEventEntryLocalService.dynamicQuery(
			dynamicQuery, start, end);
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
	@Override
	public <T> java.util.List<T> dynamicQuery(
		com.liferay.portal.kernel.dao.orm.DynamicQuery dynamicQuery, int start,
		int end,
		com.liferay.portal.kernel.util.OrderByComparator<T> orderByComparator) {

		return _cloudEventEntryLocalService.dynamicQuery(
			dynamicQuery, start, end, orderByComparator);
	}

	/**
	 * Returns the number of rows matching the dynamic query.
	 *
	 * @param dynamicQuery the dynamic query
	 * @return the number of rows matching the dynamic query
	 */
	@Override
	public long dynamicQueryCount(
		com.liferay.portal.kernel.dao.orm.DynamicQuery dynamicQuery) {

		return _cloudEventEntryLocalService.dynamicQueryCount(dynamicQuery);
	}

	/**
	 * Returns the number of rows matching the dynamic query.
	 *
	 * @param dynamicQuery the dynamic query
	 * @param projection the projection to apply to the query
	 * @return the number of rows matching the dynamic query
	 */
	@Override
	public long dynamicQueryCount(
		com.liferay.portal.kernel.dao.orm.DynamicQuery dynamicQuery,
		com.liferay.portal.kernel.dao.orm.Projection projection) {

		return _cloudEventEntryLocalService.dynamicQueryCount(
			dynamicQuery, projection);
	}

	@Override
	public com.liferay.cloudevents.model.CloudEventEntry fetchCloudEventEntry(
		long cloudEventEntryId) {

		return _cloudEventEntryLocalService.fetchCloudEventEntry(
			cloudEventEntryId);
	}

	@Override
	public com.liferay.portal.kernel.dao.orm.ActionableDynamicQuery
		getActionableDynamicQuery() {

		return _cloudEventEntryLocalService.getActionableDynamicQuery();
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
	@Override
	public java.util.List<com.liferay.cloudevents.model.CloudEventEntry>
		getCloudEventEntries(int start, int end) {

		return _cloudEventEntryLocalService.getCloudEventEntries(start, end);
	}

	/**
	 * Returns the number of cloud event entries.
	 *
	 * @return the number of cloud event entries
	 */
	@Override
	public int getCloudEventEntriesCount() {
		return _cloudEventEntryLocalService.getCloudEventEntriesCount();
	}

	/**
	 * Returns the cloud event entry with the primary key.
	 *
	 * @param cloudEventEntryId the primary key of the cloud event entry
	 * @return the cloud event entry
	 * @throws PortalException if a cloud event entry with the primary key could not be found
	 */
	@Override
	public com.liferay.cloudevents.model.CloudEventEntry getCloudEventEntry(
			long cloudEventEntryId)
		throws com.liferay.portal.kernel.exception.PortalException {

		return _cloudEventEntryLocalService.getCloudEventEntry(
			cloudEventEntryId);
	}

	@Override
	public com.liferay.portal.kernel.dao.orm.IndexableActionableDynamicQuery
		getIndexableActionableDynamicQuery() {

		return _cloudEventEntryLocalService.
			getIndexableActionableDynamicQuery();
	}

	/**
	 * Returns the OSGi service identifier.
	 *
	 * @return the OSGi service identifier
	 */
	@Override
	public String getOSGiServiceIdentifier() {
		return _cloudEventEntryLocalService.getOSGiServiceIdentifier();
	}

	/**
	 * @throws PortalException
	 */
	@Override
	public com.liferay.portal.kernel.model.PersistedModel getPersistedModel(
			java.io.Serializable primaryKeyObj)
		throws com.liferay.portal.kernel.exception.PortalException {

		return _cloudEventEntryLocalService.getPersistedModel(primaryKeyObj);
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
	@Override
	public com.liferay.cloudevents.model.CloudEventEntry updateCloudEventEntry(
		com.liferay.cloudevents.model.CloudEventEntry cloudEventEntry) {

		return _cloudEventEntryLocalService.updateCloudEventEntry(
			cloudEventEntry);
	}

	@Override
	public BasePersistence<?> getBasePersistence() {
		return _cloudEventEntryLocalService.getBasePersistence();
	}

	@Override
	public CloudEventEntryLocalService getWrappedService() {
		return _cloudEventEntryLocalService;
	}

	@Override
	public void setWrappedService(
		CloudEventEntryLocalService cloudEventEntryLocalService) {

		_cloudEventEntryLocalService = cloudEventEntryLocalService;
	}

	private CloudEventEntryLocalService _cloudEventEntryLocalService;

}
// LIFERAY-SERVICE-BUILDER-HASH:-260633693