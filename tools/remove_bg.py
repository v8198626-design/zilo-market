import argparse
from io import BytesIO
from pathlib import Path

from PIL import Image
from rembg import remove


def main():
    parser = argparse.ArgumentParser(description="Remove a background from a licensed car image.")
    parser.add_argument("source", type=Path)
    parser.add_argument("destination", type=Path)
    args = parser.parse_args()

    image = remove(args.source.read_bytes())
    with Image.open(BytesIO(image)) as result:
        args.destination.parent.mkdir(parents=True, exist_ok=True)
        result.convert("RGBA").save(args.destination, format="PNG", optimize=True)
    print(f"Saved transparent PNG: {args.destination}")


if __name__ == "__main__":
    main()
