'use strict';

const {toHaveNoViolations} = require('jest-axe');

expect.extend(toHaveNoViolations);

// eslint-disable-next-line unicorn/numeric-separators-style
jest.setTimeout(10000);
