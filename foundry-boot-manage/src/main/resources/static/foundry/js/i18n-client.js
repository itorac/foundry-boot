/**
 * 服务端 i18n 词典辅助：将模板内联脚本中的中文文案按当前语言翻译。
 * 词典由服务端按当前 Locale 注入到 window.__I18N_DICT__，未命中时返回原文。
 */
window.t = function (text) {
    var dict = window.__I18N_DICT__ || {};
    return (typeof text === 'string' && dict[text]) ? dict[text] : text;
};
