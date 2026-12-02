package com.example.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap

class NetworkMonitor(context: Context) {
    private val connectivityManager: ConnectivityManager? = try {
        (context.applicationContext ?: context)
            .getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    } catch (e: Exception) {
        Log.w(TAG, "Unable to acquire ConnectivityManager", e)
        null
    }

    private val activeNetworks: MutableSet<Network> = ConcurrentHashMap.newKeySet()

    private val _isOnline = MutableStateFlow(checkCurrentConnectivity())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            activeNetworks.add(network)
            _isOnline.value = checkCurrentConnectivity() || activeNetworks.isNotEmpty()
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            val hasInternet = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            if (hasInternet) {
                activeNetworks.add(network)
            } else {
                activeNetworks.remove(network)
            }
            _isOnline.value = checkCurrentConnectivity() || activeNetworks.isNotEmpty()
        }

        override fun onLost(network: Network) {
            activeNetworks.remove(network)
            _isOnline.value = checkCurrentConnectivity() || activeNetworks.isNotEmpty()
        }
    }

    init {
        val manager = connectivityManager
        if (manager != null) {
            try {
                val request = NetworkRequest.Builder()
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build()
                manager.registerNetworkCallback(request, callback)
            } catch (e: Exception) {
                Log.w(TAG, "Failed to register network callback; falling back to on-demand checks", e)
                _isOnline.value = checkCurrentConnectivity()
            }
        }
    }

    fun checkCurrentConnectivity(): Boolean {
        val manager = connectivityManager ?: return false
        return try {
            val active = manager.activeNetwork ?: return false
            val caps = manager.getNetworkCapabilities(active) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (e: Exception) {
            Log.w(TAG, "Connectivity check failed", e)
            false
        }
    }

    fun unregister() {
        val manager = connectivityManager ?: return
        try {
            manager.unregisterNetworkCallback(callback)
        } catch (_: Exception) {
        }
    }

    private companion object {
        const val TAG = "NetworkMonitor"
    }
}
