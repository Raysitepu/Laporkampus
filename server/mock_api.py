"""Local REST API for the P6-P10 exercises. No third-party packages required."""
import argparse
import json
import threading
import time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path


def create_server(host="127.0.0.1", port=18080, state_file=None, delay_ms=0, fail_first=0):
    lock = threading.Lock()
    rows = [{"id": i, "judul": title, "lokasi": f"GKU {i % 2 + 1} R20{i}",
             "status": "Baru", "kategori": "Fasilitas", "urgensi": "Sedang"}
            for i, title in enumerate(["Proyektor mati", "AC rusak", "Lampu berkedip"], 1)]
    storage = Path(state_file) if state_file else None
    if storage and storage.exists():
        rows = json.loads(storage.read_text(encoding="utf-8"))
    remaining_failures = fail_first

    class Handler(BaseHTTPRequestHandler):
        def send_json(self, status, value):
            body = json.dumps(value, ensure_ascii=False).encode("utf-8")
            self.send_response(status)
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            self.wfile.write(body)

        def log_message(self, *_):
            pass  # Do not log report contents or photos.

        def do_GET(self):
            nonlocal remaining_failures
            if self.path == "/health":
                return self.send_json(200, {"status": "ok"})
            time.sleep(delay_ms / 1000)
            with lock:
                if remaining_failures > 0:
                    remaining_failures -= 1
                    return self.send_json(503, {"error": "Temporary exercise failure; retry."})
                if self.path == "/laporan":
                    return self.send_json(200, list(reversed(rows)))
                if self.path.startswith("/laporan/"):
                    match = next((row for row in rows if str(row["id"]) == self.path.rsplit("/", 1)[1]), None)
                    return self.send_json(200, match) if match else self.send_json(404, {"error": "Not found"})
                self.send_json(404, {"error": "Not found"})

        def do_POST(self):
            if self.path != "/laporan":
                return self.send_json(404, {"error": "Not found"})
            try:
                length = int(self.headers.get("Content-Length", 0))
                if not 0 < length <= 8 * 1024 * 1024:
                    return self.send_json(413, {"error": "Request too large"})
                value = json.loads(self.rfile.read(length))
                title, location = value["judul"].strip(), value["lokasi"].strip()
                if not 3 <= len(title) <= 40 or not location:
                    raise ValueError("Invalid report")
                with lock:
                    client_id = value.get("clientId")
                    duplicate = next((row for row in rows if client_id and row.get("clientId") == client_id), None)
                    if duplicate:
                        return self.send_json(200, duplicate)
                    row = {k: value[k] for k in ("kategori", "urgensi", "fotoBase64", "clientId") if k in value}
                    row.update(id=max([r["id"] for r in rows], default=0) + 1, judul=title, lokasi=location, status="Baru")
                    rows.append(row)
                    if storage:
                        storage.parent.mkdir(parents=True, exist_ok=True)
                        temporary = storage.with_suffix(".tmp")
                        temporary.write_text(json.dumps(rows), encoding="utf-8")
                        temporary.replace(storage)
                    self.send_json(201, row)
            except (KeyError, ValueError, TypeError):
                self.send_json(400, {"error": "Provide a title of 3-40 characters and a location."})

    return ThreadingHTTPServer((host, port), Handler)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--host", default="127.0.0.1")
    parser.add_argument("--port", type=int, default=18080)
    parser.add_argument("--state-file", default=str(Path(__file__).with_name("laporkampus-server.json")))
    parser.add_argument("--delay-ms", type=int, default=0)
    parser.add_argument("--fail-first", type=int, default=0)
    args = parser.parse_args()
    server = create_server(args.host, args.port, args.state_file, args.delay_ms, args.fail_first)
    print(f"LaporKampus mock API: http://{args.host}:{server.server_port}", flush=True)
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()
