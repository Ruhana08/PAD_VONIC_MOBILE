package com.example.vonic.ui.history

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vonic.data.remote.dto.VoteHistoryDto
import com.example.vonic.data.repository.UserRepository
import com.example.vonic.utils.Resource
import kotlinx.coroutines.launch

class HistoryViewModel : ViewModel() {

    private val repo = UserRepository()

    private val _history = MutableLiveData<Resource<List<VoteHistoryDto>>>()
    val history: LiveData<Resource<List<VoteHistoryDto>>> = _history

    private var currentPage = 1

    fun loadHistory(token: String, page: Int = 1) {
        currentPage = page
        _history.value = Resource.Loading
        viewModelScope.launch {
            _history.value = repo.getVoteHistory(token, page)
        }
    }

    fun nextPage(token: String) {
        loadHistory(token, currentPage + 1)
    }

    fun prevPage(token: String) {
        if (currentPage > 1) loadHistory(token, currentPage - 1)
    }

    fun getCurrentPage() = currentPage
}
