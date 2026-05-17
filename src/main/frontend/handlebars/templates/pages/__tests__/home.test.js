'use strict';

const homeTemplate = require('../home.hbs');

describe('Home page', () => {
	beforeAll(async () => {
		await homeTemplate({});
	});

	it('displays pageTitle', async () => {
		const headingElement = document.querySelector(
			'[data-test="page-main-heading"]'
		);

		expect(headingElement.textContent).toEqual('Hello world!');
	});
});
