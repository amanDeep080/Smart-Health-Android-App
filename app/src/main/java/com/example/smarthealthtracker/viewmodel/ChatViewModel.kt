package com.example.smarthealthtracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.smarthealthtracker.data.database.ChatMessage
import com.example.smarthealthtracker.repository.RealtimeRepository
import com.example.smarthealthtracker.utils.Constants
import com.google.ai.client.generativeai.GenerativeModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val realtimeRepo = RealtimeRepository()

    // 🤖 AI Model for fallback / automation
    private val generativeModel = GenerativeModel(
        modelName = Constants.GEMINI_MODEL,
        apiKey = Constants.GEMINI_API_KEY
    )

    private val _targetUid = MutableStateFlow<String?>(null)
    
    // 💬 Live bi-directional messages
    val messages = _targetUid.flatMapLatest { target ->
        val current = auth.currentUser?.uid
        if (current == null || target == null) {
            // If target is null, we are in "AI Assistant" mode
            flowOf(emptyList()) 
        } else {
            realtimeRepo.getLiveMessages(current, target)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 🏥 Online Status
    private val _isTargetOnline = MutableStateFlow(false)
    val isTargetOnline = _isTargetOnline.asStateFlow()

    fun setChatPartner(uid: String?) {
        _targetUid.value = uid
        if (uid != null) listenToOnlineStatus(uid)
    }

    private fun listenToOnlineStatus(uid: String) {
        firestore.collection("status").document(uid).addSnapshotListener { snap, _ ->
            _isTargetOnline.value = snap?.getBoolean("online") ?: false
        }
    }

    fun sendMessage(text: String) {
        val currentUid = auth.currentUser?.uid ?: return
        val targetUid = _targetUid.value

        viewModelScope.launch {
            try {
                if (targetUid == null) {
                    // AI Assistant Mode
                    val userMsg = ChatMessage(senderUid = currentUid, text = text, timestamp = System.currentTimeMillis())
                    // Normally we'd add to a local list or DB, but here we'll let Firestore handle it if synced
                    // For AI, we just call the model
                    val response = generativeModel.generateContent(text)
                    val aiMsg = ChatMessage(senderUid = "AI", receiverUid = currentUid, text = response.text ?: "I couldn't understand that.")
                    // Add to firestore so it syncs back to UI via flow
                    firestore.collection("chats").add(userMsg).await()
                    firestore.collection("chats").add(aiMsg).await()
                } else {
                    // P2P Chat Mode
                    val msg = ChatMessage(
                        senderUid = currentUid,
                        receiverUid = targetUid,
                        text = text,
                        timestamp = System.currentTimeMillis()
                    )
                    firestore.collection("chats").add(msg).await()
                }
            } catch (e: Exception) {}
        }
    }
}
