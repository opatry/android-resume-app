/*
 Copyright 2026 Olivier Patry

 Permission is hereby granted, free of charge, to any person obtaining
 a copy of this software and associated documentation files (the "Software"),
 to deal in the Software without restriction, including without limitation
 the rights to use, copy, modify, merge, publish, distribute, sublicense,
 and/or sell copies of the Software, and to permit persons to whom the Software
 is furnished to do so, subject to the following conditions:

 The above copyright notice and this permission notice shall be included in
 all copies or substantial portions of the Software.

 THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
 EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES
 OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
 IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY
 CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT,
 TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE
 OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package net.opatry.resume.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.ConnectivityManager.NetworkCallback
import android.net.Network
import android.net.NetworkCapabilities
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AndroidConnectionMonitorTest {

    private val network = mockk<Network>()
    private val callback = slot<NetworkCallback>()
    private val connectivity = mockk<ConnectivityManager> {
        every { registerDefaultNetworkCallback(capture(callback)) } just runs
        every { unregisterNetworkCallback(any<NetworkCallback>()) } just runs
    }
    private val context = mockk<Context> {
        every { getSystemService(ConnectivityManager::class.java) } returns connectivity
    }

    @Test
    fun `given no network at all, when watching the connection, then it is offline although Android calls nothing back`() = runTest {
        // Given
        deviceStartsWith(network = null, capabilities = null)

        // When
        val states = watch()

        // Then
        assertEquals(listOf(false), states)
    }

    @Test
    fun `given no network, when one comes and is validated, then it is online only once validated`() = runTest {
        // Given
        deviceStartsWith(network = null, capabilities = null)
        val states = watch()

        // When
        callback.captured.onCapabilitiesChanged(network, capabilities(isValidated = false))
        assertEquals(listOf(false), states)
        callback.captured.onCapabilitiesChanged(network, capabilities(isValidated = true))

        // Then
        assertEquals(listOf(false, true), states)
    }

    @Test
    fun `given a working network, when it changes without breaking then is lost, then only the loss is told`() = runTest {
        // Given
        deviceStartsWith(network, capabilities(isValidated = true))
        val states = watch()

        // When
        callback.captured.onCapabilitiesChanged(network, capabilities(isValidated = true))
        callback.captured.onLost(network)

        // Then
        assertEquals(listOf(true, false), states)
    }

    @Test
    fun `given the connection is watched, when the screen stops watching, then Android is told to stop calling back`() = runTest {
        // Given
        deviceStartsWith(network, capabilities(isValidated = true))
        val watching = launch(UnconfinedTestDispatcher(testScheduler)) {
            AndroidConnectionMonitor(context).isOnline().collect {}
        }

        // When
        watching.cancel()
        testScheduler.runCurrent()

        // Then
        verify(exactly = 1) { connectivity.unregisterNetworkCallback(callback.captured) }
    }

    private fun TestScope.watch(): List<Boolean> {
        val states = mutableListOf<Boolean>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            AndroidConnectionMonitor(context).isOnline().toList(states)
        }
        return states
    }

    private fun deviceStartsWith(network: Network?, capabilities: NetworkCapabilities?) {
        every { connectivity.activeNetwork } returns network
        every { connectivity.getNetworkCapabilities(network) } returns capabilities
    }

    private fun capabilities(isValidated: Boolean) = mockk<NetworkCapabilities> {
        every { hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) } returns isValidated
    }
}
