package com.qym.scannimport.core.network

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import com.qym.scannimport.data.model.ServerConnection
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServiceDiscovery @Inject constructor(
    private val context: Context
) {
    companion object {
        private const val SERVICE_TYPE = "_scanimport._tcp."
    }

    private val nsdManager: NsdManager by lazy {
        context.getSystemService(Context.NSD_SERVICE) as NsdManager
    }

    fun discoverServices(): Flow<DiscoveryState> = callbackFlow {
        val discoveredServices = mutableMapOf<String, ServerConnection>()

        val discoveryListener = object : NsdManager.DiscoveryListener {
            override fun onDiscoveryStarted(serviceType: String?) {
                trySend(DiscoveryState.Started)
            }

            override fun onDiscoveryStopped(serviceType: String?) {
                trySend(DiscoveryState.Stopped)
            }

            override fun onServiceFound(serviceInfo: NsdServiceInfo) {
                nsdManager.resolveService(serviceInfo, object : NsdManager.ResolveListener {
                    override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {
                    }

                    override fun onServiceResolved(serviceInfo: NsdServiceInfo) {
                        val connection = ServerConnection(
                            ip = serviceInfo.host.hostAddress ?: return,
                            port = serviceInfo.port,
                            serverName = serviceInfo.serviceName,
                            version = serviceInfo.attributes["version"]?.decodeToString() ?: "1.0.0"
                        )
                        discoveredServices[serviceInfo.serviceName] = connection
                        trySend(DiscoveryState.ServicesFound(discoveredServices.values.toList()))
                    }
                })
            }

            override fun onServiceLost(serviceInfo: NsdServiceInfo) {
                discoveredServices.remove(serviceInfo.serviceName)
                trySend(DiscoveryState.ServicesFound(discoveredServices.values.toList()))
            }

            override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {
                trySend(DiscoveryState.Error("Discovery failed: $errorCode"))
            }

            override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {
            }
        }

        try {
            nsdManager.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, discoveryListener)
        } catch (e: Exception) {
            trySend(DiscoveryState.Error(e.message ?: "Unknown error"))
        }

        awaitClose {
            try {
                nsdManager.stopServiceDiscovery(discoveryListener)
            } catch (e: Exception) {
            }
        }
    }
}

sealed class DiscoveryState {
    object Started : DiscoveryState()
    object Stopped : DiscoveryState()
    data class ServicesFound(val services: List<ServerConnection>) : DiscoveryState()
    data class Error(val message: String) : DiscoveryState()
}
