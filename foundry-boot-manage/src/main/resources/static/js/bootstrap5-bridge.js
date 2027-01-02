/*!
 * Bootstrap 3 → Bootstrap 5.3.9 API Bridge
 * 1) 将遗留 data-* 属性映射为 data-bs-*，交由 Bootstrap 5 原生组件处理
 * 2) 为 jQuery 恢复 $.fn.modal/tab/collapse/dropdown/tooltip/... 代理方法
 * 加载顺序：jquery.min.js → bootstrap.min.js(5.x bundle) → bootstrap5-bridge.js
 */
(function (window, document) {
  'use strict';
  var $ = window.jQuery;
  var bs = window.bootstrap;
  if (!$ || !bs) return;

  var ATTR_MAP = {
    'data-toggle': 'data-bs-toggle',
    'data-dismiss': 'data-bs-dismiss',
    'data-target': 'data-bs-target',
    'data-parent': 'data-bs-parent',
    'data-placement': 'data-bs-placement',
    'data-container': 'data-bs-container',
    'data-backdrop': 'data-bs-backdrop',
    'data-keyboard': 'data-bs-keyboard',
    'data-delay': 'data-bs-delay',
    'data-trigger': 'data-bs-trigger',
    'data-offset': 'data-bs-offset',
    'data-spy': 'data-bs-spy',
    'data-autoclose': 'data-bs-auto-close'
  };
  var ATTRS = Object.keys(ATTR_MAP);

  function patchAttributes(root) {
    var nodes = [].slice.call((root || document).querySelectorAll('*'));
    if (root && root.nodeType === 1) nodes.unshift(root);
    for (var i = 0; i < nodes.length; i++) {
      var el = nodes[i];
      for (var j = 0; j < ATTRS.length; j++) {
        var from = ATTRS[j], to = ATTR_MAP[from];
        if (el.hasAttribute(from) && !el.hasAttribute(to)) {
          el.setAttribute(to, el.getAttribute(from));
        }
      }
      // BS3 的 data-spy="scroll" 需要 BS5 的 data-bs-spy 与 scroll-margin
      if (el.getAttribute('data-bs-spy') === 'scroll' && !el.hasAttribute('tabindex')) {
        el.setAttribute('tabindex', '0');
      }
    }
  }

  var METHOD_MAP = {
    show: 'show', hide: 'hide', toggle: 'toggle', dispose: 'dispose',
    destroy: 'dispose', close: 'hide', update: 'update', refresh: 'update'
  };

  var COMPONENTS = ['Modal', 'Tab', 'Collapse', 'Dropdown', 'Tooltip', 'Popover', 'Alert', 'Carousel', 'Offcanvas', 'ScrollSpy'];
  COMPONENTS.forEach(function (Name) {
    var Ctor = bs[Name];
    if (!Ctor) return;
    var plugin = Name.charAt(0).toLowerCase() + Name.slice(1);
    if (Name === 'ScrollSpy') plugin = 'scrollspy';
    if (typeof $.fn[plugin] === 'function') return; // 保留已有实现
    $.fn[plugin] = function (option) {
      var args = [].slice.call(arguments, 1);
      return this.each(function () {
        var el = this;
        patchAttributes(el);
        var inst;
        try {
          inst = Ctor.getInstance(el) || Ctor.getOrCreateInstance(el, typeof option === 'object' ? option : undefined);
        } catch (e) {
          return;
        }
        if (typeof option === 'string') {
          var m = METHOD_MAP[option] || option;
          if (typeof inst[m] === 'function') {
            var result = inst[m].apply(inst, args);
            if (option === 'show' || option === 'hide') {
              $(el).trigger('shown.bs.' + plugin.toLowerCase());
            }
            return result;
          }
        }
      });
    };
    $.fn[plugin].Constructor = Ctor;
    $.fn[plugin].noConflict = function () {
      $.fn[plugin] = Ctor;
      return this;
    };
  });

  // bootstrap-table 1.28 不再暴露全局 TABLE_EVENTS，补回兼容常量供遗留 UI JS 使用
  window.TABLE_EVENTS = window.TABLE_EVENTS ||
    'all.bs.table click-cell.bs.table dbl-click-cell.bs.table click-row.bs.table dbl-click-row.bs.table ' +
    'sort.bs.table check.bs.table uncheck.bs.table onUncheck check-all.bs.table uncheck-all.bs.table ' +
    'check-some.bs.table uncheck-some.bs.table load-success.bs.table load-error.bs.table ' +
    'column-switch.bs.table page-change.bs.table search.bs.table toggle.bs.table show-search.bs.table ' +
    'expand-row.bs.table collapse-row.bs.table refresh-options.bs.table reset-view.bs.table refresh.bs.table';

  // 兼容 BS3 的 $.fn.button('reset') / $.fn.button('loading')
  if (typeof $.fn.button !== 'function') {
    $.fn.button = function (state) {
      return this.each(function () {
        var $el = $(this);
        if (state === 'loading') {
          $el.prop('disabled', true).data('bs3-text', $el.html()).text('处理中...');
        } else if (state === 'reset' && $el.data('bs3-text') !== undefined) {
          $el.prop('disabled', false).html($el.data('bs3-text')).removeData('bs3-text');
        }
      });
    };
  }

  // bootstrap-table 1.28 在 bootstrap5 主题下默认使用 Bootstrap Icons（bi-*）渲染工具栏按钮，
  // 而项目整体使用 Font Awesome 6，未加载 bootstrap-icons 字体，按钮会显示为空白方块。
  // 这里统一改为 FA6 图标，函数幂等，可在任何时机重复调用。
  var FA_TABLE_ICONS = {
    paginationSwitchDown: 'fa-square-caret-down',
    paginationSwitchUp: 'fa-square-caret-up',
    refresh: 'fa-rotate-right',
    toggleOff: 'fa-list',
    toggleOn: 'fa-table-cells-large',
    columns: 'fa-table-list',
    detailOpen: 'fa-plus',
    detailClose: 'fa-minus',
    fullscreen: 'fa-expand',
    search: 'fa-magnifying-glass',
    clearSearch: 'fa-trash',
    sort: 'fa-sort'
  };
  function patchTableIcons() {
    var bt = $.fn.bootstrapTable;
    if (!bt || !bt.defaults) return;
    bt.defaults.iconsPrefix = 'fa-solid';
    bt.defaults.icons = $.extend({}, bt.defaults.icons, FA_TABLE_ICONS);
  }
  patchTableIcons();

  function init() { patchTableIcons(); patchAttributes(document); }
  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }
  // 动态注入的 iframe / layer 弹窗内容
  $(document).on('ajaxComplete ready', function () { init(); });
  window.__BS3_BS5_BRIDGE_VERSION__ = '1.2.0';
})(window, document);
