/*!
 * Admin theme switcher
 * 两套主题：light（干净白天）/ dark（现有深色科技风），默认 light
 * 存储键：admin-theme，值：light | dark
 * 说明：脚本放在 <head> 内，提前设置 html[data-theme] 避免首屏闪烁
 */
(function () {
    'use strict';
    var KEY = 'admin-theme';
    var LIGHT = 'light';
    var DARK = 'dark';

    function normalize(v) {
        return v === DARK ? DARK : LIGHT;
    }

    function read() {
        try {
            return normalize(window.localStorage.getItem(KEY));
        } catch (e) {
            return LIGHT;
        }
    }

    function applyDoc(doc, theme) {
        if (!doc || !doc.documentElement) {
            return;
        }
        if (doc.documentElement.getAttribute('data-theme') !== theme) {
            doc.documentElement.setAttribute('data-theme', theme);
        }
    }

    function applyAll(theme) {
        var t = normalize(theme);
        applyDoc(document, t);
        // 同步同源 iframe（后台内容页均在 iframe 中）
        var frames = document.querySelectorAll('iframe');
        for (var i = 0; i < frames.length; i++) {
            try {
                var fd = frames[i].contentDocument;
                if (fd) {
                    applyDoc(fd, t);
                }
            } catch (e) {
                // 跨域 iframe 忽略
            }
        }
        updateButton(t);
    }

    function updateButton(theme) {
        var btn = document.getElementById('themeToggle');
        if (!btn) {
            return;
        }
        var isLight = normalize(theme) === LIGHT;
        var title = isLight ? '切换深色主题' : '切换浅色主题';
        btn.setAttribute('title', title);
        btn.setAttribute('aria-label', title);
        var icon = btn.querySelector('i');
        if (icon) {
            icon.className = isLight ? 'fa-solid fa-moon' : 'fa-solid fa-sun';
        }
    }

    function set(theme) {
        var t = normalize(theme);
        try {
            window.localStorage.setItem(KEY, t);
        } catch (e) {
            // 隐私模式下仅当前页生效
        }
        applyAll(t);
    }

    function toggle() {
        set(read() === LIGHT ? DARK : LIGHT);
    }

    // 1) 首屏渲染前立即应用当前主题
    applyDoc(document, read());

    // 2) DOM 就绪后同步 iframe 与按钮图标
    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', function () {
            applyAll(read());
        });
    } else {
        applyAll(read());
    }

    // 3) 其他标签页切换主题时同步
    window.addEventListener('storage', function (e) {
        if (e.key === KEY) {
            applyAll(normalize(e.newValue));
        }
    });

    window.AdminTheme = {
        key: KEY,
        get: read,
        set: set,
        toggle: toggle,
        apply: applyAll
    };
})();
