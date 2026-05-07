package com.cyberdetective.app.ui.profile

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cyberdetective.app.R
import com.cyberdetective.app.data.model.Badge
import com.cyberdetective.app.data.model.User
import com.cyberdetective.app.data.repository.UserRepository
import com.cyberdetective.app.ui.auth.LoginActivity
import com.cyberdetective.app.ui.home.BadgeAdapter
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth

class ProfileFragment : Fragment() {

    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val auth = FirebaseAuth.getInstance()

        val tvName           = view.findViewById<TextView>(R.id.tvName)
        val tvRank           = view.findViewById<TextView>(R.id.tvRank)
        val tvEmail          = view.findViewById<TextView>(R.id.tvEmail)
        val tvCasesCompleted = view.findViewById<TextView>(R.id.tvCasesCompleted)
        val tvSuccessRate    = view.findViewById<TextView>(R.id.tvSuccessRate)
        val tvBadgesCount    = view.findViewById<TextView>(R.id.tvBadgesCount)
        val tvTotalXp        = view.findViewById<TextView>(R.id.tvTotalXp)
        val tvTotalCoins     = view.findViewById<TextView>(R.id.tvTotalCoins)
        val rvBadges         = view.findViewById<RecyclerView>(R.id.rvBadges)
        val btnLogout        = view.findViewById<MaterialButton>(R.id.btnLogout)
        val layoutWeakTopics = view.findViewById<LinearLayout>(R.id.layoutWeakTopics)
        val tvNoWeakTopics   = view.findViewById<TextView>(R.id.tvNoWeakTopics)
        val btnEditName      = view.findViewById<MaterialButton>(R.id.btnEditName)
        val layoutEditName   = view.findViewById<LinearLayout>(R.id.layoutEditName)
        val etEditName       = view.findViewById<TextInputEditText>(R.id.etEditName)
        val btnSaveName      = view.findViewById<MaterialButton>(R.id.btnSaveName)

        rvBadges.layoutManager = GridLayoutManager(requireContext(), 4)
        tvEmail.text = auth.currentUser?.email

        val uid = auth.currentUser?.uid ?: return
        viewModel.loadUser(uid)

        // ── Edit name toggle ───────────────────────────────────────────────
        btnEditName.setOnClickListener {
            layoutEditName.visibility = View.VISIBLE
            btnEditName.visibility    = View.GONE
            etEditName.setText(tvName.text)
            etEditName.requestFocus()
        }

        btnSaveName.setOnClickListener {
            val newName = etEditName.text.toString().trim()
            if (newName.isEmpty()) {
                Toast.makeText(requireContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            UserRepository.updateName(uid, newName) { success ->
                activity?.runOnUiThread {
                    if (success) {
                        tvName.text = newName
                        layoutEditName.visibility = View.GONE
                        btnEditName.visibility    = View.VISIBLE
                        Toast.makeText(requireContext(), "Name updated ✓", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "Failed to update name", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        viewModel.user.observe(viewLifecycleOwner) { user ->
            tvName.text           = user.name
            tvRank.text           = User.getRankForLevel(user.level)
            tvCasesCompleted.text = user.completedCases.size.toString()
            tvTotalXp.text        = user.xp.toString()
            tvTotalCoins.text     = user.coins.toString()
            tvBadgesCount.text    = user.badges.size.toString()

            val rate = if (user.totalQuestions > 0)
                (user.totalCorrect.toFloat() / user.totalQuestions * 100).toInt() else 0
            tvSuccessRate.text = "$rate%"

            val allBadges = Badge.ALL_BADGES.map { b -> b.copy(isUnlocked = user.badges.contains(b.id)) }
            rvBadges.adapter = BadgeAdapter(allBadges)

            // ── Weak topics skill bars ────────────────────────────────────────
            renderWeakTopics(layoutWeakTopics, tvNoWeakTopics, user.weakTopics)
        }

        btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finish()
        }
    }

    private fun renderWeakTopics(
        container: LinearLayout,
        tvEmpty: TextView,
        weakTopics: List<String>
    ) {
        // Keep only the dynamically-added rows (remove all but the tvEmpty placeholder)
        while (container.childCount > 1) container.removeViewAt(1)

        if (weakTopics.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            return
        }
        tvEmpty.visibility = View.GONE

        // Count frequency of each topic (same topic can appear multiple times → indicates severity)
        val freq = mutableMapOf<String, Int>()
        weakTopics.forEach { freq[it] = (freq[it] ?: 0) + 1 }
        val maxFreq = freq.values.maxOrNull()?.toFloat() ?: 1f

        // Colour palette cycling for bars
        val colours = listOf("#FF6B6B", "#FFD166", "#EF476F", "#06D6A0", "#118AB2")

        freq.entries.sortedByDescending { it.value }.forEachIndexed { idx, (topic, count) ->
            val rowInflater = LayoutInflater.from(requireContext())

            // Label row
            val label = TextView(requireContext()).apply {
                text = "⚠️ $topic"
                setTextColor(Color.parseColor("#CCCCCC"))
                textSize = 13f
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.topMargin = if (idx == 0) 0 else (8 * resources.displayMetrics.density).toInt()
                layoutParams = lp
            }

            // Progress bar
            val bar = ProgressBar(
                requireContext(), null, android.R.attr.progressBarStyleHorizontal
            ).apply {
                max = 100
                progress = ((count / maxFreq) * 100).toInt().coerceIn(15, 100)
                val color = Color.parseColor(colours[idx % colours.size])
                progressDrawable.setColorFilter(color, android.graphics.PorterDuff.Mode.SRC_IN)
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    (6 * resources.displayMetrics.density).toInt()
                )
                lp.topMargin = (4 * resources.displayMetrics.density).toInt()
                layoutParams = lp
            }

            container.addView(label)
            container.addView(bar)
        }
    }
}

