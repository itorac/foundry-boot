#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""旧后台页面巡检（Phase 0 回归基线）。

仅使用 Python 标准库，无需安装第三方依赖。

用法（先启动服务；自动化登录需要关闭验证码）：
    python scripts/regression/page_crawl.py --base-url http://127.0.0.1:18082
    python scripts/regression/page_crawl.py --base-url http://127.0.0.1:18082 --with-cms --portal
    python scripts/regression/page_crawl.py --base-url http://127.0.0.1:18084 --with-cms

参数说明：
  --with-cms  追加内容管理（CMS）页面检查（bastion / foundry 有 CMS 模块时使用）
  --portal    追加前台官网页面检查（bastion / foundry 使用）

每个页面校验：HTTP 200、响应为 HTML、未被重定向到登录页。
"""
import argparse
import http.cookiejar
import sys
import urllib.error
import urllib.parse
import urllib.request

if hasattr(sys.stdout, 'reconfigure'):
    sys.stdout.reconfigure(encoding='utf-8', errors='replace')

COMMON_PAGES = [
    '/manage/index',
    '/manage/system/main',
    '/manage/system/user',
    '/manage/system/role',
    '/manage/system/menu',
    '/manage/system/dept',
    '/manage/system/config',
    '/manage/system/dict',
    '/manage/system/dict/data',
    '/manage/system/notice',
    '/manage/system/loginPage',
    '/manage/system/user/profile',
    '/manage/monitor/server',
    '/manage/monitor/online',
    '/manage/monitor/operlog',
    '/manage/monitor/logininfor',
    '/manage/monitor/cache',
]

CMS_PAGES = [
    '/manage/cms/product',
    '/manage/cms/productCategory',
    '/manage/cms/news',
    '/manage/cms/newsCategory',
    '/manage/cms/notice',
    '/manage/cms/nav',
    '/manage/cms/link/friend',
    '/manage/cms/portal',
    '/manage/cms/inquiry',
    '/manage/cms/visit',
]

PORTAL_PAGES = [
    '/',
    '/products',
    '/news',
    '/about',
    '/inquiry',
]


def new_opener():
    jar = http.cookiejar.CookieJar()
    return urllib.request.build_opener(urllib.request.HTTPCookieProcessor(jar))


def call(opener, method, url, data=None, headers=None, timeout=30):
    headers = dict(headers or {})
    body = None
    if data is not None:
        body = urllib.parse.urlencode(data).encode()
        headers.setdefault('Content-Type', 'application/x-www-form-urlencoded')
    request = urllib.request.Request(url, data=body, method=method, headers=headers)
    try:
        with opener.open(request, timeout=timeout) as resp:
            return resp.status, resp.geturl(), resp.read().decode('utf-8', 'replace')
    except urllib.error.HTTPError as e:
        return e.code, getattr(e, 'url', url), e.read().decode('utf-8', 'replace')


def check_page(opener, base, path, timeout, results, expect_login=False):
    status, final_url, body = call(opener, 'GET', base + path, timeout=timeout)
    lower = body.lower()
    ok = status == 200 and '<html' in lower
    detail = 'status=%s' % status
    if not expect_login:
        if 'id="signupform"' in lower or '/manage/login' in final_url:
            ok = False
            detail = 'redirected to login (%s)' % final_url
        elif 'error/500' in lower or '系统异常' in body and 'error' in lower:
            ok = False
            detail = 'error page'
    results.append((path, ok, detail))
    print(('%s %s' % ('PASS' if ok else 'FAIL', path)) + ('' if ok else ' | ' + detail))


def main():
    parser = argparse.ArgumentParser(description='旧后台页面巡检（Phase 0 回归基线）')
    parser.add_argument('--base-url', default='http://127.0.0.1:18082', help='服务地址，如 http://127.0.0.1:18082')
    parser.add_argument('--username', default='admin', help='登录账号（默认 admin）')
    parser.add_argument('--password', default='123456', help='登录密码（默认 123456）')
    parser.add_argument('--with-cms', action='store_true', help='追加 CMS 页面')
    parser.add_argument('--portal', action='store_true', help='追加前台官网页面')
    parser.add_argument('--timeout', type=int, default=30, help='单次请求超时秒数')
    args = parser.parse_args()

    base = args.base_url.rstrip('/')
    opener = new_opener()
    results = []

    status, _, body = call(opener, 'GET', base + '/manage/login', timeout=args.timeout)
    print(('%s %s' % ('PASS' if status == 200 else 'FAIL', '/manage/login')) + ('' if status == 200 else ' | status=%s' % status))

    status, _, body = call(opener, 'POST', base + '/manage/login',
                           {'username': args.username, 'password': args.password, 'validateCode': '', 'rememberMe': False},
                           timeout=args.timeout)
    if 'code' not in body or '"code":0' not in body.replace(' ', ''):
        print('登录失败，无法继续巡检：status=%s body=%s' % (status, body[:200]))
        print('请确认服务已启动、账号密码正确；若启用了验证码，请按 README 使用关闭验证码的方式启动服务后再运行。')
        return 2

    pages = list(COMMON_PAGES)
    if args.with_cms:
        pages += CMS_PAGES

    print('--- admin pages (%d) ---' % len(pages))
    for path in pages:
        check_page(opener, base, path, args.timeout, results)

    if args.portal:
        print('--- portal pages (%d) ---' % len(PORTAL_PAGES))
        for path in PORTAL_PAGES:
            check_page(opener, base, path, args.timeout, results, expect_login=True)

    passed = sum(1 for _, ok, _ in results if ok)
    total = len(results)
    print('\nSUMMARY: %d/%d passed (%s)' % (passed, total, base))
    return 0 if passed == total else 1


if __name__ == '__main__':
    sys.exit(main())
