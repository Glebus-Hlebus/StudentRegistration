package com.example.registrationapp;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class DetailsActivity extends AppCompatActivity {

    private TextView tvFirstName, tvLastName, tvEmail, tvGrade, tvMajor, tvNotifications, tvTerms;
    private Button btnEdit, btnEmail, btnShare;

    private Student student; // the latest details shown on the screen

    // Opens the edit screen and gets the new details back when "Save and return" is pressed
    private final ActivityResultLauncher<Intent> editLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Student updated = readStudent(result.getData());
                    if (updated != null) {
                        student = updated;
                        setIntent(result.getData()); // keep the new details after a screen rotation
                        showStudent();
                        Toast.makeText(this, R.string.msg_updated, Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);
        initViews();

        student = readStudent(getIntent());
        if (student == null) { // the details did not arrive
            Toast.makeText(this, R.string.missing_student_data, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        showStudent();
        setupListeners();
    }

    private void initViews() {
        tvFirstName = findViewById(R.id.tvFirstName);
        tvLastName = findViewById(R.id.tvLastName);
        tvEmail = findViewById(R.id.tvEmail);
        tvGrade = findViewById(R.id.tvGrade);
        tvMajor = findViewById(R.id.tvMajor);
        tvNotifications = findViewById(R.id.tvNotifications);
        tvTerms = findViewById(R.id.tvTerms);
        btnEdit = findViewById(R.id.btnEdit);
        btnEmail = findViewById(R.id.btnEmail);
        btnShare = findViewById(R.id.btnShare);
    }

    private void setupListeners() {
        btnEdit.setOnClickListener(v -> openEdit());
        btnEmail.setOnClickListener(v -> sendEmail());
        btnShare.setOnClickListener(v -> shareDetails());
    }

    // Builds a Student from the Intent extras; returns null when details are missing
    private Student readStudent(Intent intent) {
        String firstName = intent.getStringExtra("firstName");
        String lastName = intent.getStringExtra("lastName");
        String email = intent.getStringExtra("email");
        String grade = intent.getStringExtra("grade");
        String major = intent.getStringExtra("major");

        if (firstName == null || lastName == null || email == null || grade == null || major == null) {
            return null;
        }
        return new Student(firstName, lastName, email, grade, major,
                intent.getBooleanExtra("notifications", false),
                intent.getBooleanExtra("terms", false));
    }

    private void showStudent() {
        tvFirstName.setText(getString(R.string.details_first_name, student.getFirstName()));
        tvLastName.setText(getString(R.string.details_last_name, student.getLastName()));
        tvEmail.setText(getString(R.string.details_email, student.getEmail()));
        tvGrade.setText(getString(R.string.details_grade, student.getGrade()));
        tvMajor.setText(getString(R.string.details_major, student.getMajor()));
        tvNotifications.setText(getString(R.string.details_notifications, yesNo(student.isNotifications())));
        tvTerms.setText(getString(R.string.details_terms, yesNo(student.isTermsAccepted())));
    }

    private String yesNo(boolean value) {
        return getString(value ? R.string.yes : R.string.no);
    }

    // All the details as one text, for the email and for sharing
    private String createStudentText() {
        return getString(R.string.student_details_template,
                student.getFirstName(),
                student.getLastName(),
                student.getEmail(),
                student.getGrade(),
                student.getMajor(),
                yesNo(student.isNotifications()),
                yesNo(student.isTermsAccepted()));
    }

    private void openEdit() {
        Intent intent = new Intent(this, EditActivity.class);
        intent.putExtra("firstName", student.getFirstName());
        intent.putExtra("lastName", student.getLastName());
        intent.putExtra("email", student.getEmail());
        intent.putExtra("grade", student.getGrade());
        intent.putExtra("major", student.getMajor());
        intent.putExtra("notifications", student.isNotifications());
        intent.putExtra("terms", student.isTermsAccepted());
        editLauncher.launch(intent);
    }

    private void sendEmail() {
        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:"));
        emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{student.getEmail()});
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.email_subject));
        emailIntent.putExtra(Intent.EXTRA_TEXT, createStudentText());

        if (emailIntent.resolveActivity(getPackageManager()) == null) {
            Toast.makeText(this, R.string.no_email_app, Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            startActivity(Intent.createChooser(emailIntent, getString(R.string.choose_email_app)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_email_app, Toast.LENGTH_SHORT).show();
        }
    }

    private void shareDetails() {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.email_subject));
        shareIntent.putExtra(Intent.EXTRA_TEXT, createStudentText());

        try {
            startActivity(Intent.createChooser(shareIntent, getString(R.string.choose_share_app)));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_share_app, Toast.LENGTH_SHORT).show();
        }
    }
}
