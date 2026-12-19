/**
 * SPDX-FileCopyrightText: (c) 2026 Liferay, Inc. https://liferay.com
 * SPDX-License-Identifier: LGPL-2.1-or-later OR LicenseRef-Liferay-DXP-EULA-2.0.0-2023-06
 */

import '@testing-library/jest-dom';

// eslint-disable-next-line
import {checkAccessibility} from '@liferay/layout-js-components-web/test/__lib__/index';
import {render, screen, waitFor} from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import {openToast} from 'frontend-js-components-web';
import React from 'react';

import DiscardDraftLayoutPageTemplateEntryDesignLibraryModalContent from '../../src/main/resources/META-INF/resources/js/DiscardDraftLayoutPageTemplateEntryDesignLibraryModalContent';

const mockFetch = jest.fn();

jest.mock('frontend-js-components-web', () => ({
	openToast: jest.fn(),
}));

jest.mock('frontend-js-web', () => ({
	escapeHTML: jest.requireActual('frontend-js-web').escapeHTML,
	fetch: (url: string, options: any) => mockFetch(url, options),
}));

const DISCARD_DRAFT_ACTION = {
	href: 'http://localhost/discard-draft',
	method: 'POST',
};

const renderComponent = () => {
	const closeModal = jest.fn();
	const loadData = jest.fn();

	const {container} = render(
		<DiscardDraftLayoutPageTemplateEntryDesignLibraryModalContent
			closeModal={closeModal}
			itemData={{actions: {discardDraft: DISCARD_DRAFT_ACTION}}}
			loadData={loadData}
		/>
	);

	return {closeModal, container, loadData};
};

describe('DiscardDraftLayoutPageTemplateEntryDesignLibraryModalContent', () => {
	beforeEach(() => {
		jest.clearAllMocks();
	});

	it('discards the draft after the confirmation', async () => {
		mockFetch.mockResolvedValueOnce({json: async () => ({}), ok: true});

		const {closeModal, container, loadData} = renderComponent();

		expect(
			screen.getByText(
				'are-you-sure-you-want-to-discard-current-draft-and-apply-latest-published-changes'
			)
		).toBeInTheDocument();

		await checkAccessibility({bestPractices: true, context: container});

		expect(mockFetch).not.toHaveBeenCalled();

		await userEvent.click(screen.getByRole('button', {name: 'discard'}));

		await waitFor(() => expect(loadData).toHaveBeenCalledTimes(1));

		const [url, options] = mockFetch.mock.calls[0];

		expect(url).toBe(DISCARD_DRAFT_ACTION.href);
		expect(options.method).toBe(DISCARD_DRAFT_ACTION.method);

		expect(closeModal).toHaveBeenCalledTimes(1);
		expect(openToast).toHaveBeenCalledWith({
			message: 'the-draft-was-discarded-successfully',
			type: 'success',
		});
	});

	it('discards nothing when the user cancels', async () => {
		const {closeModal, loadData} = renderComponent();

		await userEvent.click(screen.getByRole('button', {name: 'cancel'}));

		expect(closeModal).toHaveBeenCalledTimes(1);
		expect(mockFetch).not.toHaveBeenCalled();
		expect(loadData).not.toHaveBeenCalled();
	});

	it('shows the error of the server', async () => {
		mockFetch.mockResolvedValueOnce({
			json: async () => ({
				title: 'The master page does not have unpublished changes',
			}),
			ok: false,
		});

		const {closeModal, loadData} = renderComponent();

		await userEvent.click(screen.getByRole('button', {name: 'discard'}));

		await waitFor(() => expect(closeModal).toHaveBeenCalledTimes(1));

		expect(openToast).toHaveBeenCalledWith({
			message: 'The master page does not have unpublished changes',
			type: 'danger',
		});
		expect(loadData).not.toHaveBeenCalled();
	});

	it.each([
		['the request fails', () => Promise.reject(new TypeError('Failed'))],
		[
			'the response has no problem',
			() =>
				Promise.resolve({
					json: async () => {
						throw new SyntaxError('Unexpected token');
					},
					ok: false,
				}),
		],
	])('shows a generic error when %s', async (_, fetchImplementation) => {
		mockFetch.mockImplementationOnce(fetchImplementation);

		renderComponent();

		await userEvent.click(screen.getByRole('button', {name: 'discard'}));

		await waitFor(() =>
			expect(openToast).toHaveBeenCalledWith({
				message: 'an-unexpected-error-occurred',
				type: 'danger',
			})
		);
	});
});
