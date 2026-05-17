'use strict';

const path = require('node:path');
const {readdirSync, statSync, readFileSync} = require('node:fs');

const handlebars = require('handlebars');

const ignoreList = new Set('__tests__', '__contexts__');

/**
 * Register all `.hbs` files from the given set of partial directories onto the
 * given `handlebars` environment.
 *
 * @param {object} handlebars environment
 * @param {object[]} partialsDirectories Directories to crawl to find `.hbs`
 * file that are supposed to be partials.
 */
function registerPartials(handlebars, partialsDirectories) {
	for (const partialsDirectory of partialsDirectories) {
		const partials = getAllFilesWithExtension(partialsDirectory, '.hbs');

		for (const partial of partials) {
			const {basename, content} = partial;

			handlebars.registerPartial(basename, content);
		}
	}
}

/**
 * Register all helpers from `.js` files of the given set of helpers directories
 * onto the given `handlebars` environment.
 *
 * @param {object} handlebars environment
 * @param {object[]} helpersDirectories Directories to crawl to find `.js`
 * files that are supposed to be helpers.
 */
function registerHelpers(handlebars, helpersDirectories) {
	for (const helpersDirectory of helpersDirectories) {
		const helpers = getAllFilesWithExtension(helpersDirectory, '.js');

		for (const helper of helpers) {
			const {filePath, basename} = helper;
			const helperModule = require(filePath);

			if (typeof helperModule === 'function') {
				handlebars.registerHelper(basename, helperModule);
			} else if (typeof helperModule === 'object') {
				for (const [helperName, helperFunction] of Object.entries(
					helperModule
				)) {
					/* eslint-disable-next-line max-depth */
					if (
						typeof helperName === 'string' &&
						typeof helperFunction === 'function'
					) {
						handlebars.registerHelper(helperModule);
					}
				}
			}
		}
	}
}

/**
 * Recursively get all the files from the given directory with the given
 * extension.
 *
 * @param {string} directory Path of current directory being crawled.
 * @param {string} extension Extension of files being collected.
 * @param {string[]} [files] List of files from the current directory being crawled.
 * @param {object[]} [result] List of object that holds collected files
 * `filePath`, `basename` and `content`.
 *
 * @returns {object[]} List of object that holds recursively collected files
 * `filePath`, `basename` and `content`.
 */
function getAllFilesWithExtension(directory, extension, files, result) {
	files = files || readdirSync(directory);
	result = result || [];
	const regex = new RegExp(`\\${extension}$`);

	for (const file of files) {
		if (ignoreList.has(file)) {
			continue;
		}

		const filePath = path.join(directory, file);
		if (statSync(filePath).isDirectory()) {
			try {
				result = getAllFilesWithExtension(
					filePath,
					extension,
					readdirSync(filePath),
					result
				);
			} catch {
				continue;
			}
		} else if (regex.test(filePath)) {
			try {
				const basename = path.basename(filePath, extension);
				const content = readFileSync(filePath, 'utf8');

				result.push({filePath, basename, content});
			} catch (error) {
				console.error(error);
			}
		}
	}

	return result;
}
/* The HandlebarsEnvironment module that exposes its `init()` function which in
 * turns return the `handlebars` environment configured with collected partials
 * and helpers */
const HandlebarsEnvironment = (function () {
	function init(options) {
		const {partialsDirectories, helpersDirectories} = options;

		if (
			Array.isArray(partialsDirectories) &&
			partialsDirectories.length > 0
		) {
			registerPartials(handlebars, partialsDirectories);
		}

		if (
			Array.isArray(helpersDirectories) &&
			helpersDirectories.length > 0
		) {
			// Note: registering the helper inside of the helper file is not sufficient, and
			// it needs to be explicitly registered here
			registerHelpers(handlebars, helpersDirectories);
		}

		return handlebars;
	}

	return {
		init
	};
})();

module.exports = HandlebarsEnvironment;
