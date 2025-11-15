package com.example.todoapp

import adapter.TaskAdapter
import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todoapp.databinding.ActivityMainBinding
import com.google.android.material.snackbar.Snackbar
import model.Task


class MainActivity : AppCompatActivity() {

    private val tasks = mutableListOf<Task>()
    private lateinit var binding: ActivityMainBinding
    private lateinit var taskAdapter : TaskAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        taskAdapter = TaskAdapter(tasks)
        binding.recyclerViewTask.adapter = taskAdapter
        binding.recyclerViewTask.layoutManager = LinearLayoutManager(this)

        taskAdapter.onTaskClick = {pos ->
            showEditDialog(pos)
        }

        binding.buttonAdd.setOnClickListener {
            val text = binding.editTextTask.text.toString()
            if (text.isNotEmpty()){
                val newTask = Task(text)
                tasks.add(newTask)
                taskAdapter.notifyItemInserted(tasks.size - 1)
                binding.editTextTask.text.clear()
                Snackbar.make(binding.root,"Задача добавлена", Snackbar.LENGTH_SHORT)
                    .setAction("Отменить"){
                        tasks.removeAt(tasks.lastIndex)
                        taskAdapter.notifyItemRemoved(tasks.size)
                    }
                    .show()
            }else{
                Snackbar.make(binding.root,"Введите задачу", Snackbar.LENGTH_SHORT).show()
            }
        }

        taskAdapter.onSelectionChanged = {
            val count = taskAdapter.selectedCount()
            if (taskAdapter.isSelectionMode){
                binding.buttonAdd.text = "Удалить ($count)"
                binding.buttonCancel.visibility = View.VISIBLE

                binding.buttonAdd.setOnClickListener {
                    taskAdapter.deleteSelected()
                    binding.buttonAdd.text = "Добавить заметку"
                    binding.buttonCancel.visibility = View.GONE
                    setAddButtonListener()
                }

                binding.buttonCancel.setOnClickListener {
                    taskAdapter.cancelSelection()
                    binding.buttonAdd.text = "Добавить заметку"
                    binding.buttonCancel.visibility = View.GONE
                    setAddButtonListener()
                }
            }
            else {
                binding.buttonAdd.text = "Добавить заметку"
                setAddButtonListener()
            }
        }

        binding.buttonDeleteDone.setOnClickListener {
            tasks.removeAll { it.isDone }
            binding.recyclerViewTask.adapter?. notifyDataSetChanged()
        }
    }
    private fun setAddButtonListener(){
        binding.buttonAdd.setOnClickListener {
            val text = binding.editTextTask.text.toString()
            if (text.isNotEmpty()){
                val newTask = Task(text)
                tasks.add(newTask)
                taskAdapter.notifyItemInserted(tasks.size - 1)
                binding.editTextTask.text.clear()
                Snackbar.make(binding.root,"Задача добавлена", Snackbar.LENGTH_SHORT)
                    .setAction("Отменить"){
                        tasks.removeAt(tasks.lastIndex)
                        taskAdapter.notifyItemRemoved(tasks.size)
                    }
                    .show()
            }
        }
    }
    private fun showEditDialog(position: Int){
        val task = tasks[position]
        val editText = EditText(this).apply {
            setText(task.text)
            setSelection(task.text.length)
        }

        AlertDialog.Builder(this)
            .setTitle("Редактировать задачу")
            .setView(editText)
            .setPositiveButton("Сохранить") { dialog, _ ->
                val newText = editText.text.toString().trim()
                if (newText.isNotEmpty()) {
                    task.text = newText
                    taskAdapter.notifyItemChanged(position)
                } else {
                    Toast.makeText(this, "Текст не может быть пустым", Toast.LENGTH_SHORT).show()
                }
                dialog.dismiss()
            }
                .setNegativeButton("Отмена", null)
            .show()
    }
}