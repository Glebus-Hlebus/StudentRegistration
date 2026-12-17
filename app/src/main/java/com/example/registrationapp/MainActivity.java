package com.example.registrationapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etFirstName, etLastName, etEmail;
    private RadioGroup rgGrade;
    private Spinner spMajor;
    private CheckBox cbNotifications, cbTerms;
    private TextView tvGradeError, tvMajorError, tvTermsError;
    private Button btnRegister;

    private SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        initViews();
        setupListeners();
        loadStudent();
    }

    private void initViews() {
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etEmail = findViewById(R.id.etEmail);
        rgGrade = findViewById(R.id.rgGrade);
        spMajor = findViewById(R.id.spMajor);
        cbNotifications = findViewById(R.id.cbNotifications);
        cbTerms = findViewById(R.id.cbTerms);
        tvGradeError = findViewById(R.id.tvGradeError);
        tvMajorError = findViewById(R.id.tvMajorError);
        tvTermsError = findViewById(R.id.tvTermsError);
        btnRegister = findViewById(R.id.btnRegister);

        // The majors come from strings.xml; the first item is "choose a major"
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.majors, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMajor.setAdapter(adapter);

        preferences = getSharedPreferences("student_data", MODE_PRIVATE);
    }

    private void setupListeners() {
        btnRegister.setOnClickListener(v -> register());

        // When the user fixes a choice, its error goes away
        rgGrade.setOnCheckedChangeListener((group, checkedId) -> tvGradeError.setVisibility(View.GONE));
        cbTerms.setOnCheckedChangeListener((button, checked) -> {
            if (checked) {
                tvTermsError.setVisibility(View.GONE);
            }
        });
    }

    // Coming back from the details screen: the details may have been edited there
    @Override
    protected void onRestart() {
        super.onRestart();
        loadStudent();
    }

    private void register() {
        if (!validateForm()) {
            Toast.makeText(this, R.string.msg_fix_errors, Toast.LENGTH_SHORT).show();
            return; // stay on the screen and save nothing
        }

        RadioButton checkedGrade = findViewById(rgGrade.getCheckedRadioButtonId());
        Student student = new Student(
                etFirstName.getText().toString().trim(),
                etLastName.getText().toString().trim(),
                etEmail.getText().toString().trim(),
                checkedGrade.getText().toString(),
                spMajor.getSelectedItem().toString(),
                cbNotifications.isChecked(),
                cbTerms.isChecked());

        saveStudent(student);

        // Open the details screen and send all the details with the Intent
        Intent intent = new Intent(this, DetailsActivity.class);
        intent.putExtra("firstName", student.getFirstName());
        intent.putExtra("lastName", student.getLastName());
        intent.putExtra("email", student.getEmail());
        intent.putExtra("grade", student.getGrade());
        intent.putExtra("major", student.getMajor());
        intent.putExtra("notifications", student.isNotifications());
        intent.putExtra("terms", student.isTermsAccepted());
        startActivity(intent);
    }

    // Checks every field and shows an error next to each wrong one.
    // Returns true only when the whole form is valid.
    private boolean validateForm() {
        boolean valid = true;

        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (firstName.isEmpty()) {
            etFirstName.setError(getString(R.string.error_first_name));
            valid = false;
        }

        if (lastName.isEmpty()) {
            etLastName.setError(getString(R.string.error_last_name));
            valid = false;
        }

        if (email.isEmpty()) {
            etEmail.setError(getString(R.string.error_email_empty));
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.error_email_invalid));
            valid = false;
        }

        if (rgGrade.getCheckedRadioButtonId() == -1) {
            tvGradeError.setVisibility(View.VISIBLE);
            valid = false;
        } else {
            tvGradeError.setVisibility(View.GONE);
        }

        if (spMajor.getSelectedItemPosition() == 0) {
            tvMajorError.setVisibility(View.VISIBLE);
            valid = false;
        } else {
            tvMajorError.setVisibility(View.GONE);
        }

        // Notifications are optional, the terms must be accepted
        if (!cbTerms.isChecked()) {
            tvTermsError.setVisibility(View.VISIBLE);
            valid = false;
        } else {
            tvTermsError.setVisibility(View.GONE);
        }

        return valid;
    }

    private void saveStudent(Student student) {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putString("firstName", student.getFirstName());
        editor.putString("lastName", student.getLastName());
        editor.putString("email", student.getEmail());
        editor.putString("grade", student.getGrade());
        editor.putString("major", student.getMajor());
        editor.putBoolean("notifications", student.isNotifications());
        editor.putBoolean("terms", student.isTermsAccepted());
        editor.apply();
    }

    // Puts the last saved details back into the form
    private void loadStudent() {
        if (!preferences.contains("firstName")) {
            return; // nothing was saved yet
        }

        etFirstName.setText(preferences.getString("firstName", ""));
        etLastName.setText(preferences.getString("lastName", ""));
        etEmail.setText(preferences.getString("email", ""));

        String grade = preferences.getString("grade", "");
        for (int i = 0; i < rgGrade.getChildCount(); i++) {
            RadioButton rb = (RadioButton) rgGrade.getChildAt(i);
            if (rb.getText().toString().equals(grade)) {
                rb.setChecked(true);
            }
        }

        String major = preferences.getString("major", "");
        String[] majors = getResources().getStringArray(R.array.majors);
        for (int i = 1; i < majors.length; i++) {
            if (majors[i].equals(major)) {
                spMajor.setSelection(i);
            }
        }

        cbNotifications.setChecked(preferences.getBoolean("notifications", false));
        cbTerms.setChecked(preferences.getBoolean("terms", false));
    }
}
