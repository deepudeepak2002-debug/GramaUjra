package com.example.gramaurja

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

class ScheduleActivity : AppCompatActivity() {

    private val schedules = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_schedule)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        val zoneSpinner   = findViewById<Spinner>(R.id.schedZoneSpinner)
        val daySpinner    = findViewById<Spinner>(R.id.schedDaySpinner)
        val timeSpinner   = findViewById<Spinner>(R.id.schedTimeSpinner)
        val durationInput = findViewById<EditText>(R.id.schedDurationInput)
        val btnAdd        = findViewById<Button>(R.id.btnAddSchedule)
        val listView      = findViewById<ListView>(R.id.scheduleListView)
        val emptyText     = findViewById<TextView>(R.id.emptyScheduleText)

        // Zone spinner
        val zoneAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, MainActivity.zones)
        zoneAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        zoneSpinner.adapter = zoneAdapter

        // Day spinner
        val days = arrayOf("Monday","Tuesday","Wednesday","Thursday","Friday","Saturday","Sunday","Daily")
        val dayAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, days)
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        daySpinner.adapter = dayAdapter

        // Time spinner
        val times = (0..23).map { h -> "%02d:00".format(h) }.toTypedArray()
        val timeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, times)
        timeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        timeSpinner.adapter = timeAdapter

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, schedules)
        listView.adapter = adapter

        fun refreshEmpty() {
            emptyText.visibility = if (schedules.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }
        refreshEmpty()

        btnAdd.setOnClickListener {
            val dur = durationInput.text.toString().trim()
            if (dur.isEmpty()) {
                Toast.makeText(this, "Enter duration in hours", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val hrs = dur.toDoubleOrNull()
            if (hrs == null || hrs <= 0) {
                Toast.makeText(this, "Enter a valid positive number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val entry = "⏰ ${daySpinner.selectedItem}  ${timeSpinner.selectedItem}  |  " +
                        "${zoneSpinner.selectedItem}  (${hrs}h)"
            schedules.add(0, entry)
            adapter.notifyDataSetChanged()
            durationInput.setText("")
            refreshEmpty()
            Toast.makeText(this, "Schedule added!", Toast.LENGTH_SHORT).show()
        }

        listView.setOnItemLongClickListener { _, _, pos, _ ->
            schedules.removeAt(pos)
            adapter.notifyDataSetChanged()
            refreshEmpty()
            Toast.makeText(this, "Schedule removed", Toast.LENGTH_SHORT).show()
            true
        }
    }
}
