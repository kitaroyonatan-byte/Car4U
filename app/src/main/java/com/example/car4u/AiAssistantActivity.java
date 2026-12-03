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

public class AiAssistantActivity extends AppCompatActivity {

    private LinearLayout chatContainer;
    private NestedScrollView chatScrollView;
    private EditText etMessage;
    private ImageView btnSend;
    private ImageView btnBack;
    private Button chip1, chip2, chip3;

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

        chip1.setOnClickListener(v -> sendMessage("מחפש רכב משפחתי עד 120,000 ₪"));
        chip2.setOnClickListener(v -> sendMessage("מה הרכב החשמלי הכי מומלץ כיום?"));
        chip3.setOnClickListener(v -> sendMessage("אני רוצה רכב ספורטיבי ומהיר עם ביצועים גבוהים"));
    }

    private void sendMessage(String userText) {
        // 1. Add User Message Bubble
        addUserBubble(userText);

        // 2. Generate AI Response Logic
        String aiResponse = generateAiResponse(userText);
        
        // Delay response slightly for natural feel
        chatContainer.postDelayed(() -> {
            addBotBubble(aiResponse);
            chatScrollView.fullScroll(NestedScrollView.FOCUS_DOWN);
        }, 600);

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

    private String generateAiResponse(String query) {
        String q = query.toLowerCase();
        if (q.contains("חשמלי") || q.contains("טסלה") || q.contains("byd")) {
            return "🤖 ניתוח AI לרכבים חשמליים בולטים בישראל:\n\n" +
                    "1. BYD Atto 3 / Dolphin: התמורה הטובה ביותר למחיר, טווח נסיעה של כ-420 ק\"מ, תא נוסעים עשיר.\n" +
                    "2. Tesla Model 3: ביצועים מדהימים, תאוצה ל-100 קמ\"ש ב-4.4 שניות, תשתית טעינה מעולה.\n" +
                    "3. Hyundai Ioniq 5: טעינה סופר-מהירה ועיצוב עתידני ומרווח מאוד.\n\n" +
                    "רוצה שאפרט עוד על אחד מהדגמים?";
        } else if (q.contains("ספורטיבי") || q.contains("מהיר") || q.contains("ביצועים")) {
            return "🏎️ המלצות AI לרכבים ספורטיביים:\n\n" +
                    "1. Cupra Formentor (2.0L Turbo / 310 כ\"ס): קרוסאובר ספורטיבי עוצמתי עם אחיזת כביש מטורפת.\n" +
                    "2. Golf GTI: קלאסיקה של ביצועים, זריזות והנאה מנהיגה.\n" +
                    "3. BMW 330i: יוקרה, הנעה אחורית ודינמיקת נהיגה מושלמת.\n\n" +
                    "איזה סגנון נהיגה את/ה מעדיף/ה?";
        } else if (q.contains("משפחתי") || q.contains("120") || q.contains("תקציב")) {
            return "💰 המלצות AI לרכב משפחתי בתקציב נגיש:\n\n" +
                    "1. Toyota Corolla Hybrid: אמינות מוחלטת, צריכת דלק של 1:22 ק\"מ/ליטר וסחירות מעולה.\n" +
                    "2. Skoda Octavia: תא מטען ענקי, נוחות נסיעה ומנוע טורבו חסכוני.\n" +
                    "3. Kia Niro Hybrid: קרוסאובר משפחתי גבוה ונוח עם חיסכון ניכר בדלק.";
        } else if (q.contains("7") || q.contains("מקומות") || q.contains("גדול")) {
            return "👨‍👩‍👧‍👦 המלצות AI לרכבי 7 מקומות:\n\n" +
                    "1. Mitsubishi Outlander: 7 מקומות אמין מאוד, מבוקש בשוק המשומשות.\n" +
                    "2. Skoda Kodiaq: מרווח, איכותי וחזק למשפחות גדולות.\n" +
                    "3. Kia Sorento Hybrid: יוקרתי, חסכוני ומאובזר בטכנולוגיית בטיחות מתקדמת.";
        } else {
            return "🤖 הבנתי את בקשתך!\nלפי נתוני השוק והמפרטים:\n" +
                    "רכבים מומלצים בקטגוריה זו הם טויוטה קורולה, יונדאי טוסון וטסלה מודל 3.\n\n" +
                    "תוכל להזין תקציב מדויק או דרישה ספציפית (למשל סוג מנוע, נפח תא מטען או שנתון) ואשמח להתאים לך פתרון מדוייק!";
        }
    }
}
