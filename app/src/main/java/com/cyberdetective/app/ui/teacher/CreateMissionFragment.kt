package com.cyberdetective.app.ui.teacher

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.cyberdetective.app.R
import com.cyberdetective.app.data.model.Case
import com.cyberdetective.app.data.model.Clue
import com.cyberdetective.app.data.model.Question
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.UUID

class CreateMissionFragment : Fragment() {
    private lateinit var db: FirebaseFirestore
    private lateinit var layoutClues: LinearLayout
    private lateinit var layoutQuestions: LinearLayout
    private var caseId: String? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_create_mission, container, false)
        db = FirebaseFirestore.getInstance()
        
        caseId = arguments?.getString("caseId")
        
        layoutClues = view.findViewById(R.id.layoutClues)
        layoutQuestions = view.findViewById(R.id.layoutQuestions)
        
        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val etDescription = view.findViewById<EditText>(R.id.etDescription)
        val etStory = view.findViewById<EditText>(R.id.etStory)
        val etDifficulty = view.findViewById<EditText>(R.id.etDifficulty)
        val etCategory = view.findViewById<EditText>(R.id.etCategory)
        val etXpReward = view.findViewById<EditText>(R.id.etXpReward)
        val etCoinReward = view.findViewById<EditText>(R.id.etCoinReward)

        view.findViewById<View>(R.id.btnAddClue).setOnClickListener { addClueView() }
        view.findViewById<View>(R.id.btnAddQuestion).setOnClickListener { addQuestionView() }
        
        view.findViewById<View>(R.id.btnPublish).setOnClickListener {
            val title = etTitle.text.toString()
            val story = etStory.text.toString()
            
            if (title.isEmpty() || story.isEmpty()) {
                Toast.makeText(context, "Please fill title and story", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val clues = mutableListOf<Clue>()
            for (i in 0 until layoutClues.childCount) {
                val clueView = layoutClues.getChildAt(i)
                val cTitle = clueView.findViewById<EditText>(R.id.etClueTitle).text.toString()
                val cContent = clueView.findViewById<EditText>(R.id.etClueContent).text.toString()
                clues.add(Clue(id = UUID.randomUUID().toString(), title = cTitle, content = cContent))
            }

            val questions = mutableListOf<Question>()
            for (i in 0 until layoutQuestions.childCount) {
                val qView = layoutQuestions.getChildAt(i)
                val qText = qView.findViewById<EditText>(R.id.etQuestion).text.toString()
                val opt1 = qView.findViewById<EditText>(R.id.etCorrectAnswer).text.toString() // correct
                val opt2 = qView.findViewById<EditText>(R.id.etOption2).text.toString()
                val opt3 = qView.findViewById<EditText>(R.id.etOption3).text.toString()
                val opt4 = qView.findViewById<EditText>(R.id.etOption4).text.toString()
                val qExpl = qView.findViewById<EditText>(R.id.etExplanation).text.toString()
                // FIX: correct answer is always index 0; teacher enters it first
                questions.add(Question(
                    id = UUID.randomUUID().toString(),
                    text = qText,
                    options = listOf(opt1, opt2, opt3, opt4).filter { it.isNotEmpty() },
                    correctAnswer = 0,
                    explanation = qExpl
                ))
            }

            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
            val id = caseId ?: UUID.randomUUID().toString()

            // Get current max orderIndex so this case appears last
            db.collection("cases").orderBy("orderIndex",
                com.google.firebase.firestore.Query.Direction.DESCENDING).limit(1).get()
                .addOnSuccessListener { snapshot ->
                    val maxOrder = snapshot.documents.firstOrNull()?.getLong("orderIndex")?.toInt() ?: -1
                    val newOrder = if (caseId != null) maxOrder else maxOrder + 1

                    val newCase = Case(
                        id = id,
                        title = title,
                        description = etDescription.text.toString().trim(),
                        story = story,
                        difficulty = etDifficulty.text.toString().trim().ifEmpty { "Easy" },
                        category = etCategory.text.toString().trim().ifEmpty { "General" },
                        xpReward = etXpReward.text.toString().toIntOrNull() ?: 50,
                        coinReward = etCoinReward.text.toString().toIntOrNull() ?: 10,
                        clues = clues,
                        questions = questions,
                        createdBy = uid,
                        orderIndex = newOrder
                    )

                    db.collection("cases").document(id).set(newCase).addOnSuccessListener {
                        Toast.makeText(context, "✅ Mission Published!", Toast.LENGTH_SHORT).show()
                        activity?.onBackPressed()
                    }.addOnFailureListener { e ->
                        val msg = if (e.message?.contains("PERMISSION_DENIED") == true ||
                                      e.message?.contains("permission") == true) {
                            "Access denied — please sign out and sign back in to refresh your account."
                        } else {
                            "Failed to save mission: ${e.message}"
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                    }
                }
                .addOnFailureListener { e ->
                    val msg = if (e.message?.contains("PERMISSION_DENIED") == true ||
                                  e.message?.contains("permission") == true) {
                        "Access denied — please sign out and sign back in."
                    } else {
                        "Failed to save mission: ${e.message}"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
        }

        if (caseId != null) {
            loadCase(caseId!!)
        }

        return view
    }

    private fun addClueView(clue: Clue? = null) {
        val view = LayoutInflater.from(context).inflate(R.layout.item_teacher_clue_input, layoutClues, false)
        if (clue != null) {
            view.findViewById<EditText>(R.id.etClueTitle).setText(clue.title)
            view.findViewById<EditText>(R.id.etClueContent).setText(clue.content)
        }
        view.findViewById<View>(R.id.btnRemoveClue).setOnClickListener { layoutClues.removeView(view) }
        layoutClues.addView(view)
    }

    private fun addQuestionView(question: Question? = null) {
        val view = LayoutInflater.from(context).inflate(R.layout.item_teacher_question_input, layoutQuestions, false)
        if (question != null) {
            view.findViewById<EditText>(R.id.etQuestion).setText(question.text)
            view.findViewById<EditText>(R.id.etCorrectAnswer).setText(question.options.getOrNull(0) ?: "")
            view.findViewById<EditText>(R.id.etOption2).setText(question.options.getOrNull(1) ?: "")
            view.findViewById<EditText>(R.id.etOption3).setText(question.options.getOrNull(2) ?: "")
            view.findViewById<EditText>(R.id.etOption4).setText(question.options.getOrNull(3) ?: "")
            view.findViewById<EditText>(R.id.etExplanation).setText(question.explanation)
        }
        view.findViewById<View>(R.id.btnRemoveQuestion).setOnClickListener { layoutQuestions.removeView(view) }
        layoutQuestions.addView(view)
    }

    private fun loadCase(id: String) {
        db.collection("cases").document(id).get().addOnSuccessListener { doc ->
            val case = doc.toObject(Case::class.java) ?: return@addOnSuccessListener
            view?.findViewById<EditText>(R.id.etTitle)?.setText(case.title)
            view?.findViewById<EditText>(R.id.etDescription)?.setText(case.description)
            view?.findViewById<EditText>(R.id.etStory)?.setText(case.story)
            view?.findViewById<EditText>(R.id.etDifficulty)?.setText(case.difficulty)
            view?.findViewById<EditText>(R.id.etCategory)?.setText(case.category)
            view?.findViewById<EditText>(R.id.etXpReward)?.setText(case.xpReward.toString())
            view?.findViewById<EditText>(R.id.etCoinReward)?.setText(case.coinReward.toString())

            case.clues.forEach { addClueView(it) }
            case.questions.forEach { addQuestionView(it) }
        }
    }
}
