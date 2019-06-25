package com.lvinagre.christmasbags.services

import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.*
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.lvinagre.christmasbags.models.Bag

/*
 * Object to retrieve data from Database (Firestore)
 */
object DatabaseService {

    private const val emptyField: String = ""
    private const val db_bags: String = "bags"
    const val db_bag_owner: String = "owner"
    const val db_bag_guardian: String = "guardian"
    const val db_bag_delivered: String = "delivered"
    private const val db_config: String = "config"
    private const val db_config_general: String = "general"
    const val db_config_general_enabled: String = "enabled"
    private const val db_users: String = "users"

    // Check if app is enabled
    fun getAppEnabled(): Task<DocumentSnapshot> =
        Firebase.firestore
            .collection(db_config)
            .document(db_config_general)
            .get()

    // Create a bag with "bag" content
    fun createBag(bag: Bag): Task<DocumentReference> =
        Firebase.firestore
            .collection(db_bags)
            .add(bag)

    // Get all bags
    fun getAllBags(): Task<QuerySnapshot> =
        Firebase.firestore
            .collection(db_bags)
            .get()

    // Get all users guarding bags
    fun findGuardians(): Task<QuerySnapshot> =
        Firebase.firestore
            .collection(db_users)
            .whereGreaterThan(db_bag_guardian, emptyField)
            .get()

    // Get a bag based on its ID
    fun getBag(bagId: String): DocumentReference =
        Firebase.firestore
            .collection(db_bags)
            .document(bagId)

    // Update a bag with "bag" content
    fun updateBag(bagId: String, bag: Bag): Task<Void> =
        Firebase.firestore
            .collection(db_bags)
            .document(bagId)
            .set(bag)

    // Check bag as delivered
    fun checkBagDelivered(bagId: String): Task<Void> {
        val data = HashMap<String, Any>()
        data[db_bag_delivered] = true

        return Firebase.firestore
            .collection(db_bags)
            .document(bagId)
            .set(data, SetOptions.merge())
    }

    // Delete a bag based on its ID
    fun deleteBag(bagId: String): Task<Void> =
        Firebase.firestore
            .collection(db_bags)
            .document(bagId)
            .delete()

    // Get the owning/guarding bag references
    fun getUserBags(user: String): DocumentReference =
        Firebase.firestore
            .collection(db_users)
            .document(user)

    // Get a bag owner info
    fun getBagOwner(bagId: String): Task<QuerySnapshot> =
        Firebase.firestore
            .collection(db_users)
            .whereEqualTo(db_bag_owner, bagId)
            .get()

    // Get a bag guardian info
    fun getBagGuardian(bagId: String): Task<QuerySnapshot> =
        Firebase.firestore
            .collection(db_users)
            .whereEqualTo(db_bag_guardian, bagId)
            .get()

    // Create the owner bag reference
    fun createMyBagRef(bagOwner: String, bagId: String): Task<Void> {
        val data = HashMap<String, Any>()
        data[db_bag_owner] = bagId

        return Firebase.firestore
            .collection(db_users)
            .document(bagOwner)
            .set(data, SetOptions.merge())
    }

    // Delete the owning bag reference
    fun deleteMyBagRef(bagOwner: String): Task<Void> {
        val updates = HashMap<String, Any>()
        updates[db_bag_owner] = FieldValue.delete()

        return Firebase.firestore
            .collection(db_users)
            .document(bagOwner)
            .update(updates)
    }

    // Create the guarding bag reference
    fun createGuardingBagRef(bagGuardian: String, bagId: String): Task<Void> {
        val data = HashMap<String, Any>()
        data[db_bag_guardian] = bagId

        return Firebase.firestore
            .collection(db_users)
            .document(bagGuardian)
            .set(data, SetOptions.merge())
    }

    // Delete the guarding bag reference
    fun deleteGuardingBagRef(bagGuardian: String): Task<Void> {
        val updates = HashMap<String, Any>()
        updates[db_bag_guardian] = FieldValue.delete()

        return Firebase.firestore
            .collection(db_users)
            .document(bagGuardian)
            .update(updates)
    }
}