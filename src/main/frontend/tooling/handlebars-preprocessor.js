'use strict';

module.exports = {
	process(source) {
		return {
			code: `
				const path = require('node:path');
				const packageJsonDirectory = process.env.npm_config_local_prefix;

				const {renderTemplate} = require(path.resolve(packageJsonDirectory, './tooling/test-utils.js'));

				module.exports = renderTemplate(\`${source}\`);
			`
		};
	}
};
