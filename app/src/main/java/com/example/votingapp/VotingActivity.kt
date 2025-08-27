package com.example.votingapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class VotingActivity : AppCompatActivity() {

    private lateinit var candidateNameTextView: TextView
    private lateinit var voteButton: Button
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_voting)

        candidateNameTextView = findViewById(R.id.candidateNameTextView)
        voteButton = findViewById(R.id.voteButton)

        // Retrieve the Candidate object passed from ManifestoesActivity
        val candidate = intent.getSerializableExtra("candidate") as? Candidate
        if (candidate != null) {
            candidateNameTextView.text = "Vote for: ${candidate.name}"
        } else {
            Toast.makeText(this, "No candidate selected", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        voteButton.setOnClickListener {
            if (candidate != null) {
                // Proceed with voting logic
                castVote(candidate)
            }
        }
    }

    private fun castVote(candidate: Candidate) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
        if (userId == null) {
            Toast.makeText(this, "Please log in to vote", Toast.LENGTH_SHORT).show()
            return
        }

        // Save the vote to Firestore
        val voteData = hashMapOf(
            "voterId" to userId,
            "candidateId" to candidate.id,
            "candidateName" to candidate.name
        )

        // Check if the user has already voted
        db.collection("votes")
            .whereEqualTo("voterId", userId)
            .get()
            .addOnSuccessListener { documents ->
                if (documents.isEmpty) {
                    // Add vote to the "votes" collection
                    db.collection("votes").add(voteData)
                        .addOnSuccessListener {
                            updateVoteCount(candidate)
                        }
                        .addOnFailureListener { exception ->
                            Toast.makeText(
                                this,
                                "Error casting vote: ${exception.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                } else {
                    Toast.makeText(this, "You have already voted", Toast.LENGTH_SHORT).show()
                    navigateToPostVoteStatistics()
                }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Error checking voting status: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateVoteCount(candidate: Candidate) {
        val candidateRef = db.collection("voteCounts").document(candidate.name)

        candidateRef.get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    // Increment vote count if document exists
                    candidateRef.update("voteCount", FieldValue.increment(1))
                        .addOnSuccessListener {
                            Toast.makeText(
                                this,
                                "Vote successfully casted for ${candidate.name}",
                                Toast.LENGTH_SHORT
                            ).show()
                            navigateToPostVoteStatistics()
                        }
                        .addOnFailureListener { exception ->
                            Toast.makeText(
                                this,
                                "Error updating vote count: ${exception.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                } else {
                    // Create a new document with initial vote count
                    candidateRef.set(
                        mapOf(
                            "candidateId" to candidate.id,
                            "candidateName" to candidate.name,
                            "voteCount" to 1
                        )
                    ).addOnSuccessListener {
                        Toast.makeText(
                            this,
                            "Vote successfully casted for ${candidate.name}",
                            Toast.LENGTH_SHORT
                        ).show()
                        navigateToPostVoteStatistics()
                    }.addOnFailureListener { exception ->
                        Toast.makeText(
                            this,
                            "Error creating vote count record: ${exception.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .addOnFailureListener { exception ->
                Toast.makeText(
                    this,
                    "Error fetching candidate document: ${exception.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }

    private fun navigateToPostVoteStatistics() {
        val intent = Intent(this, PostVoteStatisticsActivity::class.java)
        startActivity(intent)
        finish() // Optionally close the VotingActivity
    }
}
