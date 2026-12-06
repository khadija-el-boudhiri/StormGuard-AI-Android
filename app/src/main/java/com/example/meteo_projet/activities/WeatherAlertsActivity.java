package com.example.meteo_projet.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meteo_projet.R;
import com.example.meteo_projet.adapters.WeatherAlertAdapter;
import com.example.meteo_projet.data.MockWeatherRepository;
import com.example.meteo_projet.data.PreferencesManager;
import com.example.meteo_projet.models.WeatherAlert;
import com.example.meteo_projet.services.NotificationHelper;

import java.util.List;

/**
 * Activity 1 : Official Weather Alerts (Centre d'alertes météorologiques)
 * 
 * Rôle : Présente l'alerte météorologique critique principale (CardView dominante en haut)
 * et la liste des alertes secondaires (RecyclerView en bas).
 * 
 * Concepts du cours appliqués :
 * - Lifecycle Android (onCreate).
 * - Component Binding (findViewById).
 * - Navigation inter-Activities via Intent et putExtra().
 * - Menu contextuel dynamique via PopupMenu.
 * - Architecture découplée via Repository Pattern (MockWeatherRepository).
 * - Persistance locale légère (PreferencesManager / SharedPreferences).
 */
public class WeatherAlertsActivity extends AppCompatActivity {

    public static final String EXTRA_ALERT_ID = "EXTRA_ALERT_ID";

    private MockWeatherRepository repository;
    private PreferencesManager preferencesManager;

    private WeatherAlert criticalAlert;

    private RecyclerView rvOtherAlerts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_weather_alerts);

        // Initialisation de la source de données et du gestionnaire de préférences
        repository = MockWeatherRepository.getInstance();
        preferencesManager = new PreferencesManager(this);

        initViews();
        bindData();
    }

    /**
     * Initialise les vues graphiques et attache les écouteurs d'événements (Listeners).
     */
    private void initViews() {
        ImageView btnHeaderBack = findViewById(R.id.btnHeaderBack);
        ImageView btnHeaderMenu = findViewById(R.id.btnHeaderMenu);

        // Navigation de retour
        if (btnHeaderBack != null) {
            btnHeaderBack.setOnClickListener(v -> finish());
        }

        // Menu à trois points supérieur (Options Menu)
        if (btnHeaderMenu != null) {
            btnHeaderMenu.setOnClickListener(this::showHeaderOptionsMenu);
        }

        // Configuration de la RecyclerView pour la liste des autres alertes
        rvOtherAlerts = findViewById(R.id.rvOtherAlerts);
        rvOtherAlerts.setLayoutManager(new LinearLayoutManager(this));

        // Accès rapide à l'Assistant IA
        View btnNavAiAssistant = findViewById(R.id.btnNavAiAssistant);
        if (btnNavAiAssistant != null) {
            btnNavAiAssistant.setOnClickListener(v -> {
                Intent intent = new Intent(WeatherAlertsActivity.this, AiAssistantActivity.class);
                if (criticalAlert != null) {
                    intent.putExtra(EXTRA_ALERT_ID, criticalAlert.getId());
                }
                startActivity(intent);
            });
        }
    }

    /**
     * Charge les données depuis le Repository et alimente les composants de l'interface.
     */
    private void bindData() {
        criticalAlert = repository.getCriticalAlert();
        List<WeatherAlert> otherAlerts = repository.getNormalAlerts();

        // Affichage de la carte d'alerte critique principale (Severe / Extreme)
        if (criticalAlert != null) {
            TextView tvCriticalSeverityLabel = findViewById(R.id.tvCriticalSeverityLabel);
            TextView tvCriticalTitle = findViewById(R.id.tvCriticalTitle);
            TextView tvCriticalDescription = findViewById(R.id.tvCriticalDescription);
            TextView tvCriticalRegion = findViewById(R.id.tvCriticalRegion);
            TextView tvCriticalTime = findViewById(R.id.tvCriticalTime);
            View btnCriticalViewDetails = findViewById(R.id.btnCriticalViewDetails);

            tvCriticalSeverityLabel.setText(criticalAlert.getSeverityLevel().getDisplayLabel());
            tvCriticalSeverityLabel.setTextColor(ContextCompat.getColor(this, criticalAlert.getSeverityLevel().getColorResId()));
            tvCriticalTitle.setText(criticalAlert.getTitle());
            tvCriticalDescription.setText(criticalAlert.getDescription());
            tvCriticalRegion.setText(criticalAlert.getRegion());
            tvCriticalTime.setText(criticalAlert.getValidPeriod());

            btnCriticalViewDetails.setOnClickListener(v -> openAlertDetails(criticalAlert.getId()));
            findViewById(R.id.cardCriticalAlert).setOnClickListener(v -> openAlertDetails(criticalAlert.getId()));
        }

        // Alimentation du RecyclerView Adapter pour les alertes secondaires
        WeatherAlertAdapter adapter = new WeatherAlertAdapter(this, otherAlerts, new WeatherAlertAdapter.OnAlertClickListener() {
            @Override
            public void onAlertClick(WeatherAlert alert) {
                openAlertDetails(alert.getId());
            }

            @Override
            public void onOverflowClick(View view, WeatherAlert alert) {
                showItemPopupMenu(view, alert);
            }
        });
        rvOtherAlerts.setAdapter(adapter);
    }

    /**
     * Ouvre l'Activity de détails pour l'alerte sélectionnée en transmettant son ID unique.
     * 
     * @param alertId Identifiant unique de l'alerte à charger
     */
    private void openAlertDetails(String alertId) {
        Intent intent = new Intent(WeatherAlertsActivity.this, AlertDetailsActivity.class);
        intent.putExtra(EXTRA_ALERT_ID, alertId);
        startActivity(intent);
    }

    /**
     * Affiche un PopupMenu sur l'élément de la liste sélectionné.
     */
    private void showItemPopupMenu(View anchorView, WeatherAlert alert) {
        PopupMenu popupMenu = new PopupMenu(this, anchorView);
        popupMenu.getMenuInflater().inflate(R.menu.menu_alert_popup, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_popup_view_details) {
                openAlertDetails(alert.getId());
                return true;
            } else if (itemId == R.id.action_popup_ai_assistant) {
                Intent intent = new Intent(WeatherAlertsActivity.this, AiAssistantActivity.class);
                intent.putExtra(EXTRA_ALERT_ID, alert.getId());
                startActivity(intent);
                return true;
            } else if (itemId == R.id.action_popup_mark_read) {
                preferencesManager.markAlertAsRead(alert.getId());
                alert.setRead(true);
                Toast.makeText(this, "Alerte marquée comme lue", Toast.LENGTH_SHORT).show();
                return true;
            }
            return false;
        });
        popupMenu.show();
    }

    /**
     * Affiche le menu d'options principal déclenché par l'icône à trois points supérieure.
     */
    private void showHeaderOptionsMenu(View anchorView) {
        PopupMenu popupMenu = new PopupMenu(this, anchorView);
        popupMenu.getMenuInflater().inflate(R.menu.menu_main, popupMenu.getMenu());
        popupMenu.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.action_ai_assistant) {
                Intent intent = new Intent(this, AiAssistantActivity.class);
                startActivity(intent);
                return true;
            } else if (itemId == R.id.action_demo_notification) {
                NotificationHelper.sendDemoNotification(this, criticalAlert != null ? criticalAlert : repository.getCriticalAlert());
                Toast.makeText(this, "Notification démo envoyée !", Toast.LENGTH_SHORT).show();
                return true;
            } else if (itemId == R.id.action_user_profile) {
                Intent intent = new Intent(this, ProfileActivity.class);
                startActivity(intent);
                return true;
            }
            return false;
        });
        popupMenu.show();
    }
}