#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""前后端分离预留接口回归冒烟（Phase 1 + 旧接口回归）。

仅使用 Python 标准库（Python 3.6+），无需安装第三方依赖。

用法（先启动服务；自动化登录需要关闭验证码）：
    python scripts/regression/api_smoke.py --base-url http://127.0.0.1:18082
    python scripts/regression/api_smoke.py --base-url http://127.0.0.1:18082 --username admin --password 123456

关闭验证码启动示例：
    bastion 系：BASTION_CAPTCHA_ENABLED=false java -jar ...
    foundry 系：java -jar ... --shiro.user.captchaEnabled=false

检查内容：
  1. 匿名访问 /manage/api/auth/info -> HTTP 401 JSON（旧页面 /manage/index -> 302 跳登录页）
  2. 登录页 200（含 ?redirect= 参数）
  3. POST /manage/login -> code 0
  4. 登录后 /manage/api/auth/info、auth/csrf、menu/routers、dict/{type}、dict/batch
  5. 未知 /manage/api/** -> 404 JSON
  6. POST /manage/api/** 未带 CSRF 的拒绝行为（自动探测：403 表示开启 CSRF，404 表示当前未开启）
  7. 带 X-CSRF-Token 的 POST 通过过滤器（落到 404 JSON 兜底）
  8. 旧后台页面 /manage/system/user 仍 200，旧 JSON 接口 /manage/system/user/list 仍返回 rows
"""
import argparse
import http.cookiejar
import json
import sys
import urllib.error
import urllib.parse
import urllib.request

if hasattr(sys.stdout, 'reconfigure'):
    sys.stdout.reconfigure(encoding='utf-8', errors='replace')


class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        return None


def new_opener(follow=True):
    jar = http.cookiejar.CookieJar()
    handlers = [urllib.request.HTTPCookieProcessor(jar)]
    if not follow:
        handlers.append(NoRedirect())
    return urllib.request.build_opener(*handlers)


def call(opener, method, url, data=None, headers=None, timeout=30):
    headers = dict(headers or {})
    body = None
    if data is not None:
        body = urllib.parse.urlencode(data).encode()
        headers.setdefault('Content-Type', 'application/x-www-form-urlencoded')
    request = urllib.request.Request(url, data=body, method=method, headers=headers)
    try:
        with opener.open(request, timeout=timeout) as resp:
            return resp.status, resp.read().decode('utf-8', 'replace')
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode('utf-8', 'replace')


def as_json(text):
    try:
        return json.loads(text)
    except Exception:
        return None


class Checker:
    def __init__(self):
        self.results = []

    def check(self, name, cond, detail=''):
        ok = bool(cond)
        self.results.append((name, ok))
        line = ('PASS ' if ok else 'FAIL ') + name
        if not ok and detail:
            line += ' | ' + str(detail).replace('\n', ' ')[:240]
        print(line)


def main():
    parser = argparse.ArgumentParser(description='前后端分离预留接口回归冒烟')
    parser.add_argument('--base-url', default='http://127.0.0.1:18082', help='服务地址，如 http://127.0.0.1:18082')
    parser.add_argument('--username', default='admin', help='登录账号（默认 admin）')
    parser.add_argument('--password', default='123456', help='登录密码（默认 123456）')
    parser.add_argument('--timeout', type=int, default=30, help='单次请求超时秒数')
    args = parser.parse_args()

    base = args.base_url.rstrip('/')
    c = Checker()

    anon = new_opener(follow=False)
    ck = lambda *a, **k: None  # noqa: E731

    status, body = call(anon, 'GET', base + '/manage/api/auth/info', timeout=args.timeout)
    j = as_json(body) or {}
    c.check('anon GET /manage/api/auth/info -> 401 JSON', status == 401 and j.get('code') == 401, '%s %s' % (status, body[:160]))

    status, body = call(anon, 'GET', base + '/manage/index', timeout=args.timeout)
    c.check('anon GET /manage/index -> 302 redirect to login', status in (301, 302), status)

    status, body = call(anon, 'GET', base + '/manage/login?redirect=/ui/dashboard', timeout=args.timeout)
    c.check('GET /manage/login?redirect= -> 200 html', status == 200 and '<html' in body.lower(), status)

    status, body = call(anon, 'POST', base + '/manage/login',
                        {'username': args.username, 'password': args.password, 'validateCode': '', 'rememberMe': False},
                        timeout=args.timeout)
    j = as_json(body) or {}
    if not (status == 200 and j.get('code') == 0):
        print('登录失败，无法继续：status=%s body=%s' % (status, body[:200]))
        print('请确认服务已启动、账号密码正确；若启用了验证码，请按 README 使用关闭验证码的方式启动服务后再运行。')
        return 2
    c.check('POST /manage/login -> code 0', True)

    status, body = call(anon, 'GET', base + '/manage/api/auth/info', timeout=args.timeout)
    j = as_json(body) or {}
    d = j.get('data') or {}
    user = d.get('user') or {}
    c.check('auth/info -> code 0 & user', status == 200 and j.get('code') == 0 and user.get('loginName') == args.username,
            '%s %s' % (status, body[:200]))
    c.check('auth/info -> permissions/roles/config',
            isinstance(d.get('permissions'), list) and isinstance(d.get('roles'), list)
            and isinstance(d.get('config'), dict) and d.get('config', {}).get('title') is not None,
            str(d)[:200])

    status, body = call(anon, 'GET', base + '/manage/api/auth/csrf', timeout=args.timeout)
    j = as_json(body) or {}
    token = (j.get('data') or {}).get('token')
    c.check('auth/csrf -> token', status == 200 and j.get('code') == 0 and bool(token), '%s %s' % (status, body[:160]))

    status, body = call(anon, 'GET', base + '/manage/api/menu/routers', timeout=args.timeout)
    j = as_json(body) or {}
    menus = j.get('data')
    c.check('menu/routers -> code 0 & non-empty list',
            status == 200 and j.get('code') == 0 and isinstance(menus, list) and len(menus) > 0, '%s %s' % (status, body[:160]))

    status, body = call(anon, 'GET', base + '/manage/api/dict/sys_normal_disable', timeout=args.timeout)
    j = as_json(body) or {}
    c.check('dict/{type} -> code 0 & list', status == 200 and j.get('code') == 0 and isinstance(j.get('data'), list),
            '%s %s' % (status, body[:160]))

    status, body = call(anon, 'GET', base + '/manage/api/dict/batch?types=sys_normal_disable,sys_yes_no', timeout=args.timeout)
    j = as_json(body) or {}
    dd = j.get('data')
    c.check('dict/batch -> map with requested keys',
            status == 200 and j.get('code') == 0 and isinstance(dd, dict)
            and 'sys_normal_disable' in dd and 'sys_yes_no' in dd, '%s %s' % (status, body[:160]))

    status, body = call(anon, 'GET', base + '/manage/api/not-exist', timeout=args.timeout)
    j = as_json(body) or {}
    c.check('GET unknown /manage/api/* -> 404 JSON', status == 404 and j.get('code') == 404, '%s %s' % (status, body[:160]))

    # 自动探测当前是否启用 CSRF 校验
    status, body = call(anon, 'POST', base + '/manage/api/probe', {'probe': '1'}, timeout=args.timeout)
    j = as_json(body) or {}
    if status == 403 and j.get('code') == 403:
        c.check('POST /manage/api/* without CSRF -> 403 JSON (CSRF enforced)', True)
    elif status == 404 and j.get('code') == 404:
        c.check('POST /manage/api/* without CSRF -> 404 JSON (CSRF disabled in config)', True)
    else:
        c.check('POST /manage/api/* without CSRF -> 403/404 JSON', False, '%s %s' % (status, body[:160]))

    status, body = call(anon, 'POST', base + '/manage/api/probe', {'probe': '1'},
                        headers={'X-CSRF-Token': token or ''}, timeout=args.timeout)
    j = as_json(body) or {}
    c.check('POST /manage/api/* with X-CSRF-Token -> 404 JSON (passed CSRF filter)',
            status == 404 and j.get('code') == 404, '%s %s' % (status, body[:160]))

    status, body = call(anon, 'GET', base + '/manage/system/user', timeout=args.timeout)
    c.check('old page GET /manage/system/user -> 200 html', status == 200 and '<html' in body.lower(), status)

    status, body = call(anon, 'POST', base + '/manage/system/user/list', {'pageNum': 1, 'pageSize': 10},
                        headers={'X-CSRF-Token': token or ''}, timeout=args.timeout)
    j = as_json(body) or {}
    c.check('old JSON POST /manage/system/user/list -> code 0 & rows',
            status == 200 and j.get('code') == 0 and isinstance(j.get('rows'), list), '%s %s' % (status, body[:200]))

    passed = sum(1 for _, ok in c.results if ok)
    total = len(c.results)
    print('\nSUMMARY: %d/%d passed (%s)' % (passed, total, base))
    return 0 if passed == total else 1


if __name__ == '__main__':
    sys.exit(main())
