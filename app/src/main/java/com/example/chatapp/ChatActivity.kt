package com.example.chatapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ChatActivity : AppCompatActivity() {

    private lateinit var recyclerChat: RecyclerView
    private lateinit var etMessage: EditText
    private lateinit var btnSend: Button
    private lateinit var messageList: ArrayList<Message>
    private lateinit var messageAdapter: MessageAdapter
    private lateinit var databaseReference: DatabaseReference

    private var receiverName: String? = null
    private var receiverUid: String? = null
    private var senderUid: String? = null
    private var senderRoom: String? = null
    private var receiverRoom: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chat)

        receiverName = intent.getStringExtra("name")
        receiverUid = intent.getStringExtra("uid")
        senderUid = FirebaseAuth.getInstance().currentUser?.uid

        supportActionBar?.title = receiverName

        senderRoom = senderUid + receiverUid
        receiverRoom = receiverUid + senderUid

        recyclerChat = findViewById(R.id.recyclerChat)
        etMessage = findViewById(R.id.etMessage)
        btnSend = findViewById(R.id.btnSend)

        messageList = ArrayList()
        messageAdapter = MessageAdapter(this, messageList)

        recyclerChat.layoutManager = LinearLayoutManager(this)
        recyclerChat.adapter = messageAdapter

        databaseReference = FirebaseDatabase.getInstance().reference

        // 🔥 READ MESSAGES
        databaseReference.child("Chats").child(senderRoom!!)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    messageList.clear()

                    for (postSnapshot in snapshot.children) {
                        val message = postSnapshot.getValue(Message::class.java)
                        if (message != null) {
                            messageList.add(message)
                        }
                    }

                    messageAdapter.notifyDataSetChanged()

                    if (messageList.isNotEmpty()) {
                        recyclerChat.scrollToPosition(messageList.size - 1)
                    }
                }

                override fun onCancelled(error: DatabaseError) {}
            })

        // 🔥 SEND MESSAGE (FIXED)
        btnSend.setOnClickListener {
            val messageText = etMessage.text.toString().trim()

            if (messageText.isNotEmpty()) {

                val messageObject = Message(messageText, senderUid, System.currentTimeMillis())
                val randomKey = databaseReference.push().key!!

                // 🔥 Write to BOTH rooms directly
                databaseReference.child("Chats").child(senderRoom!!).child(randomKey)
                    .setValue(messageObject)

                databaseReference.child("Chats").child(receiverRoom!!).child(randomKey)
                    .setValue(messageObject)

                etMessage.setText("")
            }
        }
    }
}