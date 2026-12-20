import json
import os
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen


def fetch(url, token):
    request = Request(url, headers={"Authorization": f"Bearer {token}"})
    try:
        with urlopen(request, timeout=60) as response:
            return response.read()
    except (HTTPError, URLError) as error:
        raise SystemExit(f"Image audit request failed: {error}") from error


def main():
    base_url = os.getenv("WHEELO_API_BASE_URL", "http://localhost:8081").rstrip("/")
    token = os.environ.get("WHEELO_ADMIN_TOKEN")
    if not token:
        raise SystemExit("Set WHEELO_ADMIN_TOKEN to an administrator bearer token.")

    audit = json.loads(fetch(f"{base_url}/api/admin/car-images/audit", token))
    print(f"Models: {audit['modelCount']}; without image: {audit['modelsWithoutImage']}")
    for source, count in audit["counts"].items():
        print(f"{source}: {count}")

    csv = fetch(f"{base_url}/api/admin/car-images/missing.csv", token)
    output = Path("missing_real_images.csv")
    output.write_bytes(csv)
    print(f"Wrote {output.resolve()}")


if __name__ == "__main__":
    main()
