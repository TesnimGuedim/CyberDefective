package com.cyberdetective.app.ui.cyra

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import com.cyberdetective.app.R
import com.cyberdetective.app.data.model.CyraMessages
import com.cyberdetective.app.data.model.CyraQA
import com.cyberdetective.app.data.repository.CyraRepository
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.UUID

class CyraDialogFragment : BottomSheetDialogFragment() {

    private var currentCategory: String = "Phishing"
    private var isTeacher: Boolean = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.dialog_cyra, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvMessage        = view.findViewById<TextView>(R.id.tvCyraMessage)
        val btnClose         = view.findViewById<ImageButton>(R.id.btnCloseCyra)
        val btnGetHint       = view.findViewById<LinearLayout>(R.id.btnGetHint)
        val btnGetTip        = view.findViewById<LinearLayout>(R.id.btnGetTip)
        val btnEncouragement = view.findViewById<LinearLayout>(R.id.btnEncouragement)
        val etQuestion       = view.findViewById<EditText>(R.id.etCyraQuestion)
        val btnAsk           = view.findViewById<MaterialButton>(R.id.btnAskCyra)
        val btnAddQA         = view.findViewById<LinearLayout>(R.id.btnTeacherAddQA)
        val layoutAddQA      = view.findViewById<View>(R.id.layoutTeacherAddQA)
        val etNewQuestion    = view.findViewById<EditText>(R.id.etNewQuestion)
        val etNewAnswer      = view.findViewById<EditText>(R.id.etNewAnswer)
        val etNewKeywords    = view.findViewById<EditText>(R.id.etNewKeywords)
        val btnSaveQA        = view.findViewById<MaterialButton>(R.id.btnSaveQA)
        val btnCancelQA      = view.findViewById<MaterialButton>(R.id.btnCancelQA)

        tvMessage.text = CyraMessages.getRandomWelcome()

        // Check if user is a teacher to show add-QA panel
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid != null) {
            FirebaseFirestore.getInstance().collection("users").document(uid).get()
                .addOnSuccessListener { doc ->
                    isTeacher = doc.getBoolean("isTeacher") ?: false
                    if (isTeacher) btnAddQA.visibility = View.VISIBLE
                }
        }

        btnClose.setOnClickListener { dismiss() }

        // Quick-action buttons
        btnGetHint.setOnClickListener {
            tvMessage.text = CyraMessages.getRandomHint(currentCategory)
            animateMessage(tvMessage)
        }
        btnGetTip.setOnClickListener {
            tvMessage.text = CyraMessages.getRandomTip()
            animateMessage(tvMessage)
        }
        btnEncouragement.setOnClickListener {
            tvMessage.text = CyraMessages.getRandomEncouragement()
            animateMessage(tvMessage)
        }

        // ── Real Q&A search via rule-based + ML engine ────────────────────
        val askQuestion: () -> Unit = {
            val query = etQuestion.text.toString().trim()
            if (query.isNotEmpty()) {
                tvMessage.text = "Searching knowledge base…"
                animateMessage(tvMessage)
                CyraRepository.search(query) { result ->
                    activity?.runOnUiThread {
                        if (result != null) {
                            tvMessage.text = "${result.question}\n\n${result.answer}"
                        } else {
                            tvMessage.text = "I don't have a specific answer for that yet. " +
                                "Try rephrasing, or ask your teacher to add it to my knowledge base!\n\n" +
                                "Meanwhile, here's a tip:\n${CyraMessages.getRandomHint(currentCategory)}"
                        }
                        animateMessage(tvMessage)
                    }
                }
                etQuestion.text.clear()
            }
        }

        btnAsk.setOnClickListener { askQuestion() }
        etQuestion.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) { askQuestion(); true } else false
        }

        // ── Teacher: Add Q&A to dataset ──────────────────────────────────
        btnAddQA.setOnClickListener {
            layoutAddQA.visibility = View.VISIBLE
            btnAddQA.visibility    = View.GONE
        }
        btnCancelQA.setOnClickListener {
            layoutAddQA.visibility = View.GONE
            btnAddQA.visibility    = View.VISIBLE
        }
        btnSaveQA.setOnClickListener {
            val question = etNewQuestion.text.toString().trim()
            val answer   = etNewAnswer.text.toString().trim()
            val keywords = etNewKeywords.text.toString()
                .split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }

            if (question.isEmpty() || answer.isEmpty() || keywords.isEmpty()) {
                tvMessage.text = "Please fill in question, answer, and at least one keyword."
                return@setOnClickListener
            }

            val uid2 = FirebaseAuth.getInstance().currentUser?.uid ?: ""
            val qa = CyraQA(
                id       = UUID.randomUUID().toString(),
                question = question,
                answer   = answer,
                keywords = keywords,
                category = currentCategory,
                addedBy  = uid2
            )
            CyraRepository.addQA(qa,
                onSuccess = {
                    activity?.runOnUiThread {
                        tvMessage.text     = "Question added to knowledge base! Students can now ask me about it."
                        layoutAddQA.visibility = View.GONE
                        btnAddQA.visibility    = View.VISIBLE
                        etNewQuestion.text.clear()
                        etNewAnswer.text.clear()
                        etNewKeywords.text.clear()
                        animateMessage(tvMessage)
                    }
                },
                onError = {
                    activity?.runOnUiThread {
                        tvMessage.text = "Failed to save. Check your connection."
                    }
                }
            )
        }
    }

    private fun animateMessage(view: View) {
        view.alpha = 0f
        view.animate().alpha(1f).setDuration(350).start()
    }

    fun setCategory(category: String) { currentCategory = category }

    override fun getTheme(): Int = R.style.Theme_MyApplicationpfe

    companion object {
        fun newInstance(category: String = "Phishing") = CyraDialogFragment().apply {
            currentCategory = category
        }
    }
}
