/**
 * SPDX-FileCopyrightText: (c) 2000 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.change.tracking.spi.listener;

import com.liferay.change.tracking.model.CTEntry;
import com.liferay.change.tracking.spi.exception.CTEventException;

import java.util.List;
import java.util.Map;

/**
 * CT event listeners are used for extending change tracking behavior into
 * additional types of storage. Examples include: file system, message bus, and
 * search index.
 *
 * @author Preston Crary
 */
public interface CTEventListener {

	/**
	 * Called after copying the source CTCollection into the target
	 * CTCollection.
	 *
	 * @param  sourceCTCollectionId the change tracking collection ID of the
	 *         source {@link com.liferay.change.tracking.model.CTCollection}
	 * @param  targetCTCollectionId the change tracking collection ID of the
	 *         target {@link com.liferay.change.tracking.model.CTCollection}
	 * @throws CTEventException if a exception occurred
	 */
	public default void onAfterCopy(
			long sourceCTCollectionId, long targetCTCollectionId)
		throws CTEventException {
	}

	/**
	 * Called after checking conflicts and publishing the {@link
	 * com.liferay.change.tracking.model.CTCollection}.
	 *
	 * @param  ctCollectionId the collection ID of the {@link
	 *         com.liferay.change.tracking.model.CTCollection} being published
	 * @throws CTEventException if an exception occurred
	 */
	public default void onAfterPublish(long ctCollectionId)
		throws CTEventException {
	}

	/**
	 * Called before discarding the change tracking entries from the {@link
	 * com.liferay.change.tracking.model.CTCollection}.
	 *
	 * @param  ctCollectionId the collection ID of the {@link
	 *         com.liferay.change.tracking.model.CTCollection} whose changes are
	 *         being discarded
	 * @param  relatedCTEntriesMap the map of related change tracking entries
	 *         being discarded, keyed by model class name ID, the selected
	 *         entries included
	 * @throws CTEventException if an exception occurred
	 */
	public default void onBeforeDiscard(
			long ctCollectionId, Map<Long, List<CTEntry>> relatedCTEntriesMap)
		throws CTEventException {
	}

	/**
	 * Called before checking conflicts and publishing the {@link
	 * com.liferay.change.tracking.model.CTCollection}.
	 *
	 * @param  ctCollectionId the collection ID of the {@link
	 *         com.liferay.change.tracking.model.CTCollection} being published
	 * @throws CTEventException if an exception occurred
	 */
	public default void onBeforePublish(long ctCollectionId)
		throws CTEventException {
	}

	/**
	 * Called before deleting a {@link
	 * com.liferay.change.tracking.model.CTCollection}.
	 *
	 * @param  ctCollectionId the collection ID of the {@link
	 *         com.liferay.change.tracking.model.CTCollection} being deleted
	 * @throws CTEventException if an exception occurred
	 */
	public default void onBeforeRemove(long ctCollectionId)
		throws CTEventException {
	}

}