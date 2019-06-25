package com.lvinagre.christmasbags.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.ListenerRegistration
import com.lvinagre.christmasbags.models.Bag
import com.lvinagre.christmasbags.services.DatabaseService

class BagLotteryViewModel(private var bagOwner: String) : ViewModel() {
    private val myBag: MutableLiveData<Bag>
    private val guardingBag: MutableLiveData<Bag>
    private val guardingBagOwner: MutableLiveData<String>
    private val errorMessage: MutableLiveData<String>
    private val relationships = mutableListOf<Pair<String, String>>()
    private var relationshipListener: ListenerRegistration?
    private var myBagListener: ListenerRegistration?
    private var guardingBagListener: ListenerRegistration?

    init {
        myBag = MutableLiveData()
        guardingBag = MutableLiveData()
        guardingBagOwner = MutableLiveData()
        errorMessage = MutableLiveData()
        relationshipListener = null
        myBagListener = null
        guardingBagListener = null
        loadBags(bagOwner)
    }

    fun getMyBag(): LiveData<Bag> = myBag

    fun getGuardingBag(): LiveData<Bag> = guardingBag

    fun getGuardingBagOwner(): LiveData<String> = guardingBagOwner

    fun getErrorMessage(): LiveData<String> = errorMessage

    // Sets a listener to observe the user current bag/guarded bag IDs.
    // ================================================================================================================================================
    private fun loadBags(bagOwner: String) {
        relationshipListener = DatabaseService
            .getUserBags(bagOwner)
            .addSnapshotListener { documentSnapshot, firebaseFirestoreException ->
                if (firebaseFirestoreException == null) {
                    errorMessage.postValue(null)
                    documentSnapshot?.data?.let { data ->
                        data.forEach { pair ->
                            if (!relationships.any { it.first == pair.key }) relationships.add(pair.toPair() as Pair<String, String>)
                        }

                        if (myBagListener == null)
                            getMyBagId()?.let {
                                loadMyBag(it)
                            }

                        if (guardingBagListener == null)
                            getGuardingBagId()?.let {
                                loadGuardingBag(it)
                                findGuardingBagOwner(it)
                            }
                    }
                } else {
                    firebaseFirestoreException.message?.let {
                        errorMessage.postValue(it)
                    }
                }
            }
    }
    // ================================================================================================================================================

    // Retrieves the content of the user's current bag.
    // ================================================================================================================================================
    private fun loadMyBag(bagId: String) {
        myBagListener = DatabaseService
            .getBag(bagId)
            .addSnapshotListener { documentSnapshot, firebaseFirestoreException ->
                if (firebaseFirestoreException == null) {
                    errorMessage.postValue(null)
                    documentSnapshot?.let {
                        myBag.postValue(it.toObject(Bag::class.java))
                    }
                } else {
                    firebaseFirestoreException.message?.let {
                        errorMessage.postValue(it)
                    }
                }
            }
    }
    // ================================================================================================================================================

    // Check if the user bag currently has a guardian.
    // ================================================================================================================================================
    fun findMyBagGuardian(bagId: String) = DatabaseService
        .getBagGuardian(bagId)
        .addOnFailureListener {
            errorMessage.postValue(it.message)
        }
    // ================================================================================================================================================

    // Retrieves the content of the current guarded bag.
    // ================================================================================================================================================
    private fun loadGuardingBag(bagId: String) {
        guardingBagListener = DatabaseService
            .getBag(bagId)
            .addSnapshotListener { documentSnapshot, firebaseFirestoreException ->
                if (firebaseFirestoreException == null) {
                    errorMessage.postValue(null)
                    documentSnapshot?.let {
                        guardingBag.postValue(it.toObject(Bag::class.java))
                    }
                } else {
                    firebaseFirestoreException.message?.let {
                        errorMessage.postValue(it)
                    }
                }
            }
    }
    // ================================================================================================================================================

    // Retrieves the current guarded bag owner.
    // ================================================================================================================================================
    private fun findGuardingBagOwner(bagId: String) = DatabaseService
        .getBagOwner(bagId)
        .addOnSuccessListener {
            guardingBagOwner.postValue(it.firstOrNull()?.id)
        }
        .addOnFailureListener {
            errorMessage.postValue(it.message)
        }
    // ================================================================================================================================================

    // Get the user's current bag ID.
    // ================================================================================================================================================
    fun getMyBagId(): String? = relationships
        .filter { it.first == DatabaseService.db_bag_owner }
        .let { return if (it.isNotEmpty()) it[0].second else null }
    // ================================================================================================================================================

    // Get the current guarded bag ID.
    // ================================================================================================================================================
    private fun getGuardingBagId(): String? = relationships
        .filter { it.first == DatabaseService.db_bag_guardian }
        .let { return if (it.isNotEmpty()) it[0].second else null }
    // ================================================================================================================================================

    // Remove the relationship from user to a bag as owner.
    // ================================================================================================================================================
    private fun removeMyBagRef() = relationships
        .removeAll { it.first == DatabaseService.db_bag_owner }
    // ================================================================================================================================================

    // Remove the relationship from user to a bag as a guardian.
    // ================================================================================================================================================
    private fun removeGuardingBagRef() = relationships
        .removeAll { it.first == DatabaseService.db_bag_guardian }
    // ================================================================================================================================================

    // Handle request to remove a bag.
    // ================================================================================================================================================
    private fun deleteBag(bagId: String): Task<Void> = DatabaseService
        .deleteBag(bagId)
    // ================================================================================================================================================

    // Handle user request to abandon his current bag.
    // ================================================================================================================================================
    fun abandonMyBag() {
        DatabaseService.deleteMyBagRef(bagOwner)
            .addOnSuccessListener {
                getMyBagId()?.let { bagId ->
                    deleteBag(bagId)
                        .addOnSuccessListener {
                            errorMessage.postValue(null)
                            removeMyBagListener()
                            removeMyBagRef()
                            myBag.postValue(null)
                        }
                        .addOnFailureListener { e ->
                            e.message?.let {
                                errorMessage.postValue(it)
                            }
                        }
                }
            }
            .addOnFailureListener { refEx ->
                refEx.message?.let {
                    errorMessage.postValue(it)
                }
            }
    }
    // ================================================================================================================================================

    // Handle user request to abandon current guarded bag.
    // ================================================================================================================================================
    fun abandonGuardingBag() = DatabaseService
        .deleteGuardingBagRef(bagOwner)
        .addOnSuccessListener {
            errorMessage.postValue(null)
            removeGuardingBagListener()
            removeGuardingBagRef()
            guardingBag.postValue(null)
        }
        .addOnFailureListener { e ->
            e.message?.let {
                errorMessage.postValue(it)
            }
        }
    // ================================================================================================================================================

    // Handle user request to check bag as delivered.
    // ================================================================================================================================================
    fun checkMyBagDelivered() = getMyBagId()?.let {
        DatabaseService
            .checkBagDelivered(it)
            .addOnFailureListener { e ->
                e.message?.let {
                    errorMessage.postValue(it)
                }
            }
    }
    // ================================================================================================================================================

    // Attaches listeners to ViewModel
    // ================================================================================================================================================
    fun attachListener() {
        if (relationshipListener == null) loadBags(bagOwner)
    }
    // ================================================================================================================================================

    // Detaches listeners from ViewModel
    // ================================================================================================================================================
    fun removeListener() {
        removeMyBagListener()
        removeGuardingBagListener()
        removeRelationshipListener()
    }
    // ================================================================================================================================================

    // Detaches bag relationships listener
    // ================================================================================================================================================
    fun removeRelationshipListener() {
        relationshipListener?.remove().also {
            relationshipListener = null
        }
    }
    // ================================================================================================================================================

    // Detaches owning bag listener
    // ================================================================================================================================================
    fun removeMyBagListener() {
        myBagListener?.remove().also {
            myBagListener = null
        }
    }
    // ================================================================================================================================================

    // Detaches guarding bag listener
    // ================================================================================================================================================
    fun removeGuardingBagListener() {
        guardingBagListener?.remove().also {
            guardingBagListener = null
        }
    }
    // ================================================================================================================================================
}