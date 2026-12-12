package com.uat.todoapp.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.uat.todoapp.model.Todo;

import java.util.ArrayList;
import java.util.List;

/**
 * Couche donnees : gere la base SQLite locale des taches.
 * Toute modification durable passe par cette classe.
 */
public class TodoDatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "todo_app.db";
    public static final int DATABASE_VERSION = 1;

    public static final String TABLE_TODOS = "todos";
    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_END_DATE = "end_date";
    public static final String COL_STATUS = "status";

    private static final String CREATE_TABLE =
            "CREATE TABLE " + TABLE_TODOS + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_TITLE + " TEXT NOT NULL, " +
                    COL_DESCRIPTION + " TEXT, " +
                    COL_END_DATE + " TEXT, " +
                    COL_STATUS + " TEXT NOT NULL DEFAULT 'A faire')";

    public TodoDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TODOS);
        onCreate(db);
    }

    /* --------------- CREATE --------------- */
    public long insertTodo(Todo todo) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, todo.getTitle());
        values.put(COL_DESCRIPTION, todo.getDescription());
        values.put(COL_END_DATE, todo.getEndDate());
        values.put(COL_STATUS, todo.getStatus());
        return db.insert(TABLE_TODOS, null, values);
    }

    /* --------------- READ --------------- */
    public List<Todo> getAllTodos() {
        List<Todo> liste = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String[] colonnes = {COL_ID, COL_TITLE, COL_DESCRIPTION, COL_END_DATE, COL_STATUS};
        String ordre = COL_STATUS + " ASC, " + COL_END_DATE + " ASC";

        Cursor cursor = db.query(TABLE_TODOS, colonnes, null, null, null, null, ordre);
        try {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    Todo t = new Todo(
                            cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_END_DATE)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS))
                    );
                    liste.add(t);
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
        return liste;
    }

    public Todo getTodoById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        String[] colonnes = {COL_ID, COL_TITLE, COL_DESCRIPTION, COL_END_DATE, COL_STATUS};
        Cursor cursor = db.query(TABLE_TODOS, colonnes, COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);

        try {
            if (cursor != null && cursor.moveToFirst()) {
                return new Todo(
                        cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_END_DATE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS))
                );
            }
            return null;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }
    }

    /* --------------- UPDATE --------------- */
    public int updateTodo(Todo todo) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, todo.getTitle());
        values.put(COL_DESCRIPTION, todo.getDescription());
        values.put(COL_END_DATE, todo.getEndDate());
        values.put(COL_STATUS, todo.getStatus());
        return db.update(TABLE_TODOS, values, COL_ID + " = ?",
                new String[]{String.valueOf(todo.getId())});
    }

    /**
     * Mise a jour statut : c'est la fonction centrale du choix technique
     * explique dans le README (mise a jour de l'etat d'une tache).
     */
    public int updateTodoStatus(long id, String nouveauStatut) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STATUS, nouveauStatut);
        return db.update(TABLE_TODOS, values, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }

    /* --------------- DELETE --------------- */
    public int deleteTodo(long id) {
        SQLiteDatabase db = getWritableDatabase();
        return db.delete(TABLE_TODOS, COL_ID + " = ?",
                new String[]{String.valueOf(id)});
    }
}
