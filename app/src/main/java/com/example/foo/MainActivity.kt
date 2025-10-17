package com.example.foo

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.foo.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        val sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)

        val countries = listOf("Egypt", "USA", "France")

        val adapter = ArrayAdapter(this, R.layout.spinner_item, countries)
        adapter.setDropDownViewResource(R.layout.spinner_item)
        binding.spinnerCountry.adapter = adapter

        val savedCountry = sharedPref.getString("country", "None")
        binding.selectedcountryTv.text = "Selected Country: $savedCountry"

        binding.spinnerCountry.setSelection(countries.indexOf(savedCountry).takeIf { it >= 0 } ?: 0)
        binding.spinnerCountry.setOnItemSelectedListener { _, _, position, _ ->
            val selectedCountry = countries[position]
            saveCountry(selectedCountry, sharedPref)
        }

        binding.logoutBtn.setOnClickListener {
            auth.signOut()
            sharedPref.edit().clear().apply()
            Toast.makeText(this, "Logged out successfully!", Toast.LENGTH_SHORT).show()
            binding.selectedcountryTv.text = "Selected Country: None"
            finish()
        }
    }

    private fun saveCountry(country: String, prefs: android.content.SharedPreferences) {
        prefs.edit().putString("country", country).apply()
        binding.selectedcountryTv.text = "Selected Country: $country"
        Toast.makeText(this, "Country set to $country", Toast.LENGTH_SHORT).show()
    }

    private fun android.widget.Spinner.setOnItemSelectedListener(listener: (parent: android.widget.AdapterView<*>, view: android.view.View?, position: Int, id: Long) -> Unit) {
        this.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                listener(parent, view, position, id)
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>) {}
        }
    }
}
