package com.lvinagre.christmasbags.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class BagLotteryViewModelFactory(
    private val bagOwner: String
) : ViewModelProvider.NewInstanceFactory() {
    override fun <T : ViewModel> create(modelClass: Class<T>): T = BagLotteryViewModel(bagOwner) as T
}