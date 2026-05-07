package com.cyberdetective.app.ui.learning

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cyberdetective.app.R
import com.cyberdetective.app.data.model.GlossaryItem
import com.cyberdetective.app.data.model.Lesson
import com.google.android.material.tabs.TabLayout
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class LearningFragment : Fragment() {

    private lateinit var rvContent: RecyclerView
    private var showingLessons = true
    private var lessonsListener: ListenerRegistration? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_learning, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvContent = view.findViewById(R.id.rvContent)
        rvContent.layoutManager = LinearLayoutManager(requireContext())

        val tabLayout = view.findViewById<TabLayout>(R.id.tabLayout)

        // Load lessons from Firestore (teacher-uploaded), fall back to built-in
        loadLessonsFromFirestore()

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> loadLessonsFromFirestore()
                    1 -> showGlossary()
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun loadLessonsFromFirestore() {
        showingLessons = true
        lessonsListener?.remove()
        lessonsListener = FirebaseFirestore.getInstance()
            .collection("lessons").orderBy("orderIndex")
            .addSnapshotListener { snapshot, _ ->
                if (!isAdded) return@addSnapshotListener
                val firestoreLessons = snapshot?.toObjects(Lesson::class.java) ?: emptyList()
                // Merge: built-in lessons first, then teacher-added ones not already present
                val builtInIds = Lesson.LESSONS.map { it.id }.toSet()
                val teacherLessons = firestoreLessons.filter { it.id !in builtInIds }
                rvContent.adapter = LessonAdapter(Lesson.LESSONS + teacherLessons)
            }
    }

    private fun showGlossary() {
        showingLessons = false
        lessonsListener?.remove()
        rvContent.adapter = GlossaryAdapter(GlossaryItem.GLOSSARY)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        lessonsListener?.remove()
    }
}

class LessonAdapter(private val lessons: List<Lesson>) :
    RecyclerView.Adapter<LessonAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvLessonTitle)
        val tvCategory: TextView = view.findViewById(R.id.tvLessonCategory)
        val tvContent: TextView = view.findViewById(R.id.tvLessonContent)
        val tvReadMore: TextView = view.findViewById(R.id.tvReadMore)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_lesson, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val lesson = lessons[position]
        holder.tvTitle.text = lesson.title
        holder.tvCategory.text = lesson.category
        holder.tvContent.text = lesson.content

        var expanded = false
        holder.tvReadMore.setOnClickListener {
            expanded = !expanded
            if (expanded) {
                holder.tvContent.maxLines = Integer.MAX_VALUE
                holder.tvReadMore.text = "Show less ▲"
            } else {
                holder.tvContent.maxLines = 4
                holder.tvReadMore.text = "Read more ▶"
            }
        }
    }

    override fun getItemCount() = lessons.size
}

class GlossaryAdapter(private val items: List<GlossaryItem>) :
    RecyclerView.Adapter<GlossaryAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTerm: TextView = view.findViewById(R.id.tvTerm)
        val tvCategory: TextView = view.findViewById(R.id.tvCategory)
        val tvDefinition: TextView = view.findViewById(R.id.tvDefinition)
        val tvExample: TextView = view.findViewById(R.id.tvExample)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_glossary, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvTerm.text = item.term
        holder.tvCategory.text = item.category
        holder.tvDefinition.text = item.definition

        if (item.example.isNotEmpty()) {
            holder.tvExample.text = "💡 ${item.example}"
            holder.tvExample.visibility = View.GONE

            holder.itemView.setOnClickListener {
                holder.tvExample.visibility =
                    if (holder.tvExample.visibility == View.GONE) View.VISIBLE else View.GONE
            }
        }
    }

    override fun getItemCount() = items.size
}
