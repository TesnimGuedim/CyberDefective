package com.cyberdetective.app.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cyberdetective.app.R
import com.cyberdetective.app.data.model.Badge
import com.cyberdetective.app.data.model.CyraMessages
import com.cyberdetective.app.data.model.User
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class HomeFragment : Fragment() {

    private val viewModel: HomeViewModel by viewModels()
    private var leaderboardListener: ListenerRegistration? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvUsername    = view.findViewById<TextView>(R.id.tvUsername)
        val tvXP          = view.findViewById<TextView>(R.id.tvXP)
        val tvLevel       = view.findViewById<TextView>(R.id.tvLevel)
        val tvRank        = view.findViewById<TextView>(R.id.tvRank)
        val tvCoins       = view.findViewById<TextView>(R.id.tvCoins)
        val tvXpProgress  = view.findViewById<TextView>(R.id.tvXpProgress)
        val viewXpBar     = view.findViewById<View>(R.id.viewXpBar)
        val tvDailyTip    = view.findViewById<TextView>(R.id.tvDailyTip)
        val btnStart      = view.findViewById<MaterialButton>(R.id.btnStartInvestigation)
        val rvBadges      = view.findViewById<RecyclerView>(R.id.rvBadges)
        val rvLeaderboard = view.findViewById<RecyclerView>(R.id.rvLeaderboard)

        tvDailyTip.text = CyraMessages.getRandomTip()
        rvBadges.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)

        // Leaderboard
        rvLeaderboard.layoutManager = LinearLayoutManager(requireContext())
        val leaderAdapter = LeaderboardAdapter()
        rvLeaderboard.adapter = leaderAdapter

        leaderboardListener = FirebaseFirestore.getInstance()
            .collection("users")
            .whereEqualTo("isTeacher", false)
            .orderBy("xp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(10)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Composite index might not exist yet; fall back to unordered query
                    android.util.Log.w("HomeFragment", "Leaderboard query error (index missing?): ${error.message}")
                    return@addSnapshotListener
                }
                val list = snapshot?.toObjects(User::class.java) ?: emptyList()
                leaderAdapter.submitList(list)
            }

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewModel.loadUser(uid)

        // ViewModel LiveData → no manual listener leak possible
        viewModel.user.observe(viewLifecycleOwner) { user ->
            tvUsername.text = user.name
            tvXP.text       = user.xp.toString()
            tvLevel.text    = "Lv.${user.level}"
            tvRank.text     = User.getRankForLevel(user.level)
            tvCoins.text    = user.coins.toString()

            // FIX: correct XP-within-level calculation
            val xpForPrevLevel = if (user.level <= 1) 0 else User.getXpForLevel(user.level - 1)
            val xpForNextLevel = User.getXpForLevel(user.level)
            val xpRange    = (xpForNextLevel - xpForPrevLevel).coerceAtLeast(1)
            val progressXp = (user.xp - xpForPrevLevel).coerceAtLeast(0)

            tvXpProgress.text = "$progressXp/$xpRange XP to next level"
            viewXpBar.post {
                val parentWidth = (viewXpBar.parent as? View)?.width ?: 0
                val fraction    = progressXp.toFloat() / xpRange
                val params      = viewXpBar.layoutParams
                params.width    = (parentWidth * fraction).toInt().coerceAtLeast(1)
                viewXpBar.layoutParams = params
            }

            val allBadges = Badge.ALL_BADGES.map { b -> b.copy(isUnlocked = user.badges.contains(b.id)) }
            rvBadges.adapter = BadgeAdapter(allBadges)
        }

        btnStart.setOnClickListener { findNavController().navigate(R.id.action_home_to_caseMap) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        leaderboardListener?.remove()
    }
}

// ── Leaderboard Adapter ───────────────────────────────────────────────────────

class LeaderboardAdapter : RecyclerView.Adapter<LeaderboardAdapter.VH>() {
    private var list = listOf<User>()
    fun submitList(l: List<User>) {
        if (l == list) return   // skip redraw if data unchanged
        list = l
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_teacher_student, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val user = list[position]
        holder.rank.text  = "${position + 1}"
        holder.name.text  = user.name
        holder.level.text = "Level ${user.level} \u2022 ${User.getRankForLevel(user.level)}"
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

class BadgeAdapter(private val badges: List<Badge>) :
    RecyclerView.Adapter<BadgeAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvIcon: TextView = view.findViewById(R.id.tvBadgeIcon)
        val tvName: TextView = view.findViewById(R.id.tvBadgeName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_badge, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val badge = badges[position]
        holder.tvIcon.text     = badge.iconRes
        holder.tvName.text     = badge.name
        holder.itemView.alpha  = if (badge.isUnlocked) 1.0f else 0.4f
    }

    override fun getItemCount() = badges.size
}

