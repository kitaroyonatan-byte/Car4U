package com.example.car4u;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Local SQLite database storing the Car4U vehicle catalog.
 * Mirrors the schema used by the agy CLI bridge server (server/cars.db).
 */
public class CarDatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "car4u.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_CARS = "cars";
    public static final String COL_ID = "id";
    public static final String COL_BRAND = "brand";
    public static final String COL_NAME = "name";
    public static final String COL_PRICE_ILS = "price_ils";
    public static final String COL_PRICE_DISPLAY = "price_display";
    public static final String COL_FUEL_TYPE = "fuel_type";
    public static final String COL_HORSEPOWER = "horsepower";
    public static final String COL_RANGE_KM = "range_km";
    public static final String COL_SEATS = "seats";
    public static final String COL_BODY_TYPE = "body_type";
    public static final String COL_SPECS = "specs";
    public static final String COL_DESCRIPTION = "description";

    private static final String SQL_CREATE_CARS =
            "CREATE TABLE " + TABLE_CARS + " ("
                    + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_BRAND + " TEXT NOT NULL, "
                    + COL_NAME + " TEXT NOT NULL UNIQUE, "
                    + COL_PRICE_ILS + " INTEGER NOT NULL, "
                    + COL_PRICE_DISPLAY + " TEXT NOT NULL, "
                    + COL_FUEL_TYPE + " TEXT NOT NULL, "
                    + COL_HORSEPOWER + " INTEGER, "
                    + COL_RANGE_KM + " INTEGER, "
                    + COL_SEATS + " INTEGER NOT NULL DEFAULT 5, "
                    + COL_BODY_TYPE + " TEXT NOT NULL, "
                    + COL_SPECS + " TEXT NOT NULL, "
                    + COL_DESCRIPTION + " TEXT NOT NULL"
                    + ")";

    public CarDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_CARS);
        seedCars(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CARS);
        onCreate(db);
    }

    private void seedCars(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            insertCar(db, "Toyota", "Toyota Corolla Hybrid", 145000, "₪145,000", "היברידי", 122, null, 5, "משפחתי",
                    "מנוע 1.8L היברידי | 122 כ\"ס | צריכת דלק 1:22 ק\"מ/ל'",
                    "המשפחתית הנמכרת ביותר בישראל, אמינות מושלמת וסחירות גבוהה מאוד בשוק המשומשות.");
            insertCar(db, "Toyota", "Toyota RAV4 Plug-in Hybrid", 239000, "₪239,000", "פלאג-אין היברידי", 306, 75, 5, "קרוסאובר",
                    "היברידי נטען | 306 כ\"ס | הנעה כפולה 4x4",
                    "קרוסאובר פרמיום מרווח מאוד עם יכולות שטח קלות וטווח נסיעה חשמלי נקי של כ-75 ק\"מ.");
            insertCar(db, "Toyota", "Toyota Yaris Cross", 132000, "₪132,000", "היברידי", 116, null, 5, "SUV עירוני",
                    "היברידי 1.5L | 116 כ\"ס | עיצוב SUV קומפקטי",
                    "רכב פנאי עירוני חסכוני במיוחד עם מרווח גחון גבוה וטכנולוגיות בטיחות מתקדמות.");

            insertCar(db, "Hyundai", "Hyundai Ioniq 5", 215000, "₪215,000", "חשמלי", null, 480, 5, "קרוסאובר",
                    "חשמלי מלא | טווח 480 ק\"מ | תאוצה 0-100 ב-5.2 ש'",
                    "רכב השנה החשמלי, עיצוב רטרו-פיוצ'ריסטי מהמם, טעינה אולטרה-מהירה ותא נוסעים ענק.");
            insertCar(db, "Hyundai", "Hyundai Tucson Hybrid", 189000, "₪189,000", "היברידי", 230, null, 5, "קרוסאובר",
                    "טורבו-היברידי 1.6L | 230 כ\"ס | 4x4",
                    "קרוסאובר משפחתי יוקרתי, נוחות נסיעה יוצאת דופן ואבזור עשיר ביותר.");
            insertCar(db, "Hyundai", "Hyundai Kona Electric", 169000, "₪169,000", "חשמלי", 204, 490, 5, "SUV עירוני",
                    "חשמלי | טווח 490 ק\"מ | 204 כ\"ס",
                    "רכב פנאי חשמלי קומפקטי וזריז עם טווח נסיעה מעולה ועלויות אחזקה מינימליות.");

            insertCar(db, "Kia", "Kia Sportage Hybrid", 192000, "₪192,000", "היברידי", 230, null, 5, "קרוסאובר",
                    "טורבו היברידי | 230 כ\"ס | מסכים פנורמיים",
                    "אחד הרכבים הפופולריים והמבוקשים ביותר במשפחת הקרוסאוברים בישראל.");
            insertCar(db, "Kia", "Kia Niro EV", 179000, "₪179,000", "חשמלי", 201, 460, 5, "קרוסאובר",
                    "חשמלי מלא | טווח 460 ק\"מ | 201 כ\"ס",
                    "רכב חשמלי חסכוני במיוחד, ידידותי למשפחות עם תא מטען גדול במיוחד.");
            insertCar(db, "Kia", "Kia Picanto", 92000, "₪92,000", "בנזין", null, null, 5, "עירוני",
                    "בנזין 1.25L | אוטומטי | חסכוני לעיר",
                    "המכונית העירונית המובילה בישראל, קלה לחניה וזולה לתחזוקה.");

            insertCar(db, "Tesla", "Tesla Model 3", 205000, "₪205,000", "חשמלי", null, 513, 5, "סדאן",
                    "חשמלי מלא | טווח 513 ק\"מ | Autopilot מתקדם",
                    "סדאן חשמלית מתקדמת עם טכנולוגיית נהיגה חצי-אוטונומית וביצועי ספורט מרגשים.");
            insertCar(db, "Tesla", "Tesla Model Y", 224000, "₪224,000", "חשמלי", null, 455, 5, "קרוסאובר",
                    "קרוסאובר חשמלי | טווח 455 ק\"מ | מרחב עצום",
                    "רכב הפנאי החשמלי הנמכר בעולם, תא מטען ענק וביצועים מעולים.");

            insertCar(db, "Skoda", "Skoda Octavia", 164000, "₪164,000", "בנזין / דיזל", 150, null, 5, "משפחתי",
                    "טורבו בנזין 1.4L / דיזל | 150 כ\"ס",
                    "מלכת תא המטען והמרחב המשפחתי, נוחות נסיעה גרמנית מושלמת למשפחות ולנסיעות ארוכות.");
            insertCar(db, "Skoda", "Skoda Kodiaq", 229000, "₪229,000", "בנזין", 190, null, 7, "SUV משפחתי",
                    "7 מקומות | טורבו בנזין 2.0L | 190 כ\"ס",
                    "רכב 7 מקומות יוקרתי, איכותי וחזק מאוד למשפחות גדולות ולטיולים.");

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private void insertCar(
            SQLiteDatabase db,
            String brand,
            String name,
            int priceIls,
            String priceDisplay,
            String fuelType,
            Integer horsepower,
            Integer rangeKm,
            int seats,
            String bodyType,
            String specs,
            String description
    ) {
        ContentValues values = new ContentValues();
        values.put(COL_BRAND, brand);
        values.put(COL_NAME, name);
        values.put(COL_PRICE_ILS, priceIls);
        values.put(COL_PRICE_DISPLAY, priceDisplay);
        values.put(COL_FUEL_TYPE, fuelType);
        if (horsepower != null) {
            values.put(COL_HORSEPOWER, horsepower);
        } else {
            values.putNull(COL_HORSEPOWER);
        }
        if (rangeKm != null) {
            values.put(COL_RANGE_KM, rangeKm);
        } else {
            values.putNull(COL_RANGE_KM);
        }
        values.put(COL_SEATS, seats);
        values.put(COL_BODY_TYPE, bodyType);
        values.put(COL_SPECS, specs);
        values.put(COL_DESCRIPTION, description);
        db.insertWithOnConflict(TABLE_CARS, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public List<CarModel> getAllCars() {
        List<CarModel> result = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor cursor = db.query(
                TABLE_CARS,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " ASC"
        )) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
                String brand = cursor.getString(cursor.getColumnIndexOrThrow(COL_BRAND));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME));
                int priceIls = cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRICE_ILS));
                String priceDisplay = cursor.getString(cursor.getColumnIndexOrThrow(COL_PRICE_DISPLAY));
                String fuelType = cursor.getString(cursor.getColumnIndexOrThrow(COL_FUEL_TYPE));
                int hpIdx = cursor.getColumnIndexOrThrow(COL_HORSEPOWER);
                Integer horsepower = cursor.isNull(hpIdx) ? null : cursor.getInt(hpIdx);
                int rangeIdx = cursor.getColumnIndexOrThrow(COL_RANGE_KM);
                Integer rangeKm = cursor.isNull(rangeIdx) ? null : cursor.getInt(rangeIdx);
                int seats = cursor.getInt(cursor.getColumnIndexOrThrow(COL_SEATS));
                String bodyType = cursor.getString(cursor.getColumnIndexOrThrow(COL_BODY_TYPE));
                String specs = cursor.getString(cursor.getColumnIndexOrThrow(COL_SPECS));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION));

                result.add(new CarModel(
                        id, brand, name, priceIls, priceDisplay,
                        fuelType, horsepower, rangeKm, seats, bodyType, specs, desc
                ));
            }
        }
        return result;
    }
}
