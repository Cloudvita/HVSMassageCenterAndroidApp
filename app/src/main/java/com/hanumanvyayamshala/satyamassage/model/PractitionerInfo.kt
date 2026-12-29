package com.hanumanvyayamshala.satyamassage.model

/**
 * Practitioner identity, contact details and fixed copy used across the app.
 */
object PractitionerInfo {
    const val NAME = "Mr. Satya Vigneshwar"
    const val AKHADA = "Hanuman Vyayam Shala"
    const val TRADITION = "Traditional Kushti Pahelwan Massage"
    const val APP_TITLE = "Satya Vigneshwar Traditional Massage"

    // Mr. Satya Vigneshwar's contact number.
    /** WhatsApp number: country code + number, digits only (no +, spaces or dashes). */
    const val WHATSAPP_NUMBER = "919348699939"
    /** Dialer number in international format. */
    const val PHONE_NUMBER = "+919348699939"

    const val ABOUT =
        "Rooted in the age-old Kushti Pahelwan tradition of Indian wrestling, " +
            "Mr. Satya Vigneshwar of Hanuman Vyayam Shala brings gentle, restorative bodywork " +
            "to the comfort of your home. His practice is especially suited to elders and to " +
            "anyone recovering from stiffness, strain or physical fatigue — given with patience, " +
            "care and respect."

    /** Exact disclaimer wording — do not edit without the practitioner's approval. */
    const val DISCLAIMER =
        "Disclaimer: This traditional massage is rooted in age-old Kushti Pahelwan bodywork " +
            "practices for general relaxation and physical comfort. It is not a certified medical " +
            "or clinical health massage, and it does not promise, diagnose, treat, or guarantee any " +
            "medical benefits or cures. Please consult a licensed physician for medical conditions " +
            "or acute injuries."

    val CONDITION_TAGS = listOf(
        "Elderly Care / General Stiffness",
        "Back / Shoulder Strain",
        "Knee / Joint Pain",
        "Post-Injury Recovery",
    )

    const val FIVE_PACK_SCHEDULING_NOTE =
        "You are choosing the date and time for Session 1. The remaining 4 sessions will be " +
            "scheduled directly with Mr. Satya Vigneshwar."
}
