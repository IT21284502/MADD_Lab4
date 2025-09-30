package com.example.lab4

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {
    
    private lateinit var viewModel: TodoViewModel
    private lateinit var todoAdapter: TodoAdapter
    
    private lateinit var addTodoView: LinearLayout
    private lateinit var viewTodosView: LinearLayout
    private lateinit var todoEditText: EditText
    private lateinit var addButton: Button
    private lateinit var addTodoButton: Button
    private lateinit var viewTodosButton: Button
    private lateinit var todoRecyclerView: RecyclerView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        
        initViews()
        setupViewModel()
        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
    }
    
    private fun initViews() {
        addTodoView = findViewById(R.id.addTodoView)
        viewTodosView = findViewById(R.id.viewTodosView)
        todoEditText = findViewById(R.id.todoEditText)
        addButton = findViewById(R.id.addButton)
        addTodoButton = findViewById(R.id.addTodoButton)
        viewTodosButton = findViewById(R.id.viewTodosButton)
        todoRecyclerView = findViewById(R.id.todoRecyclerView)
    }
    
    private fun setupViewModel() {
        viewModel = ViewModelProvider(this)[TodoViewModel::class.java]
    }
    
    private fun setupRecyclerView() {
        todoAdapter = TodoAdapter(
            todos = emptyList(),
            onTodoClick = { todo ->
                viewModel.updateTodo(todo)
            },
            onDeleteClick = { todo ->
                viewModel.deleteTodo(todo)
            },
            onEditClick = { todo ->
                showEditDialog(todo)
            }
        )
        
        todoRecyclerView.layoutManager = LinearLayoutManager(this)
        todoRecyclerView.adapter = todoAdapter
    }
    
    private fun setupClickListeners() {
        addButton.setOnClickListener {
            val todoText = todoEditText.text.toString().trim()
            if (todoText.isNotEmpty()) {
                viewModel.addTodo(todoText)
                todoEditText.text.clear()
            }
        }
        
        addTodoButton.setOnClickListener {
            viewModel.switchToAddTodo()
        }
        
        viewTodosButton.setOnClickListener {
            viewModel.switchToViewTodos()
        }
    }
    
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.currentView.observe(this@MainActivity) { viewType ->
                when (viewType) {
                    TodoViewModel.ViewType.ADD_TODO -> {
                        addTodoView.visibility = android.view.View.VISIBLE
                        viewTodosView.visibility = android.view.View.GONE
                    }
                    TodoViewModel.ViewType.VIEW_TODOS -> {
                        addTodoView.visibility = android.view.View.GONE
                        viewTodosView.visibility = android.view.View.VISIBLE
                    }
                }
            }
        }
        
        lifecycleScope.launch {
            viewModel.allTodos.collect { todos ->
                todoAdapter.updateTodos(todos)
            }
        }
    }
    
    private fun showEditDialog(todo: Todo) {
        val editText = EditText(this)
        editText.setText(todo.title)
        editText.selectAll()
        
        AlertDialog.Builder(this)
            .setTitle("Edit Todo")
            .setView(editText)
            .setPositiveButton("Update") { _, _ ->
                val newTitle = editText.text.toString().trim()
                if (newTitle.isNotEmpty()) {
                    val updatedTodo = todo.copy(title = newTitle)
                    viewModel.updateTodo(updatedTodo)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}