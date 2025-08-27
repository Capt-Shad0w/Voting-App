package com.example.votingapp

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class PostVoteStatisticsActivity : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()
    private lateinit var statisticsTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_post_vote_statistics)

        statisticsTextView = findViewById(R.id.statisticsTextView)

        // Fetch vote count data
        fetchVoteStatistics()
    }

    private fun fetchVoteStatistics() {
        db.collection("voteCounts")
            .get()
            .addOnSuccessListener { snapshot ->
                val statisticsBuilder = StringBuilder()
                for (document in snapshot) {
                    val candidateName = document.getString("candidateName")
                    val voteCount = document.getLong("voteCount") ?: 0
                    statisticsBuilder.append("$candidateName: $voteCount votes\n")
                }
                statisticsTextView.text = statisticsBuilder.toString()
            }
            .addOnFailureListener { exception ->
                Toast.makeText(this, "Error fetching vote statistics: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
