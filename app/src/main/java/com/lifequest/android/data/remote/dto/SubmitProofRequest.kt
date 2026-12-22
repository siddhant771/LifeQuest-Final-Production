package com.lifequest.android.data.remote.dto

data class ProofAttachment(
    val fileName: String,
    val fileType: String,
    val fileBase64: String
)

data class SubmitProofRequest(
    val proofText: String,
    val proofUrl: String? = null,
    val fileName: String? = null,
    val fileType: String? = null,
    val fileBase64: String? = null
)
