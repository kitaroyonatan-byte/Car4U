package com.example.car4u;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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

import java.util.ArrayList;
import java.util.List;

public class CarCatalogActivity extends AppCompatActivity {

    private ImageView btnBack;
    private EditText etSearchCatalog;
    private LinearLayout carsContainer;
    private Button chipAll, chipToyota, chipHyundai, chipKia, chipTesla, chipSkoda;

    private CarDatabaseHelper dbHelper;
    private final List<CarModel> allCars = new ArrayList<>();
    private String currentFilter = "All";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_car_catalog);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnBack = findViewById(R.id.btnBack);
        etSearchCatalog = findViewById(R.id.etSearchCatalog);
        carsContainer = findViewById(R.id.carsContainer);
        chipAll = findViewById(R.id.chipAll);
        chipToyota = findViewById(R.id.chipToyota);
        chipHyundai = findViewById(R.id.chipHyundai);
        chipKia = findViewById(R.id.chipKia);
        chipTesla = findViewById(R.id.chipTesla);
        chipSkoda = findViewById(R.id.chipSkoda);

        btnBack.setOnClickListener(v -> finish());

        // Initialize car models list
        initCarsData();

        // Check if intent passed a specific brand filter
        String selectedBrand = getIntent().getStringExtra("SELECTED_BRAND");
        if (selectedBrand != null && !selectedBrand.isEmpty()) {
            currentFilter = selectedBrand;
        }

        displayCars("", currentFilter);

        // Filter chip clicks
        chipAll.setOnClickListener(v -> { currentFilter = "All"; displayCars(etSearchCatalog.getText().toString(), currentFilter); });
        chipToyota.setOnClickListener(v -> { currentFilter = "Toyota"; displayCars(etSearchCatalog.getText().toString(), currentFilter); });
        chipHyundai.setOnClickListener(v -> { currentFilter = "Hyundai"; displayCars(etSearchCatalog.getText().toString(), currentFilter); });
        chipKia.setOnClickListener(v -> { currentFilter = "Kia"; displayCars(etSearchCatalog.getText().toString(), currentFilter); });
        chipTesla.setOnClickListener(v -> { currentFilter = "Tesla"; displayCars(etSearchCatalog.getText().toString(), currentFilter); });
        chipSkoda.setOnClickListener(v -> { currentFilter = "Skoda"; displayCars(etSearchCatalog.getText().toString(), currentFilter); });

        // Search text watcher
        etSearchCatalog.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                displayCars(s.toString(), currentFilter);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void initCarsData() {
        dbHelper = new CarDatabaseHelper(this);
        allCars.clear();
        allCars.addAll(dbHelper.getAllCars());
    }

    private void displayCars(String query, String brandFilter) {
        carsContainer.removeAllViews();
        String q = query.toLowerCase().trim();

        int matchedCount = 0;
        for (CarModel car : allCars) {
            boolean matchesBrand = brandFilter.equals("All") || car.brand.equalsIgnoreCase(brandFilter);
            boolean matchesQuery = q.isEmpty() || car.name.toLowerCase().contains(q) || car.brand.toLowerCase().contains(q) || car.desc.toLowerCase().contains(q) || car.price.contains(q);

            if (matchesBrand && matchesQuery) {
                matchedCount++;
                addCarCard(car);
            }
        }

        if (matchedCount == 0) {
            TextView tvEmpty = new TextView(this);
            tvEmpty.setText("לא נמצאו רכבים התואמים את החיפוש 🚗");
            tvEmpty.setTextColor(Color.parseColor("#6B21A8"));
            tvEmpty.setTextSize(15);
            tvEmpty.setGravity(Gravity.CENTER);
            tvEmpty.setPadding(32, 64, 32, 64);
            carsContainer.addView(tvEmpty);
        }
    }

    private void addCarCard(CarModel car) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundResource(R.drawable.bg_glass_card);
        card.setPadding(24, 24, 24, 24);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 16);
        card.setLayoutParams(params);

        // Header row (Brand & Name + Price)
        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView tvName = new TextView(this);
        tvName.setText(car.name);
        tvName.setTextColor(Color.parseColor("#2E1065"));
        tvName.setTextSize(17);
        tvName.setTypeface(null, Typeface.BOLD);
        tvName.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvPrice = new TextView(this);
        tvPrice.setText(car.price);
        tvPrice.setTextColor(Color.parseColor("#7C3AED"));
        tvPrice.setTextSize(16);
        tvPrice.setTypeface(null, Typeface.BOLD);

        headerRow.addView(tvName);
        headerRow.addView(tvPrice);
        card.addView(headerRow);

        // Specs row
        TextView tvSpecs = new TextView(this);
        tvSpecs.setText("⚡ " + car.specs);
        tvSpecs.setTextColor(Color.parseColor("#6B21A8"));
        tvSpecs.setTextSize(13);
        tvSpecs.setPadding(0, 8, 0, 4);
        card.addView(tvSpecs);

        // Description
        TextView tvDesc = new TextView(this);
        tvDesc.setText(car.desc);
        tvDesc.setTextColor(Color.parseColor("#4B5563"));
        tvDesc.setTextSize(13);
        tvDesc.setPadding(0, 0, 0, 12);
        card.addView(tvDesc);

        // Ask AI Button
        Button btnAskAi = new Button(this);
        btnAskAi.setText("שאל את סייע ה-AI על דגם זה 🤖");
        btnAskAi.setTextColor(Color.parseColor("#7C3AED"));
        btnAskAi.setTextSize(13);
        btnAskAi.setBackgroundResource(R.drawable.bg_button_secondary);
        LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 42);
        btnAskAi.setLayoutParams(btnParams);
        btnAskAi.setOnClickListener(v -> {
            Intent intent = new Intent(CarCatalogActivity.this, AiAssistantActivity.class);
            intent.putExtra("PRESET_QUERY", "מידע מפורט והמלצות על " + car.name + " (מחיר: " + car.price + ")");
            startActivity(intent);
        });

        card.addView(btnAskAi);
        carsContainer.addView(card);
    }
}
