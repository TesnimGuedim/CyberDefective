package com.cyberdetective.app.ui.teacher

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cyberdetective.app.R
import com.cyberdetective.app.data.model.Lesson
import com.cyberdetective.app.data.model.User
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore
import java.util.UUID

// --- LESSONS LIST FRAGMENT ---
class TeacherLessonsFragment : Fragment() {
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: TeacherLessonsAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_teacher_lessons, container, false)
        db = FirebaseFirestore.getInstance()

        val rv = view.findViewById<RecyclerView>(R.id.rvContent)
        rv.layoutManager = LinearLayoutManager(context)
        
        adapter = TeacherLessonsAdapter()
        rv.adapter = adapter

        view.findViewById<FloatingActionButton>(R.id.fabAddContent).setOnClickListener {
            findNavController().navigate(R.id.nav_add_lesson)
        }

        loadLessons()
        return view
    }

    private fun loadLessons() {
        db.collection("lessons").orderBy("orderIndex").addSnapshotListener { snapshot, _ ->
            val lessons = snapshot?.toObjects(Lesson::class.java) ?: emptyList()
            adapter.submitList(lessons)
        }
    }
}

// --- ADD LESSON FRAGMENT ---
class AddLessonFragment : Fragment() {
    private lateinit var db: FirebaseFirestore

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_add_lesson, container, false)
        db = FirebaseFirestore.getInstance()

        val etTitle = view.findViewById<EditText>(R.id.etContentTitle)
        val etCategory = view.findViewById<EditText>(R.id.etContentCategory)
        val etBody = view.findViewById<EditText>(R.id.etContentBody)

        val btnSave = view.findViewById<View>(R.id.btnSaveContent)
        btnSave.setOnClickListener {
            val title = etTitle.text.toString().trim()
            val category = etCategory.text.toString().trim()
            val content = etBody.text.toString().trim()

            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSave.isEnabled = false

            val lesson = Lesson(
                id = UUID.randomUUID().toString(),
                title = title,
                content = content,
                category = category.ifEmpty { "General" },
                orderIndex = System.currentTimeMillis().toInt()
            )

            db.collection("lessons").document(lesson.id).set(lesson)
                .addOnSuccessListener {
                    Toast.makeText(context, "✅ Lesson saved!", Toast.LENGTH_SHORT).show()
                    activity?.onBackPressed()
                }
                .addOnFailureListener { e ->
                    btnSave.isEnabled = true
                    val msg = if (e.message?.contains("PERMISSION_DENIED") == true ||
                                  e.message?.contains("permission") == true) {
                        "Access denied — please sign out and sign back in to refresh your account."
                    } else {
                        "Failed to save lesson: ${e.message}"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
        }

        return view
    }
}

// --- LESSONS ADAPTER ---
class TeacherLessonsAdapter : RecyclerView.Adapter<TeacherLessonsAdapter.ViewHolder>() {
    private var lessons = listOf<Lesson>()

    fun submitList(list: List<Lesson>) {
        lessons = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_teacher_mission, parent, false)
        // Reusing mission layout for simplicity, we'll just hide unnecessary buttons
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val lesson = lessons[position]
        holder.title.text = lesson.title
        holder.stats.text = "Category: ${lesson.category} • Content: ${lesson.content.take(50)}..."
        holder.editBtn.visibility = View.GONE
        holder.deleteBtn.setOnClickListener {
            FirebaseFirestore.getInstance().collection("lessons").document(lesson.id).delete()
        }
    }

    override fun getItemCount() = lessons.size

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val title = v.findViewById<TextView>(R.id.tvCaseTitle)
        val stats = v.findViewById<TextView>(R.id.tvCaseStats)
        val editBtn = v.findViewById<View>(R.id.btnEdit)
        val deleteBtn = v.findViewById<View>(R.id.btnDelete)
    }
}

