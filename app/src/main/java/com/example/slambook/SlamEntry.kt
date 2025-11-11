package com.example.slambook

import android.os.Parcel
import android.os.Parcelable

data class SlamEntry(
    val firstname: String,
    val nickname: String,
    val message: String,
    val favoriteMusic: String,
    val suggestedActivity: String,
    var isFavorite: Boolean = false
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readString() ?: "",
        parcel.readByte() != 0.toByte()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(firstname)
        parcel.writeString(nickname)
        parcel.writeString(message)
        parcel.writeString(favoriteMusic)
        parcel.writeString(suggestedActivity)
        parcel.writeByte(if (isFavorite) 1 else 0)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<SlamEntry> {
        override fun createFromParcel(parcel: Parcel): SlamEntry = SlamEntry(parcel)
        override fun newArray(size: Int): Array<SlamEntry?> = arrayOfNulls(size)
    }
}
