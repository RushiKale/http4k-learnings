'use strict';

const path = require('node:path');

const HandlebarsEnvironment = require('./handlebars-environment');
const {axe} = require('./jest-axe-helper');

const handlebars = HandlebarsEnvironment.init({
	partialsDirectories: [path.resolve(__dirname, '../handlebars/templates')],
	helpersDirectories: [path.resolve(__dirname, '../handlebars/helpers')]
});

const blockPartialRegex = /@partial-block/;
// Either includes the `layout` partial or <html> tag.
const fullDocumentRequirementRegex =
	/{{#> layout[^]*.*{{\/layout}}|<html[^]*.*<\/html>/;

function renderTemplate(templateSource) {
	let renderedTemplate = '';
	const template = handlebars.compile(templateSource);

	const hasBlockPartial = blockPartialRegex.test(templateSource);
	const requiresFullDocumentElement =
		fullDocumentRequirementRegex.test(templateSource);

	return function (context = {}, partialBlock = 'test') {
		renderedTemplate = hasBlockPartial ?
			template(context, {
				data: {
					'partial-block': partialBlock
				}
			}) :
			(renderedTemplate = template(context));

		if (requiresFullDocumentElement) {
			document.write(renderedTemplate);
			document.close();
		} else {
			document.body.innerHTML = renderedTemplate;
		}
	};
}

/**
 * Constructs a `it` a.k.a `test` Jest assertion that aims at running
 * accessibility checks, using Axe, after a given template was rendered with
 * a given context. Moreover it takes an optional set of rules to configure the
 * accessibility checks.
 *
 * @param {string} testLabel Label use for the `it` function call.
 * @param {object} template Executable compiled Handlebars template that will
 * be excecuted with the given `context`.
 * @param {object} context View model used to render the given template.
 * @param {object} rules Axe accessibility rules configuration (see:
 * https://github.com/dequelabs/axe-core/blob/develop/doc/rule-descriptions.md)
 */
const scanForAccessibilityIssues = (
	testLabel,
	template,
	context,
	rules = {}
) => {
	if (!testLabel || !context) {
		return;
	}

	it(`${testLabel}`, async () => {
		await template(context);

		const result = await axe(document.body, {
			rules: {
				// This has to be for the time of the A/B test.
				// Issue: Although the second landmark is with display:
				// none; this rule is picked up and fails the test.
				// Beyond the test, there will be only one landmark per
				// section and therefore the below setting will need to go.
				'landmark-unique': {enabled: false},
				...rules
			}
		});

		expect(document.body.innerHTML.length).not.toBe(0);

		expect(result).toHaveNoViolations();
	});
};

// As this is not a test file contrarily as eslint pretend, disabling it
// eslint-disable-next-line
module.exports = {
	renderTemplate,
	scanForAccessibilityIssues
};
