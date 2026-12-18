package com.example.studyplanner.utils;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.studyplanner.models.TaskModel;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TaskRepository {
    private static final String PREF_NAME = "studymate_tasks_pref";
    private static final String KEY_TASKS = "tasks_json";

    public static List<TaskModel> getTasks(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String json = prefs.getString(KEY_TASKS, null);
        List<TaskModel> list = new ArrayList<>();
        if (json == null) {
            // Add initial sample tasks
            long now = System.currentTimeMillis();
            list.add(new TaskModel(UUID.randomUUID().toString(), "Calculus Problem Set 4", "Complete exercises 1 to 15 on page 84.", "Mathematics", now + 86400000L, "High", false));
            list.add(new TaskModel(UUID.randomUUID().toString(), "Organic Chemistry Lab Report", "Summarize titration results and error analysis.", "Chemistry", now + 172800000L, "Medium", false));
            list.add(new TaskModel(UUID.randomUUID().toString(), "Read Chapter 5: Quantum Mechanics", "Focus on wave-particle duality and Schrödinger equation.", "Physics", now - 86400000L, "Low", true));
            saveTasks(context, list);
            return list;
        }

        try {
            JSONArray array = new JSONArray(json);
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                TaskModel task = new TaskModel();
                task.setId(obj.optString("id", UUID.randomUUID().toString()));
                task.setTitle(obj.optString("title", ""));
                task.setDescription(obj.optString("description", ""));
                task.setSubject(obj.optString("subject", "General"));
                task.setDueDate(obj.optLong("dueDate", System.currentTimeMillis()));
                task.setPriority(obj.optString("priority", "Medium"));
                task.setCompleted(obj.optBoolean("isCompleted", false));
                task.setCreatedAt(obj.optLong("createdAt", System.currentTimeMillis()));
                list.add(task);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void saveTasks(Context context, List<TaskModel> tasks) {
        try {
            JSONArray array = new JSONArray();
            for (TaskModel t : tasks) {
                JSONObject obj = new JSONObject();
                obj.put("id", t.getId());
                obj.put("title", t.getTitle());
                obj.put("description", t.getDescription());
                obj.put("subject", t.getSubject());
                obj.put("dueDate", t.getDueDate());
                obj.put("priority", t.getPriority());
                obj.put("isCompleted", t.isCompleted());
                obj.put("createdAt", t.getCreatedAt());
                array.put(obj);
            }
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            prefs.edit().putString(KEY_TASKS, array.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public static void addTask(Context context, TaskModel task) {
        List<TaskModel> list = getTasks(context);
        if (task.getId() == null) {
            task.setId(UUID.randomUUID().toString());
        }
        list.add(0, task);
        saveTasks(context, list);
    }

    public static void updateTask(Context context, TaskModel task) {
        List<TaskModel> list = getTasks(context);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(task.getId())) {
                list.set(i, task);
                break;
            }
        }
        saveTasks(context, list);
    }

    public static void deleteTask(Context context, String taskId) {
        List<TaskModel> list = getTasks(context);
        list.removeIf(t -> t.getId().equals(taskId));
        saveTasks(context, list);
    }
}
