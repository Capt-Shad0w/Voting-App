package com.example.votingapp

import java.io.Serializable

data class Candidate(
    val id: String = "",
    val name: String = "",
    val manifesto: String = ""
) : Serializable
