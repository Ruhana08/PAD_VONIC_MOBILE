package com.example.vonic.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vonic.data.remote.dto.NotificationDto
import com.example.vonic.data.remote.dto.PollDto
import com.example.vonic.data.remote.dto.VoteHistoryDto
import com.example.vonic.data.repository.PollRepository
import com.example.vonic.data.repository.UserRepository
import com.example.vonic.utils.Resource
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {

    private val pollRepo = PollRepository()
    private val userRepo = UserRepository()

    // ── Active Polls ───────────────────────────────────────
    private val _polls = MutableLiveData<Resource<List<PollDto>>>()
    val polls: LiveData<Resource<List<PollDto>>> = _polls

    // ── History Preview ────────────────────────────────────
    private val _historyPreview = MutableLiveData<Resource<List<VoteHistoryDto>>>()
    val historyPreview: LiveData<Resource<List<VoteHistoryDto>>> = _historyPreview

    // ── Notifications ──────────────────────────────────────
    private val _notifications = MutableLiveData<Resource<List<NotificationDto>>>()
    val notifications: LiveData<Resource<List<NotificationDto>>> = _notifications

    // ── Vote Submit ────────────────────────────────────────
    private val _voteResult = MutableLiveData<Resource<Unit>>()
    val voteResult: LiveData<Resource<Unit>> = _voteResult

    fun loadPolls(token: String, status: String? = "active") {
        _polls.value = Resource.Loading
        viewModelScope.launch {
            _polls.value = pollRepo.getPolls(token, status)
        }
    }

    fun loadHistoryPreview(token: String) {
        viewModelScope.launch {
            _historyPreview.value = userRepo.getVoteHistory(token, page = 1)
        }
    }

    fun loadNotifications(token: String) {
        viewModelScope.launch {
            _notifications.value = userRepo.getNotifications(token)
        }
    }

    fun submitVote(token: String, pollId: Int, candidateIds: List<Int>) {
        _voteResult.value = Resource.Loading
        viewModelScope.launch {
            _voteResult.value = pollRepo.submitVote(token, pollId, candidateIds)
        }
    }

    fun markNotifRead(token: String, notifId: Int) {
        viewModelScope.launch {
            userRepo.markNotificationRead(token, notifId)
        }
    }
}
