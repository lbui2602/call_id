package com.callerid.call.blocker.security.ultil.eventbus

import org.greenrobot.eventbus.EventBus

object EventBusHelper {
    private val eventBus = EventBus.getDefault()

    fun register(subscriber: Any) {
        eventBus.register(subscriber)
    }

    fun unregister(subscriber: Any) {
        eventBus.unregister(subscriber)
    }

    fun post(event: Any) {
        eventBus.post(event)
    }
}
