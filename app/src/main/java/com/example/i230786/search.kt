package com.example.i230786

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import org.json.JSONArray

class search : AppCompatActivity() {

    private lateinit var recycler: RecyclerView
    private lateinit var adapter: UserAdapter
    private val list = ArrayList<User>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search)

        val searchBar = findViewById<EditText>(R.id.searchbar)
        val cancel = findViewById<TextView>(R.id.clearbtn)

        // Setup RecyclerView
        recycler = findViewById(R.id.searchRecycler)
        recycler.layoutManager = LinearLayoutManager(this)
        adapter = UserAdapter(list)
        recycler.adapter = adapter

        // Press Clear → close screen
        cancel.setOnClickListener {
            finish()
        }

        // Listen to text change in search bar
        searchBar.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {}

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s.toString().trim()
                searchUser(query)
            }
        })
    }

    private fun searchUser(query: String) {
        val url = "http://192.168.10.9/smdass3/search_user.php?q=$query"
        // Use your PC/LAN IP if testing on real device.

        val queue = Volley.newRequestQueue(this)

        val request = StringRequest(
            Request.Method.GET, url,
            { response ->

                list.clear()

                try {
                    val arr = JSONArray(response)

                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)

                        list.add(
                            User(
                                obj.getString("id"),
                                obj.getString("username"),
                                obj.getString("first_name"),
                                obj.getString("last_name"),
                                obj.getString("email")
                            )
                        )
                    }

                    adapter.notifyDataSetChanged()

                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            {
                // error
            }
        )

        queue.add(request)
    }
}
