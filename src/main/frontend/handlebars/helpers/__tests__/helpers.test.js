'use strict';

const {asset} = require('../helpers');

const assets = {
	foo: {
		js: 'foo-bar.js'
	},
	'foo-async': {
		js: 'foo-async-bar.js'
	},
	'foo-defer': {
		js: 'foo-defer-bar.js'
	},
	'foo-async-defer': {
		js: 'foo-async-defer-bar.js'
	},
	'bar-core': {
		css: 'bar-core-baz.css'
	},
	'bar-enhanced': {
		css: 'bar-enhanced-baz.css'
	}
};

describe('asset handlebars helper', () => {
	let context = {};
	let options = {};

	beforeEach(() => {
		context.assets = assets;
		options.hash = {};
		delete context.scripts;
		delete context.stylesheets;
	});

	describe('adds scripts to context if need be', () => {
		it('{{asset "foo.js"}}', () => {
			asset.call(context, 'foo.js', options);

			expect(context.scripts).toContainEqual({file: 'foo-bar.js'});
		});

		it('{{asset "foo-async.js" async="true"}}', () => {
			options.hash.async = true;
			asset.call(context, 'foo-async.js', options);

			expect(context.scripts).toContainEqual({file: 'foo-async-bar.js', async: true});
		});

		it('{{asset "foo-defer.js" defer="true"}}', () => {
			options.hash.defer = true;
			asset.call(context, 'foo-defer.js', options);

			expect(context.scripts).toContainEqual({file: 'foo-defer-bar.js', defer: true});
		});

		it('{{asset "foo-async-defer.js" async="true" defer="true"}}', () => {
			options.hash.async = true;
			options.hash.defer = true;
			asset.call(context, 'foo-async-defer.js', options);

			expect(context.scripts).toContainEqual({file: 'foo-async-defer-bar.js', async: true, defer: true});
		});

		it('{{asset "foo.js"}} + {{asset "foo-async.js" async="true"}}', () => {
			asset.call(context, 'foo.js', options);
			options.hash.async = true;
			asset.call(context, 'foo-async.js', options);
			options.hash.defer = true;
			asset.call(context, 'foo-defer.js', options);

			expect(context.scripts).toContainEqual({file: 'foo-bar.js'});
			expect(context.scripts).toContainEqual({file: 'foo-async-bar.js', async: true});
		});
	});

	describe('adds stylesheets to context if need be', () => {
		it('{{asset "bar-core.css"}}', () => {
			asset.call(context, 'bar-core.css', options);

			expect(context.stylesheets).toContainEqual({file: 'bar-core-baz.css'});
		});

		it('{{asset "bar-enhanced.css" enhanced="true"}}', () => {
			options.hash.enhanced = true;
			asset.call(context, 'bar-enhanced.css', options);

			expect(context.stylesheets).toContainEqual({file: 'bar-enhanced-baz.css', enhanced: true});
		});

		it('{{asset "bar-core.css"}} + {{asset "bar-enhanced.css" enhanced="true"}}', () => {
			asset.call(context, 'bar-core.css', options);
			options.hash.enhanced = true;
			asset.call(context, 'bar-enhanced.css', options);

			expect(context.stylesheets).toContainEqual({file: 'bar-core-baz.css'});
			expect(context.stylesheets).toContainEqual({file: 'bar-enhanced-baz.css', enhanced: true});
		});
	});
});

