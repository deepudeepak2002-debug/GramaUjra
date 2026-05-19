package com.example.gramaurja

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var statusText: TextView
    private lateinit var statusIcon: TextView
    private lateinit var timeText: TextView
    private lateinit var zoneSpinner: Spinner
    private lateinit var cropSpinner: Spinner
    private lateinit var acreInput: EditText
    private lateinit var btnOn: Button
    private lateinit var btnOff: Button
    private lateinit var btnCalculate: Button
    private lateinit var timerResultText: TextView
    private lateinit var statusCard: CardView
    private lateinit var summaryText: TextView

    data class ZoneState(
        val status: String,
        val lastUpdated: Long,
        val reportedBy: String = "Community"
    )

    // Shared in-memory store (used by HistoryActivity too via companion)
    companion object {
        val zoneData = mutableMapOf<String, ZoneState>()
        val historyLog = mutableListOf<String>()
        val zones = arrayOf(
            "Zone A – North Village",
            "Zone B – South Village",
            "Zone C – West Fields",
            "Zone D – Main Transformer"
        )
    }

    private val handler = Handler(Looper.getMainLooper())
    private val freshnessRunnable = object : Runnable {
        override fun run() {
            updateFreshness()
            handler.postDelayed(this, 10_000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        toolbar = findViewById(R.id.toolbar)
        setSupportActionBar(toolbar)

        // Init mock data (15 min old OFF status for all zones)
        if (zoneData.isEmpty()) {
            zones.forEach {
                zoneData[it] = ZoneState("OFF", System.currentTimeMillis() - 900_000L)
            }
        }

        bindViews()
        setupSpinners()
        setupListeners()

        handler.post(freshnessRunnable)
    }

    private fun bindViews() {
        statusText      = findViewById(R.id.statusText)
        statusIcon      = findViewById(R.id.statusIcon)
        timeText        = findViewById(R.id.timeText)
        zoneSpinner     = findViewById(R.id.zoneSpinner)
        cropSpinner     = findViewById(R.id.cropSpinner)
        acreInput       = findViewById(R.id.acreInput)
        btnOn           = findViewById(R.id.btnOn)
        btnOff          = findViewById(R.id.btnOff)
        btnCalculate    = findViewById(R.id.btnCalculate)
        timerResultText = findViewById(R.id.timerResultText)
        statusCard      = findViewById(R.id.statusCard)
        summaryText     = findViewById(R.id.summaryText)
    }

    private fun setupSpinners() {
        val zoneAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, zones)
        zoneAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        zoneSpinner.adapter = zoneAdapter

        val crops = arrayOf(
            "Rice        (3.0 hrs/acre)",
            "Wheat       (1.5 hrs/acre)",
            "Sugar Cane  (4.0 hrs/acre)",
            "Cotton      (0.75 hrs/acre)",
            "Maize       (1.0 hrs/acre)",
            "Groundnut   (1.2 hrs/acre)"
        )
        val cropAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, crops)
        cropAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        cropSpinner.adapter = cropAdapter
    }

    private fun setupListeners() {
        btnOn.setOnClickListener { confirmAndUpdate("ON") }
        btnOff.setOnClickListener { confirmAndUpdate("OFF") }
        btnCalculate.setOnClickListener { calculatePumpTime() }

        zoneSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                loadZoneState(zones[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun confirmAndUpdate(status: String) {
        val zone = zoneSpinner.selectedItem.toString()
        AlertDialog.Builder(this)
            .setTitle("Confirm Report")
            .setMessage("Report power $status for\n$zone?")
            .setPositiveButton("Yes") { _, _ -> updateStatus(status) }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun loadZoneState(zoneName: String) {
        val state = zoneData[zoneName] ?: return
        displayStatus(state.status, state.lastUpdated)
        updateSummary()
    }

    private fun updateStatus(status: String) {
        val selectedZone = zoneSpinner.selectedItem.toString()
        val now = System.currentTimeMillis()
        zoneData[selectedZone] = ZoneState(status, now)

        val entry = "[${formatTime(now)}] $selectedZone → $status"
        historyLog.add(0, entry)
        if (historyLog.size > 50) historyLog.removeAt(historyLog.lastIndex)

        displayStatus(status, now)
        updateSummary()

        val msg = if (status == "ON") "⚡ Power reported ON for $selectedZone"
                  else "❌ Power reported OFF for $selectedZone"
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    private fun displayStatus(status: String, lastUpdated: Long) {
        if (status == "ON") {
            statusText.text = "POWER IS ON"
            statusIcon.text = "⚡"
            statusText.setTextColor(ContextCompat.getColor(this, R.color.power_on_green))
            statusCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.card_on_bg))
        } else {
            statusText.text = "POWER IS OFF"
            statusIcon.text = "🔴"
            statusText.setTextColor(ContextCompat.getColor(this, R.color.power_off_red))
            statusCard.setCardBackgroundColor(ContextCompat.getColor(this, R.color.card_off_bg))
        }
        updateFreshness()
    }

    private fun updateFreshness() {
        val zone = zoneSpinner.selectedItem?.toString() ?: return
        val lastUpdated = zoneData[zone]?.lastUpdated ?: return
        val diff = System.currentTimeMillis() - lastUpdated
        val sec = diff / 1000
        val min = sec / 60
        val hr  = min / 60
        timeText.text = when {
            sec < 30  -> "Updated: Just now"
            sec < 60  -> "Updated: ${sec}s ago"
            min < 60  -> "Updated: ${min}m ago"
            else      -> "Updated: ${hr}h ago"
        }
    }

    private fun updateSummary() {
        val onCount  = zoneData.values.count { it.status == "ON" }
        val offCount = zoneData.values.count { it.status == "OFF" }
        summaryText.text = "Network: $onCount zone(s) ON  •  $offCount zone(s) OFF"
    }

    private fun calculatePumpTime() {
        val acresStr = acreInput.text.toString().trim()
        if (acresStr.isEmpty()) {
            Toast.makeText(this, "Please enter land area in acres", Toast.LENGTH_SHORT).show()
            return
        }
        val acres = acresStr.toDoubleOrNull()
        if (acres == null || acres <= 0) {
            Toast.makeText(this, "Enter a valid positive number", Toast.LENGTH_SHORT).show()
            return
        }

        val crop = cropSpinner.selectedItem.toString()
        val hrsPerAcre = when {
            crop.contains("Rice")       -> 3.0
            crop.contains("Wheat")      -> 1.5
            crop.contains("Sugar")      -> 4.0
            crop.contains("Cotton")     -> 0.75
            crop.contains("Maize")      -> 1.0
            crop.contains("Groundnut")  -> 1.2
            else                        -> 1.0
        }

        val total  = hrsPerAcre * acres
        val hours  = total.toInt()
        val mins   = ((total - hours) * 60).toInt()
        val cropName = crop.substringBefore("(").trim()

        timerResultText.text =
            "🌾 $cropName  |  %.1f acres\n⏱ Estimated pump time: ${hours}h ${mins}m".format(acres)
        timerResultText.setTextColor(ContextCompat.getColor(this, R.color.black))
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_schedule -> {
                startActivity(Intent(this, ScheduleActivity::class.java))
                true
            }
            R.id.action_history -> {
                startActivity(Intent(this, HistoryActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onResume() {
        super.onResume()
        updateSummary()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(freshnessRunnable)
    }

    private fun formatTime(ms: Long): String {
        val cal = java.util.Calendar.getInstance().apply { timeInMillis = ms }
        return "%02d:%02d".format(cal.get(java.util.Calendar.HOUR_OF_DAY),
                                  cal.get(java.util.Calendar.MINUTE))
    }
}
