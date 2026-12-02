package com.example.eventmanager;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.eventmanager.db.DatabaseHelper;
import com.example.eventmanager.model.Event;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class EditEventActivity extends AppCompatActivity {

    public static final String EXTRA_EVENT = "extra_event";

    private MaterialToolbar toolbar;
    private TextInputLayout tilEventName, tilEventDate, tilEventLocation, tilEventOrganiser, tilEventType, tilEventStatus;
    private TextInputLayout tilEventDescription, tilContactEmail, tilContactPhone;
    private TextInputEditText etEventName, etEventDate, etEventLocation, etEventOrganiser;
    private TextInputEditText etEventDescription, etContactEmail, etContactPhone;
    private MaterialAutoCompleteTextView actvEventType, actvEventStatus;
    private MaterialButton btnSave, btnCancel;

    private DatabaseHelper databaseHelper;
    private Event currentEvent;

    private final Calendar calendar = Calendar.getInstance();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_event);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseHelper = new DatabaseHelper(this);

        initViews();
        setupDropdowns();
        setupDatePicker();
        loadEventData();

        btnSave.setOnClickListener(v -> validateAndConfirmSave());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_edit_event);
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        tilEventName = findViewById(R.id.tilEventName);
        tilEventDate = findViewById(R.id.tilEventDate);
        tilEventLocation = findViewById(R.id.tilEventLocation);
        tilEventOrganiser = findViewById(R.id.tilEventOrganiser);
        tilEventType = findViewById(R.id.tilEventType);
        tilEventStatus = findViewById(R.id.tilEventStatus);

        tilEventDescription = findViewById(R.id.tilEventDescription);
        tilContactEmail = findViewById(R.id.tilContactEmail);
        tilContactPhone = findViewById(R.id.tilContactPhone);

        etEventName = findViewById(R.id.etEventName);
        etEventDate = findViewById(R.id.etEventDate);
        etEventLocation = findViewById(R.id.etEventLocation);
        etEventOrganiser = findViewById(R.id.etEventOrganiser);

        etEventDescription = findViewById(R.id.etEventDescription);
        etContactEmail = findViewById(R.id.etContactEmail);
        etContactPhone = findViewById(R.id.etContactPhone);

        actvEventType = findViewById(R.id.actvEventType);
        actvEventStatus = findViewById(R.id.actvEventStatus);

        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void setupDropdowns() {
        String[] types = getResources().getStringArray(R.array.event_types);
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, types);
        actvEventType.setAdapter(typeAdapter);

        String[] statuses = getResources().getStringArray(R.array.event_statuses);
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, statuses);
        actvEventStatus.setAdapter(statusAdapter);
    }

    private void setupDatePicker() {
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, monthOfYear, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, monthOfYear);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            etEventDate.setText(dateFormat.format(calendar.getTime()));
            tilEventDate.setError(null);
        };

        View.OnClickListener showDatePicker = v -> new DatePickerDialog(
                EditEventActivity.this,
                dateSetListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        ).show();

        etEventDate.setOnClickListener(showDatePicker);
        tilEventDate.setEndIconOnClickListener(showDatePicker);
    }

    private void loadEventData() {
        Intent intent = getIntent();
        if (intent.hasExtra(EXTRA_EVENT)) {
            currentEvent = (Event) intent.getSerializableExtra(EXTRA_EVENT);
            if (currentEvent != null) {
                etEventName.setText(currentEvent.getName());
                etEventDate.setText(currentEvent.getDate());
                etEventLocation.setText(currentEvent.getLocation());
                etEventOrganiser.setText(currentEvent.getOrganiser());
                actvEventType.setText(currentEvent.getType(), false);
                actvEventStatus.setText(currentEvent.getStatus(), false);

                etEventDescription.setText(currentEvent.getDescription());
                etContactEmail.setText(currentEvent.getContactEmail());
                etContactPhone.setText(currentEvent.getContactPhone());

                try {
                    if (currentEvent.getDate() != null && !currentEvent.getDate().isEmpty()) {
                        calendar.setTime(dateFormat.parse(currentEvent.getDate()));
                    }
                } catch (ParseException ignored) {
                }
            } else {
                Toast.makeText(this, "Event not found", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            Toast.makeText(this, "Invalid event data", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void validateAndConfirmSave() {
        clearErrors();

        String name = etEventName.getText() != null ? etEventName.getText().toString().trim() : "";
        String date = etEventDate.getText() != null ? etEventDate.getText().toString().trim() : "";
        String location = etEventLocation.getText() != null ? etEventLocation.getText().toString().trim() : "";
        String organiser = etEventOrganiser.getText() != null ? etEventOrganiser.getText().toString().trim() : "";
        String type = actvEventType.getText() != null ? actvEventType.getText().toString().trim() : "";
        String status = actvEventStatus.getText() != null ? actvEventStatus.getText().toString().trim() : "";

        String description = etEventDescription.getText() != null ? etEventDescription.getText().toString().trim() : "";
        String email = etContactEmail.getText() != null ? etContactEmail.getText().toString().trim() : "";
        String phone = etContactPhone.getText() != null ? etContactPhone.getText().toString().trim() : "";

        boolean isValid = true;

        if (TextUtils.isEmpty(name)) {
            tilEventName.setError(getString(R.string.error_required));
            isValid = false;
        }

        if (TextUtils.isEmpty(date)) {
            tilEventDate.setError(getString(R.string.error_required));
            isValid = false;
        } else if (!isValidDateFormat(date)) {
            tilEventDate.setError(getString(R.string.error_invalid_date));
            isValid = false;
        }

        if (TextUtils.isEmpty(location)) {
            tilEventLocation.setError(getString(R.string.error_required));
            isValid = false;
        }

        if (TextUtils.isEmpty(organiser)) {
            tilEventOrganiser.setError(getString(R.string.error_required));
            isValid = false;
        }

        if (TextUtils.isEmpty(type)) {
            tilEventType.setError(getString(R.string.error_required));
            isValid = false;
        }

        if (TextUtils.isEmpty(status)) {
            tilEventStatus.setError(getString(R.string.error_required));
            isValid = false;
        }

        if (!TextUtils.isEmpty(email) && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilContactEmail.setError(getString(R.string.error_invalid_email));
            isValid = false;
        }

        if (!TextUtils.isEmpty(phone) && !Patterns.PHONE.matcher(phone).matches()) {
            tilContactPhone.setError(getString(R.string.error_invalid_phone));
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        // Duplicate Check (Same Name and Date, exclude current event)
        long currentId = currentEvent != null ? currentEvent.getId() : -1;
        if (databaseHelper.checkDuplicateEvent(name, date, currentId)) {
            Toast.makeText(this, R.string.error_duplicate_event, Toast.LENGTH_LONG).show();
            tilEventName.setError(getString(R.string.error_duplicate_event));
            return;
        }

        // Show Confirmation Dialog before saving
        showConfirmationDialog(name, date, location, organiser, type, status, description, email, phone);
    }

    private void showConfirmationDialog(String name, String date, String location, String organiser,
                                       String type, String status, String description,
                                       String email, String phone) {
        StringBuilder sb = new StringBuilder();
        sb.append("• Event Name: ").append(name).append("\n");
        sb.append("• Date: ").append(date).append("\n");
        sb.append("• Location: ").append(location).append("\n");
        sb.append("• Organiser: ").append(organiser).append("\n");
        sb.append("• Type: ").append(type).append("\n");
        sb.append("• Status: ").append(status).append("\n");
        if (!TextUtils.isEmpty(description)) {
            sb.append("• Description: ").append(description).append("\n");
        }
        if (!TextUtils.isEmpty(email)) {
            sb.append("• Contact Email: ").append(email).append("\n");
        }
        if (!TextUtils.isEmpty(phone)) {
            sb.append("• Contact Phone: ").append(phone).append("\n");
        }

        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.title_confirm_event)
                .setMessage(sb.toString())
                .setPositiveButton(R.string.confirm_save, (dialog, which) -> executeSave(name, date, location, organiser, type, status, description, email, phone))
                .setNegativeButton(R.string.edit, null)
                .show();
    }

    private void executeSave(String name, String date, String location, String organiser,
                             String type, String status, String description,
                             String email, String phone) {
        if (currentEvent != null) {
            currentEvent.setName(name);
            currentEvent.setDate(date);
            currentEvent.setLocation(location);
            currentEvent.setOrganiser(organiser);
            currentEvent.setType(type);
            currentEvent.setStatus(status);
            currentEvent.setDescription(description);
            currentEvent.setContactEmail(email);
            currentEvent.setContactPhone(phone);

            int updatedRows = databaseHelper.updateEvent(currentEvent);
            if (updatedRows > 0) {
                Toast.makeText(this, R.string.msg_event_updated, Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Failed to update event", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void clearErrors() {
        tilEventName.setError(null);
        tilEventDate.setError(null);
        tilEventLocation.setError(null);
        tilEventOrganiser.setError(null);
        tilEventType.setError(null);
        tilEventStatus.setError(null);
        tilEventDescription.setError(null);
        tilContactEmail.setError(null);
        tilContactPhone.setError(null);
    }

    private boolean isValidDateFormat(String dateStr) {
        dateFormat.setLenient(false);
        try {
            dateFormat.parse(dateStr);
            return true;
        } catch (ParseException e) {
            return false;
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
