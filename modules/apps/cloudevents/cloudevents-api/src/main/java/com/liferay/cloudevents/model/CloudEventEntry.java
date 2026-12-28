/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

package com.liferay.cloudevents.model;

import com.liferay.portal.kernel.annotation.ImplementationClassName;
import com.liferay.portal.kernel.model.PersistedModel;
import com.liferay.portal.kernel.util.Accessor;

import org.osgi.annotation.versioning.ProviderType;

/**
 * The extended model interface for the CloudEventEntry service. Represents a row in the &quot;CloudEventEntry&quot; database table, with each column mapped to a property of this class.
 *
 * @author Gregory Amerson
 * @see CloudEventEntryModel
 * @generated
 */
@ImplementationClassName(
	"com.liferay.cloudevents.model.impl.CloudEventEntryImpl"
)
@ProviderType
public interface CloudEventEntry extends CloudEventEntryModel, PersistedModel {

	/*
	 * NOTE FOR DEVELOPERS:
	 *
	 * Never modify this interface directly. Add methods to <code>com.liferay.cloudevents.model.impl.CloudEventEntryImpl</code> and rerun ServiceBuilder to automatically copy the method declarations to this interface.
	 */
	public static final Accessor<CloudEventEntry, Long>
		CLOUD_EVENT_ENTRY_ID_ACCESSOR = new Accessor<CloudEventEntry, Long>() {

			@Override
			public Long get(CloudEventEntry cloudEventEntry) {
				return cloudEventEntry.getCloudEventEntryId();
			}

			@Override
			public Class<Long> getAttributeClass() {
				return Long.class;
			}

			@Override
			public Class<CloudEventEntry> getTypeClass() {
				return CloudEventEntry.class;
			}

		};

}
// LIFERAY-SERVICE-BUILDER-HASH:675185126