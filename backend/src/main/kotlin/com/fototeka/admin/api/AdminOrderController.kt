package com.fototeka.admin.api

import com.fototeka.admin.web.request.UpdateShipmentRequest
import com.fototeka.common.web.response.PageResponse
import com.fototeka.common.web.response.toResponse
import com.fototeka.order.core.service.OrderService
import com.fototeka.order.web.extensions.toResponse
import com.fototeka.order.web.response.OrderResponse
import com.fototeka.shipment.core.service.ShipmentService
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/admin/orders")
class AdminOrderController(
    private val orderService: OrderService,
    private val shipmentService: ShipmentService,
) {
    @GetMapping
    fun findPage(@RequestParam(defaultValue = "0") page: Int): PageResponse<OrderResponse> =
        orderService.findPage(page).toResponse { it.toResponse() }

    @PutMapping("/{id}/shipment")
    fun updateShipment(@PathVariable id: Long, @RequestBody request: UpdateShipmentRequest): OrderResponse =
        shipmentService.updateStatus(id, request.status).toResponse()
}
