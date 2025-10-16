package com.example.studentmanagerapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.AdapterView;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Button;
import android.widget.Toast;
import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagerapp.model.Student;

import java.util.List;

public class StudentListActivity extends AppCompatActivity {

    private ListView listViewStudents;
    private EditText edtSearchStudent;
    private java.util.List<Student> currentStudents;
    private java.util.List<Student> visibleStudents;
    private ArrayAdapter<String> adapter;
    private DBHelper dbHelper;
    private Button btnAddStudent;
    private Button btnExportStudentsCsv;
	private Button btnBack;
    private int facultyId = -1; // default: show all students

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_list);

        listViewStudents = findViewById(R.id.listViewStudents);
        edtSearchStudent = findViewById(R.id.edtSearchStudent);
        btnAddStudent = findViewById(R.id.btnAddStudent);
        btnExportStudentsCsv = findViewById(R.id.btnExportStudentsCsv);
		btnBack = findViewById(R.id.btnBack);
        dbHelper = new DBHelper(this);

        // Check if coming from FacultyListActivity
        facultyId = getIntent().getIntExtra("faculty_id", -1);

        loadStudents();

        listViewStudents.setOnItemClickListener((parent, view, position, id) -> {
            Student student = visibleStudents.get(position);
            Intent intent = new Intent(StudentListActivity.this, StudentDetailsActivity.class);
            intent.putExtra("student_id", student.getStudentId());
            startActivity(intent);
        });

        listViewStudents.setOnItemLongClickListener((parent, view, position, id) -> {
            Student student = visibleStudents.get(position);
            showStudentOptionsDialog(student);
            return true;
        });

        edtSearchStudent.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { filterStudents(s.toString()); }
            @Override public void afterTextChanged(Editable s) {}
        });

        btnAddStudent.setOnClickListener(v -> {
            int userId = getIntent().getIntExtra("user_id", -1);
            Intent intent = new Intent(StudentListActivity.this, AddStudentActivity.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });

        btnExportStudentsCsv.setOnClickListener(v -> {
            String csv = dbHelper.exportStudentsCsv();
            boolean saved = saveCsvToDownloads("students.csv", csv);
            if (!saved) {
                Toast.makeText(this, "Export failed", Toast.LENGTH_LONG).show();
            }
        });

		btnBack.setOnClickListener(v -> finish());
    }

    // Save CSV to the public Downloads collection so it appears in Files app
    private boolean saveCsvToDownloads(String fileName, String csvContent) {
        try {
            byte[] data = csvContent.getBytes(java.nio.charset.StandardCharsets.UTF_8);
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(MediaStore.Downloads.MIME_TYPE, "text/csv");
                values.put(MediaStore.Downloads.IS_PENDING, 1);
                Uri collection = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY);
                Uri itemUri = getContentResolver().insert(collection, values);
                if (itemUri == null) return false;
                try (java.io.OutputStream os = getContentResolver().openOutputStream(itemUri)) {
                    if (os == null) return false;
                    os.write(data);
                }
                values.clear();
                values.put(MediaStore.Downloads.IS_PENDING, 0);
                getContentResolver().update(itemUri, values, null, null);
                Toast.makeText(this, "Exported to Downloads/" + fileName, Toast.LENGTH_LONG).show();
                return true;
            } else {
                java.io.File downloads = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS);
                if (downloads == null) return false;
                java.io.File out = new java.io.File(downloads, fileName);
                try (java.io.FileOutputStream fos = new java.io.FileOutputStream(out)) {
                    fos.write(data);
                }
                Toast.makeText(this, "Exported to: " + out.getAbsolutePath(), Toast.LENGTH_LONG).show();
                return true;
            }
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh list whenever we return to this screen
        loadStudents();
    }

    private void loadStudents() {
        List<Student> students;
        if (facultyId != -1) {
            students = dbHelper.getStudentsByFaculty(facultyId);
        } else {
            students = dbHelper.getAllStudents();
        }
        currentStudents = new java.util.ArrayList<>(students);
        visibleStudents = new java.util.ArrayList<>(currentStudents);
        // Build display strings with creator username
        com.example.studentmanagerapp.dao.UserDAO userDAO = new com.example.studentmanagerapp.dao.UserDAO(this);
        java.util.List<String> display = new java.util.ArrayList<>();
        for (Student s : visibleStudents) {
            com.example.studentmanagerapp.model.User creator = userDAO.getUserById(s.getCreatedBy());
            String username = creator != null ? creator.getUsername() : "";
            String facultyLabel = (s.getFacultyName() != null && !s.getFacultyName().isEmpty()) ? (" (" + s.getFacultyName() + ")") : "";
            display.add(s.getName() + facultyLabel + "\nCreated by: " + username);
        }
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, display);
        listViewStudents.setAdapter(adapter);
    }

    private void filterStudents(String query) {
        query = query.toLowerCase();
        java.util.List<Student> source;
        if (facultyId != -1) source = dbHelper.getStudentsByFaculty(facultyId);
        else source = dbHelper.getAllStudents();
        // Rebuild visible list and display based on filter
        com.example.studentmanagerapp.dao.UserDAO userDAO = new com.example.studentmanagerapp.dao.UserDAO(this);
        java.util.List<String> display = new java.util.ArrayList<>();
        visibleStudents.clear();
        for (Student s : source) {
            boolean matches = s.getName().toLowerCase().contains(query) ||
                    (s.getFacultyName() != null && s.getFacultyName().toLowerCase().contains(query));
            if (matches) {
                visibleStudents.add(s);
                com.example.studentmanagerapp.model.User creator = userDAO.getUserById(s.getCreatedBy());
                String username = creator != null ? creator.getUsername() : "";
                String facultyLabel = (s.getFacultyName() != null && !s.getFacultyName().isEmpty()) ? (" (" + s.getFacultyName() + ")") : "";
                display.add(s.getName() + facultyLabel + "\nCreated by: " + username);
            }
        }
        adapter.clear();
        for (String line : display) adapter.add(line);
        adapter.notifyDataSetChanged();
    }

    private void showStudentOptionsDialog(Student student) {
        String[] options = new String[]{"View details", "View enrollments", "Enroll in courses", "Update name", "Change faculty", "Delete"};
        new android.app.AlertDialog.Builder(this)
                .setTitle(student.getName())
                .setItems(options, (d, w) -> {
                    if (w == 0) {
                        Intent intent = new Intent(StudentListActivity.this, StudentDetailsActivity.class);
                        intent.putExtra("student_id", student.getStudentId());
                        startActivity(intent);
                    } else if (w == 1) {
                        Intent intent = new Intent(StudentListActivity.this, StudentCoursesActivity.class);
                        intent.putExtra("student_id", student.getStudentId());
                        startActivity(intent);
                    } else if (w == 2) {
                        Intent intent = new Intent(StudentListActivity.this, EnrollStudentActivity.class);
                        intent.putExtra("student_id", student.getStudentId());
                        startActivity(intent);
                    } else if (w == 3) {
                        promptUpdateStudentName(student);
                    } else if (w == 4) {
                        promptChangeFaculty(student);
                    } else if (w == 5) {
                        dbHelper.deleteStudent(student.getStudentId());
                        loadStudents();
                    }
                })
                .show();
    }

    private void promptUpdateStudentName(Student student) {
        android.widget.EditText input = new android.widget.EditText(this);
        input.setText(student.getName());
        new android.app.AlertDialog.Builder(this)
                .setTitle("Update student name")
                .setView(input)
                .setPositiveButton("Save", (d, w) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        dbHelper.updateStudent(student.getStudentId(), newName, student.getGender(), student.getFacultyId());
                        loadStudents();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void promptChangeFaculty(Student student) {
        java.util.List<com.example.studentmanagerapp.model.Faculty> faculties = dbHelper.getAllFaculties();
        java.util.List<String> names = new java.util.ArrayList<>();
        int preselect = -1;
        for (int i = 0; i < faculties.size(); i++) {
            names.add(faculties.get(i).getFacultyName());
            if (faculties.get(i).getFacultyId() == student.getFacultyId()) preselect = i;
        }
        final int[] selectedIdx = { preselect >= 0 ? preselect : 0 };
        new android.app.AlertDialog.Builder(this)
                .setTitle("Change faculty")
                .setSingleChoiceItems(names.toArray(new String[0]), selectedIdx[0], (dlg, which) -> selectedIdx[0] = which)
                .setPositiveButton("Save", (dlg, w) -> {
                    int newFacultyId = faculties.get(selectedIdx[0]).getFacultyId();
                    dbHelper.updateStudent(student.getStudentId(), student.getName(), student.getGender(), newFacultyId);
                    loadStudents();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
