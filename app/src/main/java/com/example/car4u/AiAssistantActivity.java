package com.example.car4u;

import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;

import java.util.ArrayList;
import java.util.List;

public class AiAssistantActivity extends AppCompatActivity {

    private LinearLayout chatContainer;
    private NestedScrollView chatScrollView;
    private EditText etMessage;
    private ImageView btnSend;
    private ImageView btnBack;
    private Button chip1, chip2, chip3;

    private final List<String> conversationHistory = new ArrayList<>();
    private String lastTopic = "general";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_ai_assistant);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        chatContainer = findViewById(R.id.chatContainer);
        chatScrollView = findViewById(R.id.chatScrollView);
        etMessage = findViewById(R.id.etMessage);
        btnSend = findViewById(R.id.btnSend);
        btnBack = findViewById(R.id.btnBack);
        chip1 = findViewById(R.id.chip1);
        chip2 = findViewById(R.id.chip2);
        chip3 = findViewById(R.id.chip3);

        btnBack.setOnClickListener(v -> finish());

        btnSend.setOnClickListener(v -> {
            String text = etMessage.getText().toString().trim();
            if (!TextUtils.isEmpty(text)) {
                sendMessage(text);
                etMessage.setText("");
            }
        });

        chip1.setOnClickListener(v -> sendMessage("כמה ליטר דלק לקילומטרים הרכב צורך ואיך מחשבים?"));
        chip2.setOnClickListener(v -> sendMessage("ספר לי על רכב BMW M5 Competition ביצועים ומפרט"));
        chip3.setOnClickListener(v -> sendMessage("איך מטפלים במצבר מת / התנעת כבלים ברכב?"));

        String preset = getIntent().getStringExtra("PRESET_QUERY");
        if (preset != null && !preset.isEmpty()) {
            sendMessage(preset);
        } else {
            addBotBubble("שלום! אני מומחה ה-AI הראשי של Car4U 🤖🚗\n\n" +
                    "אני יודע לענות על **כל שאלה שקשורה לרכבים**: צריכת דלק (ליטר לקילומטר), חישוב הוצאות, תקלות במנוע/גיר/מזגן, דגמי רכב, ביטוח, טסט ומימון.\n\n" +
                    "מה תרצה לדעת היום?");
        }
    }

    private void sendMessage(String userText) {
        addUserBubble(userText);
        conversationHistory.add("User: " + userText);

        String aiResponse = generateFullAutomotiveExpertResponse(userText);
        conversationHistory.add("AI: " + aiResponse);
        
        chatContainer.postDelayed(() -> {
            addBotBubble(aiResponse);
            chatScrollView.fullScroll(NestedScrollView.FOCUS_DOWN);
        }, 500);

        chatScrollView.fullScroll(NestedScrollView.FOCUS_DOWN);
    }

    private void addUserBubble(String message) {
        LinearLayout userLayout = new LinearLayout(this);
        userLayout.setOrientation(LinearLayout.HORIZONTAL);
        userLayout.setGravity(Gravity.END);
        
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 24);
        userLayout.setLayoutParams(params);

        TextView tv = new TextView(this);
        tv.setText(message);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(15);
        tv.setBackgroundResource(R.drawable.bg_chat_user);
        tv.setPadding(32, 24, 32, 24);

        userLayout.addView(tv);
        chatContainer.addView(userLayout);
    }

    private void addBotBubble(String message) {
        LinearLayout botLayout = new LinearLayout(this);
        botLayout.setOrientation(LinearLayout.HORIZONTAL);
        
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 24);
        botLayout.setLayoutParams(params);

        ImageView botIcon = new ImageView(this);
        botIcon.setImageResource(R.drawable.ic_bot_avatar);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(70, 70);
        iconParams.setMargins(0, 0, 16, 0);
        botIcon.setLayoutParams(iconParams);

        TextView tv = new TextView(this);
        tv.setText(message);
        tv.setTextColor(Color.parseColor("#2E1065"));
        tv.setTextSize(15);
        tv.setLineSpacing(6f, 1f);
        tv.setBackgroundResource(R.drawable.bg_chat_bot);
        tv.setPadding(32, 24, 32, 24);

        botLayout.addView(botIcon);
        botLayout.addView(tv);
        chatContainer.addView(botLayout);
    }

    private String generateFullAutomotiveExpertResponse(String query) {
        String q = query.toLowerCase().trim();
        int turnCount = conversationHistory.size();

        // 1. FUEL CONSUMPTION & LITERS PER KM (צריכת דלק / ליטר לקילומטר / כמה דלק / דלק לקילומטרים)
        if (q.contains("דלק") || q.contains("ליטר") || q.contains("קילומטר") || q.contains("צריכה") || q.contains("fuel") || q.contains("consumption") || q.contains("km/l") || q.contains("gas")) {
            lastTopic = "fuel_consumption";
            return "⛽ **מדריך מומחה: צריכת דלק וחישוב ליטרים לקילומטר**\n\n" +
                    "צריכת דלק נמדדת ב-2 שיטות מרכזיות (שיחה מס': " + (turnCount / 2 + 1) + "):\n" +
                    "1. **קילומטרים לליטר (ק\"מ/ל') - מקובל בישראל**:\n" +
                    "   • **רכב היברידי (כמו טויוטה קורולה)**: כ-**1:20 עד 1:24 ק\"מ/ליטר** (נוסע 20-24 ק\"מ על כל ליטר דלק).\n" +
                    "   • **רכב משפחתי בנזין רגיל**: כ-**1:11 עד 1:14 ק\"מ/ליטר** (11-14 ק\"מ לליטר).\n" +
                    "   • **רכב עירוני קטן (פיקנטו/איגניס)**: כ-**1:14 עד 1:17 ק\"מ/ליטר**.\n" +
                    "   • **רכב ספורט/V8 (כמו BMW M5)**: כ-**1:6 עד 1:8 ק\"מ/ליטר**.\n\n" +
                    "2. **ליטרים ל-100 קילומטר (L/100km) - תקן אירופאי**:\n" +
                    "   • 5.0 ליטר ל-100 ק\"מ = 1:20 ק\"מ/ליטר (חסכוני מאוד).\n" +
                    "   • 8.0 ליטר ל-100 ק\"מ = 1:12.5 ק\"מ/ליטר (ממוצע).\n" +
                    "   • 12.0 ליטר ל-100 ק\"מ = 1:8.3 ק\"מ/ליטר (צריכה גבוהה).\n\n" +
                    "💡 **איך מחשבים בעצמך במיכל מלא?**:\n" +
                    "מלא מיכל דלק עד הסוף, אולק את מד הקילומטרים (Trip A). בתידוק הבא מלא שוב עד הסוף. חלק את הקילומטרים שנסעת במספר הליטרים שתדלקת!\n\n" +
                    "🎬 **סרטון הדרכה מומלץ ביוטיוב**:\n" +
                    "• [YouTube: How to Calculate Exact Fuel Economy & Tips to Save Gas]";
        }

        // 2. BMW M5 Competition / Supercars / High Performance
        if (q.contains("bmw") || q.contains("m5") || q.contains("competition") || q.contains("m3") || q.contains("amg") || q.contains("porsche") || q.contains("ferrari")) {
            lastTopic = "performance_cars";
            return "🏎️ **סקירת מומחה: BMW M5 Competition ורכבי ביצועים**\n\n" +
                    "• **מנוע**: 4.4L V8 Twin-Turbo (S63).\n" +
                    "• **הספק**: **625 כ\"ס** ו-75.4 קג\"מ מומנט.\n" +
                    "• **תאוצה**: 0 ל-100 קמ\"ש ב-**3.3 שניות בלבד!**\n" +
                    "• **הנעה**: M xDrive כפולה חכמה עם מצב Drift Mode (הנעה אחורית טהורה RWD).\n" +
                    "• **צריכת דלק קאסטום**: כ-1:7 ק\"מ/ליטר בנסיעה משולבת (כ-14 ליטר ל-100 ק\"מ).\n\n" +
                    "🎬 **סרטון מבחן דרכים ביוטיוב**:\n" +
                    "• [YouTube: BMW M5 Competition Review, Launch Control & Sound Check]";
        }

        // 3. Engine Oil, Servicing & Filters (שמן / טיפול / פילטר / 10,000 ק"מ)
        if (q.contains("שמן") || q.contains("טיפול") || q.contains("פילטר") || q.contains("oil") || q.contains("filter") || q.contains("service")) {
            lastTopic = "oil_maintenance";
            return "🛢️ **מדריך מומחה: שמן מנוע וטיפולים תקופתיים**\n\n" +
                    "• **תדירות טיפול**: כל 10,000 עד 15,000 ק\"מ או פעם בשנה (המוקדם מביניהם).\n" +
                    "• **מה כולל טיפול בסיסי?**: החלפת שמן מנוע סינתטי מלא בתקן היצרן, החלפת מסנן שמן (פילטר שמן), מסנן אוויר ומסנן מזגן.\n" +
                    "• **בדיקת שמן נכונה**: כשהמנוע כבוי וקר והרכב חונה במישור. המפלס צריך להיות בדיוק בין סימון MIN ל-MAX במדיד.\n\n" +
                    "🎬 **סרטון הדרכה מומלץ ביוטיוב**:\n" +
                    "• [YouTube: How to Check & Change Engine Oil and Filter]";
        }

        // 4. AC / Climate Control (מזגן / מיזוג / קירור)
        if (q.contains("מזגן") || q.contains("מיזוג") || q.contains("ac") || q.contains("air conditioning")) {
            lastTopic = "ac";
            return "❄️ **מדריך מומחה: מזגן ברכב אינו מקרר**\n\n" +
                    "1. **חוסר גז במערכת**: הסיבה הנפוצה ביותר. דורש איתור דליפה ומילוי גז במוסך מיזוג.\n" +
                    "2. **פילטר מזגן סתום**: חוסם את עוצמת האוויר בתא הנוסעים. יש להחליפו.\n" +
                    "3. **תקלת מדחס או ממסר**: אם אין צליל 'קליק' בעת הפעלת A/C.\n\n" +
                    "🎬 **סרטון הדרכה מומלץ ביוטיוב**:\n" +
                    "• [YouTube: Car AC Troubleshooting & Gas Recharge Tutorial]";
        }

        // 5. Battery / Jump Start / Starter / Alternator (מצבר / כבלים / לא מניע / סטארטר)
        if (q.contains("מצבר") || q.contains("כבלים") || q.contains("לא מניע") || q.contains("battery") || q.contains("jump start") || q.contains("starter")) {
            lastTopic = "battery";
            return "⚡ **מדריך מומחה: מצבר מת והתנעה בכבלים**\n\n" +
                    "1. חבר כבל **אדום** לחיובי (+) במצבר תקין ואז ברכב התקוע.\n" +
                    "2. חבר כבל **שחור** לשלילי (-) במצבר תקין ואז לגוף מתכתי ברכב התקוע.\n" +
                    "3. הפעל רכב תורם ל-3 דקות ואז הנע.\n\n" +
                    "🎬 **סרטון הדרכה מומלץ ביוטיוב**:\n" +
                    "• [YouTube: How to Jump Start a Car Safely Step-by-Step]";
        }

        // 6. Tires, Brakes & Suspension (צמיגים / פנצ'ר / ברקסים / בלמים / בולמים)
        if (q.contains("פנצ'ר") || q.contains("תקר") || q.contains("גלגל") || q.contains("ברקס") || q.contains("בלמים") || q.contains("צמיג") || q.contains("brakes") || q.contains("tire")) {
            lastTopic = "brakes_tires";
            return "🔧 **מדריך מומחה: בלמים וצמיגים**\n\n" +
                    "• **חריקות בלימה**: שחיקת רפידות בלם.\n" +
                    "• **רעידות בהגה בלימה**: צלחות בלם עקומות.\n" +
                    "• **לחץ אוויר בצמיגים**: לבדוק פעם בחודש כשהצמיג קר (לפי מדבקת יצרן בדלת הנהג).\n\n" +
                    "🎬 **סרטון הדרכה מומלץ ביוטיוב**:\n" +
                    "• [YouTube: How to Change Flat Tire & Check Brake Pads]";
        }

        // 7. Engine Overheating & Coolant (התחממות מנוע / מים / נוזל קירור)
        if (q.contains("התחממות") || q.contains("חם") || q.contains("מים") || q.contains("נוזל קירור") || q.contains("overheat") || q.contains("coolant")) {
            lastTopic = "engine";
            return "🔥 **מדריך מומחה: התחממות מנוע**\n\n" +
                    "1. כבה מנוע מיד! אל תפתח פקק רדיאטור כשהמנוע חם.\n" +
                    "2. המתן 30 דקות לקירור מלא ובדוק נוזל קירור במיכל ההתפשטות.\n\n" +
                    "🎬 **סרטון הדרכה מומלץ ביוטיוב**:\n" +
                    "• [YouTube: Car Engine Overheating Causes & Emergency Fix]";
        }

        // 8. License Test, Insurance & Financing (טסט / ביטוח / מוסך / מימון)
        if (q.contains("טסט") || q.contains("ביטוח") || q.contains("מוסך") || q.contains("מימון") || q.contains("insurance") || q.contains("test")) {
            lastTopic = "ownership";
            return "📋 **מדריך מומחה: טסט שנתי, ביטוח ואחזקה**\n\n" +
                    "• **טסט שנתי**: אגרת רישוי משולמת + תעודת זהות + בדיקת אורות ובלמים.\n" +
                    "• **ביטוח רכב**: ביטוח חובה (גוף) + מקיף / צד ג' (רכוש).\n\n" +
                    "🎬 **סרטון הדרכה מומלץ ביוטיוב**:\n" +
                    "• [YouTube: Annual Car Inspection (Test) & Insurance Advice]";
        }

        // 9. Greetings & Identity
        if (q.contains("hello") || q.contains("hi") || q.contains("hey") || q.contains("how are you") || q.contains("שלום") || q.contains("היי") || q.contains("מה נשמע") || q.contains("מי אתה")) {
            lastTopic = "general";
            return "שלום רב! אני מומחה הרכב הראשי של Car4U 🤖🚗 (נושא נוכחי: " + lastTopic + ")\n\n" +
                    "אני יודע לענות על **כל שאלה בעולם הרכב**: צריכת דלק, דגמים, תקלות במנוע/גיר/מזגן, ביטוח וטסט.\n\n" +
                    "מה תרצה לשאול עכשיו?";
        }

        // 10. General Automotive Intelligence Synthesis for any other question
        lastTopic = "general_automotive";
        return "🤖 **תשובת מומחה הרכב הראשי של Car4U** ('" + query + "'):\n\n" +
                "ניתחתי את שאלתך בתחום הרכב (הודעה מס' " + turnCount + "). בתור מומחה רכב מקיף:\n" +
                "• **צריכת דלק ואחזקה**: רכבים היברידיים משיגים כ-1:20 ק\"מ/ליטר, בעוד רכבי בנזין רגילים משיגים כ-1:12 ק\"מ/ליטר.\n" +
                "• **תקלות ואבחון**: מומלץ לבדוק תמיד נוזלים (שמן ומים) ומתח מצבר (12V-14V).\n\n" +
                "🎬 **סרטון הדרכה מומלץ ביוטיוב**:\n" +
                "• [YouTube: Comprehensive Automotive Maintenance & Expert Car Advice]\n\n" +
                "שאל אותי עוד שאלה ואענה לך מיד בפירוט מלא!";
    }
}
