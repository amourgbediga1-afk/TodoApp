# Choix technique : mise à jour de l'état d'une tâche

Document de soutenance — il répond à la consigne : *« Expliquez votre choix de mise à jour de l'état d'une tâche. Je veux voir toutes les fonctions et blocs de code impliqués. »*

---

## 1. Le problème

Une tâche peut être : **A faire**, **En cours** ou **Done**.  
L'utilisateur peut changer cet état de **deux façons** :

1. En cochant la case dans la liste (`item_todo.xml`) ;
2. En choisissant le `Spinner` du formulaire (`activity_add_edit_todo.xml`).

Il faut que les deux écrans restent **cohérents** et que le changement **survive à la fermeture de l'application**.

---

## 2. Les solutions envisagées

| Solution | Avantage | Inconvénient | Décision |
|---|---|---|---|
| **A. Stocker un booléen `done` en plus du statut** | Simple à lire | Deux sources de vérité → risque de désynchronisation (`done = true` mais `status = "A faire"`) | ❌ Rejeté |
| **B. Créer une table `historique_statut`** | Historique complet | Lourd pour une app de TP, pas demandé | ❌ Rejeté |
| **C. Une seule colonne `status` dans la table `todos`** | Une seule source de vérité, une seule requête `UPDATE` | — | ✅ **Retenu** |

### Le choix retenu

> **La colonne `status` est l'unique source de vérité.** La case à cocher est seulement une *vue* de cette colonne : cochée si `status == "Done"`, décochée sinon. Il n'existe aucun booléen séparé.

**Conséquence :** quel que soit l'écran utilisé, la même fonction `updateTodoStatus()` est appelée. Il n'y a qu'un seul endroit à corriger si un bug apparaît.

---

## 3. Toutes les fonctions impliquées

| # | Fonction | Fichier | Rôle |
|---|---|---|---|
| 1 | `isDone()` | `model/Todo.java` | Dérive l'état coché à partir du seul statut |
| 2 | `onBindViewHolder()` | `adapter/TodoAdapter.java` | Affiche la case et installe l'écouteur de clic |
| 3 | `onStatusToggled()` | `MainActivity.java` | Reçoit le clic, décide du nouveau statut, appelle la base |
| 4 | `updateTodoStatus()` | `data/TodoDatabaseHelper.java` | Exécute le `UPDATE` SQLite |
| 5 | `chargerTodos()` | `MainActivity.java` | Recharge la liste et rafraîchit l'écran |
| 6 | `updateTodo()` | `data/TodoDatabaseHelper.java` | Met à jour le statut quand il vient du formulaire |
| 7 | `enregistrerTache()` | `AddEditTodoActivity.java` | Lit le `Spinner` et met à jour la tâche |

---

## 4. Les blocs de code (à montrer en vidéo)

### Bloc 1 — L'état dérivé (`Todo.java`)

```java
/** La tache est terminee uniquement si son statut vaut "Done". */
public boolean isDone() {
    return STATUS_DONE.equals(status);
}
```

> On ne demande jamais « la case est-elle cochée ? » à la base. On demande « le statut est-il Done ? ».

### Bloc 2 — L'écouteur de la case (`TodoAdapter.java`)

```java
holder.checkBox.setOnCheckedChangeListener(null);
holder.checkBox.setChecked(todo.isDone());
holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) ->
        listener.onStatusToggled(todo, isChecked));
```

> **`setOnCheckedChangeListener(null)` est indispensable.** Sans cette ligne, le simple fait de réafficher une ligne (lors d'un scroll) déclencherait un `UPDATE` et provoquerait une boucle.

### Bloc 3 — Le traitement du clic (`MainActivity.java`)

```java
@Override
public void onStatusToggled(Todo todo, boolean checked) {
    String nouveauStatut = checked ? Todo.STATUS_DONE : Todo.STATUS_TODO;
    int lignesModifiees = db.updateTodoStatus(todo.getId(), nouveauStatut);

    if (lignesModifiees > 0) {
        todo.setStatus(nouveauStatut);
        chargerTodos();
    }
}
```

> On vérifie `lignesModifiees > 0` avant de rafraîchir : si la base n'a rien changé, l'écran ne bouge pas inutilement.

### Bloc 4 — La requête SQL (`TodoDatabaseHelper.java`)

```java
public int updateTodoStatus(long id, String nouveauStatut) {
    SQLiteDatabase db = getWritableDatabase();
    ContentValues values = new ContentValues();
    values.put(COL_STATUS, nouveauStatut);
    return db.update(TABLE_TODOS, values, COL_ID + " = ?",
            new String[]{String.valueOf(id)});
}
```

> Le `WHERE id = ?` avec `String[]{...}` évite l'injection SQL. Le retour indique le nombre de lignes modifiées.

### Bloc 5 — Le rafraîchissement (`MainActivity.java`)

```java
private void chargerTodos() {
    todos.clear();
    todos.addAll(db.getAllTodos());
    adapter.notifyDataSetChanged();
}
```

### Bloc 6 — Le titre barré (`TodoAdapter.java`)

```java
if (todo.isDone()) {
    holder.textTitle.setPaintFlags(Paint.STRIKE_THRU_TEXT_FLAG);
} else {
    holder.textTitle.setPaintFlags(0);
}
```

### Bloc 7 — La mise à jour depuis le formulaire (`AddEditTodoActivity.java`)

```java
todoEnCours.setTitle(titre);
todoEnCours.setDescription(description);
todoEnCours.setEndDate(date);
todoEnCours.setStatus(spinnerStatut.getSelectedItem().toString());
db.updateTodo(todoEnCours);
```

> Ici aussi, c'est bien la colonne `status` qui est modifiée, par `updateTodo()` au lieu de `updateTodoStatus()`, car plusieurs champs changent en même temps.

---

## 5. Chaîne complète d'un clic (à réciter en vidéo)

```
1. L'utilisateur coche la case
2. TodoAdapter.onCheckedChangeListener  -> listener.onStatusToggled(todo, true)
3. MainActivity.onStatusToggled()       -> nouveauStatut = "Done"
4. TodoDatabaseHelper.updateTodoStatus()-> UPDATE todos SET status='Done' WHERE id=?
5. MainActivity.chargerTodos()          -> SELECT * FROM todos
6. adapter.notifyDataSetChanged()       -> onBindViewHolder()
7. Todo.isDone() == true                 -> titre barré + "Done" affiché
```

---

## 6. Démonstration de la persistance (à faire en direct)

1. Cocher une tâche dans la liste.
2. Voir le statut passer à **Done** et le titre se barrer.
3. Appuyer sur **Retour** puis fermer complètement l'application.
4. Relancer l'application : la tâche est toujours **Done**.
5. Ouvrir le formulaire de cette tâche : le `Spinner` affiche bien **Done**.

> C'est cette étape qui prouve au jury que le choix technique fonctionne : une seule colonne, deux écrans, un seul état cohérent.

---

## 7. Améliorations possibles (conclusion)

- Ajouter une notification quand la date limite approche.
- Ajouter un bouton « Tout marquer comme terminé ».
- Synchroniser la base SQLite avec un backend cloud (Firebase).
- Ajouter un filtre « Afficher seulement les tâches terminées ».
