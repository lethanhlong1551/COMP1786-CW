package com.example.eventmanager;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventmanager.adapter.SessionAdapter;
import com.example.eventmanager.db.DatabaseHelper;
import com.example.eventmanager.model.Event;
import com.example.eventmanager.model.Session;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class EventDetailActivity extends AppCompatActivity implements SessionAdapter.OnSessionActionListener {

    public static final String EXTRA_EVENT_ID = "extra_event_id";

    private MaterialToolbar toolbar;
    private TextView tvEventName, tvEventStatus, tvEventType, tvSessionsCount;
    private TextView tvEventDate, tvEventLocation, tvEventOrganiser;
    private TextView tvEventDescription, tvContactEmail, tvContactPhone;
    private TextInputEditText etSearchSession;
    private RecyclerView rvSessions;
    private LinearLayout layoutEmptySessions;
    private ExtendedFloatingActionButton fabAddSession;

    private DatabaseHelper databaseHelper;
    private Event currentEvent;
    private long eventId = -1;

    private SessionAdapter sessionAdapter;
    private final List<Session> sessionList = new ArrayList<>();
    private String currentSessionQuery = "";

    private final ActivityResultLauncher<Intent> addEditSessionLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadEventDetailsAndSessions();
                }
            }
    );

    private final ActivityResultLauncher<Intent> editEventLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadEventDetailsAndSessions();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseHelper = new DatabaseHelper(this);

        if (getIntent().hasExtra(EXTRA_EVENT_ID)) {
            eventId = getIntent().getLongExtra(EXTRA_EVENT_ID, -1);
        }

        if (eventId == -1) {
            Toast.makeText(this, "Invalid event", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupRecyclerView();
        setupSearch();

        fabAddSession.setOnClickListener(v -> {
            Intent intent = new Intent(EventDetailActivity.this, AddSessionActivity.class);
            intent.putExtra(AddSessionActivity.EXTRA_EVENT_ID, eventId);
            addEditSessionLauncher.launch(intent);
        });

        loadEventDetailsAndSessions();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        tvEventName = findViewById(R.id.tvEventName);
        tvEventStatus = findViewById(R.id.tvEventStatus);
        tvEventType = findViewById(R.id.tvEventType);
        tvSessionsCount = findViewById(R.id.tvSessionsCount);

        tvEventDate = findViewById(R.id.tvEventDate);
        tvEventLocation = findViewById(R.id.tvEventLocation);
        tvEventOrganiser = findViewById(R.id.tvEventOrganiser);

        tvEventDescription = findViewById(R.id.tvEventDescription);
        tvContactEmail = findViewById(R.id.tvContactEmail);
        tvContactPhone = findViewById(R.id.tvContactPhone);

        etSearchSession = findViewById(R.id.etSearchSession);
        rvSessions = findViewById(R.id.rvSessions);
        layoutEmptySessions = findViewById(R.id.layoutEmptySessions);
        fabAddSession = findViewById(R.id.fabAddSession);
    }

    private void setupRecyclerView() {
        rvSessions.setLayoutManager(new LinearLayoutManager(this));
        sessionAdapter = new SessionAdapter(this, sessionList, this);
        rvSessions.setAdapter(sessionAdapter);
    }

    private void setupSearch() {
        etSearchSession.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSessionQuery = s != null ? s.toString() : "";
                loadSessions();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void loadEventDetailsAndSessions() {
        currentEvent = databaseHelper.getEventById(eventId);
        if (currentEvent == null) {
            Toast.makeText(this, "Event not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvEventName.setText(currentEvent.getName());
        tvEventDate.setText("Date: " + currentEvent.getDate());
        tvEventLocation.setText("Location: " + currentEvent.getLocation());
        tvEventOrganiser.setText("Organiser: " + currentEvent.getOrganiser());
        tvEventType.setText(currentEvent.getType());
        tvEventStatus.setText(currentEvent.getStatus());

        setupStatusBadge(currentEvent.getStatus());

        if (!TextUtils.isEmpty(currentEvent.getDescription())) {
            tvEventDescription.setVisibility(View.VISIBLE);
            tvEventDescription.setText("Description: " + currentEvent.getDescription());
        } else {
            tvEventDescription.setVisibility(View.GONE);
        }

        if (!TextUtils.isEmpty(currentEvent.getContactEmail())) {
            tvContactEmail.setVisibility(View.VISIBLE);
            tvContactEmail.setText("Email: " + currentEvent.getContactEmail());
        } else {
            tvContactEmail.setVisibility(View.GONE);
        }

        if (!TextUtils.isEmpty(currentEvent.getContactPhone())) {
            tvContactPhone.setVisibility(View.VISIBLE);
            tvContactPhone.setText("Phone: " + currentEvent.getContactPhone());
        } else {
            tvContactPhone.setVisibility(View.GONE);
        }

        loadSessions();
    }

    private void loadSessions() {
        List<Session> sessions = databaseHelper.searchSessionsForEvent(eventId, currentSessionQuery);
        int totalSessions = databaseHelper.getSessionsCountForEvent(eventId);
        tvSessionsCount.setText("(" + totalSessions + (totalSessions == 1 ? " session)" : " sessions)"));

        sessionAdapter.setSessions(sessions);

        if (sessions.isEmpty()) {
            rvSessions.setVisibility(View.GONE);
            layoutEmptySessions.setVisibility(View.VISIBLE);
        } else {
            rvSessions.setVisibility(View.VISIBLE);
            layoutEmptySessions.setVisibility(View.GONE);
        }
    }

    private void setupStatusBadge(String status) {
        int textColor;
        int bgColor;

        if ("Completed".equalsIgnoreCase(status)) {
            textColor = ContextCompat.getColor(this, R.color.status_completed);
            bgColor = ContextCompat.getColor(this, R.color.status_completed_bg);
        } else if ("Cancelled".equalsIgnoreCase(status)) {
            textColor = ContextCompat.getColor(this, R.color.status_cancelled);
            bgColor = ContextCompat.getColor(this, R.color.status_cancelled_bg);
        } else {
            textColor = ContextCompat.getColor(this, R.color.status_upcoming);
            bgColor = ContextCompat.getColor(this, R.color.status_upcoming_bg);
        }

        tvEventStatus.setTextColor(textColor);

        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(32f);
        drawable.setColor(bgColor);
        tvEventStatus.setBackground(drawable);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_event_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_edit_event) {
            if (currentEvent != null) {
                Intent intent = new Intent(this, EditEventActivity.class);
                intent.putExtra(EditEventActivity.EXTRA_EVENT, currentEvent);
                editEventLauncher.launch(intent);
            }
            return true;
        } else if (id == R.id.action_delete_event) {
            confirmDeleteEvent();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmDeleteEvent() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(R.string.delete_confirm_msg)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    int rows = databaseHelper.deleteEvent(eventId);
                    if (rows > 0) {
                        Toast.makeText(EventDetailActivity.this, R.string.msg_event_deleted, Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    } else {
                        Toast.makeText(EventDetailActivity.this, "Failed to delete event", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void onEditSession(Session session) {
        Intent intent = new Intent(this, EditSessionActivity.class);
        intent.putExtra(EditSessionActivity.EXTRA_SESSION, session);
        addEditSessionLauncher.launch(intent);
    }

    @Override
    public void onDeleteSession(Session session) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_session_confirm_title)
                .setMessage(R.string.delete_session_confirm_msg)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    int rows = databaseHelper.deleteSession(session.getId());
                    if (rows > 0) {
                        Toast.makeText(EventDetailActivity.this, R.string.msg_session_deleted, Toast.LENGTH_SHORT).show();
                        loadEventDetailsAndSessions();
                    } else {
                        Toast.makeText(EventDetailActivity.this, "Failed to delete session", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
