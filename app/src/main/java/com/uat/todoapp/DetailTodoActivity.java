package com.uat.todoapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.uat.todoapp.data.TodoDatabaseHelper;
import com.uat.todoapp.model.Todo;
import com.uat.todoapp.util.TodoIntent;

/** Ecran de detail d'une tache (cf. panneau "todo List" du tableau). */
public class DetailTodoActivity extends AppCompatActivity {

    private TodoDatabaseHelper db;
    private Todo todo;

    private TextView textDetailTitre;
    private TextView textDetailStatut;
    private TextView textDetailDate;
    private TextView textDetailDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_todo);

        db = new TodoDatabaseHelper(this);
        todo = TodoIntent.get(getIntent());
        if (todo == null) {
            finish();
            return;
        }

        textDetailTitre = findViewById(R.id.textDetailTitre);
        textDetailStatut = findViewById(R.id.textDetailStatut);
        textDetailDate = findViewById(R.id.textDetailDate);
        textDetailDescription = findViewById(R.id.textDetailDescription);

        Button btnModifier = findViewById(R.id.btnModifier);
        Button btnSupprimer = findViewById(R.id.btnSupprimer);
        Button btnRetour = findViewById(R.id.btnRetour);

        remplir();

        btnModifier.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(DetailTodoActivity.this, AddEditTodoActivity.class);
                TodoIntent.put(intent, todo);
                startActivity(intent);
            }
        });

        btnSupprimer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                db.deleteTodo(todo.getId());
                Toast.makeText(DetailTodoActivity.this, "Tache supprimee", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        btnRetour.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (todo != null) {
            Todo frais = db.getTodoById(todo.getId());
            if (frais != null) {
                todo = frais;
                remplir();
            }
        }
    }

    private void remplir() {
        // Affichage "Titre 1 (Done)" comme sur la maquette
        textDetailTitre.setText(todo.getTitle() + " (" + todo.getStatus() + ")");
        textDetailStatut.setText("Statut : " + todo.getStatus());
        textDetailDate.setText(
                todo.getEndDate().isEmpty() ? "Pas de date" : todo.getEndDate());
        textDetailDescription.setText(
                todo.getDescription().isEmpty() ? "Lorem ipsum..." : todo.getDescription());
    }
}
