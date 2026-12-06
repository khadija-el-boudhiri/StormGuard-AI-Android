package com.example.meteo_projet.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meteo_projet.R;
import com.example.meteo_projet.models.HourlyForecast;

import java.util.List;

public class HourlyForecastAdapter extends RecyclerView.Adapter<HourlyForecastAdapter.ForecastViewHolder> {

    private final Context context;
    private final List<HourlyForecast> forecastList;

    public HourlyForecastAdapter(Context context, List<HourlyForecast> forecastList) {
        this.context = context;
        this.forecastList = forecastList;
    }

    @NonNull
    @Override
    public ForecastViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_hourly_forecast, parent, false);
        return new ForecastViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ForecastViewHolder holder, int position) {
        HourlyForecast item = forecastList.get(position);
        holder.bind(item, context);
    }

    @Override
    public int getItemCount() {
        return forecastList.size();
    }

    public static class ForecastViewHolder extends RecyclerView.ViewHolder {
        LinearLayout cardForecastLayout;
        TextView tvForecastTime;
        ImageView imgForecastIcon;
        TextView tvForecastTemp;
        TextView tvForecastIntensity;

        public ForecastViewHolder(@NonNull View itemView) {
            super(itemView);
            cardForecastLayout = itemView.findViewById(R.id.cardForecastLayout);
            tvForecastTime = itemView.findViewById(R.id.tvForecastTime);
            imgForecastIcon = itemView.findViewById(R.id.imgForecastIcon);
            tvForecastTemp = itemView.findViewById(R.id.tvForecastTemp);
            tvForecastIntensity = itemView.findViewById(R.id.tvForecastIntensity);
        }

        public void bind(HourlyForecast item, Context context) {
            tvForecastTime.setText(item.getTime());
            tvForecastTemp.setText(item.getTemperature());
            tvForecastIntensity.setText(item.getIntensity());

            if (item.getRiskLevel() != null) {
                tvForecastIntensity.setTextColor(ContextCompat.getColor(context, item.getRiskLevel().getColorResId()));
                tvForecastIntensity.setBackgroundResource(item.getRiskLevel().getDrawableResId());
                if (item.getRiskLevel() == com.example.meteo_projet.models.SeverityLevel.EXTREME) {
                    cardForecastLayout.setBackgroundResource(R.drawable.bg_card_severe);
                } else {
                    cardForecastLayout.setBackgroundResource(R.drawable.bg_card_normal);
                }
            }

            if ("cloud_lightning".equals(item.getIconType())) {
                imgForecastIcon.setImageResource(R.drawable.ic_warning_triangle);
            } else if ("warning".equals(item.getIconType())) {
                imgForecastIcon.setImageResource(R.drawable.ic_warning_triangle);
            } else if ("wave".equals(item.getIconType())) {
                imgForecastIcon.setImageResource(R.drawable.ic_wave_flood);
            } else {
                imgForecastIcon.setImageResource(R.drawable.ic_cloud);
            }
        }
    }
}