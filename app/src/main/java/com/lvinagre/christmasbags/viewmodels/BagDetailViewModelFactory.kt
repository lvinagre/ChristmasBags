package com.lvinagre.christmasbags.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.lvinagre.christmasbags.models.Bag

class BagDetailViewModelFactory(
    private val bag: Bag,
    private val bagOwner: String?
) : ViewModelProvider.NewInstanceFactory() {
    override fun <T : ViewModel> create(modelClass: Class<T>): T = BagDetailViewModel(bag, bagOwner) as T
}