/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.cloudevents.service.persistence;

import com.liferay.cloudevents.exception.NoSuchCloudEventEntryException;
import com.liferay.cloudevents.model.CloudEventEntry;
import com.liferay.portal.kernel.service.persistence.BasePersistence;

import org.osgi.annotation.versioning.ProviderType;

/**
 * The persistence interface for the cloud event entry service.
 *
 * <p>
 * Caching information and settings can be found in <code>portal.properties</code>
 * </p>
 *
 * @author Gregory Amerson
 * @see CloudEventEntryUtil
 * @generated
 */
@ProviderType
public interface CloudEventEntryPersistence
	extends BasePersistence<CloudEventEntry> {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify or reference this interface directly. Always use {@link CloudEventEntryUtil} to access the cloud event entry persistence. Modify <code>service.xml</code> and rerun ServiceBuilder to regenerate this interface.
	 */

	/**
	 * Creates a new cloud event entry with the primary key. Does not add the cloud event entry to the database.
	 *
	 * @param cloudEventEntryId the primary key for the new cloud event entry
	 * @return the new cloud event entry
	 */
	public CloudEventEntry create(long cloudEventEntryId);

	/**
	 * Removes the cloud event entry with the primary key from the database. Also notifies the appropriate model listeners.
	 *
	 * @param cloudEventEntryId the primary key of the cloud event entry
	 * @return the cloud event entry that was removed
	 * @throws NoSuchCloudEventEntryException if a cloud event entry with the primary key could not be found
	 */
	public CloudEventEntry remove(long cloudEventEntryId)
		throws NoSuchCloudEventEntryException;

	public CloudEventEntry updateImpl(CloudEventEntry cloudEventEntry);

	/**
	 * Returns the cloud event entry with the primary key or throws a <code>NoSuchCloudEventEntryException</code> if it could not be found.
	 *
	 * @param cloudEventEntryId the primary key of the cloud event entry
	 * @return the cloud event entry
	 * @throws NoSuchCloudEventEntryException if a cloud event entry with the primary key could not be found
	 */
	public CloudEventEntry findByPrimaryKey(long cloudEventEntryId)
		throws NoSuchCloudEventEntryException;

	/**
	 * Returns the cloud event entry with the primary key or returns <code>null</code> if it could not be found.
	 *
	 * @param cloudEventEntryId the primary key of the cloud event entry
	 * @return the cloud event entry, or <code>null</code> if a cloud event entry with the primary key could not be found
	 */
	public CloudEventEntry fetchByPrimaryKey(long cloudEventEntryId);

}
// LIFERAY-SERVICE-BUILDER-HASH:-1823053720