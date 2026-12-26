package com.example.car4u;

import android.app.AlertDialog;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.widget.NestedScrollView;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AiAssistantActivity extends AppCompatActivity {

    private LinearLayout chatContainer;
    private NestedScrollView chatScrollView;
    private EditText etMessage;
    private ImageView btnSend;
    private ImageView btnBack;
    private TextView tvServerStatus;
    private Button chip1, chip2, chip3;

    private final List<String> conversationHistory = new ArrayList<>();
    private final AiAgentClient agentClient = new AiAgentClient();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private boolean isWaitingForResponse = false;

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
        tvServerStatus = findViewById(R.id.tvServerStatus);
        chip1 = findViewById(R.id.chip1);
        chip2 = findViewById(R.id.chip2);
        chip3 = findViewById(R.id.chip3);

        btnBack.setOnClickListener(v -> finish());

        tvServerStatus.setOnClickListener(v -> showServerUrlDialog());

        btnSend.setOnClickListener(v -> submitCurrentInput());
        etMessage.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                submitCurrentInput();
                return true;
            }
            return false;
        });

        chip1.setOnClickListener(v -> sendMessage("איזה רכב משפחתי או עירוני יש עד 170,000 שקל?"));
        chip2.setOnClickListener(v -> sendMessage("מה הרכב החשמלי עם הטווח הכי גדול במסד הנתונים?"));
        chip3.setOnClickListener(v -> sendMessage("איזה רכבים יש עם הכי הרבה כוח סוס או 7 מקומות?"));

        String preset = getIntent().getStringExtra("PRESET_QUERY");
        if (preset != null && !preset.isEmpty()) {
            sendMessage(preset);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }

    private void submitCurrentInput() {
        String text = etMessage.getText().toString().trim();
        if (!TextUtils.isEmpty(text)) {
            sendMessage(text);
            etMessage.setText("");
        }
    }

    private void sendMessage(String userText) {
        if (isWaitingForResponse) {
            Toast.makeText(this, "ממתין לתשובה מהסוכן...", Toast.LENGTH_SHORT).show();
            return;
        }

        addUserBubble(userText);
        conversationHistory.add("User: " + userText);
        scrollToBottom();

        isWaitingForResponse = true;
        btnSend.setEnabled(false);
        btnSend.setAlpha(0.5f);

        LinearLayout loadingBubble = addBotBubble("חושב ובודק במסד הנתונים של הרכבים... 🤖", null);
        scrollToBottom();

        String serverUrl = AiAgentClient.getServerUrl(this);
        List<String> historySnapshot = new ArrayList<>(conversationHistory);

        executor.execute(() -> {
            AiAgentClient.AgentResponse response = agentClient.ask(serverUrl, userText, historySnapshot);
            runOnUiThread(() -> {
                chatContainer.removeView(loadingBubble);
                isWaitingForResponse = false;
                btnSend.setEnabled(true);
                btnSend.setAlpha(1f);

                if (response.success) {
                    String displayAnswer = response.answer;
                    if (TextUtils.isEmpty(displayAnswer)) {
                        displayAnswer = "לא התקבלה תשובה מהסוכן.";
                    }
                    String meta = null;
                    if (response.sqlQuery != null && !response.sqlQuery.isEmpty()) {
                        meta = "SQL (" + response.rowsCount + " תוצאות): " + response.sqlQuery;
                    } else if (!response.relevant) {
                        meta = "סינון נושא: שאלה מחוץ לתחום Car4U";
                    }
                    addBotBubble(displayAnswer, meta);
                    conversationHistory.add("AI: " + displayAnswer);
                } else {
                    String offlineMsg = "לא ניתן להתחבר לשרת ה-AI המקומי (agy CLI).\n"
                            + "כתובת שרת: " + serverUrl + "\n"
                            + "שגיאה: " + response.errorMessage + "\n\n"
                            + "כדי להפעיל את הסוכן עם המנוי שלך ל-Gemini:\n"
                            + "python3 server/car4u_agent_server.py\n"
                            + "(לשינוי כתובת השרת לחץ על הכותרת למעלה)";
                    addBotBubble(offlineMsg, "מצב לא מקוון");
                }
                scrollToBottom();
            });
        });
    }

    private void showServerUrlDialog() {
        EditText input = new EditText(this);
        input.setText(AiAgentClient.getServerUrl(this));
        input.setHint("http://10.0.2.2:8080");
        input.setPadding(48, 32, 48, 32);

        new AlertDialog.Builder(this)
                .setTitle("כתובת שרת agy CLI")
                .setMessage("באמולטור: http://10.0.2.2:8080\nבטלפון פיזי: כתובת ה-IP של המחשב ברשת המקומית")
                .setView(input)
                .setPositiveButton("שמור", (dialog, which) -> {
                    AiAgentClient.setServerUrl(this, input.getText().toString());
                    Toast.makeText(this, "נשמר: " + AiAgentClient.getServerUrl(this), Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("ביטול", null)
                .show();
    }

    private void scrollToBottom() {
        chatScrollView.post(() -> chatScrollView.fullScroll(NestedScrollView.FOCUS_DOWN));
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

    private LinearLayout addBotBubble(String message, String metaText) {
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

        LinearLayout contentBox = new LinearLayout(this);
        contentBox.setOrientation(LinearLayout.VERTICAL);
        contentBox.setBackgroundResource(R.drawable.bg_chat_bot);
        contentBox.setPadding(32, 24, 32, 24);
        LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        contentBox.setLayoutParams(boxParams);

        TextView tv = new TextView(this);
        tv.setText(message);
        tv.setTextColor(Color.parseColor("#2E1065"));
        tv.setTextSize(15);
        tv.setLineSpacing(6f, 1f);
        contentBox.addView(tv);

        if (!TextUtils.isEmpty(metaText)) {
            TextView tvMeta = new TextView(this);
            tvMeta.setText(metaText);
            tvMeta.setTextColor(Color.parseColor("#6B21A8"));
            tvMeta.setTextSize(11);
            tvMeta.setPadding(0, 12, 0, 0);
            contentBox.addView(tvMeta);
        }

        botLayout.addView(botIcon);
        botLayout.addView(contentBox);
        chatContainer.addView(botLayout);
        return botLayout;
    }
}
