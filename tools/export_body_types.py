import csv
import os
import re
from pathlib import Path

import mysql.connector


OUTPUT = Path(__file__).resolve().parent / "model_body_type_review.csv"
CSV_DATA = Path(__file__).resolve().parents[1] / "backend" / "src" / "main" / "resources" / "data" / "additional_car_variants.csv"


def main():
    dimensions = {}
    with CSV_DATA.open(newline="", encoding="utf-8-sig") as source:
        for row in csv.DictReader(source):
            key = (row["make"].strip().casefold(), row["model"].strip().casefold())
            values = dimensions.setdefault(key, set())
            values.add("|".join(row.get(column, "").strip() for column in (
                "length_mm", "width_mm", "height_mm", "seating_capacity"
            )))

    connection = mysql.connector.connect(
        host=os.getenv("MYSQL_HOST", "localhost"),
        port=int(os.getenv("MYSQL_PORT", "3306")),
        database=os.getenv("MYSQL_DATABASE", "wheelo_db"),
        user=os.environ["MYSQL_USER"],
        password=os.environ["MYSQL_PASSWORD"],
    )
    try:
        cursor = connection.cursor()
        cursor.execute("""
            SELECT b.name, m.name, m.body_type, m.category
            FROM models m JOIN brands b ON b.id = m.brand_id
            ORDER BY b.name, m.name
        """)
        OUTPUT.parent.mkdir(parents=True, exist_ok=True)
        with OUTPUT.open("w", newline="", encoding="utf-8") as destination:
            writer = csv.writer(destination)
            writer.writerow(("make", "model", "current_body_type", "category", "csv_dimensions_length_width_height_seats"))
            for make, model, body_type, category in cursor:
                evidence = "|".join(sorted(dimensions.get((make.casefold(), model.casefold()), set())))
                writer.writerow((make, model, body_type or "", category or "", evidence))
        print(f"Wrote {OUTPUT}")
    finally:
        connection.close()


if __name__ == "__main__":
    main()
