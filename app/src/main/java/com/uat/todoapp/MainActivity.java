package com.uat.todoapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uat.todoapp.adapter.TodoAdapter;
import com.uat.todoapp.data.TodoDatabaseHelper;
import com.uat.todoapp.model.Todo;
import com.uat.todoapp.util.TodoIntent;

import java.util.ArrayList;
import java.util.List;

/**
 * Controleur principal : affiche la liste des taches et traite
 * les interactions venant de l'adaptateur.
 */
public class MainActivity extends AppCompatActivity
        implements TodoAdapter.OnTodoActionListener {

    private TodoDatabaseHelper db;
    private List<Todo> todos;
    private TodoAdapter adapter;

    private EditText editNouvelleTache;
    private Button btnAjouter;
    private Button btnFormulaireComplet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new TodoDatabaseHelper(this);
        todos = new ArrayList<>();

        editNouvelleTache = findViewById(R.id.editNouvelleTache);
        btnAjouter = findViewById(R.id.btnAjouter);
        btnFormulaireComplet = findViewById(R.id.btnFormulaireComplet);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewTodos);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TodoAdapter(todos, this);
        recyclerView.setAdapter(adapter);

        // Ajout rapide : seulement le titre (cf. maquette "todo title" + ADD)
        btnAjouter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ajouterTacheRapide();
            }
        });

        // Ajout complet : ouvre le formulaire Titre / Description / Date / Statut
        btnFormulaireComplet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, AddEditTodoActivity.class);
                startActivity(intent);
            }
        });

        chargerTodos();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Recharge la liste au retour d'une autre activite
        chargerTodos();
    }

    private void chargerTodos() {
        todos.clear();
        todos.addAll(db.getAllTodos());
        adapter.notifyDataSetChanged();
    }

    private void ajouterTacheRapide() {
        String titre = editNouvelleTache.getText().toString().trim();
        if (titre.isEmpty()) {
            editNouvelleTache.setError("Saisissez un titre");
            return;
        }
        Todo todo = new Todo(titre, "", "", Todo.STATUS_TODO);
        db.insertTodo(todo);
        editNouvelleTache.setText("");
        chargerTodos();
        Toast.makeText(this, "Tache ajoutee", Toast.LENGTH_SHORT).show();
    }

    /* ---------- Callbacks de l'adaptateur ---------- */

    @Override
    public void onStatusToggled(Todo todo, boolean checked) {
        String nouveauStatut = checked ? Todo.STATUS_DONE : Todo.STATUS_TODO;
        int lignesModifiees = db.updateTodoStatus(todo.getId(), nouveauStatut);

        if (lignesModifiees > 0) {
            todo.setStatus(nouveauStatut);
            chargerTodos();
        }
    }

    @Override
    public void onDeleteClicked(Todo todo) {
        int lignesSupprimees = db.deleteTodo(todo.getId());
        if (lignesSupprimees > 0) {
            chargerTodos();
            Toast.makeText(this, "Tache supprimee", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onTodoClicked(Todo todo) {
        Intent intent = new Intent(this, DetailTodoActivity.class);
        TodoIntent.put(intent, todo);
        startActivity(intent);
    }
}
