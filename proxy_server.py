#!/usr/bin/env python3
"""
简单的反向代理服务器
- 静态文件: /dist 目录
- API代理: /api/* -> localhost:8080
- 管理后台: /admin/* -> localhost:8081
"""
import http.server
import http.client
import socketserver
import urllib.parse
import os
import sys

PORT = 5173
BACKEND_API = 'localhost:8080'
BACKEND_ADMIN = 'localhost:8081'
DIST_DIR = '/home/vigza/school/paotui/campus-runner-web/dist'

class ProxyHandler(http.server.BaseHTTPRequestHandler):
    def do_GET(self):
        if self.path.startswith('/api/') or self.path.startswith('/admin/'):
            self.proxy_request()
        else:
            self.serve_static()

    def do_POST(self):
        if self.path.startswith('/api/') or self.path.startswith('/admin/'):
            self.proxy_request()
        elif self.path.startswith('/auth/'):
            self.proxy_request()
        else:
            self.send_error(405, 'Method Not Allowed')

    def do_PUT(self):
        if self.path.startswith('/api/') or self.path.startswith('/admin/'):
            self.proxy_request()
        else:
            self.send_error(405, 'Method Not Allowed')

    def do_DELETE(self):
        if self.path.startswith('/api/') or self.path.startswith('/admin/'):
            self.proxy_request()
        else:
            self.send_error(405, 'Method Not Allowed')

    def proxy_request(self):
        if self.path.startswith('/admin/'):
            host = BACKEND_ADMIN
            path = self.path
        else:
            host = BACKEND_API
            path = self.path

        try:
            content_length = int(self.headers.get('Content-Length', 0))
            body = self.rfile.read(content_length) if content_length > 0 else None

            conn = http.client.HTTPConnection(host, timeout=10)
            headers = {k: v for k, v in self.headers.items()}
            if 'Host' in headers:
                del headers['Host']

            conn.request(self.command, path, body=body, headers=headers)
            resp = conn.getresponse()

            self.send_response(resp.status)
            self.send_header('Content-Type', resp.getheader('Content-Type', 'application/json'))
            self.send_header('Access-Control-Allow-Origin', '*')
            self.send_header('Access-Control-Allow-Methods', 'GET, POST, PUT, DELETE, OPTIONS')
            self.send_header('Access-Control-Allow-Headers', 'Content-Type, Authorization')

            resp_body = resp.read()
            self.send_header('Content-Length', len(resp_body))
            self.end_headers()
            self.wfile.write(resp_body)
            conn.close()
        except Exception as e:
            self.send_error(502, f'Proxy Error: {str(e)}')

    def serve_static(self):
        if self.path == '/':
            self.path = '/index.html'

        path = os.path.join(DIST_DIR, self.path.lstrip('/'))

        if os.path.isfile(path):
            ext = os.path.splitext(path)[1]
            content_types = {
                '.html': 'text/html',
                '.js': 'application/javascript',
                '.css': 'text/css',
                '.json': 'application/json',
                '.png': 'image/png',
                '.jpg': 'image/jpeg',
                '.jpeg': 'image/jpeg',
                '.gif': 'image/gif',
                '.svg': 'image/svg+xml',
                '.ico': 'image/x-icon',
                '.woff': 'font/woff',
                '.woff2': 'font/woff2',
                '.map': 'application/json'
            }
            content_type = content_types.get(ext, 'application/octet-stream')

            with open(path, 'rb') as f:
                content = f.read()

            self.send_response(200)
            self.send_header('Content-Type', content_type)
            self.send_header('Content-Length', len(content))
            self.end_headers()
            self.wfile.write(content)
        else:
            index_path = os.path.join(DIST_DIR, 'index.html')
            if os.path.isfile(index_path):
                with open(index_path, 'rb') as f:
                    content = f.read()
                self.send_response(200)
                self.send_header('Content-Type', 'text/html')
                self.send_header('Content-Length', len(content))
                self.end_headers()
                self.wfile.write(content)
            else:
                self.send_error(404, 'Not Found')

    def log_message(self, format, *args):
        print(f"[{self.log_date_time_string()}] {args[0]}")

class ReusableTCPServer(socketserver.TCPServer):
    allow_reuse_address = True

if __name__ == '__main__':
    os.chdir(DIST_DIR)
    with ReusableTCPServer(("", PORT), ProxyHandler) as httpd:
        print(f"服务器启动: http://localhost:{PORT}")
        print(f"API代理: http://localhost:{PORT}/api/* -> http://{BACKEND_API}")
        print(f"管理后台: http://localhost:{PORT}/admin/* -> http://{BACKEND_ADMIN}")
        httpd.serve_forever()
