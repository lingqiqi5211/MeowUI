package io.github.lingqiqi5211.meowui.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MeowAppearancePreviewStateTest {
    @Test
    fun phoneUsesSinglePaneWithBottomBar() {
        val state = state(widthDp = 412f, heightDp = 892f)

        assertFalse(state.sideRail)
        assertFalse(state.twoPane)
        assertFalse(state.foldable)
    }

    @Test
    fun unfoldedFoldableAlwaysShowsTwoPanesAndCrease() {
        val state = state(widthDp = 720f, heightDp = 800f)

        assertTrue(state.foldable)
        assertTrue(state.twoPane)
        assertTrue(state.sideRail)
    }

    @Test
    fun landscapeTabletUsesRailAndTwoPanes() {
        val state = state(widthDp = 1280f, heightDp = 800f)

        assertFalse(state.foldable)
        assertTrue(state.twoPane)
        assertTrue(state.sideRail)
        assertEquals(1.6f, state.aspectRatio, 0.001f)
    }

    @Test
    fun portraitTabletKeepsRailWithSinglePane() {
        val state = state(widthDp = 800f, heightDp = 1280f)

        assertTrue(state.sideRail)
        assertFalse(state.twoPane)
    }

    @Test
    fun floatingBarReplacesRail() {
        assertFalse(state(widthDp = 1280f, heightDp = 800f, floatingBar = true).sideRail)
    }

    @Test
    fun disabledSideRailKeepsBottomBarOnWideScreen() {
        val state =
            appearancePreviewState(
                widthDp = 1280f,
                heightDp = 800f,
                sideNavigationRail = false,
                floatingBar = false,
                blur = true,
            )

        assertFalse(state.sideRail)
        assertTrue(state.twoPane)
    }

    @Test
    fun landscapePhoneKeepsSinglePaneWithoutFoldableCrease() {
        val state = state(widthDp = 892f, heightDp = 412f)

        assertFalse(state.foldable)
        assertFalse(state.twoPane)
        assertTrue(state.sideRail)
    }

    @Test
    fun zeroHeightFallsBackToSafeAspectRatio() {
        val state = state(widthDp = 412f, heightDp = 0f)

        assertTrue(state.aspectRatio > 0f && state.aspectRatio.isFinite())
    }

    private fun state(
        widthDp: Float,
        heightDp: Float,
        floatingBar: Boolean = false,
    ) = appearancePreviewState(
        widthDp = widthDp,
        heightDp = heightDp,
        sideNavigationRail = true,
        floatingBar = floatingBar,
        blur = true,
    )
}
