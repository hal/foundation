/**
 * @fileoverview Declaration for the i18n module.
 *
 * @externs
 */

/**
 * @constructor
 * @param {string} message
 * @param {string=} locales
 * @param {Object=} formats
 * @param {Object=} options
 */
function IntlMessageFormat(message, locales, formats, options) {}

/**
 * @param {Object=} values
 * @return {string}
 */
IntlMessageFormat.prototype.format = function(values) {};
