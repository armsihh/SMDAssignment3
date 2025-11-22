package com.example.i230786

import android.content.Intent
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

        recycler = findViewById(R.id.searchRecycler)
        recycler.layoutManager = LinearLayoutManager(this)

        adapter = UserAdapter(list) { selectedUser ->

            val intent = Intent(this, friendfollow::class.java)
            intent.putExtra("id", selectedUser.id)
            intent.putExtra("username", selectedUser.username)
            intent.putExtra("first_name", selectedUser.firstName)
            intent.putExtra("last_name", selectedUser.lastName)
            intent.putExtra("email", selectedUser.email)
            intent.putExtra("id", selectedUser.id)

            startActivity(intent)
        }


        recycler.adapter = adapter

        cancel.setOnClickListener {
            finish()
        }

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
        val url = "http://192.168.1.3/smdass3/search_user.php?q=$query"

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
                                id = obj.getString("id"),
                                username = obj.getString("username"),
                                firstName = obj.getString("first_name"),
                                lastName = obj.getString("last_name"),
                                email = obj.getString("email"),
                                profilePicBase64 = obj.optString("profile_pic_base64")
                            )
                        )

                    }

                    adapter.notifyDataSetChanged()

                } catch (e: Exception) {
                    e.printStackTrace()
                }
            },
            {
            }
        )

        queue.add(request)
    }
}
