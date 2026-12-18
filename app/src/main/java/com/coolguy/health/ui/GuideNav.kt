package com.coolguy.health.ui

enum class AppScreen {
    Home,
    Guide,
}

data class GuideNavState(
    val screen: AppScreen = AppScreen.Home,
    val guideRequestId: Int = 0,
) {
    fun openGuide(): GuideNavState = copy(
        screen = AppScreen.Guide,
        guideRequestId = guideRequestId + 1,
    )

    fun back(): GuideNavState = copy(screen = AppScreen.Home)

    fun openHome(): GuideNavState = copy(screen = AppScreen.Home)
}
