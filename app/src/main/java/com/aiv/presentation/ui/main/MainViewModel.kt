package com.aiv.presentation.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aiv.domain.repository.RandomTextRepository
import com.aiv.domain.model.RandomTextItem
import kotlinx.coroutines.launch


class MainViewModel(
    private val repository: RandomTextRepository
) : ViewModel() {

    private val _randomTextItems = MutableLiveData<List<RandomTextItem>>(emptyList())
    val randomTextItems: LiveData<List<RandomTextItem>> = _randomTextItems
    
    private val _newItem = MutableLiveData<RandomTextItem?>()
    val newItem: LiveData<RandomTextItem?> = _newItem

    private val _isLoading = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage


    fun generateRandomText(length: Int) {
        if (length <= 0) {
            _errorMessage.value = "Length must be greater than 0"
            return
        }

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val result = repository.generateRandomText(length)
                result.fold(
                    onSuccess = { newItem ->
                        val currentItems = _randomTextItems.value ?: emptyList()
                        _randomTextItems.value = listOf(newItem) + currentItems
                        _newItem.value = newItem
                    },
                    onFailure = { exception ->
                        _errorMessage.value = "Failed to generate text: ${exception.message}"
                    }
                )
            } catch (e: Exception) {
                _errorMessage.value = "Unexpected error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
    
    fun clearNewItem() {
        _newItem.value = null
    }



    fun removeItem(item: RandomTextItem) {
        val currentItems = _randomTextItems.value ?: return
        _randomTextItems.value = currentItems.filter { it.id != item.id }
    }


    fun clearAllItems() {
        _randomTextItems.value = emptyList()
    }
}
