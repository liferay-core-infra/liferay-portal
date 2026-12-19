/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import ClayButton from '@clayui/button';
import ClayModal from '@clayui/modal';
import {openToast} from 'frontend-js-components-web';
import {escapeHTML, fetch} from 'frontend-js-web';
import React, {useState} from 'react';

interface Props {
	closeModal: () => void;
	itemData: {
		actions: {discardDraft: {href: string; method: string}};
	};
	loadData: () => void;
}

export default function DiscardDraftLayoutPageTemplateEntryDesignLibraryModalContent({
	closeModal,
	itemData,
	loadData,
}: Props) {
	const [loading, setLoading] = useState(false);

	const handleDiscard = async () => {
		setLoading(true);

		let errorMessage = Liferay.Language.get('an-unexpected-error-occurred');

		try {
			const {href, method} = itemData.actions.discardDraft;

			const response = await fetch(href, {
				headers: {
					'Accept': 'application/json',
					'Accept-Language':
						Liferay.ThemeDisplay.getBCP47LanguageId(),
				},
				method,
			});

			if (response.ok) {
				closeModal();

				openToast({
					message: Liferay.Language.get(
						'the-draft-was-discarded-successfully'
					),
					type: 'success',
				});

				loadData();

				return;
			}

			const problem = await response.json().catch(() => null);

			if (problem?.title) {
				errorMessage = escapeHTML(problem.title);
			}
		}
		catch {}

		closeModal();

		openToast({message: errorMessage, type: 'danger'});
	};

	return (
		<>
			<ClayModal.Header
				closeButtonAriaLabel={Liferay.Language.get('close')}
			>
				{Liferay.Language.get('discard-draft')}
			</ClayModal.Header>

			<ClayModal.Body>
				<p>
					{Liferay.Language.get(
						'are-you-sure-you-want-to-discard-current-draft-and-apply-latest-published-changes'
					)}
				</p>
			</ClayModal.Body>

			<ClayModal.Footer
				last={
					<ClayButton.Group spaced>
						<ClayButton
							displayType="secondary"
							onClick={closeModal}
							type="button"
						>
							{Liferay.Language.get('cancel')}
						</ClayButton>

						<ClayButton
							disabled={loading}
							displayType="primary"
							onClick={handleDiscard}
							type="button"
						>
							{Liferay.Language.get('discard')}
						</ClayButton>
					</ClayButton.Group>
				}
			/>
		</>
	);
}
