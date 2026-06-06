package com.proofofvisualization.app

import android.util.Log

object ProofEngine {
    companion object {
        init {
            System.loadLibrary("proof_engine")
        }
    }

    external fun parseProof(input: String): String
}
