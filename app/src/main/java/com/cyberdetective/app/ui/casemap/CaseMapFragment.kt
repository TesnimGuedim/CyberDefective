package com.cyberdetective.app.ui.casemap

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cyberdetective.app.R
import com.cyberdetective.app.data.model.Case
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

class CaseMapFragment : Fragment() {

    // Activity-scoped: same ViewModel instance shared with all mission fragments
    private val caseViewModel: CaseViewModel by activityViewModels()

    private var completedCases: List<String> = emptyList()
    private var userListenerReg: ListenerRegistration? = null
    private lateinit var rvCases: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_case_map, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvCases = view.findViewById(R.id.rvCases)
        rvCases.layoutManager = LinearLayoutManager(requireContext())

        // Listen for user's completedCases list
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            userListenerReg = FirebaseFirestore.getInstance()
                .collection("users").document(uid)
                .addSnapshotListener { snapshot, error ->
                    // Silently ignore permission errors — just show all cases as unlockable
                    if (!isAdded) return@addSnapshotListener
                    if (snapshot != null && snapshot.exists()) {
                        @Suppress("UNCHECKED_CAST")
                        completedCases = (snapshot.get("completedCases") as? List<String>) ?: emptyList()
                    }
                    rebuildAdapter()
                }
        }

        // Cases from Firestore via ViewModel
        caseViewModel.cases.observe(viewLifecycleOwner) {
            rebuildAdapter()
        }
    }

    private fun rebuildAdapter() {
        if (!isAdded) return
        val cases = caseViewModel.cases.value
        if (cases.isNullOrEmpty()) return   // wait for data — no crash

        rvCases.adapter = CaseAdapter(cases, completedCases) { caseIndex ->
            // Guard: make sure the nav action is still valid
            try {
                val bundle = bundleOf("caseIndex" to caseIndex)
                findNavController().navigate(R.id.action_cases_to_missionStory, bundle)
            } catch (e: Exception) {
                // Navigation already happened or graph is gone — ignore
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        userListenerReg?.remove()
    }
}

// ── Case list adapter ─────────────────────────────────────────────────────

class CaseAdapter(
    private val cases: List<Case>,
    private val completedCases: List<String>,
    private val onCaseClick: (Int) -> Unit
) : RecyclerView.Adapter<CaseAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvCaseNumber:      TextView  = view.findViewById(R.id.tvCaseNumber)
        val tvDifficulty:      TextView  = view.findViewById(R.id.tvDifficulty)
        val ivStatus:          android.widget.ImageView = view.findViewById(R.id.tvStatus)
        val tvCaseTitle:       TextView  = view.findViewById(R.id.tvCaseTitle)
        val tvCaseDescription: TextView  = view.findViewById(R.id.tvCaseDescription)
        val tvXpReward:        TextView  = view.findViewById(R.id.tvXpReward)
        val tvCoinReward:      TextView  = view.findViewById(R.id.tvCoinReward)
        val tvCategory:        TextView  = view.findViewById(R.id.tvCategory)
        val layoutLocked:      View      = view.findViewById(R.id.tvLocked)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_case_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val case        = cases[position]
        val isCompleted = completedCases.contains(case.id)
        val isUnlocked  = position == 0 || completedCases.contains(cases[position - 1].id)

        holder.tvCaseNumber.text      = "CASE ${String.format("%02d", position + 1)}"
        holder.tvCaseTitle.text       = case.title
        holder.tvCaseDescription.text = case.description
        holder.tvXpReward.text        = "+${case.xpReward} XP"
        holder.tvCoinReward.text      = "+${case.coinReward}"
        holder.tvCategory.text        = case.category

        val diffColor = when (case.difficulty) {
            "Easy"   -> holder.itemView.context.getColor(R.color.cyber_green)
            "Medium" -> holder.itemView.context.getColor(R.color.cyber_yellow)
            "Hard"   -> holder.itemView.context.getColor(R.color.cyber_red)
            else     -> holder.itemView.context.getColor(R.color.text_secondary)
        }
        holder.tvDifficulty.text = case.difficulty
        holder.tvDifficulty.setTextColor(diffColor)

        when {
            isCompleted -> {
                holder.ivStatus.setImageResource(R.drawable.ic_check)
                holder.ivStatus.imageTintList = android.content.res.ColorStateList.valueOf(holder.itemView.context.getColor(R.color.cyber_green))
                holder.layoutLocked.visibility = View.GONE
                holder.itemView.alpha       = 0.75f
            }
            isUnlocked -> {
                holder.ivStatus.setImageResource(R.drawable.ic_cases)
                holder.ivStatus.imageTintList = android.content.res.ColorStateList.valueOf(holder.itemView.context.getColor(R.color.cyber_blue))
                holder.layoutLocked.visibility = View.GONE
                holder.itemView.alpha       = 1.0f
            }
            else -> {
                holder.ivStatus.setImageResource(R.drawable.ic_lock)
                holder.ivStatus.imageTintList = android.content.res.ColorStateList.valueOf(holder.itemView.context.getColor(R.color.text_secondary))
                holder.layoutLocked.visibility = View.VISIBLE
                holder.itemView.alpha       = 0.5f
            }
        }

        holder.itemView.setOnClickListener {
            if (isUnlocked || isCompleted) onCaseClick(position)
        }
    }

    override fun getItemCount() = cases.size
}
