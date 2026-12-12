# Documentation détaillée du code XML des interfaces

Ce document accompagne la vidéo de présentation. Il explique **tout le code XML des layouts**, le **rôle de chaque fichier** et **pourquoi ce découpage** a été choisi.

---

## 1. Organisation des ressources

```
app/src/main/res/
├── layout/
│   ├── activity_main.xml          -> Écran 1 : liste des tâches
│   ├── item_todo.xml              -> Une ligne de la liste (réutilisée par le RecyclerView)
│   ├── activity_add_edit_todo.xml -> Écran 3 : formulaire Titre / Description / Date / Statut
│   └── activity_detail_todo.xml   -> Écran 2 : détail d'une tâche
├── drawable/
│   └── dashed_border.xml          -> Cadre pointillé de la description
└── values/
    ├── colors.xml                 -> Palette de couleurs
    ├── styles.xml                 -> Thème de l'application
    └── strings.xml                -> Nom de l'application
```

---

## 2. `activity_main.xml` — Écran de liste

**Rôle :** afficher le champ de saisie, le bouton `ADD`, le bouton du formulaire complet et la liste des tâches.

### Structure

```xml
<LinearLayout android:orientation="vertical">
    <TextView  ... android:text="Todo List" />          <!-- titre -->
    <LinearLayout android:orientation="horizontal">    <!-- saisie rapide -->
        <EditText android:hint="input title" />
        <Button   android:text="ADD" />
    </LinearLayout>
    <Button android:id="@+id/btnFormulaireComplet"
            android:text="+ Ajouter une tache"
            android:drawableEnd="@android:drawable/ic_menu_edit" />
    <TextView android:text="Mes taches" />
    <androidx.recyclerview.widget.RecyclerView
            android:id="@+id/recyclerViewTodos" />
</LinearLayout>
```

### Points importants à expliquer

| Attribut | Explication |
|---|---|
| `android:orientation="vertical"` | Les éléments s'empilent de haut en bas. |
| `android:layout_weight="1"` sur l'`EditText` | Le champ prend toute la largeur restante à côté du bouton `ADD`. |
| `android:drawableEnd="@android:drawable/ic_menu_edit"` | Ajoute l'icône crayon à droite du bouton (comme sur la maquette). |
| `android:layout_height="0dp"` + `layout_weight="1"` sur le `RecyclerView` | La liste occupe tout l'espace libre sous les boutons. |
| `@color/primary`, `@color/background` | Références vers `colors.xml` : les couleurs ne sont jamais codées en dur. |

**IDs utilisés par `MainActivity.java` :** `editNouvelleTache`, `btnAjouter`, `btnFormulaireComplet`, `recyclerViewTodos`.

---

## 3. `item_todo.xml` — Une ligne de la liste

**Rôle :** définir l'apparence d'**une seule tâche**. Ce fichier est gonflé (`inflate`) autant de fois qu'il y a de tâches visibles, par le `TodoAdapter`.

### Structure

```xml
<androidx.cardview.widget.CardView>
    <LinearLayout android:orientation="horizontal">
        <CheckBox android:id="@+id/checkTodo" />
        <LinearLayout android:orientation="vertical">   <!-- titre + date + statut -->
            <TextView android:id="@+id/textTodoTitle" />
            <TextView android:id="@+id/textTodoDate" />
            <TextView android:id="@+id/textTodoStatus" />
        </LinearLayout>
        <ImageButton android:id="@+id/btnDeleteTodo"
                     android:src="@android:drawable/ic_menu_delete" />
    </LinearLayout>
</androidx.cardview.widget.CardView>
```

### Points importants à expliquer

- La **`CardView`** donne l'effet de carte avec ombre et coins arrondis (`cardCornerRadius`, `cardElevation`).
- La **`CheckBox`** n'est pas seulement décorative : sa case à cocher déclenche la mise à jour du statut en base (voir `DOCUMENTATION_STATUT.md`).
- Le `ImageButton` avec l'icône poubelle correspond à l'icône de suppression dessinée sur la maquette.
- Les trois `TextView` empilés verticalement reproduisent : **titre**, **date** (`02 nov à 09h00`) et **statut**.
- Ce layout est lié au `TodoViewHolder` de `TodoAdapter.java` : le `ViewHolder` garde les 4 références (`checkTodo`, `textTodoTitle`, `textTodoDate`, `btnDeleteTodo`).

---

## 4. `activity_add_edit_todo.xml` — Formulaire

**Rôle :** créer ou modifier une tâche avec les quatre champs demandés : `Titre`, `Description`, `End Date`, `Status`.

### Structure

```xml
<ScrollView>
    <LinearLayout android:orientation="vertical">
        <TextView android:text="Todo List" />
        <TextView android:text="Titre :" />
        <EditText android:id="@+id/editTitre" />
        <TextView android:text="Description :" />
        <EditText android:id="@+id/editDescription"
                  android:inputType="textMultiLine" android:minLines="4" />
        <TextView android:text="End Date :" />
        <EditText android:id="@+id/editEndDate"
                  android:focusable="false" android:clickable="true"
                  android:drawableEnd="@android:drawable/ic_menu_my_calendar" />
        <TextView android:text="Status :" />
        <Spinner android:id="@+id/spinnerStatut" />
        <Button android:id="@+id/btnEnregistrer" />
        <Button android:id="@+id/btnAnnuler" />
    </LinearLayout>
</ScrollView>
```

### Points importants à expliquer

| Élément | Explication |
|---|---|
| `ScrollView` | Permet de faire défiler le formulaire sur les petits écrans. |
| `inputType="textMultiLine"` + `minLines="4"` | Zone de description de plusieurs lignes. |
| `focusable="false"` + `clickable="true"` sur `editEndDate` | Empêche le clavier d'apparaître ; le clic ouvre le `DatePickerDialog`. |
| `drawableEnd="@android:drawable/ic_menu_my_calendar"` | Affiche l'icône calendrier à droite du champ, comme sur la maquette. |
| `Spinner` | Liste déroulante avec flèche intégrée : `A faire`, `En cours`, `Done`. |

**IDs utilisés par `AddEditTodoActivity.java` :** `editTitre`, `editDescription`, `editEndDate`, `spinnerStatut`, `btnEnregistrer`, `btnAnnuler`.

---

## 5. `activity_detail_todo.xml` — Détail d'une tâche

**Rôle :** afficher « Titre 1 (Done) », la date, le statut et la description dans un cadre pointillé, avec les boutons Modifier / Supprimer / Retour.

### Le cadre pointillé (`drawable/dashed_border.xml`)

```xml
<shape android:shape="rectangle">
    <solid android:color="@android:color/white" />
    <stroke android:width="1dp" android:color="#9AA5A0"
            android:dashWidth="5dp" android:dashGap="4dp" />
    <corners android:radius="4dp" />
</shape>
```

`dashWidth` = longueur d'un tiret, `dashGap` = espace entre deux tirets. Cela reproduit exactement les lignes pointillées du tableau.

### Points importants à expliquer

- Le titre et le statut sont affichés ensemble : `todo.getTitle() + " (" + todo.getStatus() + ")"` dans `DetailTodoActivity.remplir()`.
- La description utilise `android:layout_height="0dp"` + `layout_weight="1"` pour remplir l'espace restant.
- `lineSpacingExtra="10dp"` simule l'espacement entre les lignes pointillées.

---

## 6. `values/` — Les ressources communes

| Fichier | Contenu | Pourquoi |
|---|---|---|
| `colors.xml` | `primary`, `primary_dark`, `accent`, `background`, `text_secondary` | Changer le thème se fait en un seul endroit. |
| `styles.xml` | `AppTheme` (AppCompat) + `colorPrimary`, `colorAccent` | Applique la charte graphique à toute l'application. |
| `strings.xml` | `app_name = Todo App` | Centralise les textes (utile pour la traduction). |

---

## 7. Pourquoi ce découpage ? (à dire en vidéo)

1. **Un layout par écran** — chaque activité a son fichier XML. Quand on corrige l'écran de détail, on n'ouvre que `activity_detail_todo.xml`.
2. **Un layout pour une ligne** — `item_todo.xml` est réutilisé pour chaque tâche. C'est le principe du `RecyclerView` : on ne dessine que les lignes visibles.
3. **Séparation du style et du contenu** — les couleurs et le thème sont dans `values/`, pas dans les layouts. Une seule modification change toute l'application.
4. **Liens explicites avec le Java** — chaque `android:id` du XML retrouve un `findViewById()` dans une activité ou dans le `ViewHolder`. C'est le contrat entre la vue et le contrôleur.
5. **Lisibilité pour la soutenance** — quand le jury demande « montrez-moi l'interface », on ouvre un seul fichier et on pointe directement les éléments.

### Correspondance ID ↔ Java (récapitulatif)

| Layout | ID XML | Utilisé dans |
|---|---|---|
| `activity_main.xml` | `recyclerViewTodos` | `MainActivity` |
| `item_todo.xml` | `checkTodo`, `textTodoTitle`, `textTodoDate`, `btnDeleteTodo` | `TodoAdapter.TodoViewHolder` |
| `activity_add_edit_todo.xml` | `editTitre`, `editDescription`, `editEndDate`, `spinnerStatut` | `AddEditTodoActivity` |
| `activity_detail_todo.xml` | `textDetailTitre`, `textDetailDate`, `textDetailStatut`, `textDetailDescription` | `DetailTodoActivity` |
