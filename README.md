StudentManagerApp – Short Technical Report

Overview
This Android app implements basic student, course, and faculty management with a focus on auditability via a Users table. Each domain record stores created_by as a foreign key to the Users table, allowing attribution of who created each record and enabling exports to include creator information.

How to Access Key Screens
- Student screen
  - After successful login, you land on the Student List.
  - Tap “Add Student” to create a new record.
  - Tap a row to view details, or long‑press for actions (View enrollments, Enroll, Update name, Change faculty, Delete).

- Faculty screen
  - From Student List → tap “Add Student” → tap “Add Faculty” to open Add Faculty.
  - In Add Faculty screen → tap “View Faculties” to open the Faculty List.
  - In the Faculty List: tap a faculty to view its students; long‑press a faculty for actions (View courses, Update, Delete).

- Courses screen
  - Open the Faculty List (steps above), then long‑press a faculty → choose “View courses”.
  - In the Course List: use the search bar, tap “Add Course” to create, long‑press a course to Update/Delete.

Database Design
Storage: SQLite via a single helper (DBHelper). Schema is created in onCreate and versioned with onUpgrade.

Core tables
- users
  - user_id INTEGER PRIMARY KEY AUTOINCREMENT
  - username TEXT NOT NULL
  - fullname TEXT
  - email TEXT NOT NULL
  - phone TEXT
  - password TEXT NOT NULL
  - gender TEXT
  - hobbies TEXT
  - faculty TEXT

- faculties
  - faculty_id INTEGER PRIMARY KEY AUTOINCREMENT
  - faculty_name TEXT NOT NULL
  - dean_name TEXT
  - created_by INTEGER NOT NULL
  - FOREIGN KEY(created_by) REFERENCES users(user_id)

- students
  - student_id INTEGER PRIMARY KEY AUTOINCREMENT
  - name TEXT NOT NULL
  - gender TEXT
  - faculty_id INTEGER
  - created_by INTEGER NOT NULL
  - FOREIGN KEY(faculty_id) REFERENCES faculties(faculty_id)
  - FOREIGN KEY(created_by) REFERENCES users(user_id)

- courses
  - course_id INTEGER PRIMARY KEY AUTOINCREMENT
  - course_name TEXT NOT NULL
  - faculty_id INTEGER
  - created_by INTEGER NOT NULL
  - FOREIGN KEY(faculty_id) REFERENCES faculties(faculty_id)
  - FOREIGN KEY(created_by) REFERENCES users(user_id)

- enrollments
  - enrollment_id INTEGER PRIMARY KEY AUTOINCREMENT
  - student_id INTEGER NOT NULL
  - course_id INTEGER NOT NULL
  - created_by INTEGER NOT NULL
  - FOREIGN KEY(student_id) REFERENCES students(student_id)
  - FOREIGN KEY(course_id) REFERENCES courses(course_id)
  - FOREIGN KEY(created_by) REFERENCES users(user_id)

Relationships
- A user can create many faculties, students, courses, and enrollments. The created_by column on each table ties back to users.user_id (one-to-many audit relationship).
- A faculty can have many students and courses (one-to-many via faculty_id).
- Students and courses are related many-to-many through enrollments.

Rationale/Notes
- Keeping a separate Users table enables auditing across all entities and supports statistics.
- created_by is required on all domain tables to attribute data ownership and include that info in CSV exports.
- Joins are used to derive display-friendly strings (e.g., student with faculty name, creator username) and to power the statistics screen.

Data Flow Between Activities
Authentication / Session
- LoginScreen → validates credentials via UserDAO.validateLogin and persists the session (SharedPreferences: logged_in_user_id, logged_in_username). On success, it navigates to StudentListActivity with the current user context.

Students
- StudentListActivity → displays students (optionally filtered by faculty). The list shows each student’s name (+ faculty) and “Created by <username>”.
  - Add Student: navigates to AddStudentActivity (user_id passed). On save, the activity inserts into students with created_by set to the logged-in user, returns to the list, and the list auto-refreshes in onResume.
  - Item click: navigates to StudentDetailsActivity to show details, creator, and actions.
  - Long-press actions: View details, View enrollments (StudentCoursesActivity), Enroll in courses (EnrollStudentActivity), Update name, Change faculty, Delete.
- AddStudentActivity → loads faculties into a Spinner; on save, inserts student with created_by and returns to list.
- StudentDetailsActivity → loads student (with faculty name and created_by) and displays creator username via UserDAO.
- EnrollStudentActivity → lists courses for the student’s faculty in multi-select; on save, inserts enrollments with created_by.
- StudentCoursesActivity → displays courses the student is enrolled in; simple Back finishes the screen.

Courses
- FacultyListActivity → long-press “View courses” navigates to CourseListActivity for that faculty.
- CourseListActivity → displays course rows as “Course name” and “Created by <username>”.
  - Add course: navigates to AddCourseActivity; on save, inserts with created_by and returns to the list.
  - Long-press actions: Update name (implemented as delete+insert for simplicity), Delete.

Faculties
- FacultyListActivity → displays each faculty with name, dean, and “Created by <username>”.
  - Add faculty: navigates to AddFacultyActivity; on save, inserts with created_by.
  - Item click: opens StudentListActivity filtered by that faculty.
  - Long-press actions: View courses, Update (inline edit), Delete.
- FacultyDetailsActivity → shows name, dean, and creator username.

Statistics
- StatisticsActivity → aggregates user counts and most common hobby using UserDAO queries; includes a dedicated Back.

Back Navigation and Refresh Behavior
- All Activities include explicit Back buttons that call finish() and/or the system back stack is respected.
- Lists refresh onResume() to reflect changes made by add/update/delete screens.

CSV Export
- StudentListActivity exports students.csv via DBHelper.exportStudentsCsv(). Export includes: student_id, name, gender, faculty_id, faculty_name, created_by, created_by_username.
- File location: app’s external files directory. On device/emulator: /storage/emulated/0/Android/data/com.example.studentmanagerapp/files/students.csv. Android Studio’s Device File Explorer can also be used to retrieve it.
- Courses/Faculties CSV export can be added similarly (optional enhancement).

Challenges and Lessons Learned
1) Ensuring auditability (created_by) across all entities
   - Challenge: Propagating the logged-in user ID through navigation and consistently setting created_by in inserts.
   - Solution: Carry user_id via Intents from login to list/add screens; DBHelper insert methods require created_by; UIs display creator by joining with Users.
   - Lesson: Establish a clear session source of truth and keep function signatures explicit about the actor context.

2) Managing joins for user-friendly displays without overcomplicating DAOs
   - Challenge: Showing faculty names and creator usernames without building complex repository layers.
   - Solution: Targeted JOIN queries inside DBHelper for list/detail needs; simple view-model style assembly in Activities to produce readable rows.
   - Lesson: For small apps, pragmatic SQL in a single helper is acceptable; keep methods cohesive and readable.

3) Navigation and state consistency
   - Challenge: After add/update/delete, users should immediately see the new list state without redundant Activity stacks.
   - Solution: Use finish() to return, and refresh data in onResume() on list screens. Back buttons explicitly call finish() to avoid duplicate instances.
   - Lesson: onResume() refreshes are a simple, reliable pattern for CRUD UIs.

4) Compatibility and API levels
   - Challenge: Avoiding Java Stream APIs (e.g., toList) that require higher API levels than minSdk.
   - Solution: Replace streams with simple loops and adapter methods compatible with API 24.
   - Lesson: Favor widely compatible constructs in Android UI code unless desugaring is configured.

5) Error handling and UX
   - Challenge: Clear feedback on empty lists, invalid inputs, and missing selections.
   - Solution: Use Toasts for empty states and input validation; long-press menus provide clear CRUD affordances.
   - Lesson: Small UX touches (toasts, back buttons, refresh) create a smoother experience with minimal code.

Potential Extensions
- Add confirmation dialogs before delete operations.
- Add CSV export for Faculties and Courses including creator info.
- Add richer detail views (e.g., Course details) and show created_by everywhere.
- Replace ListView with RecyclerView for more advanced layouts and performance.

Build/Run Notes
- Minimum SDK: 24. No Java Streams usage; standard adapters used.
- Exports are written to app external files; the exact saved path is shown in a Toast.


# StudentManagerAPP
