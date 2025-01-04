package com.example.projet.database

import com.example.projet.DA_ID
import com.example.projet.UN_ID
import com.example.projet.WE_ID

enum class RecurrenceType (val numberInt : Int){
    UNIQUE(0),
    DAILY(1),
    WEEKLY(2),
    UNKNOWN(-1);

    fun getChannelId(): String {
        if (numberInt == 0) {
            return UN_ID
        } else if (numberInt == 1) {
            return DA_ID
        }else if (numberInt == 2) {
            return WE_ID
        } else {
            return "UNKNOWN"
        }
    }
}