package com.example.icetask5

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

// 1. OOP: Student Class
data class Student(val id: String, val name: String)

class MainActivity : AppCompatActivity() {

    // 2. Array of objects (using MutableList for dynamic updates)
    private val studentList = mutableListOf<Student>()
    private lateinit var adapter: StudentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etName = findViewById<EditText>(R.id.etStudentName)
        val etId = findViewById<EditText>(R.id.etStudentID)
        val btnAdd = findViewById<Button>(R.id.btnAdd)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)

        // Setup RecyclerView
        adapter = StudentAdapter(studentList)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // Add Student Logic
        btnAdd.setOnClickListener {
            val name = etName.text.toString()
            val id = etId.text.toString()

            if (name.isNotEmpty() && id.isNotEmpty()) {
                studentList.add(Student(id, name))
                adapter.notifyItemInserted(studentList.size - 1)
                etName.text.clear()
                etId.text.clear()
            } else {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 3. RecyclerView Adapter (Internal to satisfy the "no other files" rule)
    inner class StudentAdapter(private val students: MutableList<Student>) :
        RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
            // Programmatically creating the item layout since we can't use a 2nd XML
            val layout = LinearLayout(parent.context).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    matchParent,
                    wrapContent
                )
                setPadding(20, 20, 20, 20)
            }

            val textView = TextView(parent.context).apply {
                layoutParams = LinearLayout.LayoutParams(0, wrapContent, 1f)
                textSize = 18f
            }

            val deleteButton = Button(parent.context).apply {
                text = "Delete"
                setBackgroundColor(Color.RED)
                setTextColor(Color.WHITE)
            }

            layout.addView(textView)
            layout.addView(deleteButton)

            return StudentViewHolder(layout, textView, deleteButton)
        }

        override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
            val student = students[position]
            holder.infoText.text = "${student.name} (ID: ${student.id})"

            // Delete Logic
            holder.deleteBtn.setOnClickListener {
                val currentPosition = holder.adapterPosition
                if (currentPosition != RecyclerView.NO_POSITION) {
                    students.removeAt(currentPosition)
                    notifyItemRemoved(currentPosition)
                    // notifyItemRangeChanged is often needed to update subsequent positions
                    notifyItemRangeChanged(currentPosition, students.size)
                }
            }
        }

        override fun getItemCount() = students.size

        private val matchParent = ViewGroup.LayoutParams.MATCH_PARENT
        private val wrapContent = ViewGroup.LayoutParams.WRAP_CONTENT

        inner class StudentViewHolder(
            view: View,
            val infoText: TextView,
            val deleteBtn: Button
        ) : RecyclerView.ViewHolder(view)
    }
}
