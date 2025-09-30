package com.example.lab4

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TodoAdapter(
    private var todos: List<Todo>,
    private val onTodoClick: (Todo) -> Unit,
    private val onDeleteClick: (Todo) -> Unit,
    private val onEditClick: (Todo) -> Unit
) : RecyclerView.Adapter<TodoAdapter.TodoViewHolder>() {
    
    class TodoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val titleTextView: TextView = itemView.findViewById(R.id.todoTitle)
        val completedCheckBox: CheckBox = itemView.findViewById(R.id.todoCompleted)
        val deleteButton: TextView = itemView.findViewById(R.id.deleteButton)
        val editButton: TextView = itemView.findViewById(R.id.editButton)
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TodoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_todo, parent, false)
        return TodoViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: TodoViewHolder, position: Int) {
        val todo = todos[position]
        holder.titleTextView.text = todo.title
        holder.completedCheckBox.isChecked = todo.isCompleted
        
        holder.completedCheckBox.setOnCheckedChangeListener { _, isChecked ->
            val updatedTodo = todo.copy(isCompleted = isChecked)
            onTodoClick(updatedTodo)
        }
        
        holder.deleteButton.setOnClickListener {
            onDeleteClick(todo)
        }
        
        holder.editButton.setOnClickListener {
            onEditClick(todo)
        }
    }
    
    override fun getItemCount(): Int = todos.size
    
    fun updateTodos(newTodos: List<Todo>) {
        todos = newTodos
        notifyDataSetChanged()
    }
}
