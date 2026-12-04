import json
import tempfile
import threading
import unittest
import urllib.error
import urllib.request
from pathlib import Path
from mock_api import create_server


class MockApiTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.storage = Path(self.temp.name) / "reports.json"
        self.server = create_server(port=0, state_file=self.storage)
        self.thread = threading.Thread(target=self.server.serve_forever, daemon=True)
        self.thread.start()
        self.url = f"http://127.0.0.1:{self.server.server_port}"

    def tearDown(self):
        self.server.shutdown()
        self.server.server_close()
        self.thread.join()
        self.temp.cleanup()

    def request(self, path, value=None):
        data = json.dumps(value).encode() if value is not None else None
        request = urllib.request.Request(self.url + path, data, {"Content-Type": "application/json"})
        with urllib.request.urlopen(request) as response:
            return response.status, json.load(response)

    def test_list_detail_and_missing_id(self):
        _, rows = self.request("/laporan")
        self.assertEqual(3, len(rows))
        self.assertEqual(1, self.request("/laporan/1")[1]["id"])
        with self.assertRaises(urllib.error.HTTPError) as error:
            self.request("/laporan/999")
        self.assertEqual(404, error.exception.code)

    def test_post_persists_and_is_idempotent(self):
        report = {"judul": "Lampu rusak", "lokasi": "GKU 1", "clientId": "same-submission"}
        self.assertEqual(201, self.request("/laporan", report)[0])
        self.assertEqual(200, self.request("/laporan", report)[0])
        self.assertEqual(4, len(self.request("/laporan")[1]))
        self.assertEqual(4, len(json.loads(self.storage.read_text())))

    def test_invalid_title_rejected(self):
        for title in [" ", "x" * 41]:
            with self.assertRaises(urllib.error.HTTPError) as error:
                self.request("/laporan", {"judul": title, "lokasi": "GKU 1"})
            self.assertEqual(400, error.exception.code)


if __name__ == "__main__":
    unittest.main()
