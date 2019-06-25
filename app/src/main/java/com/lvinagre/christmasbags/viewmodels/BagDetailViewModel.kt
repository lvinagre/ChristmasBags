package com.lvinagre.christmasbags.viewmodels


import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.lvinagre.christmasbags.models.Bag
import com.lvinagre.christmasbags.services.DatabaseService

class BagDetailViewModel(bagParam: Bag, bagOwnerParam: String?) : ViewModel() {
    private val bag: MutableLiveData<Bag>
    private val bagOwner: String?
    private val errorMessage: MutableLiveData<String>

    init {
        bag = MutableLiveData<Bag>().apply { postValue(bagParam) }
        bagOwner = bagOwnerParam
        errorMessage = MutableLiveData()
    }

    fun getBag(): LiveData<Bag> = bag

    fun getBagOwner(): String? = bagOwner

    fun getErrorMessage(): LiveData<String> = errorMessage


    // Handle user's bag creation.
    // ================================================================================================================================================
    fun createBag(myBag: Bag) = DatabaseService
        .createBag(myBag)
        .addOnFailureListener {
            errorMessage.postValue(it.toString())
        }
    // ================================================================================================================================================

    // Handle user's bag content reference creation.
    // ================================================================================================================================================
    fun createMyBagRef(bagOwn: String, bagId: String) = DatabaseService
        .createMyBagRef(bagOwn, bagId)
        .addOnFailureListener {
            errorMessage.postValue(it.toString())
        }
    // ================================================================================================================================================

    // Handle user's bag content update.
    // ================================================================================================================================================
    fun updateBag(bagId: String, bagUpdated: Bag) = DatabaseService
        .updateBag(bagId, bagUpdated)
        .addOnFailureListener {
            errorMessage.postValue(it.toString())
        }
    // ================================================================================================================================================
}