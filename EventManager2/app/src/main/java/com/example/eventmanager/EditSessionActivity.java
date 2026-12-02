package com.example.eventmanager;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.eventmanager.db.DatabaseHelper;
import com.example.eventmanager.model.Session;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class EditSessionActivity extends AppCompatActivity {

    public static final String EXTRA_SESSION = "extra_session";

    private TextInputLayout tilSessionName, tilSessionTime, tilSessionType;
    private TextInputLayout tilSessionSpeaker, tilSessionRoom, tilSessionDescription;
    private TextInputEditText etSessionName, etSessionTime, etSessionSpeaker, etSessionRoom, etSessionDescription;
    private MaterialAutoCompleteTextView actvSessionType;
    private MaterialButton btnSave, btnCancel;

    private DatabaseHelper databaseHelper;
    private Session currentSession;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_session);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseHelper = new DatabaseHelper(this);

        initViews();
        setupDropdown();
        loadSessionData();

        btnSave.setOnClickListener(v -> saveSession());
        btnCancel.setOnClickListener(v -> finish());
    }

    private void initViews() {
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.title_edit_session);
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        tilSessionName = findViewById(R.id.tilSessionName);
        tilSessionTime = findViewById(R.id.tilSessionTime);
        tilSessionType = findViewById(R.id.tilSessionType);
        tilSessionSpeaker = findViewById(R.id.tilSessionSpeaker);
        tilSessionRoom = findViewById(R.id.tilSessionRoom);
        tilSessionDescription = findViewById(R.id.tilSessionDescription);

        etSessionName = findViewById(R.id.etSessionName);
        etSessionTime = findViewById(R.id.etSessionTime);
        etSessionSpeaker = findViewById(R.id.etSessionSpeaker);
        etSessionRoom = findViewById(R.id.etSessionRoom);
        etSessionDescription = findViewById(R.id.etSessionDescription);

        actvSessionType = findViewById(R.id.actvSessionType);

        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void setupDropdown() {
        String[] types = getResources().getStringArray(R.array.session_types);
        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, types);
        actvSessionType.setAdapter(typeAdapter);
    }

    private void loadSessionData() {
        Intent intent = getIntent();
        if (intent.hasExtra(EXTRA_SESSION)) {
            currentSession = (Session) intent.getSerializableExtra(EXTRA_SESSION);
            if (currentSession != null) {
                etSessionName.setText(currentSession.getName());
                etSessionTime.setText(currentSession.getTime());
                actvSessionType.setText(currentSession.getType(), false);
                etSessionSpeaker.setText(currentSession.getSpeaker());
                etSessionRoom.setText(currentSession.getRoom());
                etSessionDescription.setText(currentSession.getDescription());
            } else {
                Toast.makeText(this, "Session not found", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            Toast.makeText(this, "Invalid Session Data", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void saveSession() {
        clearErrors();

        String name = etSessionName.getText() != null ? etSessionName.getText().toString().trim() : "";
        String time = etSessionTime.getText() != null ? etSessionTime.getText().toString().trim() : "";
        String type = actvSessionType.getText() != null ? actvSessionType.getText().toString().trim() : "";
        String speaker = etSessionSpeaker.getText() != null ? etSessionSpeaker.getText().toString().trim() : "";
        String room = etSessionRoom.getText() != null ? etSessionRoom.getText().toString().trim() : "";
        String description = etSessionDescription.getText() != null ? etSessionDescription.getText().toString().trim() : "";

        boolean isValid = true;

        if (TextUtils.isEmpty(name)) {
            tilSessionName.setError(getString(R.string.error_required));
            isValid = false;
        }

        if (TextUtils.isEmpty(time)) {
            tilSessionTime.setError(getString(R.string.error_required));
            isValid = false;
        }

        if (TextUtils.isEmpty(type)) {
            tilSessionType.setError(getString(R.string.error_required));
            isValid = false;
        }

        if (!isValid) {
            return;
        }

        if (currentSession != null) {
            currentSession.setName(name);
            currentSession.setTime(time);
            currentSession.setType(type);
            currentSession.setSpeaker(speaker);
            currentSession.setRoom(room);
            currentSession.setDescription(description);

            int updatedRows = databaseHelper.updateSession(currentSession);
            if (updatedRows > 0) {
                Toast.makeText(this, R.string.msg_session_updated, Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Failed to update session", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void clearErrors() {
        tilSessionName.setError(null);
        tilSessionTime.setError(null);
        tilSessionType.setError(null);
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
