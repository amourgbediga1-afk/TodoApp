# Todo App — Application Android de gestion de tâches

**Dossier :** `project de amour` — projet à ouvrir directement dans Android Studio (`File > Open`).

Application Android native (Java + XML) permettant de créer, consulter, modifier, supprimer des tâches et de mettre à jour leur statut.

> **Livrables :** code source sur GitHub + README + vidéo de présentation de 10 minutes.

### Documents complémentaires

| Document | Contenu |
|---|---|
| [`DOCUMENTATION_LAYOUTS.md`](DOCUMENTATION_LAYOUTS.md) | Explication détaillée de tout le code XML, rôle de chaque fichier, pourquoi ce découpage |
| [`DOCUMENTATION_STATUT.md`](DOCUMENTATION_STATUT.md) | Le choix de mise à jour du statut : fonctions et blocs de code impliqués, chaîne complète, démo de persistance |
| [`PRESENTATION.md`](PRESENTATION.md) | Script minute par minute de la vidéo de 10 minutes (phrases à dire + écrans à montrer) |

---

## 1. Présentation

Une tâche possède :

| Champ | Description |
|---|---|
| **Titre** | Obligatoire, saisi dans la barre `todo title` ou dans le formulaire |
| **Description** | Texte libre (`Lorem ipsum...` dans la maquette) |
| **End Date** | Date limite choisie avec un `DatePicker` (format `jj/mm/aaaa`) |
| **Status** | `A faire`, `En cours` ou `Done` |

### Fonctionnalités

- Ajout rapide d'une tâche par le titre (bouton **ADD**)
- Ajout complet avec le formulaire **Titre / Description / End Date / Status**
- Affichage de la liste dans un `RecyclerView` avec case à cocher
- Bascule du statut par la case à cocher (`Done` / `A faire`)
- Vue détaillée d'une tâche
- Modification et suppression d'une tâche
- Persistance des données dans une base **SQLite** locale

### Correspondance avec les trois panneaux dessinés au tableau

| Panneau du tableau | Écran de l'application | Fichier |
|---|---|---|
| `todo List` avec « input title » + `ADD`, cases à cocher, dates, icône poubelle | Écran principal | `activity_main.xml` + `item_todo.xml` |
| `todo List` avec « Titre 1 (Done) », « 02 nov à 09h31 », « Lorem ipsum... » et lignes pointillées | Écran de détail | `activity_detail_todo.xml` + `dashed_border.xml` |
| `todo List` avec `Titre :`, `Description :`, `End Date :`, `Status :` | Formulaire d'ajout / modification | `activity_add_edit_todo.xml` |

La date choisie est formatée « **02 nov à 09h00** » (`dd MMM 'a' HH'h'mm`, locale française) pour reprendre exactement l'affichage de la maquette.

---

## 2. Arborescence du projet

```
TodoApp/
├── settings.gradle
├── build.gradle
├── gradle.properties
├── .gitignore
├── README.md
└── app/
    ├── build.gradle
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/uat/todoapp/
        │   ├── MainActivity.java
        │   ├── AddEditTodoActivity.java
        │   ├── DetailTodoActivity.java
        │   ├── adapter/TodoAdapter.java
        │   ├── data/TodoDatabaseHelper.java
        │   ├── model/Todo.java
        │   └── util/TodoIntent.java
        └── res/
            ├── layout/
            │   ├── activity_main.xml
            │   ├── item_todo.xml
            │   ├── activity_add_edit_todo.xml
            │   └── activity_detail_todo.xml
            ├── drawable/
            │   └── dashed_border.xml
            └── values/
                ├── colors.xml
                ├── styles.xml
                └── strings.xml
```

---

## 3. Rôle de chaque fichier

### Fichiers Gradle et configuration

| Fichier | Rôle |
|---|---|
| `settings.gradle` | Déclare le module `app` et les dépôts Gradle (`google()`, `mavenCentral()`) |
| `build.gradle` (racine) | Déclare le plugin Android sans l'appliquer au projet racine |
| `app/build.gradle` | Configure `compileSdk`, `minSdk`, `targetSdk` et les dépendances AndroidX |
| `gradle.properties` | Active AndroidX et fixe la mémoire Gradle |
| `AndroidManifest.xml` | Déclare les 3 activités et l'activité de lancement |
| `.gitignore` | Exclut les fichiers générés (build/, .gradle/, local.properties) |

### Code Java (Architecture MVC)

| Fichier | Couche | Rôle |
|---|---|---|
| `model/Todo.java` | **Modèle** | Représente une tâche : id, titre, description, date, statut. Aucune logique d'interface. |
| `data/TodoDatabaseHelper.java` | **Modèle / Données** | Crée la base SQLite et fournit `insertTodo()`, `getAllTodos()`, `getTodoById()`, `updateTodo()`, `updateTodoStatus()`, `deleteTodo()`. |
| `adapter/TodoAdapter.java` | **Vue** | Convertit chaque `Todo` en ligne de liste et gère les clics (case, suppression, détail). |
| `MainActivity.java` | **Contrôleur** | Écran d'accueil : ajout rapide, liste, et traitements des actions de l'adaptateur. |
| `AddEditTodoActivity.java` | **Contrôleur** | Formulaire complet : création ou modification, sélection de date, choix du statut. |
| `DetailTodoActivity.java` | **Contrôleur** | Affichage du détail et actions Modifier / Supprimer / Retour. |
| `util/TodoIntent.java` | **Utilitaire** | Transporte un objet `Todo` entre activités via les extras d'un `Intent`. |

### Fichiers de mise en page (XML)

| Fichier | Rôle |
|---|---|
| `activity_main.xml` | Barre de saisie + bouton ADD + bouton formulaire complet + `RecyclerView` |
| `item_todo.xml` | Une ligne de la liste : `CheckBox`, titre, date, statut, bouton supprimer, le tout dans une `CardView` |
| `activity_add_edit_todo.xml` | Formulaire avec `EditText`, `Spinner` de statut et boutons Enregistrer / Annuler |
| `activity_detail_todo.xml` | Écran de détail : « Titre 1 (Done) », date, description dans un cadre pointillé, 3 boutons |
| `drawable/dashed_border.xml` | Cadre pointillé derrière la description (comme sur la maquette au tableau) |
| `colors.xml` | Palette de couleurs (vert, or, fond crème) |
| `styles.xml` | Thème global `AppTheme` (AppCompat) |
| `strings.xml` | Nom de l'application |

---

## 4. Pourquoi ce découpage ?

1. **Séparation Modèle / Vue / Contrôleur (MVC)**  
   Le modèle (`Todo`) ne connaît pas l'écran, la vue (`XML` + `TodoAdapter`) ne connaît pas la base, et le contrôleur (`Activities`) fait le lien. Modifier la base n'oblige pas à modifier l'interface.

2. **Un adaptateur pour le `RecyclerView`**  
   Le `RecyclerView` recycle les vues : avec 1000 tâches, seules les lignes visibles sont créées. L'`ViewHolder` garde les références des vues pour éviter les `findViewById()` répétés.

3. **Une classe dédiée à la base (`TodoDatabaseHelper`)**  
   Toutes les requêtes SQL sont regroupées au même endroit. Si on remplace SQLite par une API distante, une seule classe change.

4. **Un layout par écran**  
   Chaque activité a son propre fichier XML : plus facile à lire, à corriger et à présenter en soutenance.

5. **Un utilitaire pour le transport des données**  
   `TodoIntent` évite de répéter les `putExtra()` / `getExtra()` dans chaque activité.

---

## 5. Base de données SQLite

Table `todos` (créée dans `onCreate()` de `TodoDatabaseHelper`) :

| Colonne | Type | Détail |
|---|---|---|
| `id` | INTEGER | `PRIMARY KEY AUTOINCREMENT` |
| `title` | TEXT | `NOT NULL` |
| `description` | TEXT | — |
| `end_date` | TEXT | Date au format `jj/mm/aaaa` |
| `status` | TEXT | `A faire`, `En cours` ou `Done` |

---

## 6. Choix technique : mise à jour de l'état d'une tache

### Le choix retenu

La case à cocher de la liste **et** le `Spinner` du formulaire modifient **la même colonne `status`** de la base SQLite. On ne stocke donc pas l'état à deux endroits différents : la case à cocher est simplement une vue du statut.

- `Done` = tâche terminée → titre barré dans la liste
- `A faire` = tâche en attente
- `En cours` = modifiable uniquement depuis le formulaire

**Pourquoi ce choix ?**
- Une seule source de vérité (la colonne `status`) : pas de désynchronisation.
- Mise à jour immédiate et persistante : même après fermeture de l'application, le statut est conservé.
- Peu de code : une seule requête SQL `UPDATE` pour tous les écrans.

### Les fonctions et blocs de code impliqués

**1. La requête SQL (couche données) — `TodoDatabaseHelper.java`**

```java
public int updateTodoStatus(long id, String nouveauStatut) {
    SQLiteDatabase db = getWritableDatabase();
    ContentValues values = new ContentValues();
    values.put(COL_STATUS, nouveauStatut);
    return db.update(TABLE_TODOS, values, COL_ID + " = ?",
            new String[]{String.valueOf(id)});
}
```

**2. L'événement case à cocher (couche vue) — `TodoAdapter.java`**

```java
holder.checkBox.setOnCheckedChangeListener(null);
holder.checkBox.setChecked(todo.isDone());
holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) ->
        listener.onStatusToggled(todo, isChecked));
```

> `setOnCheckedChangeListener(null)` est indispensable : sans cela, le simple fait d'afficher la ligne déclencherait une mise à jour en base.

**3. Le traitement (couche contrôleur) — `MainActivity.java`**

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

**4. L'état dérivé (couche modèle) — `Todo.java`**

```java
public boolean isDone() {
    return STATUS_DONE.equals(status);
}
```

Le titre barré est appliqué dans `TodoAdapter.onBindViewHolder()` :

```java
if (todo.isDone()) {
    holder.textTitle.setPaintFlags(Paint.STRIKE_THRU_TEXT_FLAG);
} else {
    holder.textTitle.setPaintFlags(0);
}
```

**5. Mise à jour depuis le formulaire — `AddEditTodoActivity.java`**

```java
todoEnCours.setStatus(spinnerStatut.getSelectedItem().toString());
db.updateTodo(todoEnCours);
```

**6. Rafraîchissement de l'écran — `MainActivity.java`**

```java
private void chargerTodos() {
    todos.clear();
    todos.addAll(db.getAllTodos());
    adapter.notifyDataSetChanged();
}
```

### Chaîne complète d'un clic

```
Utilisateur coche la case
   -> TodoAdapter.onCheckedChangeListener
   -> MainActivity.onStatusToggled(todo, true)
   -> TodoDatabaseHelper.updateTodoStatus(id, "Done")
   -> chargerTodos() -> getAllTodos() -> notifyDataSetChanged()
   -> isDone() == true -> titre barré + statut "Done" affiché
```

---

## 7. Installation et lancement

### Android Studio

1. Ouvrir **Android Studio**
2. `File > Open...` puis sélectionner le dossier `TodoApp`
3. Laisser Gradle synchroniser (téléchargement des dépendances AndroidX)
4. Brancher un téléphone Android (mode développeur + débogage USB) ou démarrer un émulateur
5. Cliquer sur **Run ▶** (appiel `app`)

### Sans Android Studio (ligne de commande)

```bash
cd TodoApp
gradlew assembleDebug
```

L'APK se trouve dans `app/build/outputs/apk/debug/app-debug.apk`.

---

## 8. Publication sur GitHub

```bash
cd TodoApp
git init
git add .
git commit -m "Premiere version de Todo App"
git branch -M main
git remote add origin https://github.com/<votre-pseudo>/TodoApp.git
git push -u origin main
```

Le `.gitignore` empêche les dossiers `build/` et `.gradle/` d'être envoyés.

---

## 9. Plan de la vidéo de présentation (10 minutes)

| Temps | Étape | Ce qu'il faut montrer à l'écran |
|---|---|---|
| **00:00 – 01:00** | Introduction | Nom du projet, objectif, nom du développeur. Présenter le README ouvert. |
| **01:00 – 03:00** | L'interface (application) | Lancer l'app : ajout rapide avec `ADD`, formulaire complet, liste des tâches, vue détaillée, suppression. |
| **03:00 – 05:00** | Le code XML des layouts | Ouvrir `activity_main.xml` et `item_todo.xml`. Montrer les IDs et expliquer la `CardView`, le `RecyclerView`, le `CheckBox`. |
| **05:00 – 06:30** | Le rôle de chaque fichier de layout | Montrer l'arborescence `res/layout` et `res/values`. Expliquer pourquoi 4 layouts séparés et le rôle de `colors.xml` / `styles.xml`. |
| **06:30 – 08:00** | Pourquoi ce découpage | Montrer les packages `model`, `data`, `adapter`, `util` + les 3 activités. Expliquer MVC et le recyclage des vues. |
| **08:00 – 09:30** | La mise à jour du statut | Montrer `updateTodoStatus()`, l'écouteur de la case, `onStatusToggled()`, `isDone()`. Faire la démo en direct : cocher une tâche, voir le titre barré, redémarrer l'app et montrer que le statut est conservé. |
| **09:30 – 10:00** | Conclusion | Résumé des fonctionnalités, difficultés rencontrées, améliorations possibles (notifications, synchronisation cloud). |

### Astuces pour la vidéo

- Parler **fort et lentement**, regarder la caméra au début et à la fin.
- Garder le code lisible (zoomer sur l'éditeur, `Ctrl + +`).
- Préparer 3 tâches de démonstration avant de lancer l'enregistrement.
- Montrer le repository GitHub ouvert dans le navigateur à la fin.

---

## 10. Vérification rapide (checklist)

- [ ] L'application se lance sans erreur
- [ ] Le bouton **ADD** ajoute une tâche
- [ ] Le formulaire crée une tâche avec description, date et statut
- [ ] Cocher une tâche affiche « Done » et barre le titre
- [ ] Le statut reste après fermeture et relancement de l'application
- [ ] Le bouton poubelle supprime la tâche
- [ ] Le bouton Modifier met à jour les champs
- [ ] Les liens de navigation (Retour) fonctionnent

---

**Auteur :** [Votre nom]  
**Année académique :** 2026
