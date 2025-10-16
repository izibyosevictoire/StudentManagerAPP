package com.example.studentmanagerapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import android.widget.Button;
import android.widget.EditText;
import android.text.TextWatcher;
import android.text.Editable;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagerapp.dao.UserDAO;
import com.example.studentmanagerapp.model.User;

import java.util.ArrayList;
import java.util.List;

public class UserListActivity extends AppCompatActivity {

    private ListView listViewUsers;
    private List<User> users;
    private Button btnAddUser, btnBackToLogin, btnStatistics;
    private UserDAO userDAO;
    private EditText edtSearchUser;
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_list);

        // Initialize views
        listViewUsers = findViewById(R.id.listViewUsers);
        edtSearchUser = findViewById(R.id.edtSearchUser);
        btnAddUser = findViewById(R.id.btnAddUser);
        btnBackToLogin = findViewById(R.id.btnBackToLogin);
        btnStatistics = findViewById(R.id.btnStatistics);
        userDAO = new UserDAO(this);

        loadUsers();
        setItemClickListener();

        // Navigate to SignUp screen
        btnAddUser.setOnClickListener(v -> {
            Intent intent = new Intent(UserListActivity.this, SignUpScreen.class);
            startActivity(intent);
        });

        // Navigate to Login
        btnBackToLogin.setOnClickListener(v -> {
            Intent intent = new Intent(UserListActivity.this, LoginScreen.class);
            startActivity(intent);
            finish();
        });

        // Navigate to Statistics screen
        btnStatistics.setOnClickListener(v -> {
            Intent i = new Intent(UserListActivity.this, StatisticsActivity.class);
            startActivity(i);
        });
    }

    private void loadUsers() {
        users = userDAO.getAllUsers();

        if (users.isEmpty()) {
            Toast.makeText(this, "No users found", Toast.LENGTH_SHORT).show();
            return;
        }

        // Populate the list with usernames
        List<String> usernames = new ArrayList<>();
        for (User u : users) {
            usernames.add(u.getUsername());
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, usernames);
        listViewUsers.setAdapter(adapter);
    }

    private void setItemClickListener() {
        listViewUsers.setOnItemClickListener((parent, view, position, id) -> {
            User selectedUser = users.get(position);
            Intent intent = new Intent(UserListActivity.this, UserDetailsScreen.class);
            intent.putExtra("userId", selectedUser.getId()); // ✅ Correct getter
            startActivity(intent);
        });
        listViewUsers.setOnItemLongClickListener((parent, view, position, id) -> {
            User selectedUser = users.get(position);
            new android.app.AlertDialog.Builder(this)
                    .setTitle(selectedUser.getUsername())
                    .setItems(new String[]{"Delete"}, (d, w) -> {
                        userDAO.deleteUser(selectedUser.getId());
                        loadUsers();
                    })
                    .show();
            return true;
        });

        edtSearchUser.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { filterUsers(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void filterUsers(String q) {
        q = q.toLowerCase();
        users = userDAO.getAllUsers();
        List<String> usernames = new ArrayList<>();
        for (User u : users) {
            if (u.getUsername().toLowerCase().contains(q) ||
                    (u.getName() != null && u.getName().toLowerCase().contains(q))) {
                usernames.add(u.getUsername());
            }
        }
        adapter.clear();
        adapter.addAll(usernames);
        adapter.notifyDataSetChanged();
    }
}
