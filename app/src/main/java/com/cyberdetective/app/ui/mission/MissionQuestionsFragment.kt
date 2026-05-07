package com.cyberdetective.app.ui.mission

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.cyberdetective.app.R
import com.cyberdetective.app.data.model.Case
import com.cyberdetective.app.data.model.Question
import com.cyberdetective.app.ui.casemap.CaseViewModel
import com.google.android.material.button.MaterialButton

class MissionQuestionsFragment : Fragment() {

    private val caseViewModel: CaseViewModel by activityViewModels()

    private var caseIndex       = 0
    private var currentQuestion = 0
    private var correctAnswers  = 0
    private var selectedAnswer  = -1
    private var answered        = false
    private var questions       = listOf<Question>()
    private var currentCase: Case? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_mission_questions, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        caseIndex = arguments?.getInt("caseIndex", 0) ?: 0

        caseViewModel.cases.observe(viewLifecycleOwner) { cases ->
            if (currentCase != null) return@observe   // already initialised
            val case = cases.getOrNull(caseIndex) ?: return@observe
            currentCase = case
            questions   = case.questions
            displayQuestion(view)
        }

        view.findViewById<MaterialButton>(R.id.btnNext).setOnClickListener {
            if (!answered) {
                submitAnswer(view)
            } else {
                currentQuestion++
                if (currentQuestion < questions.size) {
                    selectedAnswer = -1
                    answered       = false
                    displayQuestion(view)
                } else {
                    findNavController().navigate(
                        R.id.action_questions_to_result,
                        bundleOf(
                            "caseIndex"      to caseIndex,
                            "correctAnswers" to correctAnswers,
                            "totalQuestions" to questions.size
                        )
                    )
                }
            }
        }
    }

    private fun displayQuestion(view: View) {
        val question = questions[currentQuestion]

        view.findViewById<TextView>(R.id.tvQuestionProgress).text =
            "Question ${currentQuestion + 1} of ${questions.size}"
        view.findViewById<TextView>(R.id.tvScore).text    = "$correctAnswers/${currentQuestion}"
        view.findViewById<TextView>(R.id.tvQuestion).text = question.text

        val progress = ((currentQuestion + 1).toFloat() / questions.size * 100).toInt()
        view.findViewById<ProgressBar>(R.id.progressQuestion).progress = progress

        val llOptions = view.findViewById<LinearLayout>(R.id.llOptions)
        llOptions.removeAllViews()

        val btnNext = view.findViewById<MaterialButton>(R.id.btnNext)
        btnNext.text      = getString(R.string.submit_answer)
        btnNext.isEnabled = false
        btnNext.alpha     = 0.5f

        view.findViewById<LinearLayout>(R.id.llExplanation).visibility = View.GONE

        for (i in question.options.indices) {
            llOptions.addView(createOptionView(question.options[i], i, llOptions, btnNext))
        }
    }

    private fun createOptionView(text: String, index: Int, container: LinearLayout, btnNext: MaterialButton): View {
        return TextView(requireContext()).apply {
            this.text = "${('A' + index)}.  $text"
            textSize  = 15f
            setTextColor(requireContext().getColor(R.color.text_primary))
            setPadding(48, 40, 48, 40)
            setBackgroundResource(R.drawable.bg_option_default)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 12 }

            setOnClickListener {
                if (!answered) {
                    selectedAnswer = index
                    for (j in 0 until container.childCount)
                        container.getChildAt(j).setBackgroundResource(R.drawable.bg_option_default)
                    setBackgroundResource(R.drawable.bg_option_selected)
                    btnNext.isEnabled = true
                    btnNext.alpha     = 1.0f
                }
            }
        }
    }

    private fun submitAnswer(view: View) {
        if (selectedAnswer < 0) return
        answered = true
        val question  = questions[currentQuestion]
        val isCorrect = selectedAnswer == question.correctAnswer
        if (isCorrect) correctAnswers++

        val llOptions = view.findViewById<LinearLayout>(R.id.llOptions)
        for (i in 0 until llOptions.childCount) {
            val child = llOptions.getChildAt(i)
            when {
                i == question.correctAnswer           -> child.setBackgroundResource(R.drawable.bg_correct_answer)
                i == selectedAnswer && !isCorrect     -> child.setBackgroundResource(R.drawable.bg_wrong_answer)
                else                                  -> child.setBackgroundResource(R.drawable.bg_option_default)
            }
            child.isClickable = false
        }

        view.findViewById<LinearLayout>(R.id.llExplanation).visibility = View.VISIBLE
        view.findViewById<TextView>(R.id.tvExplanation).text           = question.explanation
        view.findViewById<TextView>(R.id.tvScore).text = "$correctAnswers/${currentQuestion + 1}"

        val btnNext = view.findViewById<MaterialButton>(R.id.btnNext)
        btnNext.text = if (currentQuestion < questions.size - 1) getString(R.string.next_question)
                       else getString(R.string.view_results)
    }
}
