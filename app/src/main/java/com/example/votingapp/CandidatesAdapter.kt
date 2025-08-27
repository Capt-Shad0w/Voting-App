package com.example.votingapp

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class CandidatesAdapter(private val context: Context, private val candidatesList: List<Candidate>) : BaseAdapter() {

    override fun getCount(): Int {
        return candidatesList.size
    }

    override fun getItem(position: Int): Any {
        return candidatesList[position]
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View = convertView ?: LayoutInflater.from(context).inflate(android.R.layout.simple_list_item_1, parent, false)
        val candidate = getItem(position) as Candidate

        val textView = view.findViewById<TextView>(android.R.id.text1)
        textView.text = candidate.name  // Display candidate name in the list


        textView.setTextColor(Color.parseColor("#000000"))

        return view
    }
}
