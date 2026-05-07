package com.cyberdetective.app.ui.teacher

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.cyberdetective.app.R
import com.cyberdetective.app.data.model.CyraQA
import com.cyberdetective.app.data.repository.CyraRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import java.util.UUID

/**
 * Lets the teacher view all Q&A pairs in the Cyra dataset,
 * and add new ones directly from this screen.
 */
class TeacherCyraFragment : Fragment() {

    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: CyraQAAdapter
    private var listener: ListenerRegistration? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_teacher_cyra, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = FirebaseFirestore.getInstance()

        val rv      = view.findViewById<RecyclerView>(R.id.rvCyraQA)
        val etQ     = view.findViewById<EditText>(R.id.etCyraQuestion)
        val etA     = view.findViewById<EditText>(R.id.etCyraAnswer)
        val etKw    = view.findViewById<EditText>(R.id.etCyraKeywords)
        val etCat   = view.findViewById<EditText>(R.id.etCyraCategory)
        val btnSave = view.findViewById<MaterialButton>(R.id.btnSaveCyraQA)

        rv.layoutManager = LinearLayoutManager(context)
        adapter = CyraQAAdapter { qa ->
            // delete
            db.collection("cyra_qa").document(qa.id).delete()
        }
        rv.adapter = adapter

        // Real-time list
        listener = db.collection("cyra_qa").orderBy("category")
            .addSnapshotListener { snapshot, _ ->
                adapter.submitList(snapshot?.toObjects(CyraQA::class.java) ?: emptyList())
            }

        btnSave.setOnClickListener {
            val question = etQ.text.toString().trim()
            val answer   = etA.text.toString().trim()
            val keywords = etKw.text.toString().split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
            val category = etCat.text.toString().trim().ifEmpty { "General" }

            if (question.isEmpty() || answer.isEmpty() || keywords.isEmpty()) {
                Toast.makeText(context, "Question, answer and keywords are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val qa = CyraQA(
                id       = UUID.randomUUID().toString(),
                question = question,
                answer   = answer,
                keywords = keywords,
                category = category,
                addedBy  = "teacher"
            )

            CyraRepository.addQA(qa,
                onSuccess = {
                    Toast.makeText(context, "✅ Q&A added to Cyra's knowledge!", Toast.LENGTH_SHORT).show()
                    etQ.text.clear(); etA.text.clear(); etKw.text.clear(); etCat.text.clear()
                },
                onError = { e ->
                    // Permission denied usually means the account's isTeacher flag
                    // was not saved correctly — saving succeeded via Auth but Firestore
                    // doesn't see isTeacher=true yet. Prompt the user to sign out & back in.
                    val msg = if (e.message?.contains("PERMISSION_DENIED") == true ||
                                  e.message?.contains("permission") == true) {
                        "Access denied — please sign out and sign back in to refresh your account."
                    } else {
                        "Could not save: ${e.message}"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        listener?.remove()
    }
}

class CyraQAAdapter(private val onDelete: (CyraQA) -> Unit) :
    RecyclerView.Adapter<CyraQAAdapter.ViewHolder>() {

    private var items = listOf<CyraQA>()
    fun submitList(list: List<CyraQA>) { items = list; notifyDataSetChanged() }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cyra_qa, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val qa = items[position]
        holder.tvQuestion.text  = "Q: ${qa.question}"
        holder.tvAnswer.text    = "A: ${qa.answer}"
        holder.tvKeywords.text  = "Keywords: ${qa.keywords.joinToString(", ")}"
        holder.tvCategory.text  = qa.category
        holder.btnDelete.setOnClickListener { onDelete(qa) }
    }

    override fun getItemCount() = items.size

    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val tvQuestion  = v.findViewById<TextView>(R.id.tvCyraQuestion)
        val tvAnswer    = v.findViewById<TextView>(R.id.tvCyraAnswer)
        val tvKeywords  = v.findViewById<TextView>(R.id.tvCyraKeywords)
        val tvCategory  = v.findViewById<TextView>(R.id.tvCyraCategory)
        val btnDelete   = v.findViewById<View>(R.id.btnDeleteQA)
    }
}
