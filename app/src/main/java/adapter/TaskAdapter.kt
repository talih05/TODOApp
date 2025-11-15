package adapter

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.todoapp.databinding.ItemTaskBinding
import model.Task

class TaskAdapter
    (private val tasks: MutableList<Task>)
    :RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    var isSelectionMode = false
    var onSelectionChanged : (()-> Unit)? = null
    var onTaskClick: ((Int) -> Unit)? = null

    class TaskViewHolder(val binding: ItemTaskBinding):
        RecyclerView.ViewHolder(binding.root){

    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context),parent,false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: TaskViewHolder,
        position: Int
    ) {
        val task = tasks[position]

        holder.binding.checkboxDone.setOnCheckedChangeListener(null)

        holder.binding.textViewTask.text = task.text
        holder.binding.checkboxDone.isChecked = task.isDone

        if (task.isDone){
            holder.binding.textViewTask.paintFlags = holder.binding.textViewTask.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.binding.textViewTask.paintFlags = holder.binding.textViewTask.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        holder.binding.checkboxDone.setOnCheckedChangeListener { _,isChecked ->
            task.isDone = isChecked
            notifyItemChanged(position)
        }

        holder.binding.root.setBackgroundColor(
            if (task.isSelected) Color.LTGRAY else Color.WHITE
        )

        holder.binding.root.setOnClickListener {
            if (isSelectionMode){
                task.isSelected =!task.isSelected
                notifyItemChanged(position)
                onSelectionChanged?.invoke()
            } else {
                onTaskClick?.invoke(position)
            }
        }

        holder.binding.root.setOnLongClickListener {
            isSelectionMode = true
            task.isSelected = true
            notifyItemChanged(position)
            onSelectionChanged?.invoke()
            true
        }
    }

    override fun getItemCount()= tasks.size


    fun deleteSelected(){
        tasks.removeAll { it.isSelected }
        isSelectionMode = false
        notifyDataSetChanged()
        onSelectionChanged?.invoke()
    }

    fun cancelSelection(){
        tasks.forEach { it.isSelected = false }
        isSelectionMode = false
        notifyDataSetChanged()
        onSelectionChanged?.invoke()

    }
    fun selectedCount(): Int = tasks.count { it.isSelected }
}