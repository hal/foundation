/**
 * @fileoverview Declaration for the UI module.
 *
 * @externs
 */

/**
 * marked namespace
 * @const
 */
var marked = {};

/**
 * @param {string} markdown
 * @param {MarkedOptions=} options
 * @return {string}
 */
marked.parse = function(markdown, options) {};

/**
 * @param {string} markdown
 * @param {MarkedOptions=} options
 * @return {string}
 */
marked.parseInline = function(markdown, options) {};

/**
 * Options for configuring the marked markdown parser.
 * @constructor
 */
function MarkedOptions() {}

/** @type {boolean} */
MarkedOptions.prototype.async;

/** @type {string} */
MarkedOptions.prototype.baseUrl;

/** @type {boolean} */
MarkedOptions.prototype.breaks;

/** @type {boolean} */
MarkedOptions.prototype.gfm;

/** @type {boolean} */
MarkedOptions.prototype.headerIds;

/** @type {string} */
MarkedOptions.prototype.headerPrefix;

/** @type {string} */
MarkedOptions.prototype.langPrefix;

/** @type {boolean} */
MarkedOptions.prototype.pedantic;

/** @type {boolean} */
MarkedOptions.prototype.silent;

/** @type {boolean} */
MarkedOptions.prototype.smartypants;
