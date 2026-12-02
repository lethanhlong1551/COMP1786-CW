package com.example.eventmanager.network;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Handler;
import android.os.Looper;

import com.example.eventmanager.R;
import com.example.eventmanager.db.DatabaseHelper;
import com.example.eventmanager.model.Event;
import com.example.eventmanager.model.Session;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CloudSyncHelper {

    public static final String FIREBASE_DB_URL = "https://comp1786-cw-default-rtdb.asia-southeast1.firebasedatabase.app/";

    public interface SyncCallback {
        void onSyncStarted();
        void onSyncSuccess(String responseMessage);
        void onSyncError(String errorMessage);
    }

    private final Context context;
    private final DatabaseHelper databaseHelper;
    private final ExecutorService executorService;
    private final Handler mainHandler;

    public CloudSyncHelper(Context context) {
        this.context = context.getApplicationContext();
        this.databaseHelper = new DatabaseHelper(context);
        this.executorService = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        Network activeNetwork = cm.getActiveNetwork();
        if (activeNetwork == null) return false;

        NetworkCapabilities capabilities = cm.getNetworkCapabilities(activeNetwork);
        return capabilities != null && (
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        );
    }

    public void uploadAllEventsToCloud(SyncCallback callback) {
        if (!isNetworkAvailable()) {
            if (callback != null) {
                callback.onSyncError(context.getString(R.string.cloud_no_network));
            }
            return;
        }

        if (callback != null) {
            callback.onSyncStarted();
        }

        // Try syncing via Firebase Realtime Database SDK
        try {
            FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance(FIREBASE_DB_URL);
            DatabaseReference eventsRef = firebaseDatabase.getReference("events");

            List<Event> events = databaseHelper.getAllEvents();
            List<Map<String, Object>> payload = new ArrayList<>();

            for (Event event : events) {
                Map<String, Object> eventMap = new HashMap<>();
                eventMap.put("id", event.getId());
                eventMap.put("name", event.getName());
                eventMap.put("date", event.getDate());
                eventMap.put("location", event.getLocation());
                eventMap.put("organiser", event.getOrganiser());
                eventMap.put("type", event.getType());
                eventMap.put("status", event.getStatus());
                eventMap.put("description", event.getDescription() != null ? event.getDescription() : "");
                eventMap.put("contactEmail", event.getContactEmail() != null ? event.getContactEmail() : "");
                eventMap.put("contactPhone", event.getContactPhone() != null ? event.getContactPhone() : "");

                List<Session> sessions = databaseHelper.getSessionsForEvent(event.getId());
                List<Map<String, Object>> sessionList = new ArrayList<>();
                for (Session session : sessions) {
                    Map<String, Object> sessionMap = new HashMap<>();
                    sessionMap.put("id", session.getId());
                    sessionMap.put("eventId", session.getEventId());
                    sessionMap.put("name", session.getName());
                    sessionMap.put("time", session.getTime());
                    sessionMap.put("speaker", session.getSpeaker() != null ? session.getSpeaker() : "");
                    sessionMap.put("room", session.getRoom() != null ? session.getRoom() : "");
                    sessionMap.put("type", session.getType());
                    sessionMap.put("description", session.getDescription() != null ? session.getDescription() : "");
                    sessionList.add(sessionMap);
                }
                eventMap.put("sessions", sessionList);
                payload.add(eventMap);
            }

            eventsRef.setValue(payload)
                    .addOnSuccessListener(aVoid -> {
                        if (callback != null) {
                            callback.onSyncSuccess("Events and Sessions successfully uploaded to Firebase Realtime Database!");
                        }
                    })
                    .addOnFailureListener(e -> {
                        // Fallback to REST API if Firebase SDK fails
                        uploadViaRestApi(callback);
                    });

        } catch (Exception e) {
            // Fallback to Firebase REST API
            uploadViaRestApi(callback);
        }
    }

    private void uploadViaRestApi(SyncCallback callback) {
        executorService.execute(() -> {
            String jsonPayload = databaseHelper.getAllEventsWithSessionsAsJson();
            HttpURLConnection urlConnection = null;

            try {
                // Firebase Realtime Database REST API endpoint
                URL url = new URL(FIREBASE_DB_URL + "events.json");
                urlConnection = (HttpURLConnection) url.openConnection();
                urlConnection.setRequestMethod("PUT");
                urlConnection.setRequestProperty("Content-Type", "application/json; utf-8");
                urlConnection.setRequestProperty("Accept", "application/json");
                urlConnection.setDoOutput(true);
                urlConnection.setConnectTimeout(10000);
                urlConnection.setReadTimeout(10000);

                try (OutputStream os = urlConnection.getOutputStream()) {
                    byte[] input = jsonPayload.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }

                int responseCode = urlConnection.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                    mainHandler.post(() -> {
                        if (callback != null) {
                            callback.onSyncSuccess("Events and Sessions successfully uploaded to Firebase!");
                        }
                    });
                } else {
                    mainHandler.post(() -> {
                        if (callback != null) {
                            callback.onSyncError(context.getString(R.string.cloud_upload_failed) + "HTTP " + responseCode);
                        }
                    });
                }

            } catch (Exception e) {
                String errorMsg = e.getMessage() != null ? e.getMessage() : "Unknown network error";
                mainHandler.post(() -> {
                    if (callback != null) {
                        callback.onSyncError(context.getString(R.string.cloud_upload_failed) + errorMsg);
                    }
                });
            } finally {
                if (urlConnection != null) {
                    urlConnection.disconnect();
                }
            }
        });
    }
}
