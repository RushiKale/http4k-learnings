'use strict';

var Handlebars = require('handlebars');

function asset(file, options) {
	var assets = this.assets;

	if (assets) {
		var isScript = file.endsWith('.js');
		var isStylesheet = file.endsWith('.css');

		if (isScript) {
			var currentScripts = this.scripts || [];
			var scriptName = file.split('.').slice(0, -1).join('.');

			var async = options.hash.async;
			var defer = options.hash.defer;

			var script = {
				file: assets[scriptName].js
			};

			if (async) {
				script.async = true;
			}

			if (defer) {
				script.defer = true;
			}

			this.scripts = currentScripts.concat([script]);
		} else if (isStylesheet) {
			var currentStylesheets = this.stylesheets || [];
			var stylesheetName = file.split('.').slice(0, -1).join('.');

			var enhanced = options.hash.enhanced;
			var stylesheet = {
				file: assets[stylesheetName].css
			};

			if (enhanced) {
				stylesheet.enhanced = true;
			}

			this.stylesheets = currentStylesheets.concat([stylesheet]);
		}
	}
	return '';
}

Handlebars.registerHelper('asset', asset);

module.exports = {asset};

