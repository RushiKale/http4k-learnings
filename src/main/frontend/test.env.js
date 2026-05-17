/* eslint-disable unicorn/prevent-abbreviations */
'use strict';

process.env.RP_USER_SERVICE_BACKEND = 'http://backend';
process.env.BACKEND = 'http://backend';
process.env.BANDIERA_URL = 'http://backend';
process.env.CUSTOMER_SERVICE_EMAIL = 'onlineservice@springernature.com';
process.env.EDITORIAL_DASHBOARD_URL = 'https://editorial-staging.snpaas.private.springernature.com/';
process.env.IDP_API_URL = 'http://backend';
process.env.IDP_CLIENT_TOKEN = 'idp-client-token';
process.env.IDP_CLIENT_USERNAME = 'idp-client-username';
process.env.IDP_TOKEN_GRANT_TYPE = 'https://local-idp.springernature.com/grants/session_cookie_as_authorization_code';
process.env.INDIVIDUAL_SERVICE_BACKEND = 'http://backend';
process.env.MAGPIE_BACKEND = 'http://backend';
process.env.RECOMMENDATIONS_SERVICE_DEPLOYED_HOST = 'http://backend';
process.env.MY_ACCOUNT_PAGE_URL = 'https://my-profile-qa.springernature.com';
process.env.NODE_ENV = 'test';
process.env.GA_API_SECRET = 'gaApiSecret';
process.env.GA_MEASUREMENT_ID = 'gaMeasurementId';
process.env.SUBMISSION_MANAGER_URL = 'https://monk-swan-staging.snpaas.private.nature.com';
process.env.SNAPP_SERVICE_URL = 'https://submission-staging.snpaas.private.springernature.com';
process.env.SUBMISSION_SERVICE_BACKEND = 'https://anura-submission-web-bff-staging.snpaas.private.nature.com/internal';

// Helpful when debugging while create tests with nock
// process.env.DEBUG = 'nock.scope:backend';
// eslint-disable-next-line unicorn/numeric-separators-style
jest.setTimeout.Timeout = 10000;
