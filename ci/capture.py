"""Walk through the app on an emulator and take screenshots (CI only).

Drives the UI with `adb shell uiautomator dump` + `input tap`, finding views by resource-id or text.
A missing view is logged and the walk carries on, so one bad step never loses the other screenshots.
Usage: python3 ci/capture.py OUT_DIR
"""
import os
import re
import subprocess
import sys
import time

PKG = 'uae.synergia.delivery_techsys'
OUT = sys.argv[1] if len(sys.argv) > 1 else 'shots'
os.makedirs(OUT, exist_ok=True)
LOG = []


def adb(*args, check=False):
    r = subprocess.run(['adb', *args], capture_output=True)
    return r.stdout


def sh(cmd):
    return adb('shell', cmd).decode(errors='ignore')


def dump():
    for _ in range(3):
        sh('uiautomator dump /sdcard/ui.xml >/dev/null 2>&1')
        xml = sh('cat /sdcard/ui.xml')
        if '<hierarchy' in xml:
            return xml
        time.sleep(1)
    return ''


NODE = re.compile(r'<node [^>]*>')


def find(rid=None, text=None, contains=None, xml=None):
    xml = xml or dump()
    for node in NODE.findall(xml):
        if rid and f'resource-id="{PKG}:id/{rid}"' not in node:
            continue
        t = re.search(r' text="([^"]*)"', node)
        t = t.group(1) if t else ''
        if text is not None and t.strip().lower() != text.lower():
            continue
        if contains is not None and contains.lower() not in t.lower():
            continue
        b = re.search(r'bounds="\[(\d+),(\d+)\]\[(\d+),(\d+)\]"', node)
        if b:
            x1, y1, x2, y2 = map(int, b.groups())
            if x2 > x1 and y2 > y1:
                return (x1 + x2) // 2, (y1 + y2) // 2
    return None


def tap(rid=None, text=None, contains=None, wait=2.5, tries=4):
    for _ in range(tries):
        p = find(rid, text, contains)
        if p:
            sh(f'input tap {p[0]} {p[1]}')
            time.sleep(wait)
            return True
        time.sleep(1.5)
    LOG.append(f'not found: id={rid} text={text} contains={contains}')
    print(LOG[-1])
    return False


def type_into(rid, value):
    if tap(rid, wait=0.5):
        sh('input keyevent KEYCODE_MOVE_END')
        for _ in range(30):
            sh('input keyevent KEYCODE_DEL')
        sh(f"input text '{value}'")
        time.sleep(0.5)


def back(wait=2):
    sh('input keyevent KEYCODE_BACK')
    time.sleep(wait)


def hide_keyboard():
    if 'mInputShown=true' in sh('dumpsys input_method | grep mInputShown'):
        back(1)


def allow_dialogs():
    # runtime permission / location prompts that -g did not cover
    for label in ('While using the app', 'Allow', 'ALLOW', 'Only this time', 'OK'):
        p = find(text=label)
        if p:
            sh(f'input tap {p[0]} {p[1]}')
            time.sleep(1)


def shot(name):
    allow_dialogs()
    time.sleep(1)
    png = adb('exec-out', 'screencap', '-p')
    with open(os.path.join(OUT, f'{name}.png'), 'wb') as f:
        f.write(png)
    with open(os.path.join(OUT, f'{name}.xml'), 'w') as f:
        f.write(dump())
    print('shot', name, len(png))


def main():
    sh('input keyevent KEYCODE_WAKEUP')
    sh('wm dismiss-keyguard')
    sh(f'monkey -p {PKG} -c android.intent.category.LAUNCHER 1')
    for i in range(20):
        time.sleep(3)
        allow_dialogs()
        act = sh('dumpsys activity activities | grep -E "mResumedActivity|topResumedActivity"').strip()
        LOG.append(f'{i}: {act}')
        if 'SplashActivity' not in act and act:
            break
    shot('01_login')

    type_into('etUsername', 'E015')
    type_into('etPassword', 'demo1234')
    hide_keyboard()
    shot('02_login_filled')
    tap('btnLogin', wait=6)
    allow_dialogs()
    time.sleep(3)
    shot('03_dashboard')
    sh('input swipe 540 1600 540 600 400')
    time.sleep(1.5)
    shot('04_dashboard_scrolled')
    sh('input swipe 540 600 540 1600 400')
    time.sleep(1)

    def home():
        for _ in range(6):
            act = sh('dumpsys activity activities | grep -E "mResumedActivity"')
            if 'MainDashboardActivity' in act:
                return
            if PKG not in act:
                sh(f'monkey -p {PKG} -c android.intent.category.LAUNCHER 1')
                time.sleep(8)
                continue
            back()

    def go(rid):
        home()
        sh('input swipe 540 700 540 1700 300')
        time.sleep(1)
        for _ in range(3):
            if find(rid):
                return tap(rid, wait=4)
            sh('input swipe 540 1700 540 900 400')
            time.sleep(1.5)
        ok = tap(rid, wait=4)
        if not ok:
            LOG.append('dump len %d act %s' % (len(dump()), sh('dumpsys activity activities | grep mResumedActivity').strip()))
            shot('fail_' + rid)
        return ok

    if go('all_pending'):
        shot('05_delivery_list')
        if tap('inv_number', wait=4):
            shot('06_delivery_detail')
            sh('input swipe 540 1800 540 500 400')
            time.sleep(1.5)
            shot('07_delivery_detail_expanded')
    if go('all_overdue_delivery'):
        shot('08_overdue_list')
    if go('all_delivered'):
        shot('09_delivered_list')
    if go('all_col_pending'):
        shot('10_collection_list')
        if tap('customer_name', wait=4):
            shot('11_collection_detail')
            if tap('collect', wait=4):
                shot('12_collect_form')
    if go('all_pending'):
        if tap(contains='INV/2026/5001', wait=4):
            if tap('state', wait=4):
                shot('13_pick_dialog')
                tap(text='Yes', wait=4) or tap(text='YES', wait=4) or tap(text='OK', wait=4)
                shot('14_after_pick')
                if tap('state', wait=4):
                    shot('15_deliver_form')

    with open(os.path.join(OUT, 'capture.log'), 'w') as f:
        f.write('\n'.join(LOG) + '\n')


if __name__ == '__main__':
    main()
