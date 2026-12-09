"""Tiny stand-in for the Odoo driver API (driver_delivery module), for UI screenshots in CI.

Serves /api/driver/v1/... with sample deliveries and collections. Not used in production.
Run: python3 ci/mock_odoo.py 8000
"""
import json
import re
import sys
from datetime import datetime, timedelta, timezone
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qs, urlparse

NOW = datetime.now(timezone.utc).replace(microsecond=0)
TODAY = NOW.date()


def iso(dt):
    return dt.strftime('%Y-%m-%dT%H:%M:%SZ') if dt else None


def day(offset):
    return (TODAY + timedelta(days=offset)).isoformat()


DRIVER = {'id': 7, 'name': 'Ashraf Paremmal Mohammed', 'login': 'E015'}


def line(code, name, qty, unit):
    return {'product_code': code, 'product': f'[{code}] {name}', 'description': name, 'quantity': qty,
            'uom': 'Units', 'serial_numbers': None, 'unit_price': unit, 'amount': round(unit * qty, 2)}


def job(id, type, state, ref, inv, customer, code, mobile, total, due, lines, offset=0, collect=0.0,
        method=None, done=None, dn=None):
    return {
        'id': id, 'reference': f'DJ/2026/{id:05d}', 'type': type, 'state': state, 'priority': False,
        'scheduled_date': day(offset), 'expected_at': iso(NOW + timedelta(days=offset, hours=2)),
        'overdue': offset < 0 and state in ('assigned', 'in_progress'),
        'driver': DRIVER,
        'customer': {'id': id + 100, 'name': customer, 'code': code, 'phone': None, 'mobile': mobile},
        'contact_name': None, 'contact_phone': mobile, 'address': 'Shop 12, Al Quoz 3, Dubai',
        'customer_latitude': 25.1412, 'customer_longitude': 55.2271,
        'origin': inv, 'delivery_order': dn,
        'invoice': {'id': id + 500, 'number': inv, 'date': day(offset - 1), 'amount_total': total,
                    'amount_due': due, 'customer_reference': ref},
        'currency': 'AED', 'amount_to_collect': collect, 'amount_collected': collect if state == 'done' else 0.0,
        'payment_method': None, 'expected_payment_method': method, 'pickup': None, 'invoice_submitted_at': None,
        'instructions': 'Call before arriving', 'completed_at': iso(done), 'updated_at': iso(NOW),
        'lines': lines, 'started_at': None, 'received_by': 'Ahmed' if state == 'done' else None,
        'receiver_mobile': None, 'cheque_no': None, 'cheque_date': None, 'latitude': None, 'longitude': None,
        'has_signature': state == 'done', 'has_photo': state == 'done', 'signature_url': None, 'photo_url': None,
        'pick': None, 'note': None, 'failure_reason': None, 'payment': None, 'client_ref': None, 'rma': None,
    }


JOBS = [
    job(1, 'delivery', 'assigned', 'PO-7781', 'INV/2026/5001', 'Al Noor Trading LLC', 'C0001', '+971501112222',
        4800.0, 4800.0, [line('PS-ZC300', 'Zebra ZC300 Card Printer', 1, 4200.0),
                         line('PS-RIB800', 'YMCKO Ribbon 300 prints', 2, 300.0)],
        collect=4800.0, method='cheque', dn='WH/OUT/05031'),
    job(2, 'delivery', 'in_progress', 'PO-1290', 'INV/2026/5002', 'Gulf Office Supplies', 'C0002', '+971552223333',
        1575.0, 1575.0, [line('PS-XP80', 'Receipt Printer Xprinter XP80 USB ETH', 3, 525.0)], dn='WH/OUT/05032'),
    job(3, 'delivery', 'assigned', 'PO-0042', 'INV/2026/4990', 'Emirates Print House', 'C0003', '+971563334444',
        3507.0, 3507.0, [line('PS-PTVE1500', 'Postic PTVE1500 15inch POS', 1, 2900.0),
                         line('PS-CRECH410', 'E-Pos Cash Drawer ECH410 Black', 1, 340.0),
                         line('PS-PARCO8080', 'Paper Roll 80/80 Thermal 65gsm', 2, 133.5)],
        offset=-1, collect=3507.0, method='cash', dn='WH/OUT/05020'),
    job(4, 'delivery', 'done', 'PO-0040', 'INV/2026/4985', 'Still and More Cafe LLC', 'C2353', '+971503104597',
        980.0, 0.0, [line('PS-SFTBCLD25U', 'Biocloud 1 Device 25 Users', 1, 980.0)],
        offset=-1, done=NOW - timedelta(hours=20), dn='WH/OUT/05011'),
    job(5, 'collection', 'assigned', None, 'INV/2026/4987', 'Topspeed Advertising LLC', 'C2354', '+971504445566',
        210.0, 210.0, [], collect=210.0, method='cash'),
    job(6, 'collection', 'assigned', None, 'INV/2026/4972', 'Alhekma Natural Herbals LLC', 'C2052', '+971505556677',
        414.75, 414.75, [], collect=414.75, method='cheque'),
    job(7, 'collection', 'done', None, 'INV/2026/4970', 'Alhekma Natural Herbals LLC', 'C2052', '+971505556677',
        446.25, 0.0, [], offset=-1, collect=446.25, method='cash', done=NOW - timedelta(hours=5)),
]


class Handler(BaseHTTPRequestHandler):
    def _send(self, status, payload):
        body = json.dumps(payload).encode()
        self.send_response(status)
        self.send_header('Content-Type', 'application/json')
        self.send_header('Content-Length', str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def _route(self, method):
        url = urlparse(self.path)
        path = url.path.replace('/api/driver/v1', '', 1)
        q = {k: v[0] for k, v in parse_qs(url.query).items()}
        if path == '/health':
            return self._send(200, {'data': {'status': 'ok'}})
        if path == '/auth/login':
            return self._send(200, {'data': {'token': 'mock' * 10, 'token_type': 'Bearer', 'user': dict(
                DRIVER, mobile=None, email=None, company={'id': 1, 'name': 'Techsys'}, is_manager=False, tz='Asia/Dubai')}})
        if path == '/auth/logout':
            return self._send(200, {'data': {'logged_out': True}})
        if path == '/drivers':
            return self._send(403, {'error': {'code': 'forbidden', 'message': 'Managers only'}})
        if path == '/customers':
            seen = {}
            for j in JOBS:
                c = j['customer']
                seen[c['id']] = {'id': c['id'], 'name': c['name'], 'code': c['code'], 'mobile': c['mobile']}
            return self._send(200, {'data': list(seen.values())})
        if path == '/jobs':
            items = list(JOBS)
            if q.get('type'):
                items = [j for j in items if j['type'] in q['type'].split(',')]
            state = q.get('state', 'open')
            if state == 'open':
                items = [j for j in items if j['state'] in ('assigned', 'in_progress')]
            elif state == 'overdue':
                items = [j for j in items if j['overdue']]
            elif state != 'all':
                items = [j for j in items if j['state'] in state.split(',')]
            if q.get('search'):
                s = q['search'].lower()
                items = [j for j in items if s in (j['invoice']['number'] or '').lower()
                         or s in (j['delivery_order'] or '').lower() or s in j['reference'].lower()]
            return self._send(200, {'data': {'total': len(items), 'limit': 500, 'offset': 0,
                                             'server_time': iso(NOW), 'items': items}})
        if path == '/reports/completed':
            items = [j for j in JOBS if j['state'] == 'done' and (not q.get('type') or j['type'] in q['type'].split(','))]
            return self._send(200, {'data': {'date': q.get('date'), 'count': len(items),
                                             'amount_collected': 0, 'items': items}})
        m = re.match(r'^/jobs/(\d+)(?:/(\w[\w-]*))?$', path)
        if m:
            j = next((x for x in JOBS if x['id'] == int(m.group(1))), None)
            if not j:
                return self._send(404, {'error': {'code': 'not_found', 'message': 'Job not found'}})
            action = m.group(2)
            if action == 'start':
                j['state'] = 'in_progress'
            elif action == 'complete':
                j['state'] = 'done'
                j['completed_at'] = iso(datetime.now(timezone.utc).replace(microsecond=0))
            elif action == 'fail':
                j['state'] = 'failed'
            return self._send(200, {'data': j})
        return self._send(404, {'error': {'code': 'not_found', 'message': path}})

    def do_GET(self):
        self._route('GET')

    def do_POST(self):
        length = int(self.headers.get('Content-Length') or 0)
        if length:
            self.rfile.read(length)
        self._route('POST')

    def log_message(self, fmt, *args):
        sys.stderr.write('mock: ' + fmt % args + '\n')


if __name__ == '__main__':
    port = int(sys.argv[1]) if len(sys.argv) > 1 else 8000
    ThreadingHTTPServer(('0.0.0.0', port), Handler).serve_forever()
