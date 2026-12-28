package com.example.cineverse.activities;

import com.example.cineverse.R;
import com.example.cineverse.adapters.ReviewAdapter;
import com.example.cineverse.database.AppDatabase;
import com.example.cineverse.database.ReviewDao;
import com.example.cineverse.models.Review;
import com.example.cineverse.network.MovieApi;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

public class ReviewsActivity extends AppCompatActivity {
    private ReviewDao dao;
    private MovieApi api;
    private ListView list;
    private TextView empty, count;
    private ProgressBar progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getDelegate().setLocalNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reviews);

        Toolbar toolbar = findViewById(R.id.p2ReviewsToolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Mes évaluations");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        list = findViewById(R.id.p2ReviewsList);
        list.setItemsCanFocus(false);
        empty = findViewById(R.id.p2ReviewsEmpty);
        count = findViewById(R.id.p2ReviewsCount);
        progress = findViewById(R.id.p2ReviewsProgress);
        dao = AppDatabase.getInstance(this).reviewDao();
        api = new MovieApi(this);

        list.setOnItemClickListener((parent, view, position, id) -> {
            Review item = (Review) parent.getItemAtPosition(position);
            startActivity(LibraryMedia.details(this, item.type, item.id));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualiserListe();
    }

    private void actualiserListe() {
        progress.setVisibility(View.VISIBLE);
        list.setEnabled(false);
        empty.setVisibility(View.GONE);
        Team.run(this, dao::getAll, items -> {
            progress.setVisibility(View.GONE);
            list.setAdapter(new ReviewAdapter(this, items, api, new ReviewAdapter.Listener() {
                @Override
                public void onEdit(Review item) {
                    startActivity(LibraryMedia.rating(ReviewsActivity.this, item.type,
                            item.id, item.title, item.poster));
                }

                @Override
                public void onDelete(Review item) {
                    confirmerSuppression(item);
                }
            }));
            list.setEnabled(true);
            count.setText("Mes avis (" + items.size() + ")");
            empty.setText("Aucune évaluation enregistrée");
            empty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
        }, () -> {
            progress.setVisibility(View.GONE);
            list.setEnabled(true);
            if (list.getAdapter() == null || list.getAdapter().isEmpty()) {
                empty.setText("Impossible de charger les évaluations.");
                empty.setVisibility(View.VISIBLE);
            }
        });
    }

    private void confirmerSuppression(Review item) {
        new AlertDialog.Builder(this)
                .setTitle("Supprimer cette évaluation ?")
                .setMessage(LibraryMedia.text(item.title))
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", (dialog, which) -> {
                    Team.run(this, () -> dao.delete(item), rows -> {
                        if (rows > 0) Toast.makeText(this, "Évaluation supprimée",
                                Toast.LENGTH_SHORT).show();
                        actualiserListe();
                    }, this::actualiserListe);
                }).show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        if (api != null) api.cancel();
        super.onDestroy();
    }
}
