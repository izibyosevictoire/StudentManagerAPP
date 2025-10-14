package com.example.studentmanagerapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagerapp.dao.UserDAO;
import com.example.studentmanagerapp.model.User;

import java.util.ArrayList;
import java.util.List;

public class UserListActivity extends AppCompatActivity {

    private ListView listViewUsers;
    private List<User> users;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_list);

        listViewUsers = findViewById(R.id.listViewUsers);
        loadUsers();
        setItemClickListener();

        Button btnViewAllUsers = findViewById(R.id.btnViewAllUsers);
        btnViewAllUsers.setOnClickListener(v -> {
            Intent intent = new Intent(UserListActivity.this, UserDetailsScreen.class);
            // Optionally, you can pass a userId or just open a blank user detail screen
            startActivity(intent);
        });
    }


    private void loadUsers() {
        UserDAO userDAO = new UserDAO(this);
        users = userDAO.getAllUsers();

        if (users.isEmpty()) {
            Toast.makeText(this, "No users found", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> usernames = new ArrayList<>();
        for (User u : users) usernames.add(u.getUsername());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, usernames);
        listViewUsers.setAdapter(adapter);
    }

    private void setItemClickListener() {
        listViewUsers.setOnItemClickListener((parent, view, position, id) -> {
            User selectedUser = users.get(position);
            Intent intent = new Intent(UserListActivity.this, UserDetailsScreen.class);
            intent.putExtra("userId", selectedUser.getUserId());
            startActivity(intent);
        });
    }
}
