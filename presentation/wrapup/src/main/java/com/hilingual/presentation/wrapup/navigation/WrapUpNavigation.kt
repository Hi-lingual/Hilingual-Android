package com.hilingual.presentation.wrapup.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import com.hilingual.core.navigation.Route
import com.hilingual.presentation.wrapup.WrapUpRoute
import kotlinx.serialization.Serializable

@Serializable
data object WrapUp : Route

fun NavController.navigateToWrapUp(navOptions: NavOptions? = null) {
    navigate(route = WrapUp, navOptions = navOptions)
}

fun NavGraphBuilder.wrapUpNavGraph(
    onClose: () -> Unit,
    onWriteDiary: () -> Unit,
    onOpenSurvey: () -> Unit,
) {
    composable<WrapUp> {
        WrapUpRoute(onClose = onClose, onWriteDiary = onWriteDiary, onOpenSurvey = onOpenSurvey)
    }
}
