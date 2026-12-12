package com.uat.todoapp.model;

/**
 * Classe Modele : represente une tache (todo).
 * Elle ne contient aucune logique d'interface : uniquement les donnees.
 */
public class Todo {

    public static final String STATUS_TODO = "A faire";
    public static final String STATUS_DOING = "En cours";
    public static final String STATUS_DONE = "Done";

    private long id;
    private String title;
    private String description;
    private String endDate;
    private String status;

    public Todo() {
        this.status = STATUS_TODO;
        this.description = "";
        this.endDate = "";
    }

    public Todo(String title, String description, String endDate, String status) {
        this.title = title;
        this.description = description;
        this.endDate = endDate;
        this.status = status;
    }

    public Todo(long id, String title, String description, String endDate, String status) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.endDate = endDate;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    /** La tache est terminee uniquement si son statut vaut "Done". */
    public boolean isDone() {
        return STATUS_DONE.equals(status);
    }

    @Override
    public String toString() {
        return title + " (" + status + ")";
    }
}
