package com.example.meteo_projet;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class DetailRisqueActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_risque);
        findViewById(R.id.btnRetour).setOnClickListener(v -> finish());
    }
}