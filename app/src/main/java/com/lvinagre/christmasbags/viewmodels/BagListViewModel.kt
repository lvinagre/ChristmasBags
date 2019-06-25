package com.lvinagre.christmasbags.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.DocumentSnapshot
import com.lvinagre.christmasbags.models.Bag
import com.lvinagre.christmasbags.services.DatabaseService

class BagListViewModel(emailParam: String, ownBagId: String?) : ViewModel() {
    private val errorMessage: MutableLiveData<String>
    private val loadingBags: MutableLiveData<Boolean>
    private val bags: MutableLiveData<List<Pair<String, Bag>>>
    private val bagList: MutableList<Pair<String, Bag>>
    private val owningBagId: String?
    val email: String

    init {
        errorMessage = MutableLiveData()
        loadingBags = MutableLiveData<Boolean>().apply { postValue(true) }
        bags = MutableLiveData<List<Pair<String, Bag>>>().apply { postValue(listOf()) }
        bagList = mutableListOf()
        owningBagId = ownBagId
        email = emailParam
        loadBagList()
    }

    fun getErrorMessage(): LiveData<String> = errorMessage

    fun getLoadingBags(): LiveData<Boolean> = loadingBags

    fun getBags(): LiveData<List<Pair<String, Bag>>> = bags

    // Populate the bag list with the bags from the database,
    // filtering those which already have a guardian and the user bag (if any).
    // ================================================================================================================================================
    private fun loadBagList() {
        loadingBags.postValue(true)
        DatabaseService.getAllBags()
            .addOnSuccessListener { fsBags ->
                bagList.clear()

                for (i in 0 until fsBags.size()) {
                    bagList.add((fsBags.documents[i].id to fsBags.documents[i].toObject(Bag::class.java)) as Pair<String, Bag>)
                }

                DatabaseService.findGuardians()
                    .addOnSuccessListener { fsUsers ->
                        for (document: DocumentSnapshot in fsUsers.documents) {
                            document.data?.get(DatabaseService.db_bag_guardian)?.let { bagId ->
                                bagList.removeAll { it.first == bagId }
                            }
                        }

                        bagList.removeAll { it.first == owningBagId }

                        bags.postValue(bagList)
                        loadingBags.postValue(false)
                    }
                    .addOnFailureListener {
                        errorMessage.postValue(it.message)
                        loadingBags.postValue(false)
                    }
            }
            .addOnFailureListener {
                errorMessage.postValue(it.message)
                loadingBags.postValue(false)
            }
    }
    // ================================================================================================================================================

    // Check if a bag currently has a Guardian.
    // ================================================================================================================================================
    fun findBagGuardian(bagId: String) = DatabaseService
        .getBagGuardian(bagId)
        .addOnFailureListener {
            errorMessage.postValue(it.message)
        }
    // ================================================================================================================================================

    // Handle creation of the reference of the user with the bag to be guarded.
    // ================================================================================================================================================
    fun guardBag(bagGuardian: String, bagId: String) =
        DatabaseService.createGuardingBagRef(bagGuardian, bagId)
            .addOnFailureListener {
                errorMessage.postValue(it.message)
            }
    // ================================================================================================================================================

    // Remove a bag from the bag list.
    // ================================================================================================================================================
    fun removeBag(position: Int) {
        bagList.removeAt(position)
        bags.postValue(bagList)
    }
    // ================================================================================================================================================
}