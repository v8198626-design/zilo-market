from io import BytesIO
from pathlib import Path
import re

from PIL import Image
from rembg import remove


REPOSITORY_ROOT = Path(__file__).resolve().parents[1]
INPUT_DIRECTORY = Path(__file__).resolve().parent / "input"
OUTPUT_DIRECTORY = REPOSITORY_ROOT / "frontend" / "public" / "cars"
SUPPORTED_EXTENSIONS = {".jpg", ".jpeg", ".png", ".webp"}


def slug(value):
    normalized = re.sub(r"[^a-z0-9]+", "-", value.lower()).strip("-")
    return re.sub(r"-+", "-", normalized)


def main():
    INPUT_DIRECTORY.mkdir(parents=True, exist_ok=True)
    sources = sorted(
        path for path in INPUT_DIRECTORY.iterdir()
        if path.is_file() and path.suffix.lower() in SUPPORTED_EXTENSIONS
    )
    if not sources:
        raise SystemExit(f"No supported photos found in {INPUT_DIRECTORY}")

    OUTPUT_DIRECTORY.mkdir(parents=True, exist_ok=True)
    converted = skipped = 0
    for source in sources:
        destination = OUTPUT_DIRECTORY / f"{slug(source.stem)}.png"
        if destination.exists():
            print(f"Skipped existing image: {destination.name}")
            skipped += 1
            continue

        processed_image = remove(source.read_bytes())
        with Image.open(BytesIO(processed_image)) as result:
            result.convert("RGBA").save(destination, format="PNG", optimize=True)
        print(f"Saved transparent PNG: {destination}")
        converted += 1

    print(f"Converted {converted} photo(s); skipped {skipped} existing PNG(s).")


if __name__ == "__main__":
    main()
