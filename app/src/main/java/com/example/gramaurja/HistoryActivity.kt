package com.example.gramaurja

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

class HistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        val listView  = findViewById<ListView>(R.id.historyListView)
        val emptyText = findViewById<TextView>(R.id.emptyHistoryText)
        val btnClear  = findViewById<Button>(R.id.btnClearHistory)

        val log = MainActivity.historyLog

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, log)
        listView.adapter = adapter

        emptyText.visibility = if (log.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE

        btnClear.setOnClickListener {
            log.clear()
            adapter.notifyDataSetChanged()
            emptyText.visibility = android.view.View.VISIBLE
            Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show()
        }
    }
}
