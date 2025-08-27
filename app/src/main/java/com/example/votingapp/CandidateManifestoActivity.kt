package com.example.votingapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class CandidateManifestoActivity : AppCompatActivity() {

    private lateinit var candidateNameTextView: TextView
    private lateinit var candidateManifestoTextView: TextView
    private lateinit var voteButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_candidate_manifesto)

        candidateNameTextView = findViewById(R.id.candidateNameTextView)
        candidateManifestoTextView = findViewById(R.id.candidateManifestoTextView)
        voteButton = findViewById(R.id.voteButton)

        // Retrieve the passed candidate data
        val candidate = intent.getSerializableExtra("candidate") as? Candidate

        if (candidate != null) {
            candidateNameTextView.text = candidate.name
            candidateManifestoTextView.text = candidate.manifesto
        }

        // Set up the Vote button click listener
        voteButton.setOnClickListener {
            navigateToVotingScreen(candidate)
        }
    }

    private fun navigateToVotingScreen(candidate: Candidate?) {
        // Navigate to the voting screen, passing the candidate ID and name for the voting process
        val intent = Intent(this, VotingActivity::class.java)
        intent.putExtra("candidate", candidate)  // Pass the selected candidate data
        startActivity(intent)
    }
}
