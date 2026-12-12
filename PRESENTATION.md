# Script de la vidéo de présentation (10 minutes)

À lire en regardant la caméra, en gardant l'éditeur Android Studio ou le téléphone à l'écran.  
Les passages entre guillemets sont des suggestions de phrases à dire.

---

## 00:00 – 01:00 — Introduction

**Montrer :** la couverture du README ouverte dans Android Studio, ou l'application sur le téléphone.

> « Bonjour, je m'appelle **[Votre nom]**. Je vous présente **Todo App**, une application Android de gestion de tâches réalisée en Java avec des interfaces en XML.  
> L'objectif est simple : créer une tâche, la dater, choisir son statut, et pouvoir le modifier rapidement d'un simple clic.  
> Cette vidéo dure dix minutes. Je vais d'abord montrer l'application, puis le code XML des interfaces, le rôle de chaque fichier, et enfin le choix technique que j'ai fait pour la mise à jour du statut. »

---

## 01:00 – 03:00 — L'interface (l'application)

**Montrer :** le téléphone ou l'émulateur, dans cet ordre :

1. Écran de liste : champ `input title`, bouton **ADD**.
2. Taper « Faire le rapport » → **ADD** → la tâche apparaît avec la date et la poubelle.
3. Bouton **+ Ajouter une tache** → formulaire : Titre, Description, **End Date** (ouvrir le calendrier), **Status** (ouvrir la liste).
4. Enregistrer → la tâche apparaît dans la liste.
5. Toucher une tâche → écran de détail avec « Titre 1 (Done) » et le cadre pointillé.
6. Bouton **Modifier**, puis **Supprimer**.

> « Voici l'écran principal. Je saisis un titre et j'appuie sur ADD : la tâche est ajoutée immédiatement dans la base SQLite locale.  
> Pour une saisie complète, j'utilise le bouton "+ Ajouter une tache" : je peux préciser la description, choisir une date limite avec l'icône calendrier, et sélectionner le statut dans cette liste déroulante.  
> En touchant une tâche, j'accède à son détail : le titre, la date, le statut entre parenthèses, et la description dans un cadre pointillé, exactement comme sur la maquette.  
> Je peux ensuite modifier ou supprimer la tâche. »

---

## 03:00 – 05:00 — Le code XML des layouts

**Montrer :** `app/src/main/res/layout/activity_main.xml`, puis `item_todo.xml`.

> « Passons au code. Tous les écrans sont décrits en XML dans le dossier `res/layout`.  
> Ici, dans `activity_main.xml`, je vois un `LinearLayout` vertical : le titre "Todo List", puis une ligne horizontale avec l'`EditText` "input title" et le bouton ADD.  
> Le champ prend toute la place restante grâce à `layout_weight="1"`.  
> En bas, le `RecyclerView` occupe le reste de l'écran avec `layout_height="0dp"` et `layout_weight="1"`.  
> Deuxième fichier, `item_todo.xml` : il décrit **une seule ligne**. Une `CardView`, une `CheckBox`, le titre, la date, le statut et l'icône poubelle. Ce fichier est réutilisé pour chaque tâche visible. »

---

## 05:00 – 06:30 — Le rôle de chaque fichier de layout

**Montrer :** l'arborescence `res/` dans Android Studio (vue Project).

> « J'ai quatre fichiers de layout, un par écran :  
> `activity_main.xml` pour la liste, `item_todo.xml` pour une ligne de cette liste, `activity_add_edit_todo.xml` pour le formulaire, et `activity_detail_todo.xml` pour le détail.  
> Le cadre pointillé du détail n'est pas du code Java : c'est un fichier `drawable/dashed_border.xml` avec une bordure en tirets.  
> Enfin, dans `values/`, `colors.xml` contient la palette, `styles.xml` le thème et `strings.xml` le nom de l'application.  
> Chaque identifiant XML est retrouvé dans le Java par un `findViewById()` : c'est le lien entre l'interface et le code. »

---

## 06:30 – 08:00 — Pourquoi ce découpage

**Montrer :** les packages `model`, `data`, `adapter`, `util` et les trois activités.

> « J'ai choisi de séparer le projet en couches, selon le modèle MVC.  
> Le **modèle**, c'est `Todo.java` : une tâche, sans aucun code d'interface.  
> La **donnée**, c'est `TodoDatabaseHelper.java` : toutes les requêtes SQLite sont regroupées là. Si je remplace SQLite par une API, je ne change que cette classe.  
> La **vue**, ce sont les fichiers XML et l'adaptateur `TodoAdapter.java`. L'adaptateur recycle les vues : avec mille tâches, je ne crée que les lignes visibles à l'écran.  
> Les **contrôleurs**, ce sont les trois activités : elles reçoivent les clics et appellent la base.  
> Ce découpage rend le code lisible, facile à corriger et facile à présenter : quand on me demande une partie précise, j'ouvre un seul fichier. »

---

## 08:00 – 09:30 — La mise à jour du statut (partie importante)

**Montrer :** `TodoDatabaseHelper.updateTodoStatus()`, puis l'écouteur dans `TodoAdapter`, puis `MainActivity.onStatusToggled()`, puis `Todo.isDone()`.

> « Le point le plus important : comment je mets à jour l'état d'une tâche.  
> J'ai écarté l'idée de stocker un booléen `done` en plus du statut, parce que ça créerait deux sources de vérité qui peuvent se contredire.  
> Mon choix : **une seule colonne `status`** dans la table `todos`. La case à cocher en est simplement une vue.  
> Quand l'utilisateur coche la case, l'adaptateur appelle `onStatusToggled()`. Cette fonction décide du nouveau statut — "Done" ou "A faire" — et appelle `updateTodoStatus()`, qui exécute un `UPDATE status='Done' WHERE id=?`.  
> Ensuite je recharge la liste : `isDone()` renvoie vrai, donc le titre est barré.  
> Attention à un détail : avant de positionner la case, je retire l'écouteur avec `setOnCheckedChangeListener(null)`. Sinon, le simple affichage de la ligne déclencherait une mise à jour en base.  
> Le formulaire utilise la même colonne, mais par la fonction `updateTodo()` puisque plusieurs champs changent à la fois. »

**Démo en direct :** cocher une tâche → titre barré + « Done » → fermer l'app → relancer → le statut est conservé.

---

## 09:30 – 10:00 — Conclusion

**Montrer :** le README ouvert dans le navigateur / le repository GitHub.

> « Pour résumer : l'application permet de créer, consulter, modifier et supprimer des tâches, avec une persistance locale et une mise à jour du statut en un seul endroit.  
> Le code source est disponible sur GitHub avec un README qui explique le projet et permet de le prendre en main facilement.  
> Comme améliorations possibles, je pourrais ajouter des notifications de date limite, un filtre sur les tâches terminées ou une synchronisation cloud.  
> Merci pour votre attention. »

---

## Conseils pratiques

- Parler **fort, lentement**, regarder la caméra au début et à la fin.
- Préparer **3 tâches de démonstration** avant de lancer l'enregistrement.
- Zoomer sur le code (`Ctrl + +` dans Android Studio) pour que les lignes soient lisibles.
- Faire une **répétition à vide** avant d'enregistrer, surtout pour la partie 08:00–09:30.
- Si le jury coupe la parole, les documents `DOCUMENTATION_LAYOUTS.md` et `DOCUMENTATION_STATUT.md` contiennent toutes les réponses détaillées.
