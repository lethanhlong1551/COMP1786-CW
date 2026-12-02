package com.example.eventmanager.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.eventmanager.model.Event;
import com.example.eventmanager.model.Session;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "event_manager.db";
    private static final int DATABASE_VERSION = 2;

    // Events table
    public static final String TABLE_EVENTS = "events";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_LOCATION = "location";
    public static final String COLUMN_ORGANISER = "organiser";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_STATUS = "status";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_CONTACT_EMAIL = "contact_email";
    public static final String COLUMN_CONTACT_PHONE = "contact_phone";

    // Sessions table
    public static final String TABLE_SESSIONS = "sessions";
    public static final String COLUMN_SESSION_ID = "id";
    public static final String COLUMN_SESSION_EVENT_ID = "event_id";
    public static final String COLUMN_SESSION_NAME = "name";
    public static final String COLUMN_SESSION_TIME = "time";
    public static final String COLUMN_SESSION_SPEAKER = "speaker";
    public static final String COLUMN_SESSION_ROOM = "room";
    public static final String COLUMN_SESSION_TYPE = "type";
    public static final String COLUMN_SESSION_DESCRIPTION = "description";

    private static final String CREATE_TABLE_EVENTS = "CREATE TABLE " + TABLE_EVENTS + " ("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_NAME + " TEXT NOT NULL, "
            + COLUMN_DATE + " TEXT NOT NULL, "
            + COLUMN_LOCATION + " TEXT NOT NULL, "
            + COLUMN_ORGANISER + " TEXT NOT NULL, "
            + COLUMN_TYPE + " TEXT NOT NULL, "
            + COLUMN_STATUS + " TEXT NOT NULL, "
            + COLUMN_DESCRIPTION + " TEXT, "
            + COLUMN_CONTACT_EMAIL + " TEXT, "
            + COLUMN_CONTACT_PHONE + " TEXT"
            + ");";

    private static final String CREATE_TABLE_SESSIONS = "CREATE TABLE " + TABLE_SESSIONS + " ("
            + COLUMN_SESSION_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
            + COLUMN_SESSION_EVENT_ID + " INTEGER NOT NULL, "
            + COLUMN_SESSION_NAME + " TEXT NOT NULL, "
            + COLUMN_SESSION_TIME + " TEXT NOT NULL, "
            + COLUMN_SESSION_SPEAKER + " TEXT, "
            + COLUMN_SESSION_ROOM + " TEXT, "
            + COLUMN_SESSION_TYPE + " TEXT NOT NULL, "
            + COLUMN_SESSION_DESCRIPTION + " TEXT, "
            + "FOREIGN KEY (" + COLUMN_SESSION_EVENT_ID + ") REFERENCES " + TABLE_EVENTS + "(" + COLUMN_ID + ") ON DELETE CASCADE"
            + ");";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_EVENTS);
        db.execSQL(CREATE_TABLE_SESSIONS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_SESSIONS);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_EVENTS);
            onCreate(db);
        }
    }

    // ================= EVENTS CRUD =================

    public long insertEvent(Event event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, event.getName());
        values.put(COLUMN_DATE, event.getDate());
        values.put(COLUMN_LOCATION, event.getLocation());
        values.put(COLUMN_ORGANISER, event.getOrganiser());
        values.put(COLUMN_TYPE, event.getType());
        values.put(COLUMN_STATUS, event.getStatus());
        values.put(COLUMN_DESCRIPTION, event.getDescription());
        values.put(COLUMN_CONTACT_EMAIL, event.getContactEmail());
        values.put(COLUMN_CONTACT_PHONE, event.getContactPhone());

        long id = db.insert(TABLE_EVENTS, null, values);
        db.close();
        return id;
    }

    public boolean checkDuplicateEvent(String name, String date, long excludeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_NAME + " = ? AND " + COLUMN_DATE + " = ? AND " + COLUMN_ID + " != ?";
        String[] selectionArgs = new String[]{name.trim(), date.trim(), String.valueOf(excludeId)};
        Cursor cursor = db.query(TABLE_EVENTS, null, selection, selectionArgs, null, null, null);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) {
            cursor.close();
        }
        db.close();
        return exists;
    }

    public Event getEventById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_EVENTS,
                null,
                COLUMN_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null);

        Event event = null;
        if (cursor != null && cursor.moveToFirst()) {
            event = cursorToEvent(cursor);
            cursor.close();
        }
        db.close();
        return event;
    }

    public List<Event> getAllEvents() {
        List<Event> events = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_EVENTS + " ORDER BY " + COLUMN_DATE + " DESC, " + COLUMN_ID + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                events.add(cursorToEvent(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return events;
    }

    public int updateEvent(Event event) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, event.getName());
        values.put(COLUMN_DATE, event.getDate());
        values.put(COLUMN_LOCATION, event.getLocation());
        values.put(COLUMN_ORGANISER, event.getOrganiser());
        values.put(COLUMN_TYPE, event.getType());
        values.put(COLUMN_STATUS, event.getStatus());
        values.put(COLUMN_DESCRIPTION, event.getDescription());
        values.put(COLUMN_CONTACT_EMAIL, event.getContactEmail());
        values.put(COLUMN_CONTACT_PHONE, event.getContactPhone());

        int rowsAffected = db.update(TABLE_EVENTS, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(event.getId())});
        db.close();
        return rowsAffected;
    }

    public int deleteEvent(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_EVENTS, COLUMN_ID + " = ?",
                new String[]{String.valueOf(id)});
        db.close();
        return rowsDeleted;
    }

    public List<Event> searchAndFilterEvents(String query, String dateFilter, String organiserFilter, String typeFilter, String statusFilter) {
        List<Event> events = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM " + TABLE_EVENTS + " WHERE 1=1");
        List<String> argsList = new ArrayList<>();

        if (query != null && !query.trim().isEmpty()) {
            sql.append(" AND (").append(COLUMN_NAME).append(" LIKE ? OR ")
                    .append(COLUMN_LOCATION).append(" LIKE ? OR ")
                    .append(COLUMN_ORGANISER).append(" LIKE ? OR ")
                    .append(COLUMN_DESCRIPTION).append(" LIKE ?)");
            String wildcardQuery = "%" + query.trim() + "%";
            argsList.add(wildcardQuery);
            argsList.add(wildcardQuery);
            argsList.add(wildcardQuery);
            argsList.add(wildcardQuery);
        }

        if (dateFilter != null && !dateFilter.trim().isEmpty()) {
            sql.append(" AND ").append(COLUMN_DATE).append(" LIKE ?");
            argsList.add("%" + dateFilter.trim() + "%");
        }

        if (organiserFilter != null && !organiserFilter.trim().isEmpty()) {
            sql.append(" AND ").append(COLUMN_ORGANISER).append(" LIKE ?");
            argsList.add("%" + organiserFilter.trim() + "%");
        }

        if (typeFilter != null && !typeFilter.trim().isEmpty() && !typeFilter.equalsIgnoreCase("All Types")) {
            sql.append(" AND ").append(COLUMN_TYPE).append(" = ?");
            argsList.add(typeFilter.trim());
        }

        if (statusFilter != null && !statusFilter.trim().isEmpty() && !statusFilter.equalsIgnoreCase("All Statuses")) {
            sql.append(" AND ").append(COLUMN_STATUS).append(" = ?");
            argsList.add(statusFilter.trim());
        }

        sql.append(" ORDER BY ").append(COLUMN_DATE).append(" DESC, ").append(COLUMN_ID).append(" DESC");

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(sql.toString(), argsList.toArray(new String[0]));

        if (cursor.moveToFirst()) {
            do {
                events.add(cursorToEvent(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return events;
    }

    private Event cursorToEvent(Cursor cursor) {
        int idIndex = cursor.getColumnIndexOrThrow(COLUMN_ID);
        int nameIndex = cursor.getColumnIndexOrThrow(COLUMN_NAME);
        int dateIndex = cursor.getColumnIndexOrThrow(COLUMN_DATE);
        int locationIndex = cursor.getColumnIndexOrThrow(COLUMN_LOCATION);
        int organiserIndex = cursor.getColumnIndexOrThrow(COLUMN_ORGANISER);
        int typeIndex = cursor.getColumnIndexOrThrow(COLUMN_TYPE);
        int statusIndex = cursor.getColumnIndexOrThrow(COLUMN_STATUS);
        int descIndex = cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION);
        int emailIndex = cursor.getColumnIndexOrThrow(COLUMN_CONTACT_EMAIL);
        int phoneIndex = cursor.getColumnIndexOrThrow(COLUMN_CONTACT_PHONE);

        return new Event(
                cursor.getLong(idIndex),
                cursor.getString(nameIndex),
                cursor.getString(dateIndex),
                cursor.getString(locationIndex),
                cursor.getString(organiserIndex),
                cursor.getString(typeIndex),
                cursor.getString(statusIndex),
                cursor.getString(descIndex),
                cursor.getString(emailIndex),
                cursor.getString(phoneIndex)
        );
    }

    // ================= SESSIONS CRUD =================

    public long insertSession(Session session) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SESSION_EVENT_ID, session.getEventId());
        values.put(COLUMN_SESSION_NAME, session.getName());
        values.put(COLUMN_SESSION_TIME, session.getTime());
        values.put(COLUMN_SESSION_SPEAKER, session.getSpeaker());
        values.put(COLUMN_SESSION_ROOM, session.getRoom());
        values.put(COLUMN_SESSION_TYPE, session.getType());
        values.put(COLUMN_SESSION_DESCRIPTION, session.getDescription());

        long id = db.insert(TABLE_SESSIONS, null, values);
        db.close();
        return id;
    }

    public List<Session> getSessionsForEvent(long eventId) {
        List<Session> sessions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_SESSIONS,
                null,
                COLUMN_SESSION_EVENT_ID + "=?",
                new String[]{String.valueOf(eventId)},
                null, null, COLUMN_SESSION_TIME + " ASC, " + COLUMN_SESSION_ID + " ASC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                sessions.add(cursorToSession(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return sessions;
    }

    public List<Session> searchSessionsForEvent(long eventId, String query) {
        List<Session> sessions = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selection;
        String[] selectionArgs;

        if (query != null && !query.trim().isEmpty()) {
            selection = COLUMN_SESSION_EVENT_ID + "=? AND (" + COLUMN_SESSION_NAME + " LIKE ? OR " + COLUMN_SESSION_DESCRIPTION + " LIKE ? OR " + COLUMN_SESSION_SPEAKER + " LIKE ?)";
            String wildcard = "%" + query.trim() + "%";
            selectionArgs = new String[]{String.valueOf(eventId), wildcard, wildcard, wildcard};
        } else {
            selection = COLUMN_SESSION_EVENT_ID + "=?";
            selectionArgs = new String[]{String.valueOf(eventId)};
        }

        Cursor cursor = db.query(TABLE_SESSIONS,
                null,
                selection,
                selectionArgs,
                null, null, COLUMN_SESSION_TIME + " ASC");

        if (cursor != null && cursor.moveToFirst()) {
            do {
                sessions.add(cursorToSession(cursor));
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return sessions;
    }

    public int getSessionsCountForEvent(long eventId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_SESSIONS + " WHERE " + COLUMN_SESSION_EVENT_ID + " = ?",
                new String[]{String.valueOf(eventId)});
        int count = 0;
        if (cursor != null && cursor.moveToFirst()) {
            count = cursor.getInt(0);
            cursor.close();
        }
        db.close();
        return count;
    }

    public int updateSession(Session session) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SESSION_NAME, session.getName());
        values.put(COLUMN_SESSION_TIME, session.getTime());
        values.put(COLUMN_SESSION_SPEAKER, session.getSpeaker());
        values.put(COLUMN_SESSION_ROOM, session.getRoom());
        values.put(COLUMN_SESSION_TYPE, session.getType());
        values.put(COLUMN_SESSION_DESCRIPTION, session.getDescription());

        int rows = db.update(TABLE_SESSIONS, values, COLUMN_SESSION_ID + " = ?",
                new String[]{String.valueOf(session.getId())});
        db.close();
        return rows;
    }

    public int deleteSession(long sessionId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_SESSIONS, COLUMN_SESSION_ID + " = ?",
                new String[]{String.valueOf(sessionId)});
        db.close();
        return rows;
    }

    private Session cursorToSession(Cursor cursor) {
        int idIndex = cursor.getColumnIndexOrThrow(COLUMN_SESSION_ID);
        int eventIdIndex = cursor.getColumnIndexOrThrow(COLUMN_SESSION_EVENT_ID);
        int nameIndex = cursor.getColumnIndexOrThrow(COLUMN_SESSION_NAME);
        int timeIndex = cursor.getColumnIndexOrThrow(COLUMN_SESSION_TIME);
        int speakerIndex = cursor.getColumnIndexOrThrow(COLUMN_SESSION_SPEAKER);
        int roomIndex = cursor.getColumnIndexOrThrow(COLUMN_SESSION_ROOM);
        int typeIndex = cursor.getColumnIndexOrThrow(COLUMN_SESSION_TYPE);
        int descIndex = cursor.getColumnIndexOrThrow(COLUMN_SESSION_DESCRIPTION);

        return new Session(
                cursor.getLong(idIndex),
                cursor.getLong(eventIdIndex),
                cursor.getString(nameIndex),
                cursor.getString(timeIndex),
                cursor.getString(speakerIndex),
                cursor.getString(roomIndex),
                cursor.getString(typeIndex),
                cursor.getString(descIndex)
        );
    }

    // ================= CLOUD SYNC EXPORT =================

    public String getAllEventsWithSessionsAsJson() {
        try {
            List<Event> events = getAllEvents();
            JSONArray eventsJsonArray = new JSONArray();

            for (Event event : events) {
                JSONObject eventObj = new JSONObject();
                eventObj.put("id", event.getId());
                eventObj.put("name", event.getName());
                eventObj.put("date", event.getDate());
                eventObj.put("location", event.getLocation());
                eventObj.put("organiser", event.getOrganiser());
                eventObj.put("type", event.getType());
                eventObj.put("status", event.getStatus());
                eventObj.put("description", event.getDescription() != null ? event.getDescription() : "");
                eventObj.put("contactEmail", event.getContactEmail() != null ? event.getContactEmail() : "");
                eventObj.put("contactPhone", event.getContactPhone() != null ? event.getContactPhone() : "");

                List<Session> sessions = getSessionsForEvent(event.getId());
                JSONArray sessionsJsonArray = new JSONArray();
                for (Session session : sessions) {
                    JSONObject sessionObj = new JSONObject();
                    sessionObj.put("id", session.getId());
                    sessionObj.put("eventId", session.getEventId());
                    sessionObj.put("name", session.getName());
                    sessionObj.put("time", session.getTime());
                    sessionObj.put("speaker", session.getSpeaker() != null ? session.getSpeaker() : "");
                    sessionObj.put("room", session.getRoom() != null ? session.getRoom() : "");
                    sessionObj.put("type", session.getType());
                    sessionObj.put("description", session.getDescription() != null ? session.getDescription() : "");
                    sessionsJsonArray.put(sessionObj);
                }

                eventObj.put("sessions", sessionsJsonArray);
                eventsJsonArray.put(eventObj);
            }

            JSONObject payload = new JSONObject();
            payload.put("userId", "admin");
            payload.put("timestamp", System.currentTimeMillis());
            payload.put("events", eventsJsonArray);

            return payload.toString(2);
        } catch (Exception e) {
            e.printStackTrace();
            return "{}";
        }
    }
}
