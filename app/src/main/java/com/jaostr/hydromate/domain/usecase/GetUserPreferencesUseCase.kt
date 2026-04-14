package com.jaostr.hydromate.domain.usecase

import com.jaostr.hydromate.domain.model.UserPreferences
import com.jaostr.hydromate.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Provides a reactive stream of user preferences.
 */
class GetUserPreferencesUseCase @Inject constructor(
    private val repository: UserPreferencesRepository
) {
    operator fun invoke(): Flow<UserPreferences> {
        return repository.preferences
    }
}
