
package com.lifequest.android.data.remote.dto

data class ReviewSubmissionRequest(
    val decision: String,
    val reviewerNote: String? = null
)
