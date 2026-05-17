'use strict';

const {axe} = require('../../../../tooling/jest-axe-helper');

const layout = require('../layout.hbs');

const redirectUrl = 'https://example.com';

describe('App default layout', () => {
	it('has skip link with a href of `#main-content` if `skipLinkHref` is not provided in view context', async () => {
		await layout({});

		const skipLink = document.querySelector('[data-test="skip-link"]');
		expect(skipLink.getAttribute('href')).toEqual('#main-content');
	});

	it('has skip link with the correct href if `skipLinkHref` is provided in view context', async () => {
		const context = {
			skipLinkHref: '#test-selector'
		};

		await layout(context);

		const skipLink = document.querySelector('[data-test="skip-link"]');
		expect(skipLink.getAttribute('href')).toEqual(context.skipLinkHref);
	});

	it('has no accessibility errors', async () => {
		let result;

		await layout({
			body: '<main>Main content</main>'
		});
		expect(document.body.innerHTML.length).not.toBe(0);

		result = await axe(document.body);
		expect(result).toHaveNoViolations();

		// This extra text refers to potential a11y violation of
		// https://dequeuniversity.com/rules/axe/4.0/meta-refresh
		//
		// Although since we have a 0s timeout should be fine as by
		// https://www.w3.org/TR/WCAG20-TECHS/H76.html
		await layout({
			body: '<main>Main content</main>',
			redirectUrl
		});
		expect(document.body.innerHTML.length).not.toBe(0);

		result = await axe(document.body);
		expect(result).toHaveNoViolations();
	});

	describe('Javascript scripts', () => {
		it('includes the `default-scripts` scripts by default', async () => {
			await layout({});
			expect(
				document.querySelector('[data-test="default-scripts"]')
			).not.toBe(null);
		});

		it('includes the custom scripts if given a `scripts` array', async () => {
			const scripts = [
				{
					file: 'custom-page-6789.js',
					async: true,
					defer: true
				},
				{
					file: 'main-12345.js',
					async: false,
					defer: false
				}
			];

			await layout({
				scripts
			});

			const customScriptsElement = document.querySelector(
				'[data-test="custom-scripts"]'
			);
			const customScriptsContent = customScriptsElement.innerHTML;

			expect(
				document.querySelector('[data-test="default-scripts"]')
			).toBe(null);
			expect(customScriptsElement).not.toBe(null);

			for (const script of scripts) {
				const {file, async, defer} = script;
				const regexString = `^.*${file}.*$${async ? '[^]^.*async = true.*$' : ''}${defer ? '[^]^.*defer = true.*$' : ''}`;
				const regex = new RegExp(regexString, 'gm');

				expect(regex.test(customScriptsContent)).toBe(true);
			}
		});
	});

	describe('CSS stylesheets', () => {
		it('includes default core and enhanced CSS stylesheets', async () => {
			const assets = {
				'main-core': {
					css: 'main-core-1234.css'
				},
				'main-enhanced': {
					css: 'main-enhanced-5678.css'
				}
			};
			const context = {
				assets
			};

			await layout(context);

			const defaultCoreStylesheet = document.querySelector(
				`link[href="/assets/${assets['main-core'].css}"]`
			);
			const defaultEnhancedStylesheet = document.querySelector(
				`link[href="/assets/${assets['main-enhanced'].css}"]`
			);

			expect(defaultCoreStylesheet).not.toBe(null);
			expect(defaultEnhancedStylesheet).not.toBe(null);
			expect(defaultEnhancedStylesheet.dataset.type).toEqual(
				'enhanced-stylesheet'
			);
		});

		it('includes custom core and enhanced CSS stylesheets', async () => {
			const stylesheets = [
				{
					file: 'main-core-6789.css',
					enhanced: false
				},
				{
					file: 'main-enhanced-12345.css',
					enhanced: true
				}
			];

			const context = {
				stylesheets
			};

			await layout(context);

			for (const stylesheet of stylesheets) {
				const {file, enhanced} = stylesheet;
				const customStylesheetElement = document.querySelector(
					`link[href="/assets/${file}"]`
				);
				expect(customStylesheetElement).not.toBe(null);

				if (enhanced) {
					expect(customStylesheetElement.dataset.type).toEqual(
						'enhanced-stylesheet'
					);
				}
			}
		});
	});
});
