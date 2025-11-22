package com.example.i230786

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley

class RequestsAdapter(
    private val context: Context,
    private val list: ArrayList<RequestModel>
) : RecyclerView.Adapter<RequestsAdapter.RequestViewHolder>() {

    class RequestViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val username: TextView = v.findViewById(R.id.request_name)
        val accept: Button = v.findViewById(R.id.acceptBtn)
        val reject: Button = v.findViewById(R.id.rejectBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val v = LayoutInflater.from(context).inflate(R.layout.item_follow_request, parent, false)
        Toast.makeText(context, "onCreateViewHolder called", Toast.LENGTH_SHORT).show()
        return RequestViewHolder(v)
    }

    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        val item = list[position]

        // DEBUGGING TOAST
        Toast.makeText(context, "Binding: ${item.username}", Toast.LENGTH_SHORT).show()
        Log.e("ADAPTER", "Binding item -> username: ${item.username}, request_id: ${item.id}")

        holder.username.text = item.username

        holder.accept.setOnClickListener {
            Toast.makeText(context, "Accept clicked for ID: ${item.id}", Toast.LENGTH_SHORT).show()
            updateRequest(item.id, "accept", position)
        }

        holder.reject.setOnClickListener {
            Toast.makeText(context, "Reject clicked for ID: ${item.id}", Toast.LENGTH_SHORT).show()
            updateRequest(item.id, "reject", position)
        }
    }

    override fun getItemCount(): Int {
        Toast.makeText(context, "Total items: ${list.size}", Toast.LENGTH_SHORT).show()
        Log.e("ADAPTER", "getItemCount -> ${list.size}")
        return list.size
    }

    private fun updateRequest(requestId: String, action: String, position: Int) {

        Toast.makeText(context, "Updating request $requestId ($action)", Toast.LENGTH_SHORT).show()

        val url = if (action == "accept")
            "http://192.168.1.3/smdass3/accept_request.php"
        else
            "http://192.168.1.3/smdass3/reject_request.php"

        val req = object : StringRequest(Method.POST, url,
            { response ->
                Toast.makeText(context, "Server OK: $response", Toast.LENGTH_SHORT).show()
                Log.e("ADAPTER", "Response: $response")

                list.removeAt(position)
                notifyItemRemoved(position)
                Toast.makeText(context, "Item removed from list", Toast.LENGTH_SHORT).show()
            },
            { error ->
                Toast.makeText(context, "Server ERR: ${error.message}", Toast.LENGTH_LONG).show()
                Log.e("ADAPTER", "Error: ${error.message}")
            }) {
            override fun getParams(): MutableMap<String, String> {
                val map = HashMap<String, String>()
                map["request_id"] = requestId
                map["current_user_id"] = SessionManager.getUserId().toString()
                Log.e("ADAPTER", "POST Params -> request_id=$requestId, current_user_id=${SessionManager.getUserId()}")
                return map
            }

        }

        Volley.newRequestQueue(context).add(req)
    }
}
