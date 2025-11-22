package com.example.i230786

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import de.hdodenhof.circleimageview.CircleImageView
import org.json.JSONArray

class younotif : AppCompatActivity() {

    lateinit var adapter: RequestsAdapter
    val list = ArrayList<RequestModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_younotif)

        val rv = findViewById<RecyclerView>(R.id.requestsRecycler)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = RequestsAdapter(this, list)
        rv.adapter = adapter

        loadRequests()

        findViewById<ImageButton>(R.id.homebtn).setOnClickListener { finish() }

        findViewById<ImageButton>(R.id.searchbtn).setOnClickListener {
            startActivity(Intent(this, explore::class.java))
        }

        findViewById<ImageButton>(R.id.newpostbtn).setOnClickListener {
            startActivity(Intent(this, createpost::class.java))
        }

        findViewById<ImageButton>(R.id.notifbtn).setOnClickListener {
            startActivity(Intent(this, followingnotif::class.java))
        }

        val myaccountpg = findViewById<de.hdodenhof.circleimageview.CircleImageView>(R.id.myaccbtn)
        val profileBitmap = SessionManager.getProfileBitmap()
        if (profileBitmap != null) {
            myaccountpg.setImageBitmap(profileBitmap)
        } else {
            myaccountpg.setImageResource(R.drawable.mypfp)
        }
        myaccountpg.setOnClickListener {
            startActivity(Intent(this, myaccount::class.java))
        }

    }

    private fun loadRequests() {

        val uid = SessionManager.getUserId()
        Toast.makeText(this, "Loading requests for UID = $uid", Toast.LENGTH_LONG).show()

        val url = "http://192.168.1.3/smdass3/get_request.php?user_id=$uid"

        val req = StringRequest(Request.Method.GET, url,
            { response ->

                Toast.makeText(this, "Response: $response", Toast.LENGTH_LONG).show()
                Log.e("YOUNOTIF", "SERVER RESPONSE = $response")

                try {
                    val arr = JSONArray(response)
                    Toast.makeText(this, "Array length=${arr.length()}", Toast.LENGTH_LONG).show()

                    list.clear()

                    for (i in 0 until arr.length()) {
                        val obj = arr.getJSONObject(i)

                        Toast.makeText(
                            this,
                            "Adding: ${obj.getString("username")}",
                            Toast.LENGTH_SHORT
                        ).show()

                        list.add(
                            RequestModel(
                                obj.getString("id"),
                                obj.getString("sender_id"),
                                obj.getString("username")
                            )
                        )
                    }

                    adapter.notifyDataSetChanged()
                    Toast.makeText(this, "Adapter Updated", Toast.LENGTH_SHORT).show()

                } catch (e: Exception) {
                    Toast.makeText(this, "JSON Error: ${e.message}", Toast.LENGTH_LONG).show()
                    Log.e("YOUNOTIF", "JSON PARSE ERROR", e)
                }
            },
            { error ->
                Toast.makeText(this, "Volley Error: ${error.message}", Toast.LENGTH_LONG).show()
                Log.e("YOUNOTIF", "VOLLEY ERROR", error)
            })

        Volley.newRequestQueue(this).add(req)
    }

}
