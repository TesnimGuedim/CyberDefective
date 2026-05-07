package com.cyberdetective.app.ui.teacher

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cyberdetective.app.R
import com.cyberdetective.app.data.model.Case
import com.cyberdetective.app.data.model.User
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

// --- DASHBOARD FRAGMENT ---
class TeacherDashboardFragment : Fragment() {
    private lateinit var db: FirebaseFirestore
    private var studentsListener: ListenerRegistration? = null
    private var missionsListener: ListenerRegistration? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_teacher_dashboard, container, false)
        db = FirebaseFirestore.getInstance()

        val tvTotalStudents  = view.findViewById<TextView>(R.id.tvTotalStudents)
        val tvTotalMissions  = view.findViewById<TextView>(R.id.tvTotalMissions)
        val tvAvgSuccess     = view.findViewById<TextView>(R.id.tvAvgSuccess)
        val tvDifficultTopic = view.findViewById<TextView>(R.id.tvDifficultTopic)
        val rvLeaderboard    = view.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvRecentActions)

        rvLeaderboard.layoutManager =
            androidx.recyclerview.widget.LinearLayoutManager(requireContext())
        val leaderAdapter = DashboardLeaderboardAdapter()
        rvLeaderboard.adapter = leaderAdapter

        // Real-time counts + stats from students
        fun applyStudents(students: List<User>) {
            tvTotalStudents.text = students.size.toString()
            val withQuestions = students.filter { it.totalQuestions > 0 }
            val avgRate = if (withQuestions.isNotEmpty()) {
                withQuestions.map { it.totalCorrect.toFloat() / it.totalQuestions * 100 }
                    .average().toInt()
            } else 0
            tvAvgSuccess.text = "$avgRate%"
            val topicFreq = mutableMapOf<String, Int>()
            students.flatMap { it.weakTopics }
                .forEach { topic -> topicFreq[topic] = (topicFreq[topic] ?: 0) + 1 }
            tvDifficultTopic.text = topicFreq.maxByOrNull { it.value }?.key ?: "N/A"
            leaderAdapter.submitList(students.sortedByDescending { it.xp })
        }

        // Full scan + client-side filter ensures we catch students whose isTeacher field
        // may have been stored under a different key in older app versions.
        studentsListener = db.collection("users")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.w("TeacherDashboard",
                        "Query failed (${error.code}): ${error.message}.")
                    return@addSnapshotListener
                }
                val allUsers = snapshot?.toObjects(User::class.java) ?: emptyList()
                applyStudents(allUsers.filter { !it.isTeacher })
            }

        missionsListener = db.collection("cases")
            .addSnapshotListener { s, _ -> tvTotalMissions.text = (s?.size() ?: 0).toString() }

        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        studentsListener?.remove()
        missionsListener?.remove()
    }
}

// --- DASHBOARD LEADERBOARD ADAPTER ---
class DashboardLeaderboardAdapter :
    RecyclerView.Adapter<DashboardLeaderboardAdapter.VH>() {

    private var list = listOf<User>()
    fun submitList(l: List<User>) { list = l; notifyDataSetChanged() }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_teacher_student, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val user = list[position]
        holder.rank.text  = "${position + 1}"
        holder.name.text  = user.name
        holder.level.text = "Level ${user.level} • ${user.rank}"
        holder.xp.text    = "${user.xp}"
    }

    override fun getItemCount() = list.size

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val rank  = v.findViewById<TextView>(R.id.tvRankNumber)
        val name  = v.findViewById<TextView>(R.id.tvStudentName)
        val level = v.findViewById<TextView>(R.id.tvStudentLevel)
        val xp    = v.findViewById<TextView>(R.id.tvStudentXPValue)
    }
}

// --- MISSIONS LIST FRAGMENT ---
class TeacherMissionsFragment : Fragment() {
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: TeacherMissionsAdapter
    private var listener: ListenerRegistration? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_teacher_missions, container, false)
        db = FirebaseFirestore.getInstance()

        val rv = view.findViewById<RecyclerView>(R.id.rvTeacherMissions)
        rv.layoutManager = LinearLayoutManager(context)
        adapter = TeacherMissionsAdapter { case ->
            val bundle = Bundle().apply { putString("caseId", case.id) }
            findNavController().navigate(R.id.nav_create_mission, bundle)
        }
        rv.adapter = adapter

        view.findViewById<com.google.android.material.floatingactionbutton.FloatingActionButton>(R.id.fabAddMission).setOnClickListener {
            findNavController().navigate(R.id.nav_create_mission)
        }

        // Real-time listener — teacher-created missions appear instantly to students too
        listener = db.collection("cases").orderBy("orderIndex")
            .addSnapshotListener { snapshot, _ ->
                adapter.submitList(snapshot?.toObjects(Case::class.java) ?: emptyList())
            }

        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listener?.remove()
    }
}

// --- STUDENTS LIST FRAGMENT ---
class TeacherStudentsFragment : Fragment() {
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: TeacherStudentsAdapter
    private var listener: ListenerRegistration? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_teacher_students, container, false)
        db = FirebaseFirestore.getInstance()

        val rv = view.findViewById<RecyclerView>(R.id.rvStudents)
        rv.layoutManager = LinearLayoutManager(context)
        adapter = TeacherStudentsAdapter()
        rv.adapter = adapter

        // Full scan + client-side filter — avoids missing students whose isTeacher
        // field was stored under a different key before the @field:PropertyName fix.
        listener = db.collection("users")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.w("TeacherStudents",
                        "Query failed (${error.code}): ${error.message}.")
                    return@addSnapshotListener
                }
                val students = (snapshot?.toObjects(User::class.java) ?: emptyList())
                    .filter { !it.isTeacher }
                    .sortedByDescending { it.xp }
                adapter.submitList(students)
            }

        return view
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listener?.remove()
    }
}

// --- ADAPTERS ---

class TeacherMissionsAdapter(private val onEdit: (Case) -> Unit) :
    RecyclerView.Adapter<TeacherMissionsAdapter.ViewHolder>() {

    private var missions = listOf<Case>()

    fun submitList(list: List<Case>) { missions = list; notifyDataSetChanged() }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_teacher_mission, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val mission = missions[position]
        holder.title.text = mission.title
        holder.stats.text = "${mission.clues.size} Clues • ${mission.questions.size} Questions • ${mission.category}"
        holder.editBtn.setOnClickListener { onEdit(mission) }
        holder.deleteBtn.setOnClickListener {
            FirebaseFirestore.getInstance().collection("cases").document(mission.id).delete()
        }
    }

    override fun getItemCount() = missions.size

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val title     = v.findViewById<TextView>(R.id.tvCaseTitle)
        val stats     = v.findViewById<TextView>(R.id.tvCaseStats)
        val editBtn   = v.findViewById<View>(R.id.btnEdit)
        val deleteBtn = v.findViewById<View>(R.id.btnDelete)
    }
}

class TeacherStudentsAdapter : RecyclerView.Adapter<TeacherStudentsAdapter.ViewHolder>() {
    private var students = listOf<User>()

    fun submitList(list: List<User>) {
        students = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_student_detail, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val user = students[position]

        holder.rank.text  = "${position + 1}"
        holder.name.text  = user.name
        holder.level.text = "Level ${user.level} • ${User.getRankForLevel(user.level)}"
        holder.xp.text    = "${user.xp} XP"

        holder.cases.text   = user.completedCases.size.toString()
        holder.coins.text   = user.coins.toString()
        holder.qCorrect.text = "${user.totalCorrect}/${user.totalQuestions}"

        val rate = if (user.totalQuestions > 0)
            (user.totalCorrect.toFloat() / user.totalQuestions * 100).toInt() else 0
        holder.success.text = "$rate%"

        // Weak topics: show top 2 most frequent
        if (user.weakTopics.isNotEmpty()) {
            val freq = mutableMapOf<String, Int>()
            user.weakTopics.forEach { freq[it] = (freq[it] ?: 0) + 1 }
            val top = freq.entries.sortedByDescending { it.value }.take(2)
                .joinToString(", ") { it.key }
            holder.llWeakTopics.visibility = View.VISIBLE
            holder.weakTopic.text = top
        } else {
            holder.llWeakTopics.visibility = View.GONE
        }

        // Colour-code success rate
        val ctx = holder.itemView.context
        holder.success.setTextColor(when {
            rate >= 80 -> ctx.getColor(R.color.cyber_green)
            rate >= 50 -> ctx.getColor(R.color.cyber_yellow)
            else       -> ctx.getColor(R.color.cyber_red)
        })
    }

    override fun getItemCount() = students.size

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val rank         = v.findViewById<TextView>(R.id.tvRankNumber)
        val name         = v.findViewById<TextView>(R.id.tvStudentName)
        val level        = v.findViewById<TextView>(R.id.tvStudentLevel)
        val xp           = v.findViewById<TextView>(R.id.tvStudentXPValue)
        val cases        = v.findViewById<TextView>(R.id.tvCasesCompleted)
        val success      = v.findViewById<TextView>(R.id.tvSuccessRate)
        val coins        = v.findViewById<TextView>(R.id.tvStudentCoins)
        val qCorrect     = v.findViewById<TextView>(R.id.tvTotalQuestions)
        val llWeakTopics = v.findViewById<View>(R.id.llWeakTopics)
        val weakTopic    = v.findViewById<TextView>(R.id.tvWeakTopic)
    }
}
