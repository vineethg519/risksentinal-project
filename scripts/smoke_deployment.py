"""Verify a real Java deployment, including custom inputs and error responses."""
import argparse
import json
import time
from urllib.error import HTTPError, URLError
from urllib.parse import urlparse
from urllib.request import Request, urlopen


def request(base, path, payload=None):
    body = None if payload is None else json.dumps(payload).encode()
    req = Request(base + path, data=body, headers={"Content-Type": "application/json"} if body else {})
    try:
        with urlopen(req, timeout=15) as response:
            return response.status, response.headers, response.read(131072)
    except HTTPError as error:
        return error.code, error.headers, error.read(131072)


def verify(base, wait_seconds):
    deadline = time.monotonic() + wait_seconds
    while True:
        try:
            status, _, body = request(base, "/actuator/health")
            if status == 200 and json.loads(body).get("status") == "UP":
                break
        except (URLError, OSError, ValueError):
            pass
        if time.monotonic() >= deadline:
            raise RuntimeError("Java health endpoint did not become ready before the deadline.")
        time.sleep(2)

    status, headers, body = request(base, "/")
    assert status == 200 and b"Risk Sentinel" in body, "Dashboard HTML unavailable"
    assert headers.get("X-Content-Type-Options") == "nosniff", "Expected Java security headers"
    status, _, body = request(base, "/api/v1/sentinel/scenarios")
    assert status == 200, "Scenarios endpoint unavailable"
    scenarios = json.loads(body)
    assert len(scenarios) == 6, "Expected six synthetic scenarios"
    data = dict(scenarios[0]["input"])
    status, _, body = request(base, "/api/v1/sentinel/assess", data)
    result = json.loads(body)
    assert status == 200 and result["severity"] == "HIGH" and result["shortfall"] == 350, "Baseline assessment failed"
    data["currentBalance"] = 2000
    status, _, body = request(base, "/api/v1/sentinel/assess", data)
    result = json.loads(body)
    assert status == 200 and result["severity"] == "WATCH" and result["shortfall"] == 0, "Custom assessment did not change the outcome"
    data["currentBalance"] = -1
    status, _, body = request(base, "/api/v1/sentinel/assess", data)
    assert status == 400 and json.loads(body)["status"] == 400, "Invalid money was not rejected"
    status, _, body = request(base, "/api/v1/sentinel/assess", "x" * 32769)
    assert status == 413 and json.loads(body)["status"] == 413, "Request limit was not enforced"
    print("PASS: health, dashboard, security headers, scenarios, custom assessments, validation and request limit")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--base-url", default="http://127.0.0.1:8091")
    parser.add_argument("--wait-seconds", type=int, default=150)
    args = parser.parse_args()
    base = args.base_url.rstrip("/")
    if urlparse(base).scheme not in ("http", "https"):
        parser.error("base URL must use http(s)")
    verify(base, args.wait_seconds)


if __name__ == "__main__":
    main()
