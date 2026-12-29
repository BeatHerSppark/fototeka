package com.fototeka.order.core.service

import com.fototeka.cart.core.domain.Cart
import com.fototeka.cart.core.dto.CartOwner
import com.fototeka.cart.core.service.CartPricing
import com.fototeka.cart.core.service.CartService
import com.fototeka.cart.core.service.ReservationService
import com.fototeka.catalog.core.domain.Article
import com.fototeka.catalog.core.repository.ArticleRepository
import com.fototeka.common.core.config.FototekaProperties
import com.fototeka.common.core.exception.ConflictException
import com.fototeka.common.core.exception.NotFoundException
import com.fototeka.common.core.service.Notifier
import com.fototeka.order.core.domain.Order
import com.fototeka.order.core.domain.OrderStatus
import com.fototeka.order.core.dto.AddressDto
import com.fototeka.order.core.dto.CheckoutDto
import com.fototeka.order.core.dto.OrderDetails
import com.fototeka.order.core.repository.OrderRepository
import com.fototeka.payment.core.service.PaymentService
import com.fototeka.shipment.core.domain.Shipment
import com.fototeka.shipment.core.domain.ShipmentStatus
import com.fototeka.shipment.core.repository.ShipmentRepository
import com.fototeka.shipment.core.service.ShippingCalendar
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock

@Service
class OrderService(
    private val orderRepository: OrderRepository,
    private val articleRepository: ArticleRepository,
    private val shipmentRepository: ShipmentRepository,
    private val cartService: CartService,
    private val cartPricing: CartPricing,
    private val reservationService: ReservationService,
    private val paymentService: PaymentService,
    private val shippingCalendar: ShippingCalendar,
    private val notifier: Notifier,
    private val properties: FototekaProperties,
    private val clock: Clock,
) {
    /** Turns the cart into a NEW order. Nothing is sold until [confirmOrder]. */
    @Transactional
    fun createOrder(owner: CartOwner, checkout: CheckoutDto): Order {
        reservationService.releaseExpired()
        val cart = cartService.findByOwner(owner)
        val priced = cartPricing.price(cart)
        if (cart == null || priced.items.isEmpty()) throw ConflictException("Your cart is empty.")
        if (priced.total.compareTo(checkout.expectedTotal) != 0) {
            throw ConflictException("Your cart has changed. Please review it before ordering.")
        }
        reservationService.extend(cart.items)

        val order = orderRepository.save(
            Order(
                userId = owner.userId,
                customerName = checkout.customerName.trim(),
                customerEmail = checkout.customerEmail.trim().lowercase(),
                itemsTotal = priced.itemsTotal,
                shippingCost = priced.shippingCost,
                paymentMethod = checkout.paymentMethod,
                createdAt = clock.instant(),
            )
        )
        priced.items.forEach { order.addItem(it.item.article, it.item.quantity, it.unitPrice, it.item.isUpsell && it.discountPct > 0) }
        val (phone, address, city, postalCode) = checkout.address
        shipmentRepository.save(Shipment(order.orderId, order.customerName, phone, address, city, postalCode))
        return order
    }

    /** The order can be confirmed while the same cart still holds everything in it. */
    @Transactional(readOnly = true)
    fun isConfirmable(order: Order, owner: CartOwner): Boolean =
        order.status == OrderStatus.NEW && cartService.findByOwner(owner).holds(order)

    /** Sells the articles, empties the cart and hands the order over to shipping. */
    @Transactional
    fun confirmOrder(order: Order, owner: CartOwner) {
        val cart = cartService.findByOwner(owner)
        if (cart == null || order.status != OrderStatus.NEW || !cart.holds(order)) {
            throw ConflictException("The reservation has expired. Please order again.")
        }
        forEachArticle(order) { article, quantity -> article.sell(quantity) }
        cart.items.clear()
        order.status = OrderStatus.CONFIRMED
        findShipment(order.orderId).waybillNo = "FT-%07d".format(order.orderId)
        notifier.orderConfirmed(order.orderId)
    }

    /** Card orders that were never paid. Their cameras are released together with the cart reservation. */
    @Transactional
    fun cancelUnpaid() {
        orderRepository.findByStatusAndCreatedAtBefore(OrderStatus.NEW, clock.instant() - properties.shop.reservation).forEach {
            it.status = OrderStatus.CANCELLED
            findShipment(it.orderId).moveTo(ShipmentStatus.CANCELLED)
        }
    }

    @Transactional
    fun returnToStock(order: Order) = forEachArticle(order) { article, quantity -> article.returnToStock(quantity) }

    @Transactional(readOnly = true)
    fun findById(orderId: Long): Order =
        orderRepository.findByIdOrNull(orderId) ?: throw NotFoundException("Order not found.")

    @Transactional(readOnly = true)
    fun findDetails(orderId: Long): OrderDetails = findById(orderId).toDetails()

    @Transactional(readOnly = true)
    fun findDetailsForUser(orderId: Long, userId: Long): OrderDetails =
        findById(orderId).takeIf { it.userId == userId }?.toDetails() ?: throw NotFoundException("Order not found.")

    /** Guests prove the order is theirs with the e-mail they used. */
    @Transactional(readOnly = true)
    fun lookup(orderId: Long, email: String): OrderDetails =
        orderRepository.findByIdOrNull(orderId)?.takeIf { it.customerEmail == email.trim().lowercase() }?.toDetails()
            ?: throw NotFoundException("We could not find an order with this number and e-mail.")

    @Transactional(readOnly = true)
    fun findByUser(userId: Long): List<OrderDetails> =
        orderRepository.findByUserIdOrderByOrderIdDesc(userId).filter { it.status != OrderStatus.NEW }.map { it.toDetails() }

    @Transactional(readOnly = true)
    fun findPage(page: Int): Page<OrderDetails> =
        orderRepository.findByStatusNotOrderByOrderIdDesc(OrderStatus.NEW, PageRequest.of(page.coerceAtLeast(0), PAGE_SIZE))
            .map { it.toDetails() }

    /** The address of the customer's last order, offered at checkout. */
    @Transactional(readOnly = true)
    fun findLastAddress(userId: Long): AddressDto? =
        orderRepository.findByUserIdOrderByOrderIdDesc(userId).firstOrNull()?.let { order ->
            findShipment(order.orderId).let { AddressDto(it.phone, it.address, it.city, it.postalCode) }
        }

    private fun Order.toDetails() = OrderDetails(
        order = this,
        shipment = findShipment(orderId),
        payment = paymentService.findLatest(orderId),
        invoice = paymentService.findInvoice(orderId),
        shipDate = shippingCalendar.shipDate(createdAt),
        deliveryDate = shippingCalendar.deliveryDate(createdAt),
    )

    private fun findShipment(orderId: Long): Shipment =
        shipmentRepository.findByOrderId(orderId) ?: throw NotFoundException("Shipment not found.")

    private fun Cart?.holds(order: Order): Boolean =
        order.items.all { item -> this?.findItem(item.article.articleId)?.quantity == item.quantity }

    /** Always locks in the same order, so two orders with the same articles cannot deadlock. */
    private fun forEachArticle(order: Order, action: (Article, Int) -> Unit) {
        order.items.sortedBy { it.article.articleId }.forEach { item ->
            val article = articleRepository.findByIdForUpdate(item.article.articleId)
                ?: throw NotFoundException("Article not found.")
            action(article, item.quantity)
        }
    }

    private companion object {
        const val PAGE_SIZE = 20
    }
}
