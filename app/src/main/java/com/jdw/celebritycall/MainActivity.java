package com.jdw.celebritycall;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private EditText inputQuery;
    private AppCompatButton btnRecommend, btnReset, btnShare;
    private LinearLayout resultsList;
    private View resultsCard;

    // Store last shown suggestions for sharing
    private String lastShareSuggestions = "";

    private static final Map<String, List<Movie>> genreMovies = new HashMap<>();
    private static final List<Movie> defaultMovies = new ArrayList<>();

    // Movie class for title and blurb
    static class Movie {
        String title;
        String blurb;
        Movie(String title, String blurb) {
            this.title = title;
            this.blurb = blurb;
        }
    }

    static {
        // List of 30 common genres
        String[] genres = {
                "action", "adventure", "animation", "comedy", "crime", "drama", "fantasy", "historical", "horror",
                "mystery", "romance", "sci-fi", "thriller", "western", "family", "war", "sports", "musical",
                "biography", "documentary", "superhero", "spy", "noir", "teen", "political", "disaster",
                "dystopian", "period", "road", "coming of age"
        };

        // Action sample
        List<Movie> actionMovies = new ArrayList<>();
        actionMovies.add(new Movie("Die Hard", "A New York cop single-handedly battles terrorists in a skyscraper."));
        actionMovies.add(new Movie("Mad Max: Fury Road", "A high-octane chase through a post-apocalyptic wasteland."));
        actionMovies.add(new Movie("John Wick", "An ex-hitman seeks vengeance with relentless precision."));
        actionMovies.add(new Movie("The Dark Knight", "Batman faces the Joker in a gritty crime saga."));
        actionMovies.add(new Movie("Gladiator", "A betrayed Roman general seeks revenge as a gladiator."));
        for (int i = 6; i <= 20; i++) {
            actionMovies.add(new Movie("Action Movie " + i, "An adrenaline-fueled adventure number " + i + "."));
        }
        genreMovies.put("action", actionMovies);

        // Romance sample
        List<Movie> romanceMovies = new ArrayList<>();
        romanceMovies.add(new Movie("The Notebook", "A heartfelt love story spanning decades."));
        romanceMovies.add(new Movie("Pride & Prejudice", "A classic tale of love and misunderstanding."));
        romanceMovies.add(new Movie("La La Land", "Two dreamers fall in and out of love in Los Angeles."));
        romanceMovies.add(new Movie("Titanic", "A romance blossoms aboard the ill-fated ship."));
        romanceMovies.add(new Movie("Before Sunrise", "Two strangers connect during a night in Vienna."));
        for (int i = 6; i <= 20; i++) {
            romanceMovies.add(new Movie("Romance Movie " + i, "A moving romance story number " + i + "."));
        }
        genreMovies.put("romance", romanceMovies);

        // Horror sample
        List<Movie> horrorMovies = new ArrayList<>();
        horrorMovies.add(new Movie("The Shining", "A family is haunted by supernatural forces in an isolated hotel."));
        horrorMovies.add(new Movie("Get Out", "A young man uncovers chilling secrets at his girlfriend's home."));
        horrorMovies.add(new Movie("Hereditary", "A family's dark history comes to terrifying life."));
        horrorMovies.add(new Movie("A Nightmare on Elm Street", "A killer stalks his victims through their dreams."));
        horrorMovies.add(new Movie("The Conjuring", "Paranormal investigators confront evil in a haunted house."));
        for (int i = 6; i <= 20; i++) {
            horrorMovies.add(new Movie("Horror Movie " + i, "A chilling horror tale number " + i + "."));
        }
        genreMovies.put("horror", horrorMovies);

        // Add ALL other genres generically, 20 movies each
        for (String genre : genres) {
            if (genreMovies.containsKey(genre)) continue;
            List<Movie> movies = new ArrayList<>();
            for (int i = 1; i <= 20; i++) {
                movies.add(new Movie(capitalize(genre) + " Movie " + i, "A must-watch " + genre + " movie, number " + i + "."));
            }
            genreMovies.put(genre, movies);
        }

        // Default suggestions for unknown genres
        defaultMovies.add(new Movie("Inception", "A mind-bending thriller about dreams within dreams."));
        defaultMovies.add(new Movie("Forrest Gump", "A heartwarming story of life's unexpected journey."));
        defaultMovies.add(new Movie("The Godfather", "A gripping saga of crime and family."));
        defaultMovies.add(new Movie("The Matrix", "A hacker discovers reality is not what it seems."));
        defaultMovies.add(new Movie("Pulp Fiction", "Intersecting stories in a stylish crime drama."));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputQuery = findViewById(R.id.inputQuery);
        btnRecommend = findViewById(R.id.btnRecommend);
        btnReset = findViewById(R.id.btnReset);
        btnShare = findViewById(R.id.btnShare);
        resultsList = findViewById(R.id.resultsList);
        resultsCard = findViewById(R.id.resultsCard);

        btnRecommend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                recommendMovies();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetForm();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareSuggestions();
            }
        });
    }

    private void recommendMovies() {
        String query = inputQuery.getText().toString().trim().toLowerCase();
        if (TextUtils.isEmpty(query)) {
            Toast.makeText(this, "Please enter a genre or movie name.", Toast.LENGTH_SHORT).show();
            return;
        }

        // Try to match genre
        List<Movie> suggestions = null;
        for (String genre : genreMovies.keySet()) {
            if (query.contains(genre)) {
                suggestions = genreMovies.get(genre);
                break;
            }
        }

        // If not a genre, match by favorite movie title (simple contains)
        if (suggestions == null) {
            for (List<Movie> movies : genreMovies.values()) {
                for (Movie movie : movies) {
                    if (movie.title.toLowerCase().contains(query)) {
                        suggestions = movies;
                        break;
                    }
                }
                if (suggestions != null) break;
            }
        }

        // If still nothing, use default
        if (suggestions == null) {
            suggestions = defaultMovies;
        }

        resultsList.removeAllViews();
        StringBuilder shareBuilder = new StringBuilder();
        int count = 0;
        for (Movie movie : suggestions) {
            if (count++ >= 4) break; // Show up to 4
            String movieText = "• " + movie.title + "\n" + movie.blurb;
            TextView tv = new TextView(this);
            tv.setText(movieText);
            tv.setTextSize(16f);
            tv.setTextColor(0xFF222222);
            tv.setPadding(0, 0, 0, 24);
            resultsList.addView(tv);

            shareBuilder.append(movieText).append("\n\n");
        }
        lastShareSuggestions = shareBuilder.toString().trim();

        resultsCard.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void resetForm() {
        inputQuery.setText("");
        resultsList.removeAllViews();
        resultsCard.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
        lastShareSuggestions = "";
    }

    private void shareSuggestions() {
        if (TextUtils.isEmpty(lastShareSuggestions)) {
            Toast.makeText(this, "No suggestions to share.", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, lastShareSuggestions);
        sendIntent.setType("text/plain");
        startActivity(Intent.createChooser(sendIntent, "Share movie suggestions"));
    }

    private static String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}