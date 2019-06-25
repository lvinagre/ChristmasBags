package com.lvinagre.christmasbags.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class BagListViewModelFactory(
    private val email: String,
    private val bagId: String?
) : ViewModelProvider.NewInstanceFactory() {
    override fun <T : ViewModel> create(modelClass: Class<T>): T = BagListViewModel(email, bagId) as T
}