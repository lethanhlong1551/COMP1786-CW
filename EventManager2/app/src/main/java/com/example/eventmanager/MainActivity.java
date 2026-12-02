package com.example.eventmanager;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.eventmanager.adapter.EventAdapter;
import com.example.eventmanager.db.DatabaseHelper;
import com.example.eventmanager.model.Event;
import com.example.eventmanager.network.CloudSyncHelper;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements EventAdapter.OnEventActionListener {

    private MaterialToolbar toolbarMain;
    private RecyclerView rvEvents;
    private LinearLayout layoutEmptyState;
    private TextInputEditText etSearch, etFilterDate, etFilterOrganiser;
    private Spinner spinnerFilterType, spinnerFilterStatus;
    private FloatingActionButton fabAddEvent;

    private EventAdapter adapter;
    private DatabaseHelper databaseHelper;
    private CloudSyncHelper cloudSyncHelper;
    private final List<Event> eventList = new ArrayList<>();

    private String currentSearchQuery = "";
    private String currentFilterDate = "";
    private String currentFilterOrganiser = "";
    private String currentTypeFilter = "All Types";
    private String currentStatusFilter = "All Statuses";

    private final ActivityResultLauncher<Intent> eventDetailLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> loadEvents()
    );

    private final ActivityResultLauncher<Intent> addEditEventLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    loadEvents();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        databaseHelper = new DatabaseHelper(this);
        cloudSyncHelper = new CloudSyncHelper(this);

        initViews();
        setupRecyclerView();
        setupFilterSpinners();
        setupSearchAndFilters();

        fabAddEvent.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEventActivity.class);
            addEditEventLauncher.launch(intent);
        });

        loadEvents();
    }

    private void initViews() {
        toolbarMain = findViewById(R.id.toolbarMain);
        setSupportActionBar(toolbarMain);

        rvEvents = findViewById(R.id.rvEvents);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        etSearch = findViewById(R.id.etSearch);
        etFilterDate = findViewById(R.id.etFilterDate);
        etFilterOrganiser = findViewById(R.id.etFilterOrganiser);
        spinnerFilterType = findViewById(R.id.spinnerFilterType);
        spinnerFilterStatus = findViewById(R.id.spinnerFilterStatus);
        fabAddEvent = findViewById(R.id.fabAddEvent);
    }

    private void setupRecyclerView() {
        rvEvents.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EventAdapter(this, eventList, this);
        rvEvents.setAdapter(adapter);
    }

    private void setupFilterSpinners() {
        // Type Filter Spinner
        String[] originalTypes = getResources().getStringArray(R.array.event_types);
        String[] typeFilterOptions = new String[originalTypes.length + 1];
        typeFilterOptions[0] = getString(R.string.all_types);
        System.arraycopy(originalTypes, 0, typeFilterOptions, 1, originalTypes.length);

        ArrayAdapter<String> typeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, typeFilterOptions);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilterType.setAdapter(typeAdapter);

        spinnerFilterType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentTypeFilter = parent.getItemAtPosition(position).toString();
                loadEvents();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // Status Filter Spinner
        String[] originalStatuses = getResources().getStringArray(R.array.event_statuses);
        String[] statusFilterOptions = new String[originalStatuses.length + 1];
        statusFilterOptions[0] = getString(R.string.all_statuses);
        System.arraycopy(originalStatuses, 0, statusFilterOptions, 1, originalStatuses.length);

        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, statusFilterOptions);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFilterStatus.setAdapter(statusAdapter);

        spinnerFilterStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentStatusFilter = parent.getItemAtPosition(position).toString();
                loadEvents();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupSearchAndFilters() {
        TextWatcher filterWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = etSearch.getText() != null ? etSearch.getText().toString() : "";
                currentFilterDate = etFilterDate.getText() != null ? etFilterDate.getText().toString() : "";
                currentFilterOrganiser = etFilterOrganiser.getText() != null ? etFilterOrganiser.getText().toString() : "";
                loadEvents();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        };

        etSearch.addTextChangedListener(filterWatcher);
        etFilterDate.addTextChangedListener(filterWatcher);
        etFilterOrganiser.addTextChangedListener(filterWatcher);
    }

    private void loadEvents() {
        List<Event> filteredList = databaseHelper.searchAndFilterEvents(
                currentSearchQuery,
                currentFilterDate,
                currentFilterOrganiser,
                currentTypeFilter,
                currentStatusFilter
        );
        adapter.setEvents(filteredList);

        if (filteredList.isEmpty()) {
            rvEvents.setVisibility(View.GONE);
            layoutEmptyState.setVisibility(View.VISIBLE);
        } else {
            rvEvents.setVisibility(View.VISIBLE);
            layoutEmptyState.setVisibility(View.GONE);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_cloud_sync) {
            performCloudSync();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void performCloudSync() {
        cloudSyncHelper.uploadAllEventsToCloud(new CloudSyncHelper.SyncCallback() {
            @Override
            public void onSyncStarted() {
                Toast.makeText(MainActivity.this, R.string.cloud_upload_syncing, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onSyncSuccess(String responseMessage) {
                Snackbar.make(rvEvents, responseMessage, Snackbar.LENGTH_LONG).show();
            }

            @Override
            public void onSyncError(String errorMessage) {
                new MaterialAlertDialogBuilder(MainActivity.this)
                        .setTitle("Cloud Sync")
                        .setMessage(errorMessage)
                        .setPositiveButton("OK", null)
                        .show();
            }
        });
    }

    @Override
    public void onEventClick(Event event) {
        Intent intent = new Intent(MainActivity.this, EventDetailActivity.class);
        intent.putExtra(EventDetailActivity.EXTRA_EVENT_ID, event.getId());
        eventDetailLauncher.launch(intent);
    }

    @Override
    public void onEditEvent(Event event) {
        Intent intent = new Intent(MainActivity.this, EditEventActivity.class);
        intent.putExtra(EditEventActivity.EXTRA_EVENT, event);
        addEditEventLauncher.launch(intent);
    }

    @Override
    public void onDeleteEvent(Event event) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_confirm_title)
                .setMessage(R.string.delete_confirm_msg)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    int deletedRows = databaseHelper.deleteEvent(event.getId());
                    if (deletedRows > 0) {
                        Toast.makeText(MainActivity.this, R.string.msg_event_deleted, Toast.LENGTH_SHORT).show();
                        loadEvents();
                    } else {
                        Toast.makeText(MainActivity.this, "Failed to delete event", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
