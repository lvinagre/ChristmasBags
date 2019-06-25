package com.lvinagre.christmasbags.models

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

/*
 * Bag object class
 */
@Parcelize
data class Bag(
    val name: String = "",
    val age: Int = 0,
    var gender: String = "",
    val shoeSize: Double = 0.0,
    val shirtSize: String = "",
    val pantsSize: String = "",
    val toy: String = "",
    val delivered: Boolean = false
) : Parcelable