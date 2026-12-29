package com.fototeka.common.core.service

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

/** Customer notifications. The demo only logs them; an e-mail or SMS provider plugs in here. */
interface Notifier {
    fun orderConfirmed(orderId: Long)
    fun orderShipped(orderId: Long, waybillNo: String?)
}

@Service
class LoggingNotifier : Notifier {
    private val logger = LoggerFactory.getLogger(javaClass)

    override fun orderConfirmed(orderId: Long) = logger.info("Notify customer: order {} confirmed", orderId)

    override fun orderShipped(orderId: Long, waybillNo: String?) =
        logger.info("Notify customer: order {} shipped, waybill {}", orderId, waybillNo)
}
