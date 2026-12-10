/**
 * @fileoverview Declaration for the halOP console module.
 *
 * @externs
 */

/**
 * halI18n namespace, set up by main.js before loading console.js. Exposes the locales for which a message catalog file
 * exists and a loader that dynamically imports a catalog by locale.
 * @const
 */
var halI18n = {};

/** @type {!Array<string>} */
halI18n.locales;

/**
 * @param {string} locale
 * @return {!Promise<!Object<string, string>>}
 */
halI18n.load = function (locale) {};
