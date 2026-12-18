package com.example.studyplanner.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.studyplanner.models.StudySessionModel;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SessionRepository {
    private static final String PREF_NAME = "studymate_sessions_pref";
    private static final String KEY_SESSIONS = "sessions_json";

    public static List<StudySessionModel> getSessions(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_SESSIONS, null);
        List<StudySessionModel> list = new ArrayList<>();
        if (json == null) {
            long now = System.currentTimeMillis();
            list.add(new StudySessionModel(UUID.randomUUID().toString(), "Mathematics", 45, now - 3600000L));
            list.add(new StudySessionModel(UUID.randomUUID().toString(), "Physics", 30, now - 86400000L));
            list.add(new StudySessionModel(UUID.randomUUID().toString(), "Chemistry", 60, now - 172800000L));
            saveSessions(context, list);
            return list;
        }

        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                StudySessionModel session = new StudySessionModel();
                session.setId(obj.optString("id", UUID.randomUUID().toString()));
                session.setSubject(obj.optString("subject", "General"));
                session.setDurationMinutes(obj.optInt("durationMinutes", 25));
                session.setTimestamp(obj.optLong("timestamp", System.currentTimeMillis()));
                list.add(session);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void saveSessions(Context context, List<StudySessionModel> sessions) {
        try {
            JSONArray array = new JSONArray();
            for (StudySessionModel s : sessions) {
                JSONObject obj = new JSONObject();
                obj.put("id", s.getId());
                obj.put("subject", s.getSubject());
                obj.put("durationMinutes", s.getDurationMinutes());
                obj.put("timestamp", s.getTimestamp());
                array.put(obj);
            }
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            prefs.edit().putString(KEY_SESSIONS, array.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public static void addSession(Context context, StudySessionModel session) {
        List<StudySessionModel> list = getSessions(context);
        if (session.getId() == null) {
            session.setId(UUID.randomUUID().toString());
        }
        list.add(0, session);
        saveSessions(context, list);
    }
}
