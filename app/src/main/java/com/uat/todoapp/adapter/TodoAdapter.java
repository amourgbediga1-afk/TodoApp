package com.uat.todoapp.adapter;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.uat.todoapp.R;
import com.uat.todoapp.model.Todo;

import java.util.List;

/**
 * Adaptateur : fait le lien entre la liste de donnees (List<Todo>)
 * et les vues recyclees dans le RecyclerView.
 */
public class TodoAdapter extends RecyclerView.Adapter<TodoAdapter.TodoViewHolder> {

    /** Callbacks delegates a l'activite (le controleur). */
    public interface OnTodoActionListener {
        void onStatusToggled(Todo todo, boolean checked);
        void onDeleteClicked(Todo todo);
        void onTodoClicked(Todo todo);
    }

    private final List<Todo> todos;
    private final OnTodoActionListener listener;

    public TodoAdapter(List<Todo> todos, OnTodoActionListener listener) {
        this.todos = todos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public TodoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vue = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_todo, parent, false);
        return new TodoViewHolder(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull TodoViewHolder holder, int position) {
        final Todo todo = todos.get(position);

        holder.textTitle.setText(todo.getTitle());
        holder.textStatus.setText(todo.getStatus());
        holder.textDate.setText(
                (todo.getEndDate() == null || todo.getEndDate().isEmpty())
                        ? "Pas de date"
                        : todo.getEndDate()
        );

        if (todo.isDone()) {
            holder.textTitle.setPaintFlags(Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            holder.textTitle.setPaintFlags(0);
        }

        // On retire l'ecouteur avant de positionner la case, sinon le clic
        // programmer declencherait une mise a jour inutile en base.
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(todo.isDone());
        holder.checkBox.setOnCheckedChangeListener((buttonView, isChecked) ->
                listener.onStatusToggled(todo, isChecked));

        holder.btnDelete.setOnClickListener(v -> listener.onDeleteClicked(todo));
        holder.itemView.setOnClickListener(v -> listener.onTodoClicked(todo));
    }

    @Override
    public int getItemCount() {
        return todos.size();
    }

    /** ViewHolder : garde en cache les references des vues d'une ligne. */
    static class TodoViewHolder extends RecyclerView.ViewHolder {
        final CheckBox checkBox;
        final TextView textTitle;
        final TextView textDate;
        final TextView textStatus;
        final ImageButton btnDelete;

        TodoViewHolder(View itemView) {
            super(itemView);
            checkBox = itemView.findViewById(R.id.checkTodo);
            textTitle = itemView.findViewById(R.id.textTodoTitle);
            textDate = itemView.findViewById(R.id.textTodoDate);
            textStatus = itemView.findViewById(R.id.textTodoStatus);
            btnDelete = itemView.findViewById(R.id.btnDeleteTodo);
        }
    }
}
