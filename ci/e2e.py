"""ADDED: check the real container via its published HTTP port."""
import json
import time
import unittest
from urllib.error import HTTPError, URLError
from urllib.request import urlopen


def request(path):
    try:
        with urlopen("http://127.0.0.1:18080" + path, timeout=3) as response:
            return response.status, json.load(response)
    except HTTPError as error:
        with error:
            return error.code, json.load(error)


class ReadingScenario(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        for _ in range(30):
            try:
                if request("/health") == (200, {"status": "ok"}):
                    return
            except (URLError, ConnectionError, TimeoutError):
                pass
            time.sleep(1)
        raise RuntimeError("API did not start")

    def test_change_speed_for_same_article(self):
        for speed, minutes in [(200, 4), (325, 2)]:
            result = request(f"/api/reading-time?words=650&wpm={speed}")
            self.assertEqual((200, {"minutes": minutes}), result)
            print(f"650 words / {speed} wpm -> {minutes} minutes", flush=True)

    def test_reject_zero_speed(self):
        status, body = request("/api/reading-time?words=650&wpm=0")
        self.assertEqual(400, status)
        self.assertIn("error", body)


if __name__ == "__main__":
    unittest.main(verbosity=2)
