package com.lazyadaptivelayout

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.LookaheadScope
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.lazyadaptivelayout.state.AdaptiveGridState
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GridWindowTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun scrollBringsNewRowsIntoComposition() {
        checkWindow(lookahead = false)
    }

    @Test
    fun scrollBringsNewRowsIntoCompositionWithLookahead() {
        checkWindow(lookahead = true)
    }

    private fun checkWindow(lookahead: Boolean) {
        val active = mutableSetOf<Int>()
        lateinit var state: AdaptiveGridState
        val grid: @Composable () -> Unit = {
            state = rememberAdaptiveGridState()
            LazyAdaptiveGrid<Int>(Modifier.size(300.dp), state) {
                items((0 until 300).toList(), columns = 2) { item, _, _, _ ->
                    DisposableEffect(item) {
                        active.add(item)
                        onDispose { active.remove(item) }
                    }
                    Box(Modifier.height(100.dp))
                }
            }
        }
        rule.setContent {
            if (lookahead) LookaheadScope { grid() } else grid()
        }
        rule.runOnIdle {
            assertTrue("at rest: $active", 0 in active && active.size < 40)
        }
        repeat(30) {
            rule.runOnIdle { state.dispatchRawDelta(with(rule.density) { 100.dp.toPx() }) }
        }
        rule.runOnIdle {
            assertTrue("after scrolling: $active", 60 in active && 0 !in active && active.size < 40)
        }
        rule.runOnIdle { state.dispatchRawDelta(with(rule.density) { -3000.dp.toPx() }) }
        rule.runOnIdle {
            assertTrue("back at start: $active", 0 in active && 60 !in active && active.size < 40)
        }
    }
}
