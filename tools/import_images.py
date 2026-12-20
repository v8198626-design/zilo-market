import argparse
import os
import re
import shutil
from pathlib import Path

import mysql.connector


REPOSITORY_ROOT = Path(__file__).resolve().parents[1]
DEFAULT_ASSET_ROOT = REPOSITORY_ROOT / "backend" / "src" / "main" / "resources" / "static" / "cars"


def slug(value):
    return re.sub(r"-+", "-", re.sub(r"[^a-z0-9]+", "-", value.lower())).strip("-")


def main():
    parser = argparse.ArgumentParser(description="Import licensed car PNG files and update models.image_url.")
    parser.add_argument("image_directory", type=Path)
    parser.add_argument("--asset-root", type=Path, default=DEFAULT_ASSET_ROOT)
    parser.add_argument("--overwrite", action="store_true", help="Replace existing PNGs and model image overrides.")
    args = parser.parse_args()

    connection = mysql.connector.connect(
        host=os.getenv("MYSQL_HOST", "localhost"),
        port=int(os.getenv("MYSQL_PORT", "3306")),
        database=os.getenv("MYSQL_DATABASE", "wheelo_db"),
        user=os.environ["MYSQL_USER"],
        password=os.environ["MYSQL_PASSWORD"],
    )
    copied = skipped = 0
    try:
        cursor = connection.cursor(dictionary=True)
        cursor.execute("""
            SELECT m.id, m.slug AS model_slug, m.image_url, b.name AS make_name, b.slug AS make_slug
            FROM models m
            JOIN brands b ON b.id = m.brand_id
            ORDER BY b.name, m.name
        """)
        for model in cursor.fetchall():
            make_slug = slug(model["make_slug"])
            model_slug = slug(model["model_slug"])
            source = args.image_directory / f"{make_slug.replace('-', '_')}_{model_slug.replace('-', '_')}.png"
            target_directory = args.asset_root / make_slug
            target = target_directory / f"{model_slug}.png"
            if not source.is_file():
                continue
            if (target.exists() or model["image_url"]) and not args.overwrite:
                print(f"Skipped existing image override: {model['make_name']} {model['model_slug']}")
                skipped += 1
                continue

            target_directory.mkdir(parents=True, exist_ok=True)
            shutil.copy2(source, target)
            cursor.execute("UPDATE models SET image_url = %s WHERE id = %s", (
                f"/cars/{make_slug}/{model_slug}.png",
                model["id"],
            ))
            connection.commit()
            print(f"Imported: {model['make_name']} {model['model_slug']}")
            copied += 1

        print(f"Imported {copied} image(s); skipped {skipped} existing image(s).")
    finally:
        connection.close()


if __name__ == "__main__":
    main()
