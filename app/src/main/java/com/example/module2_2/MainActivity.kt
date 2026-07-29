package project.data

import android.graphics.Color
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.utils.ColorTemplate
import org.json.JSONArray
import java.io.InputStream

class MainActivity : AppCompatActivity() {

    private lateinit var lineChart: LineChart
    private lateinit var barChart: BarChart
    private lateinit var pieChart: PieChart
    private lateinit var chartSpinner: Spinner
    private lateinit var dataSourceSpinner: Spinner
    private lateinit var btnRefresh: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)  // This should work after clean build

        initializeViews()
        setupSpinners()
        setupButtonListeners()

        // Load initial chart
        loadLocalData()
    }

    private fun initializeViews() {
        // IMPORTANT: Use the exact IDs from your XML file
        lineChart = findViewById(R.id.lineChart)
        barChart = findViewById(R.id.barChart)
        pieChart = findViewById(R.id.pieChart)
        chartSpinner = findViewById(R.id.chartSpinner)
        dataSourceSpinner = findViewById(R.id.dataSourceSpinner)
        btnRefresh = findViewById(R.id.btnRefresh)
    }

    private fun setupSpinners() {
        // Chart type spinner
        val chartTypes = arrayOf("Line Chart", "Bar Chart", "Pie Chart")
        val chartAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, chartTypes)
        chartAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        chartSpinner.adapter = chartAdapter

        // Data source spinner
        val dataSources = arrayOf("Local Data", "Sample API Data")
        val dataAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, dataSources)
        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dataSourceSpinner.adapter = dataAdapter
    }

    private fun setupButtonListeners() {
        btnRefresh.setOnClickListener {
            when (dataSourceSpinner.selectedItem.toString()) {
                "Local Data" -> loadLocalData()
                "Sample API Data" -> loadSampleAPIData()
            }
        }
    }

    private fun loadLocalData() {
        // Read data from local JSON file
        val json = loadJSONFromAsset("sales_data.json")
        val dataPoints = parseJSONData(json)

        updateChart(dataPoints)
    }

    private fun loadSampleAPIData() {
        // Simulated API data
        val sampleData = listOf(
            DataPoint("Jan", 15000f, Color.BLUE),
            DataPoint("Feb", 22000f, Color.GREEN),
            DataPoint("Mar", 18000f, Color.RED),
            DataPoint("Apr", 25000f, Color.YELLOW),
            DataPoint("May", 30000f, Color.CYAN),
            DataPoint("Jun", 28000f, Color.MAGENTA)
        )

        updateChart(sampleData)
    }

    private fun updateChart(dataPoints: List<DataPoint>) {
        val chartType = chartSpinner.selectedItem.toString()

        // Hide all charts first
        lineChart.visibility = android.view.View.GONE
        barChart.visibility = android.view.View.GONE
        pieChart.visibility = android.view.View.GONE

        when (chartType) {
            "Line Chart" -> showLineChart(dataPoints)
            "Bar Chart" -> showBarChart(dataPoints)
            "Pie Chart" -> showPieChart(dataPoints)
        }
    }

    private fun showLineChart(dataPoints: List<DataPoint>) {
        lineChart.visibility = android.view.View.VISIBLE

        val entries = ArrayList<Entry>()
        dataPoints.forEachIndexed { index, dataPoint ->
            entries.add(Entry(index.toFloat(), dataPoint.value))
        }

        val dataSet = LineDataSet(entries, "Sales Data")
        dataSet.color = Color.BLUE
        dataSet.valueTextColor = Color.BLACK
        dataSet.valueTextSize = 12f
        dataSet.setCircleColor(Color.BLUE)
        dataSet.lineWidth = 3f

        val lineData = LineData(dataSet)
        lineChart.data = lineData

        // Customize chart
        lineChart.description.text = "Monthly Sales Trend"
        lineChart.description.textSize = 16f
        lineChart.description.textColor = Color.BLACK

        val xAxis = lineChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val index = value.toInt()
                return if (index >= 0 && index < dataPoints.size) dataPoints[index].label else ""
            }
        }

        lineChart.animateXY(1000, 1000)
        lineChart.invalidate()
    }

    private fun showBarChart(dataPoints: List<DataPoint>) {
        barChart.visibility = android.view.View.VISIBLE

        val entries = ArrayList<BarEntry>()
        dataPoints.forEachIndexed { index, dataPoint ->
            entries.add(BarEntry(index.toFloat(), dataPoint.value))
        }

        val dataSet = BarDataSet(entries, "Sales Data")
        dataSet.colors = ColorTemplate.MATERIAL_COLORS.toList()
        dataSet.valueTextColor = Color.BLACK
        dataSet.valueTextSize = 12f

        val barData = BarData(dataSet)
        barChart.data = barData

        // Customize chart
        barChart.description.text = "Monthly Sales Comparison"
        barChart.description.textSize = 16f
        barChart.description.textColor = Color.BLACK

        val xAxis = barChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                val index = value.toInt()
                return if (index >= 0 && index < dataPoints.size) dataPoints[index].label else ""
            }
        }

        barChart.animateXY(1000, 1000)
        barChart.invalidate()
    }

    private fun showPieChart(dataPoints: List<DataPoint>) {
        pieChart.visibility = android.view.View.VISIBLE

        val entries = ArrayList<PieEntry>()
        dataPoints.forEach { dataPoint ->
            entries.add(PieEntry(dataPoint.value, dataPoint.label))
        }

        val dataSet = PieDataSet(entries, "Sales Distribution")
        dataSet.colors = ColorTemplate.COLORFUL_COLORS.toList()
        dataSet.valueTextColor = Color.BLACK
        dataSet.valueTextSize = 13f

        val pieData = PieData(dataSet)
        pieChart.data = pieData

        // Customize chart
        pieChart.description.text = "Sales Distribution by Month"
        pieChart.description.textSize = 16f
        pieChart.description.textColor = Color.BLACK
        pieChart.setEntryLabelColor(Color.BLACK)
        pieChart.setEntryLabelTextSize(12f)
        pieChart.centerText = "Total Sales\n${dataPoints.sumOf { it.value.toDouble() }.toInt()}"
        pieChart.setCenterTextSize(18f)

        pieChart.animateXY(1000, 1000)
        pieChart.invalidate()
    }

    private fun loadJSONFromAsset(filename: String): String? {
        return try {
            val inputStream: InputStream = assets.open(filename)
            inputStream.bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            e.printStackTrace()
            // Return sample data if file not found
            """
            [
                {"month": "January", "sales": 15000},
                {"month": "February", "sales": 22000},
                {"month": "March", "sales": 18000},
                {"month": "April", "sales": 25000},
                {"month": "May", "sales": 30000},
                {"month": "June", "sales": 28000}
            ]
            """.trimIndent()
        }
    }

    private fun parseJSONData(json: String?): List<DataPoint> {
        val dataPoints = mutableListOf<DataPoint>()

        if (!json.isNullOrEmpty()) {
            try {
                val jsonArray = JSONArray(json)
                val colors = arrayOf(Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW, Color.CYAN, Color.MAGENTA)

                for (i in 0 until jsonArray.length()) {
                    val jsonObject = jsonArray.getJSONObject(i)
                    val month = jsonObject.getString("month")
                    val sales = jsonObject.getDouble("sales").toFloat()
                    val color = colors[i % colors.size]

                    dataPoints.add(DataPoint(month, sales, color))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Return sample data if parsing fails
        if (dataPoints.isEmpty()) {
            dataPoints.addAll(listOf(
                DataPoint("Jan", 15000f, Color.RED),
                DataPoint("Feb", 22000f, Color.GREEN),
                DataPoint("Mar", 18000f, Color.BLUE),
                DataPoint("Apr", 25000f, Color.YELLOW),
                DataPoint("May", 30000f, Color.CYAN),
                DataPoint("Jun", 28000f, Color.MAGENTA)
            ))
        }

        return dataPoints
    }
}

data class DataPoint(val label: String, val value: Float, val color: Int = Color.BLUE)