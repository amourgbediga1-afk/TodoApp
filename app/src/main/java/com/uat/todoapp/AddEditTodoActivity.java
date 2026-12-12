package com.uat.todoapp;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.uat.todoapp.data.TodoDatabaseHelper;
import com.uat.todoapp.model.Todo;
import com.uat.todoapp.util.TodoIntent;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Formulaire complet : Titre, Description, End Date et Status.
 * Sert a la fois a la creation et a la modification.
 */
public class AddEditTodoActivity extends AppCompatActivity {

    private static final String[] STATUTS = {
            Todo.STATUS_TODO,
            Todo.STATUS_DOING,
            Todo.STATUS_DONE
    };

    private TodoDatabaseHelper db;
    private Todo todoEnCours;

    private EditText editTitre;
    private EditText editDescription;
    private EditText editEndDate;
    private Spinner spinnerStatut;
    private Button btnEnregistrer;
    private Button btnAnnuler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_todo);

        db = new TodoDatabaseHelper(this);

        editTitre = findViewById(R.id.editTitre);
        editDescription = findViewById(R.id.editDescription);
        editEndDate = findViewById(R.id.editEndDate);
        spinnerStatut = findViewById(R.id.spinnerStatut);
        btnEnregistrer = findViewById(R.id.btnEnregistrer);
        btnAnnuler = findViewById(R.id.btnAnnuler);

        ArrayAdapter<String> adapterStatut = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, STATUTS);
        adapterStatut.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatut.setAdapter(adapterStatut);

        todoEnCours = TodoIntent.get(getIntent());
        if (todoEnCours != null) {
            setTitle("Modifier la tache");
            editTitre.setText(todoEnCours.getTitle());
            editDescription.setText(todoEnCours.getDescription());
            editEndDate.setText(todoEnCours.getEndDate());
            spinnerStatut.setSelection(positionDuStatut(todoEnCours.getStatus()));
            btnEnregistrer.setText("Mettre a jour");
        } else {
            setTitle("Nouvelle tache");
        }

        editEndDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                afficherDatePicker();
            }
        });

        btnEnregistrer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                enregistrerTache();
            }
        });

        btnAnnuler.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private int positionDuStatut(String statut) {
        for (int i = 0; i < STATUTS.length; i++) {
            if (STATUTS[i].equals(statut)) {
                return i;
            }
        }
        return 0;
    }

    private void afficherDatePicker() {
        int annee = Calendar.getInstance().get(Calendar.YEAR);
        int mois = Calendar.getInstance().get(Calendar.MONTH);
        int jour = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, y, m, d) -> {
                    Calendar cal = Calendar.getInstance();
                    cal.set(y, m, d);
                    cal.set(Calendar.HOUR_OF_DAY, 9);
                    cal.set(Calendar.MINUTE, 0);
                    SimpleDateFormat format =
                            new SimpleDateFormat("dd MMM 'a' HH'h'mm", Locale.FRENCH);
                    editEndDate.setText(format.format(cal.getTime()));
                },
                annee, mois, jour);
        dialog.show();
    }

    private void enregistrerTache() {
        String titre = editTitre.getText().toString().trim();
        if (titre.isEmpty()) {
            editTitre.setError("Le titre est obligatoire");
            return;
        }

        String description = editDescription.getText().toString().trim();
        String date = editEndDate.getText().toString().trim();
        String statut = spinnerStatut.getSelectedItem().toString();

        if (todoEnCours == null) {
            db.insertTodo(new Todo(titre, description, date, statut));
            Toast.makeText(this, "Tache creee", Toast.LENGTH_SHORT).show();
        } else {
            todoEnCours.setTitle(titre);
            todoEnCours.setDescription(description);
            todoEnCours.setEndDate(date);
            todoEnCours.setStatus(statut);
            db.updateTodo(todoEnCours);
            Toast.makeText(this, "Tache mise a jour", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
