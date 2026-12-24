package com.example.car4u;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HomeActivity extends AppCompatActivity {

    private Button btnStartAi;
    private Button btnSearchGps;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnStartAi = findViewById(R.id.btnStartAi);
        btnSearchGps = findViewById(R.id.btnSearchGps);
        bottomNavigationView = findViewById(R.id.bottomNavigation);

        // מותגי רכב
        findViewById(R.id.cardToyota).setOnClickListener(v -> openCatalog("Toyota"));
        findViewById(R.id.cardHyundai).setOnClickListener(v -> openCatalog("Hyundai"));
        findViewById(R.id.cardKia).setOnClickListener(v -> openCatalog("Kia"));
        findViewById(R.id.cardTesla).setOnClickListener(v -> openCatalog("Tesla"));
        findViewById(R.id.cardSkoda).setOnClickListener(v -> openCatalog("Skoda"));

        // כפתור הפעלת עוזר ה-AI לבחירת רכב
        btnStartAi.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, AiAssistantActivity.class);
            startActivity(intent);
        });

        // כפתור איתור סוכנויות ב-GPS
        btnSearchGps.setOnClickListener(v -> {
            Toast.makeText(HomeActivity.this, "מחפש סוכנויות רכב בסביבתך ב-GPS 📍", Toast.LENGTH_SHORT).show();
        });

        // סרגל ניווט תחתון
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_home) {
                return true;
            } else if (itemId == R.id.nav_catalog) {
                openCatalog("All");
                return true;
            } else if (itemId == R.id.nav_ai) {
                Intent intent = new Intent(HomeActivity.this, AiAssistantActivity.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.nav_gps) {
                Toast.makeText(HomeActivity.this, "איתור סוכנויות רכב ב-GPS 📍", Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });
    }

    private void openCatalog(String brand) {
        Intent intent = new Intent(HomeActivity.this, CarCatalogActivity.class);
        intent.putExtra("SELECTED_BRAND", brand);
        startActivity(intent);
    }
}
