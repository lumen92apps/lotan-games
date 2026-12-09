package com.lotan.games

import android.content.Context
import com.google.android.gms.nearby.Nearby
import com.google.android.gms.nearby.connection.AdvertisingOptions
import com.google.android.gms.nearby.connection.ConnectionInfo
import com.google.android.gms.nearby.connection.ConnectionLifecycleCallback
import com.google.android.gms.nearby.connection.ConnectionResolution
import com.google.android.gms.nearby.connection.DiscoveredEndpointInfo
import com.google.android.gms.nearby.connection.DiscoveryOptions
import com.google.android.gms.nearby.connection.EndpointDiscoveryCallback
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadCallback
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.android.gms.nearby.connection.Strategy

class NearbyManager(
    context: Context,
    private val onText: (String) -> Unit,
    private val onInfo: (String) -> Unit,
    private val onLinked: () -> Unit,
    private val onLost: () -> Unit
) {
    private val client = Nearby.getConnectionsClient(context)
    private val serviceId = "com.lotan.games.lotan"
    private val strategy = Strategy.P2P_POINT_TO_POINT
    private var peer: String? = null

    private val payloadCallback = object : PayloadCallback() {
        override fun onPayloadReceived(endpointId: String, payload: Payload) {
            val bytes = payload.asBytes() ?: return
            onText(String(bytes))
        }

        override fun onPayloadTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {}
    }

    private val connectionCallback = object : ConnectionLifecycleCallback() {
        override fun onConnectionInitiated(endpointId: String, info: ConnectionInfo) {
            onInfo("Connect ho raha hai...")
            client.acceptConnection(endpointId, payloadCallback)
        }

        override fun onConnectionResult(endpointId: String, result: ConnectionResolution) {
            if (result.status.isSuccess) {
                peer = endpointId
                client.stopAdvertising()
                client.stopDiscovery()
                onLinked()
            } else {
                onInfo("Connection nahi bana. Dobara koshish karo.")
            }
        }

        override fun onDisconnected(endpointId: String) {
            peer = null
            onLost()
        }
    }

    fun host() {
        onInfo("Room ban gaya. Dusre phone ka intezar hai...")
        client.startAdvertising(
            "Lotan",
            serviceId,
            connectionCallback,
            AdvertisingOptions.Builder().setStrategy(strategy).build()
        ).addOnFailureListener { onInfo("Room nahi ban saka: ${it.message}") }
    }

    fun join() {
        onInfo("Room dhoond raha hai...")
        val found = object : EndpointDiscoveryCallback() {
            override fun onEndpointFound(endpointId: String, info: DiscoveredEndpointInfo) {
                onInfo("Room mil gaya, jud raha hai...")
                client.requestConnection("Lotan", endpointId, connectionCallback)
                    .addOnFailureListener { onInfo("Judne mein masla: ${it.message}") }
            }

            override fun onEndpointLost(endpointId: String) {}
        }
        client.startDiscovery(
            serviceId,
            found,
            DiscoveryOptions.Builder().setStrategy(strategy).build()
        ).addOnFailureListener { onInfo("Room nahi mila: ${it.message}") }
    }

    fun send(text: String) {
        peer?.let { client.sendPayload(it, Payload.fromBytes(text.toByteArray())) }
    }

    fun stop() {
        client.stopAdvertising()
        client.stopDiscovery()
        client.stopAllEndpoints()
        peer = null
    }
}