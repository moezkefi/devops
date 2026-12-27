import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer


class AlertReceiver(BaseHTTPRequestHandler):
    def do_POST(self):
        if self.path != "/alerts":
            self.send_error(404)
            return
        try:
            size = int(self.headers.get("Content-Length", "0"))
            if not 0 < size <= 65536:
                self.send_error(413)
                return
            event = json.loads(self.rfile.read(size))
        except (ValueError, UnicodeError):
            self.send_error(400)
            return
        if not isinstance(event, dict) or "alerts" not in event:
            self.send_error(400)
            return
        print(json.dumps(event, ensure_ascii=True), flush=True)
        self.send_response(204)
        self.end_headers()


if __name__ == "__main__":
    ThreadingHTTPServer(("0.0.0.0", 8000), AlertReceiver).serve_forever()
