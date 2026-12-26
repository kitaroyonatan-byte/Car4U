#!/usr/bin/env python3
"""Create and seed server/cars.db with the exact same schema & data as the Android CarDatabaseHelper."""

from pathlib import Path
import sqlite3

DB_PATH = Path(__file__).resolve().parent / "cars.db"

SCHEMA_SQL = """
CREATE TABLE IF NOT EXISTS cars (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    brand TEXT NOT NULL,
    name TEXT NOT NULL UNIQUE,
    price_ils INTEGER NOT NULL,
    price_display TEXT NOT NULL,
    fuel_type TEXT NOT NULL,
    horsepower INTEGER,
    range_km INTEGER,
    seats INTEGER NOT NULL DEFAULT 5,
    body_type TEXT NOT NULL,
    specs TEXT NOT NULL,
    description TEXT NOT NULL
);
"""

SEED_CARS = [
    ("Toyota", "Toyota Corolla Hybrid", 145000, "₪145,000", "היברידי", 122, None, 5, "משפחתי",
     "מנוע 1.8L היברידי | 122 כ\"ס | צריכת דלק 1:22 ק\"מ/ל'",
     "המשפחתית הנמכרת ביותר בישראל, אמינות מושלמת וסחירות גבוהה מאוד בשוק המשומשות."),
    ("Toyota", "Toyota RAV4 Plug-in Hybrid", 239000, "₪239,000", "פלאג-אין היברידי", 306, 75, 5, "קרוסאובר",
     "היברידי נטען | 306 כ\"ס | הנעה כפולה 4x4",
     "קרוסאובר פרמיום מרווח מאוד עם יכולות שטח קלות וטווח נסיעה חשמלי נקי של כ-75 ק\"מ."),
    ("Toyota", "Toyota Yaris Cross", 132000, "₪132,000", "היברידי", 116, None, 5, "SUV עירוני",
     "היברידי 1.5L | 116 כ\"ס | עיצוב SUV קומפקטי",
     "רכב פנאי עירוני חסכוני במיוחד עם מרווח גחון גבוה וטכנולוגיות בטיחות מתקדמות."),
    ("Hyundai", "Hyundai Ioniq 5", 215000, "₪215,000", "חשמלי", None, 480, 5, "קרוסאובר",
     "חשמלי מלא | טווח 480 ק\"מ | תאוצה 0-100 ב-5.2 ש'",
     "רכב השנה החשמלי, עיצוב רטרו-פיוצ'ריסטי מהמם, טעינה אולטרה-מהירה ותא נוסעים ענק."),
    ("Hyundai", "Hyundai Tucson Hybrid", 189000, "₪189,000", "היברידי", 230, None, 5, "קרוסאובר",
     "טורבו-היברידי 1.6L | 230 כ\"ס | 4x4",
     "קרוסאובר משפחתי יוקרתי, נוחות נסיעה יוצאת דופן ואבזור עשיר ביותר."),
    ("Hyundai", "Hyundai Kona Electric", 169000, "₪169,000", "חשמלי", 204, 490, 5, "SUV עירוני",
     "חשמלי | טווח 490 ק\"מ | 204 כ\"ס",
     "רכב פנאי חשמלי קומפקטי וזריז עם טווח נסיעה מעולה ועלויות אחזקה מינימליות."),
    ("Kia", "Kia Sportage Hybrid", 192000, "₪192,000", "היברידי", 230, None, 5, "קרוסאובר",
     "טורבו היברידי | 230 כ\"ס | מסכים פנורמיים",
     "אחד הרכבים הפופולריים והמבוקשים ביותר במשפחת הקרוסאוברים בישראל."),
    ("Kia", "Kia Niro EV", 179000, "₪179,000", "חשמלי", 201, 460, 5, "קרוסאובר",
     "חשמלי מלא | טווח 460 ק\"מ | 201 כ\"ס",
     "רכב חשמלי חסכוני במיוחד, ידידותי למשפחות עם תא מטען גדול במיוחד."),
    ("Kia", "Kia Picanto", 92000, "₪92,000", "בנזין", None, None, 5, "עירוני",
     "בנזין 1.25L | אוטומטי | חסכוני לעיר",
     "המכונית העירונית המובילה בישראל, קלה לחניה וזולה לתחזוקה."),
    ("Tesla", "Tesla Model 3", 205000, "₪205,000", "חשמלי", None, 513, 5, "סדאן",
     "חשמלי מלא | טווח 513 ק\"מ | Autopilot מתקדם",
     "סדאן חשמלית מתקדמת עם טכנולוגיית נהיגה חצי-אוטונומית וביצועי ספורט מרגשים."),
    ("Tesla", "Tesla Model Y", 224000, "₪224,000", "חשמלי", None, 455, 5, "קרוסאובר",
     "קרוסאובר חשמלי | טווח 455 ק\"מ | מרחב עצום",
     "רכב הפנאי החשמלי הנמכר בעולם, תא מטען ענק וביצועים מעולים."),
    ("Skoda", "Skoda Octavia", 164000, "₪164,000", "בנזין / דיזל", 150, None, 5, "משפחתי",
     "טורבו בנזין 1.4L / דיזל | 150 כ\"ס",
     "מלכת תא המטען והמרחב המשפחתי, נוחות נסיעה גרמנית מושלמת למשפחות ולנסיעות ארוכות."),
    ("Skoda", "Skoda Kodiaq", 229000, "₪229,000", "בנזין", 190, None, 7, "SUV משפחתי",
     "7 מקומות | טורבו בנזין 2.0L | 190 כ\"ס",
     "רכב 7 מקומות יוקרתי, איכותי וחזק מאוד למשפחות גדולות ולטיולים."),
]


def seed_database(db_path: Path = DB_PATH) -> int:
    db_path.parent.mkdir(parents=True, exist_ok=True)
    with sqlite3.connect(db_path) as conn:
        conn.execute(SCHEMA_SQL)
        conn.executemany(
            """
            INSERT INTO cars (
                brand, name, price_ils, price_display, fuel_type,
                horsepower, range_km, seats, body_type, specs, description
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(name) DO UPDATE SET
                brand=excluded.brand,
                price_ils=excluded.price_ils,
                price_display=excluded.price_display,
                fuel_type=excluded.fuel_type,
                horsepower=excluded.horsepower,
                range_km=excluded.range_km,
                seats=excluded.seats,
                body_type=excluded.body_type,
                specs=excluded.specs,
                description=excluded.description
            """,
            SEED_CARS,
        )
        conn.commit()
        count = conn.execute("SELECT COUNT(*) FROM cars").fetchone()[0]
    return int(count)


if __name__ == "__main__":
    total = seed_database()
    print(f"Seeded {total} cars into {DB_PATH}")
