package com.example.lostandfoundapp.util

object ContactMasker {

    /**
     * Masks a Ugandan-style phone number.
     * Example: 0789456123 -> 07XX XXX 123
     */
    fun mask(phone: String): String {
        if (phone.length < 9) return phone

        return if (phone.length >= 10) {
            val prefix = phone.substring(0, 2)
            val lastThree = phone.takeLast(3)
            "${prefix}XX XXX $lastThree"
        } else {
            // Fallback for shorter numbers
            "07XX XXX ${phone.takeLast(3)}"
        }
    }
}


