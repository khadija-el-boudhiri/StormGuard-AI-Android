package com.example.meteo_projet.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meteo_projet.R;
import com.example.meteo_projet.models.WeatherAlert;

import java.util.List;

/**
 * Adapter : WeatherAlertAdapter
 * 
 * Rôle : Assure la liaison entre la liste d'objets WeatherAlert et le composant RecyclerView
 * des alertes secondaires dans WeatherAlertsActivity.
 * 
 * Concept du cours :
 * - ViewHolder Pattern : Évite les appels répétitifs coûteux à findViewById().
 * - Pattern Listener / Callback : Transmet les événements de clic d'un élément vers l'Activity.
 */
public class WeatherAlertAdapter extends RecyclerView.Adapter<WeatherAlertAdapter.AlertViewHolder> {

    public interface OnAlertClickListener {
        void onAlertClick(WeatherAlert alert);
        void onOverflowClick(View view, WeatherAlert alert);
    }

    private final Context context;
    private final List<WeatherAlert> alertList;
    private final OnAlertClickListener listener;

    public WeatherAlertAdapter(Context context, List<WeatherAlert> alertList, OnAlertClickListener listener) {
        this.context = context;
        this.alertList = alertList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AlertViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_weather_alert, parent, false);
        return new AlertViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AlertViewHolder holder, int position) {
        WeatherAlert alert = alertList.get(position);
        holder.bind(alert, listener, context);
    }

    @Override
    public int getItemCount() {
        return alertList.size();
    }

    public static class AlertViewHolder extends RecyclerView.ViewHolder {
        ImageView imgAlertIcon;
        TextView tvAlertTitle;
        TextView tvSeverityBadge;
        TextView tvAlertRegion;
        TextView tvAlertTime;
        ImageView btnOverflowMenu;

        public AlertViewHolder(@NonNull View itemView) {
            super(itemView);
            imgAlertIcon = itemView.findViewById(R.id.imgAlertIcon);
            tvAlertTitle = itemView.findViewById(R.id.tvAlertTitle);
            tvSeverityBadge = itemView.findViewById(R.id.tvSeverityBadge);
            tvAlertRegion = itemView.findViewById(R.id.tvAlertRegion);
            tvAlertTime = itemView.findViewById(R.id.tvAlertTime);
            btnOverflowMenu = itemView.findViewById(R.id.btnOverflowMenu);
        }

        public void bind(WeatherAlert alert, OnAlertClickListener listener, Context context) {
            tvAlertTitle.setText(alert.getTitle());
            tvAlertRegion.setText(alert.getRegion());
            tvAlertTime.setText(alert.getValidPeriod());

            tvSeverityBadge.setText(alert.getSeverityLevel().getDisplayLabel());
            tvSeverityBadge.setTextColor(ContextCompat.getColor(context, alert.getSeverityLevel().getColorResId()));
            tvSeverityBadge.setBackgroundResource(alert.getSeverityLevel().getDrawableResId());

            if ("wave".equals(alert.getIconType())) {
                imgAlertIcon.setImageResource(R.drawable.ic_wave_flood);
            } else if ("warning".equals(alert.getIconType())) {
                imgAlertIcon.setImageResource(R.drawable.ic_warning_triangle);
            } else {
                imgAlertIcon.setImageResource(R.drawable.ic_cloud);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onAlertClick(alert);
            });

            btnOverflowMenu.setOnClickListener(v -> {
                if (listener != null) listener.onOverflowClick(v, alert);
            });
        }
    }
}