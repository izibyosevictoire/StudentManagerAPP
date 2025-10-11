package com.example.studentmanagerapp;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class StatisticsActivity extends AppCompatActivity {

    private TextView tvTotalUsers, tvMaleCount, tvFemaleCount, tvMostCommonHobby;
    private Button btnBack;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistics);

        // Show back arrow in ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Statistics");
        }

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        // Find Views
        tvTotalUsers = findViewById(R.id.tvTotalUsers);
        tvMaleCount = findViewById(R.id.tvMaleCount);
        tvFemaleCount = findViewById(R.id.tvFemaleCount);
        tvMostCommonHobby = findViewById(R.id.tvMostCommonHobby);
        btnBack = findViewById(R.id.btnBack);

        // Set Back button listener
        btnBack.setOnClickListener(v -> finish());

        // Calculate statistics
        calculateStatistics();
    }

    // ActionBar back arrow functionality
    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void calculateStatistics() {
        Set<String> users = sharedPreferences.getStringSet("registered_users", new HashSet<>());

        int maleCount = 0;
        int femaleCount = 0;
        Map<String, Integer> hobbyCounts = new HashMap<>();

        for (String username : users) {
            String gender = sharedPreferences.getString(username + "_gender", "");
            if (gender.equalsIgnoreCase("Male")) maleCount++;
            else if (gender.equalsIgnoreCase("Female")) femaleCount++;

            String hobbies = sharedPreferences.getString(username + "_hobbies", "");
            for (String hobby : hobbies.split(", ")) {
                if (!hobby.isEmpty()) {
                    hobbyCounts.put(hobby, hobbyCounts.getOrDefault(hobby, 0) + 1);
                }
            }
        }

        // Most common hobby
        String mostCommonHobby = "N/A";
        int maxCount = 0;
        for (Map.Entry<String, Integer> entry : hobbyCounts.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                mostCommonHobby = entry.getKey();
            }
        }

        // Display results
        tvTotalUsers.setText("Total Users: " + users.size());
        tvMaleCount.setText("Male: " + maleCount);
        tvFemaleCount.setText("Female: " + femaleCount);
        tvMostCommonHobby.setText("Most Common Hobby: " + mostCommonHobby);
    }
}
