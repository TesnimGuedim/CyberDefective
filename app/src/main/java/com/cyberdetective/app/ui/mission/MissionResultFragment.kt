package com.cyberdetective.app.ui.mission

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.cyberdetective.app.R
import com.cyberdetective.app.data.model.CyraMessages
import com.cyberdetective.app.data.model.User
import com.cyberdetective.app.ui.casemap.CaseViewModel
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class MissionResultFragment : Fragment() {

    private val caseViewModel: CaseViewModel by activityViewModels()

    private var caseIndex      = 0
    private var correctAnswers = 0
    private var totalQuestions = 0
    private var progressSaved  = false  // guard: save only once

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_mission_result, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        caseIndex      = arguments?.getInt("caseIndex", 0) ?: 0
        correctAnswers = arguments?.getInt("correctAnswers", 0) ?: 0
        totalQuestions = arguments?.getInt("totalQuestions", 0) ?: 0

        val ivResultIcon  = view.findViewById<android.widget.ImageView>(R.id.ivResultIcon)
        val tvResultTitle = view.findViewById<TextView>(R.id.tvResultTitle)
        val tvCyraMessage = view.findViewById<TextView>(R.id.tvCyraMessage)
        val tvScore       = view.findViewById<TextView>(R.id.tvScore)
        val tvXpEarned    = view.findViewById<TextView>(R.id.tvXpEarned)
        val tvCoinsEarned = view.findViewById<TextView>(R.id.tvCoinsEarned)
        val llBadge       = view.findViewById<LinearLayout>(R.id.llBadgeUnlocked)
        val tvBadgeName   = view.findViewById<TextView>(R.id.tvBadgeName)
        val btnNextCase   = view.findViewById<MaterialButton>(R.id.btnNextCase)
        val btnBackToMap  = view.findViewById<MaterialButton>(R.id.btnBackToMap)

        caseViewModel.cases.observe(viewLifecycleOwner) { cases ->
            val case = cases.getOrNull(caseIndex) ?: return@observe

            // FIX: 70% pass threshold (≥0.7)
            val passed = correctAnswers.toFloat() / totalQuestions.coerceAtLeast(1) >= 0.70f

            if (passed) {
                ivResultIcon.setImageResource(R.drawable.ic_check)
                tvResultTitle.text = getString(R.string.case_passed)
                tvResultTitle.setTextColor(requireContext().getColor(R.color.cyber_green))
                tvCyraMessage.text = CyraMessages.getRandomSuccess()
            } else {
                ivResultIcon.setImageResource(R.drawable.ic_lock)
                tvResultTitle.text = getString(R.string.case_failed)
                tvResultTitle.setTextColor(requireContext().getColor(R.color.cyber_red))
                tvCyraMessage.text = CyraMessages.getRandomFailure()
                btnNextCase.text   = getString(R.string.retry_case)
            }

            tvScore.text = "$correctAnswers/$totalQuestions correct"

            val xpEarned    = if (passed) case.xpReward + (correctAnswers * 10) else correctAnswers * 5
            val coinsEarned = if (passed) case.coinReward else 0
            tvXpEarned.text    = "+$xpEarned"
            tvCoinsEarned.text = "+$coinsEarned"

            if (passed && !progressSaved) {
                progressSaved = true
                saveProgress(case.id, xpEarned, coinsEarned, case.badge, case.category, case.questions)
                if (case.badge.isNotEmpty()) {
                    llBadge.visibility = View.VISIBLE
                    tvBadgeName.text   = case.badge.replace("_", " ").replaceFirstChar { it.uppercase() }
                }
            }

            btnNextCase.setOnClickListener {
                if (passed && caseIndex + 1 < cases.size) {
                    findNavController().navigate(R.id.action_result_to_nextCase, bundleOf("caseIndex" to caseIndex + 1))
                } else if (!passed) {
                    findNavController().navigate(R.id.action_result_to_nextCase, bundleOf("caseIndex" to caseIndex))
                } else {
                    findNavController().navigate(R.id.action_result_to_cases)
                }
            }

            btnBackToMap.setOnClickListener {
                findNavController().navigate(R.id.action_result_to_cases)
            }
        }
    }

    private fun saveProgress(
        caseId: String,
        xpEarned: Int,
        coinsEarned: Int,
        badge: String,
        caseCategory: String,
        questions: List<com.cyberdetective.app.data.model.Question>
    ) {
        val uid     = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val userRef = FirebaseFirestore.getInstance().collection("users").document(uid)

        userRef.get().addOnCompleteListener { task ->
            val snapshot = task.result
            val currentXp    = (snapshot?.getLong("xp") ?: 0).toInt()
            val currentLevel = (snapshot?.getLong("level") ?: 1).toInt()
            val newXp        = currentXp + xpEarned

            var newLevel  = currentLevel
            var xpNeeded  = User.getXpForLevel(newLevel)
            while (newXp >= xpNeeded) {
                newLevel++
                xpNeeded = User.getXpForLevel(newLevel)
            }

            val updates = hashMapOf<String, Any>(
                "xp"              to newXp,
                "level"           to newLevel,
                "coins"           to FieldValue.increment(coinsEarned.toLong()),
                "rank"            to User.getRankForLevel(newLevel),
                "totalCorrect"    to FieldValue.increment(correctAnswers.toLong()),
                "totalQuestions"  to FieldValue.increment(totalQuestions.toLong()),
                "completedCases"  to FieldValue.arrayUnion(caseId)
            )
            if (badge.isNotEmpty()) updates["badges"] = FieldValue.arrayUnion(badge)

            // Record weak topics
            val missedCount = totalQuestions - correctAnswers
            if (missedCount > 0) {
                val weakEntries = mutableListOf<String>()
                repeat(missedCount) { weakEntries.add(caseCategory) }
                questions.filter { it.topic.isNotEmpty() }.take(missedCount).forEach {
                    weakEntries.add(it.topic)
                }
                if (weakEntries.isNotEmpty()) {
                    updates["weakTopics"] = FieldValue.arrayUnion(*weakEntries.toTypedArray())
                }
            }

            userRef.set(updates, com.google.firebase.firestore.SetOptions.merge())
                .addOnSuccessListener {
                    android.util.Log.d("MissionResult", "Progress saved successfully!")
                }
                .addOnFailureListener { e ->
                    android.util.Log.e("MissionResult", "Error saving progress", e)
                }
        }
    }
}
