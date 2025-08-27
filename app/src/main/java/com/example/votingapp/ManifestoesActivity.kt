package com.example.votingapp

import android.content.Intent
import android.os.Bundle
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class ManifestoesActivity : AppCompatActivity() {

    private lateinit var candidatesListView: ListView
    private lateinit var candidatesAdapter: CandidatesAdapter
    private val db = FirebaseFirestore.getInstance()
    private val candidatesList = mutableListOf<Candidate>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manifestoes)

        candidatesListView = findViewById(R.id.candidatesListView)

        // Fetch the list of candidates from Firestore
        fetchCandidates()

        // Set up the candidates adapter
        candidatesAdapter = CandidatesAdapter(this, candidatesList)
        candidatesListView.adapter = candidatesAdapter

        // Set the item click listener for selecting a candidate
        candidatesListView.setOnItemClickListener { _, _, position, _ ->
            val selectedCandidate = candidatesList[position]
            navigateToCandidateManifesto(selectedCandidate)
        }
    }

    private fun fetchCandidates() {
        db.collection("candidates")
            .get()
            .addOnSuccessListener { result ->
                for (document in result) {
                    val candidate = document.toObject(Candidate::class.java)
                    candidatesList.add(candidate)
                }
                candidatesAdapter.notifyDataSetChanged()
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Error getting candidates: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun navigateToCandidateManifesto(candidate: Candidate) {
        // Navigate to the manifesto details screen for the selected candidate
        val intent = Intent(this, CandidateManifestoActivity::class.java)
        intent.putExtra("candidate", candidate)  // Pass the selected candidate as extra
        startActivity(intent)
    }
}
