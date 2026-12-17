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

// Edit screen: "Cancel" closes without changes, "Save and return" checks the details,
// saves them in SharedPreferences and sends them back to the details screen.
public class EditActivity extends AppCompatActivity {

    private EditText etFirstName, etLastName, etEmail;
    private RadioGroup rgGrade;
    private Spinner spMajor;
    private CheckBox cbNotifications, cbTerms;
    private TextView tvGradeError, tvMajorError, tvTermsError;
    private Button btnSave, btnCancel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit);
        initViews();
        setupListeners();

        // After a rotation Android puts the typed values back by itself
        if (savedInstanceState == null) {
            fillForm(getIntent());
        }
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
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.majors, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMajor.setAdapter(adapter);
    }

    private void setupListeners() {
        btnSave.setOnClickListener(v -> saveAndReturn());
        btnCancel.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });

        rgGrade.setOnCheckedChangeListener((group, checkedId) -> tvGradeError.setVisibility(View.GONE));
        cbTerms.setOnCheckedChangeListener((button, checked) -> {
            if (checked) {
                tvTermsError.setVisibility(View.GONE);
            }
        });
    }

    // Shows the current details (that came from the details screen) in the form
    private void fillForm(Intent intent) {
        etFirstName.setText(intent.getStringExtra("firstName"));
        etLastName.setText(intent.getStringExtra("lastName"));
        etEmail.setText(intent.getStringExtra("email"));

        String grade = intent.getStringExtra("grade");
        for (int i = 0; i < rgGrade.getChildCount(); i++) {
            RadioButton rb = (RadioButton) rgGrade.getChildAt(i);
            if (rb.getText().toString().equals(grade)) {
                rb.setChecked(true);
            }
        }

        String major = intent.getStringExtra("major");
        String[] majors = getResources().getStringArray(R.array.majors);
        for (int i = 1; i < majors.length; i++) {
            if (majors[i].equals(major)) {
                spMajor.setSelection(i);
            }
        }

        cbNotifications.setChecked(intent.getBooleanExtra("notifications", false));
        cbTerms.setChecked(intent.getBooleanExtra("terms", false));
    }

    private void saveAndReturn() {
        if (!validateForm()) {
            Toast.makeText(this, R.string.msg_fix_errors, Toast.LENGTH_SHORT).show();
            return; // wrong details are not saved and not sent back
        }

        RadioButton checkedGrade = findViewById(rgGrade.getCheckedRadioButtonId());
        String firstName = etFirstName.getText().toString().trim();
        String lastName = etLastName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String grade = checkedGrade.getText().toString();
        String major = spMajor.getSelectedItem().toString();
        boolean notifications = cbNotifications.isChecked();
        boolean terms = cbTerms.isChecked();

        // Save the new details, so the registration screen also shows them
        SharedPreferences.Editor editor = getSharedPreferences("student_data", MODE_PRIVATE).edit();
        editor.putString("firstName", firstName);
        editor.putString("lastName", lastName);
        editor.putString("email", email);
        editor.putString("grade", grade);
        editor.putString("major", major);
        editor.putBoolean("notifications", notifications);
        editor.putBoolean("terms", terms);
        editor.apply();

        // Send the details back. finish() returns to the details screen that is already open.
        Intent result = new Intent();
        result.putExtra("firstName", firstName);
        result.putExtra("lastName", lastName);
        result.putExtra("email", email);
        result.putExtra("grade", grade);
        result.putExtra("major", major);
        result.putExtra("notifications", notifications);
        result.putExtra("terms", terms);
        setResult(RESULT_OK, result);
        finish();
    }

    // The same checks as on the registration screen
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

        if (!cbTerms.isChecked()) {
            tvTermsError.setVisibility(View.VISIBLE);
            valid = false;
        } else {
            tvTermsError.setVisibility(View.GONE);
        }

        return valid;
    }
}
