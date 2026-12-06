package com.example.meteo_projet.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meteo_projet.R;
import com.example.meteo_projet.adapters.HourlyForecastAdapter;
import com.example.meteo_projet.data.MockWeatherRepository;
import com.example.meteo_projet.models.HourlyForecast;
import com.example.meteo_projet.models.WeatherAlert;
import com.example.meteo_projet.services.NotificationHelper;

import java.util.List;

public class AlertDetailsActivity extends AppCompatActivity {

    private WeatherAlert alert;
    private List<HourlyForecast> hourlyForecasts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alert_details);

        String alertId = getIntent().getStringExtra(WeatherAlertsActivity.EXTRA_ALERT_ID);
        MockWeatherRepository repository = MockWeatherRepository.getInstance();

        alert = repository.getAlertById(alertId);
        hourlyForecasts = repository.getHourlyForecastsForAlert(alert.getId());

        initViews();
        bindData();
    }

    private void initViews() {
        ImageView btnHeaderBack = findViewById(R.id.btnHeaderBack);
        btnHeaderBack.setOnClickListener(v -> finish());

        View btnAskAiWithContext = findViewById(R.id.btnAskAiWithContext);
        btnAskAiWithContext.setOnClickListener(v -> {
            Intent intent = new Intent(AlertDetailsActivity.this, AiAssistantActivity.class);
            intent.putExtra(WeatherAlertsActivity.EXTRA_ALERT_ID, alert.getId());
            startActivity(intent);
        });

        View btnTriggerDemoNotification = findViewById(R.id.btnTriggerDemoNotification);
        btnTriggerDemoNotification.setOnClickListener(v -> {
            NotificationHelper.sendDemoNotification(this, alert);
            Toast.makeText(this, "Notification démo envoyée pour: " + alert.getTitle(), Toast.LENGTH_SHORT).show();
        });
    }

    private void bindData() {
        if (alert == null) return;

        LinearLayout layoutAlertCardBg = findViewById(R.id.layoutAlertCardBg);
        ImageView imgDetailsIcon = findViewById(R.id.imgDetailsIcon);
        TextView tvDetailsSeverityBadge = findViewById(R.id.tvDetailsSeverityBadge);
        TextView tvDetailsTitle = findViewById(R.id.tvDetailsTitle);
        TextView tvDetailsDescription = findViewById(R.id.tvDetailsDescription);
        TextView tvDetailsRegion = findViewById(R.id.tvDetailsRegion);
        TextView tvDetailsTime = findViewById(R.id.tvDetailsTime);

        tvDetailsTitle.setText(alert.getTitle());
        tvDetailsDescription.setText(alert.getDescription());
        tvDetailsRegion.setText(alert.getRegion());
        tvDetailsTime.setText(alert.getValidPeriod());

        tvDetailsSeverityBadge.setText(alert.getSeverityLevel().getDisplayLabel());
        tvDetailsSeverityBadge.setTextColor(ContextCompat.getColor(this, alert.getSeverityLevel().getColorResId()));
        tvDetailsSeverityBadge.setBackgroundResource(alert.getSeverityLevel().getDrawableResId());

        if (alert.isCritical()) {
            layoutAlertCardBg.setBackgroundResource(R.drawable.bg_card_severe);
            imgDetailsIcon.setImageResource(R.drawable.ic_warning_triangle);
        } else {
            layoutAlertCardBg.setBackgroundResource(R.drawable.bg_card_normal);
            if ("wave".equals(alert.getIconType())) {
                imgDetailsIcon.setImageResource(R.drawable.ic_wave_flood);
            } else {
                imgDetailsIcon.setImageResource(R.drawable.ic_cloud);
            }
        }

        // Setup 6-Hour Forecast RecyclerView
        RecyclerView rvHourlyForecast = findViewById(R.id.rvHourlyForecast);
        rvHourlyForecast.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        HourlyForecastAdapter adapter = new HourlyForecastAdapter(this, hourlyForecasts);
        rvHourlyForecast.setAdapter(adapter);

        // Populate Precautions
        LinearLayout containerPrecautions = findViewById(R.id.containerPrecautions);
        containerPrecautions.removeAllViews();

        if (alert.getPrecautions() != null && !alert.getPrecautions().isEmpty()) {
            for (String precaution : alert.getPrecautions()) {
                TextView tvBullet = new TextView(this);
                tvBullet.setText("• " + precaution);
                tvBullet.setTextColor(ContextCompat.getColor(this, R.color.text_body));
                tvBullet.setTextSize(14f);
                tvBullet.setPadding(0, 6, 0, 6);
                containerPrecautions.addView(tvBullet);
            }
        }

        // Clicking safety card shows detailed AlertDialog
        findViewById(R.id.containerPrecautions).setOnClickListener(v -> showPrecautionsDialog());
    }

    private void showPrecautionsDialog() {
        StringBuilder sb = new StringBuilder();
        if (alert.getPrecautions() != null) {
            for (String p : alert.getPrecautions()) {
                sb.append("• ").append(p).append("\n\n");
            }
        }

        new AlertDialog.Builder(this)
                .setTitle("Consignes de sécurité - " + alert.getTitle())
                .setMessage(sb.toString().trim())
                .setPositiveButton("J'ai compris", (dialog, which) -> dialog.dismiss())
                .show();
    }
}