package com.example.studentmanagerapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagerapp.model.User;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class UserListActivity extends AppCompatActivity {

    private ListView listViewUsers;
    private Button btnAddUser, btnBackToLogin;
    private TextView lblTotalUsers;
    private SharedPreferences sharedPreferences;
    private ArrayList<User> userList;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_list);

        sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);

        listViewUsers = findViewById(R.id.listViewUsers);
        btnAddUser = findViewById(R.id.btnAddUser);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);
        lblTotalUsers = findViewById(R.id.lblTotalUsers);
        Button btnStatistics = findViewById(R.id.btnStatistics);
        loadUsers();

        listViewUsers.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                User selectedUser = userList.get(position);
                openUserDetails(selectedUser);
            }
        });

        btnAddUser.setOnClickListener(v -> {
            Intent intent = new Intent(UserListActivity.this, SignUpScreen.class);
            startActivity(intent);
        });

        btnBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(UserListActivity.this, LoginScreen.class);
            startActivity(intent);
            finish();
        });

        btnStatistics.setOnClickListener(v -> {
            Intent intent = new Intent(UserListActivity.this, StatisticsActivity.class);
            startActivity(intent);
        });

    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUsers();
    }

    private void loadUsers() {
        userList = new ArrayList<>();

        Set<String> registeredUsers = sharedPreferences.getStringSet("registered_users", new HashSet<>());

        // DEBUG: Check what's in SharedPreferences
        Toast.makeText(this, "Found " + registeredUsers.size() + " users", Toast.LENGTH_LONG).show();

        if (registeredUsers.isEmpty()) {
            Toast.makeText(this, "No users registered yet! Please register first.", Toast.LENGTH_LONG).show();
            return; // Exit early if no users
        }

        for (String username : registeredUsers) {
            String fullname = sharedPreferences.getString(username + "_fullname", "N/A");

            // DEBUG: Log each user
            Toast.makeText(this, "Loading: " + fullname, Toast.LENGTH_SHORT).show();

            User user = new User(
                    username,
                    fullname,
                    sharedPreferences.getString(username + "_email", "N/A"),
                    sharedPreferences.getString(username + "_phone", "N/A"),
                    sharedPreferences.getString(username + "_password", "N/A"),
                    sharedPreferences.getString(username + "_gender", "N/A"),
                    sharedPreferences.getString(username + "_hobbies", "N/A")
            );
            userList.add(user);
        }

        lblTotalUsers.setText("Total Users: " + userList.size());

        if (userList.isEmpty()) {
            Toast.makeText(this, "User list is empty!", Toast.LENGTH_LONG).show();
            return;
        }

        ArrayList<String> displayList = new ArrayList<>();
        for (int i = 0; i < userList.size(); i++) {
            User user = userList.get(i);
            String displayText = "ID: " + (i + 1) + " | " + user.getFullname() + "\n@" + user.getUsername();
            displayList.add(displayText);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this,
                R.layout.item_user,
                R.id.txtFullname,
                displayList
        );
        listViewUsers.setAdapter(adapter);


        // Force refresh
        adapter.notifyDataSetChanged();
    }
    private void openUserDetails(User user) {
        Intent intent = new Intent(UserListActivity.this, UserDetailsScreen.class);
        intent.putExtra("username", user.getUsername());
        intent.putExtra("fullname", user.getFullname());
        intent.putExtra("email", user.getEmail());
        intent.putExtra("phone", user.getPhone());
        intent.putExtra("password", user.getPassword());
        intent.putExtra("gender", user.getGender());
        intent.putExtra("hobbies", user.getHobbies());
        startActivity(intent);
    }

}