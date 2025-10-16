package com.example.studentmanagerapp;



import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Button;
import android.widget.EditText;
import android.text.TextWatcher;
import android.text.Editable;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagerapp.DBHelper;
import com.example.studentmanagerapp.R;
import com.example.studentmanagerapp.model.Faculty;

import java.util.ArrayList;
import java.util.List;

public class FacultyListActivity extends AppCompatActivity {

    private ListView listViewFaculties;
    private Button btnAddFaculty;
    private EditText edtSearchFaculty;
    private List<Faculty> facultyList;
    private List<String> displayList;
    private ArrayAdapter<String> adapter;
    private DBHelper dbHelper;
	private Button btnBackToStudents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_faculity_list);

        listViewFaculties = findViewById(R.id.listViewFaculties);
        btnAddFaculty = findViewById(R.id.btnAddFaculty);
        edtSearchFaculty = findViewById(R.id.edtSearchFaculty);
		btnBackToStudents = findViewById(R.id.btnBackToStudents);
        dbHelper = new DBHelper(this);

        loadFaculties();

        btnAddFaculty.setOnClickListener(v -> {
            Intent intent = new Intent(FacultyListActivity.this, AddFacultyActivity.class);
            startActivity(intent);
        });

		btnBackToStudents.setOnClickListener(v -> finish());
    }

    private void loadFaculties() {
        facultyList = dbHelper.getAllFaculties();
        displayList = new ArrayList<>();

        com.example.studentmanagerapp.dao.UserDAO userDAO = new com.example.studentmanagerapp.dao.UserDAO(this);
        for (Faculty f : facultyList) {
            com.example.studentmanagerapp.model.User creator = userDAO.getUserById(f.getCreatedBy());
            String username = creator != null ? creator.getUsername() : "";
            displayList.add("Faculty: " + f.getFacultyName() + "\nDean: " + f.getDeanName() + "\nCreated by: " + username);
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listViewFaculties.setAdapter(adapter);

        listViewFaculties.setOnItemClickListener((parent, view, position, id) -> {
            Faculty selectedFaculty = facultyList.get(position);
            Intent intent = new Intent(FacultyListActivity.this, StudentListActivity.class);
            intent.putExtra("faculty_id", selectedFaculty.getFacultyId());
            startActivity(intent);
        });

        listViewFaculties.setOnItemLongClickListener((parent, view, position, id) -> {
            Faculty selectedFaculty = facultyList.get(position);
            showFacultyOptionsDialog(selectedFaculty);
            return true;
        });

        edtSearchFaculty.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterFaculties(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void showFacultyOptionsDialog(Faculty faculty) {
        String[] options = new String[]{"View courses", "Update", "Delete"};
        new android.app.AlertDialog.Builder(this)
                .setTitle(faculty.getFacultyName())
                .setItems(options, (d, w) -> {
                    if (w == 0) {
                        Intent intent = new Intent(FacultyListActivity.this, CourseListActivity.class);
                        intent.putExtra("faculty_id", faculty.getFacultyId());
                        startActivity(intent);
                    } else if (w == 1) {
                        promptUpdateFaculty(faculty);
                    } else if (w == 2) {
                        dbHelper.deleteFaculty(faculty.getFacultyId());
                        loadFaculties();
                    }
                })
                .show();
    }

    private void promptUpdateFaculty(Faculty faculty) {
        android.widget.LinearLayout container = new android.widget.LinearLayout(this);
        container.setOrientation(android.widget.LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad, pad, 0);

        android.widget.EditText nameInput = new android.widget.EditText(this);
        nameInput.setHint("Faculty name");
        nameInput.setText(faculty.getFacultyName());
        container.addView(nameInput);

        android.widget.EditText deanInput = new android.widget.EditText(this);
        deanInput.setHint("Dean name");
        deanInput.setText(faculty.getDeanName());
        container.addView(deanInput);

        new android.app.AlertDialog.Builder(this)
                .setTitle("Update faculty")
                .setView(container)
                .setPositiveButton("Save", (dlg, w) -> {
                    String newName = nameInput.getText().toString().trim();
                    String newDean = deanInput.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        dbHelper.updateFaculty(faculty.getFacultyId(), newName, newDean);
                        loadFaculties();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void filterFaculties(String query) {
        query = query.toLowerCase();
        facultyList = dbHelper.getAllFaculties();
        displayList.clear();
        com.example.studentmanagerapp.dao.UserDAO userDAO = new com.example.studentmanagerapp.dao.UserDAO(this);
        for (Faculty f : facultyList) {
            if (f.getFacultyName().toLowerCase().contains(query) ||
                    (f.getDeanName() != null && f.getDeanName().toLowerCase().contains(query))) {
                com.example.studentmanagerapp.model.User creator = userDAO.getUserById(f.getCreatedBy());
                String username = creator != null ? creator.getUsername() : "";
                displayList.add("Faculty: " + f.getFacultyName() + "\nDean: " + f.getDeanName() + "\nCreated by: " + username);
            }
        }
        adapter.notifyDataSetChanged();
    }
}
