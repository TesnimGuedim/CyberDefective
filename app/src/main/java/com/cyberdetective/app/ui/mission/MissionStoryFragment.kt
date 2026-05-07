package com.cyberdetective.app.ui.mission

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.cyberdetective.app.R
import com.cyberdetective.app.ui.casemap.CaseViewModel
import com.google.android.material.button.MaterialButton

class MissionStoryFragment : Fragment() {

    private val caseViewModel: CaseViewModel by activityViewModels()
    private var caseIndex = 0
    private var uiInitialised = false  // prevent re-setup on Firestore re-emissions

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_mission_story, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        caseIndex = arguments?.getInt("caseIndex", 0) ?: 0

        caseViewModel.cases.observe(viewLifecycleOwner) { cases ->
            if (uiInitialised) return@observe
            val case = cases.getOrNull(caseIndex) ?: return@observe
            uiInitialised = true

            view.findViewById<TextView>(R.id.tvCaseTitle).text  = case.title
            view.findViewById<TextView>(R.id.tvDifficulty).text = case.difficulty
            view.findViewById<TextView>(R.id.tvCategory).text   = case.category
            view.findViewById<TextView>(R.id.tvStory).text      = case.story
            view.findViewById<TextView>(R.id.tvXpReward).text   = "+${case.xpReward}"
            view.findViewById<TextView>(R.id.tvCoinReward).text = "+${case.coinReward}"

            val color = when (case.difficulty) {
                "Easy"   -> requireContext().getColor(R.color.cyber_green)
                "Medium" -> requireContext().getColor(R.color.cyber_yellow)
                "Hard"   -> requireContext().getColor(R.color.cyber_red)
                else     -> requireContext().getColor(R.color.text_secondary)
            }
            view.findViewById<TextView>(R.id.tvDifficulty).setTextColor(color)
        }

        view.findViewById<MaterialButton>(R.id.btnBeginInvestigation).setOnClickListener {
            findNavController().navigate(R.id.action_story_to_clues, bundleOf("caseIndex" to caseIndex))
        }
    }
}
