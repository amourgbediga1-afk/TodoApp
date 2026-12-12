package com.uat.todoapp.util;

import android.content.Intent;

import com.uat.todoapp.model.Todo;

/** Utilitaire pour transporter un Todo d'une activite a l'autre via un Intent. */
public final class TodoIntent {

    public static final String EXTRA_ID = "todo_id";
    public static final String EXTRA_TITLE = "todo_title";
    public static final String EXTRA_DESCRIPTION = "todo_description";
    public static final String EXTRA_END_DATE = "todo_end_date";
    public static final String EXTRA_STATUS = "todo_status";

    private TodoIntent() {
    }

    public static void put(Intent intent, Todo todo) {
        intent.putExtra(EXTRA_ID, todo.getId());
        intent.putExtra(EXTRA_TITLE, todo.getTitle());
        intent.putExtra(EXTRA_DESCRIPTION, todo.getDescription());
        intent.putExtra(EXTRA_END_DATE, todo.getEndDate());
        intent.putExtra(EXTRA_STATUS, todo.getStatus());
    }

    public static Todo get(Intent intent) {
        if (!intent.hasExtra(EXTRA_ID)) {
            return null;
        }
        String titre = valeur(intent, EXTRA_TITLE);
        String description = valeur(intent, EXTRA_DESCRIPTION);
        String date = valeur(intent, EXTRA_END_DATE);
        String statut = valeur(intent, EXTRA_STATUS);
        if (statut.isEmpty()) {
            statut = Todo.STATUS_TODO;
        }
        return new Todo(intent.getLongExtra(EXTRA_ID, -1), titre, description, date, statut);
    }

    private static String valeur(Intent intent, String cle) {
        String v = intent.getStringExtra(cle);
        return v == null ? "" : v;
    }
}
