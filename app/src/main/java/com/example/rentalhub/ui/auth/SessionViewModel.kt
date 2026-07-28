package com.example.rentalhub.ui.auth

import androidx.lifecycle.ViewModel
import com.example.rentalhub.data.security.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * Owns app-wide session actions that aren't tied to a single screen.
 */
@HiltViewModel
class SessionViewModel @Inject constructor(
    private val sessionManager: SessionManager
) : ViewModel() {

    fun logout() {
        sessionManager.clear()
    }
}
