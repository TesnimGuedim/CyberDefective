package com.cyberdetective.app.ui.mission

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.cyberdetective.app.R
import com.cyberdetective.app.data.model.Clue
import com.cyberdetective.app.data.model.CyraMessages
import com.cyberdetective.app.ui.casemap.CaseViewModel
import com.google.android.material.button.MaterialButton

class MissionCluesFragment : Fragment() {

    private val caseViewModel: CaseViewModel by activityViewModels()
    private var caseIndex = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_mission_clues, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        caseIndex = arguments?.getInt("caseIndex", 0) ?: 0

        val vpClues      = view.findViewById<ViewPager2>(R.id.vpClues)
        val tvClueCount  = view.findViewById<TextView>(R.id.tvClueCount)
        val llIndicators = view.findViewById<LinearLayout>(R.id.llIndicators)
        val btnHint      = view.findViewById<MaterialButton>(R.id.btnHint)
        val btnContinue  = view.findViewById<MaterialButton>(R.id.btnContinue)

        caseViewModel.cases.observe(viewLifecycleOwner) { cases ->
            val case = cases.getOrNull(caseIndex) ?: return@observe

            tvClueCount.text = "${case.clues.size} clues to examine"
            vpClues.adapter  = ClueAdapter(case.clues)

            setupIndicators(llIndicators, case.clues.size, 0)
            vpClues.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    setupIndicators(llIndicators, case.clues.size, position)
                }
            })

            btnHint.setOnClickListener {
                Toast.makeText(requireContext(), CyraMessages.getRandomHint(case.category), Toast.LENGTH_LONG).show()
            }
        }

        btnContinue.setOnClickListener {
            findNavController().navigate(R.id.action_clues_to_questions, bundleOf("caseIndex" to caseIndex))
        }
    }

    private fun setupIndicators(container: LinearLayout, count: Int, active: Int) {
        container.removeAllViews()
        for (i in 0 until count) {
            val dot = View(requireContext()).apply {
                layoutParams = LinearLayout.LayoutParams(if (i == active) 24 else 8, 8).apply {
                    marginStart = 4; marginEnd = 4
                }
                setBackgroundColor(
                    if (i == active) requireContext().getColor(R.color.cyber_green)
                    else requireContext().getColor(R.color.cyber_bg_card_light)
                )
            }
            container.addView(dot)
        }
    }
}

class ClueAdapter(private val clues: List<Clue>) : RecyclerView.Adapter<ClueAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvClueType:    TextView = view.findViewById(R.id.tvClueType)
        val tvClueTitle:   TextView = view.findViewById(R.id.tvClueTitle)
        val tvClueContent: TextView = view.findViewById(R.id.tvClueContent)
        val tvSender:      TextView = view.findViewById(R.id.tvSender)
        val tvTimestamp:   TextView = view.findViewById(R.id.tvTimestamp)
        val llSenderInfo:  View     = view.findViewById(R.id.llSenderInfo)
        val llSuspicious:  View     = view.findViewById(R.id.llSuspicious)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_clue_page, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val clue = clues[position]
        holder.tvClueTitle.text   = clue.title
        holder.tvClueContent.text = clue.content
        holder.tvClueType.text = when (clue.type) {
            "email"      -> "📧 Email Evidence"
            "chat"       -> "💬 Chat Log"
            "screenshot" -> "📸 Screenshot"
            else         -> "📝 Report"
        }
        if (clue.sender.isNotEmpty()) {
            holder.llSenderInfo.visibility = View.VISIBLE
            holder.tvSender.text    = clue.sender
            holder.tvTimestamp.text = clue.timestamp
        } else {
            holder.llSenderInfo.visibility = View.GONE
        }
        holder.llSuspicious.visibility = if (clue.isSuspicious) View.VISIBLE else View.GONE
    }

    override fun getItemCount() = clues.size
}
