package ru.progyammer.mdown.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class TextViewModel : ViewModel() {
    private val _text = MutableLiveData("")
    val text: LiveData<String> = _text

    private val _scrollY = MutableLiveData(0)
    val scrollY: LiveData<Int> = _scrollY

    private val _isPreviewMode = MutableLiveData(false)
    val isPreviewMode: LiveData<Boolean> = _isPreviewMode

    fun setText(newText: String) {
        _text.value = newText
    }

    fun setScrollY(newScrollY: Int) {
        _scrollY.value = newScrollY
    }

    fun setIsPreviewMode(newVal: Boolean) {
        _isPreviewMode.value = newVal
    }
}