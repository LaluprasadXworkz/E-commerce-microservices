package com.mypro.ecomorderservice.service;

import com.mypro.ecomorderservice.client.ProductClient;
import com.mypro.ecomorderservice.dto.CreateOrderRequest;
import com.mypro.ecomorderservice.dto.ProductDto;
import com.mypro.ecomorderservice.entity.Order;
import com.mypro.ecomorderservice.exception.*;
import com.mypro.ecomorderservice.repository.OrderRepository;
import com.mypro.ecomorderservice.service.OrderService;
import com.mypro.ecomorderservice.service.ProductServiceCaller;
import feign.FeignException;
import feign.RetryableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductClient productClient;
    private final ProductServiceCaller productServiceCaller;

    @Override
    @Transactional
    public Order placeOrder(CreateOrderRequest request) {

        // Step 1: Fetch product details
        ProductDto product;

        try {
            product = productServiceCaller.getProductById(request.getProductId());

        } catch (RetryableException ex) {

            log.error("Product Service connection failed while fetching product", ex);

            throw new ProductServiceUnavailableException("Product Service is unavailable or timed out", ex);
        }

        // Step 2: Calculate total amount
        BigDecimal totalAmount = product.getPrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()));

        // Step 3: Deduct product stock
        deductProductStock(request.getProductId(), request.getQuantity());

        // Step 4: Create order
        Order order = new Order();

        order.setProductId(product.getId());
        order.setProductName(product.getProductName());
        order.setPrice(product.getPrice());
        order.setQuantity(request.getQuantity());
        order.setTotalAmount(totalAmount);
        order.setOrderDate(LocalDateTime.now());

        // Step 5: Save order
        try {

            return orderRepository.save(order);

        } catch (RuntimeException ex) {

            log.error("Order saving failed. Attempting stock restoration.", ex);

            // Step 6: Restore stock if order saving fails
            try {

                productClient.restoreStock(request.getProductId(), request.getQuantity());

                log.info("Stock restored successfully for product ID: {}", request.getProductId());

            } catch (RuntimeException restoreException) {

                log.error("Stock restoration failed for product ID: {}", request.getProductId(), restoreException);

                ex.addSuppressed(restoreException);
            }

            throw ex;
        }
    }

    private void deductProductStock(Long productId, Long quantity) {

        try {

            productClient.deductStock(productId, quantity);

            log.info("Stock deducted successfully. Product ID: {}, Quantity: {}", productId, quantity);

        } catch (RetryableException ex) {

            // Important: Log the original Feign exception
            log.error("Feign connection failed while deducting stock. Product ID: {}, Quantity: {}", productId, quantity, ex);

            throw new ProductServiceUnavailableException("Product Service is unavailable while deducting stock", ex);

        } catch (FeignException.NotFound ex) {

            throw new ProductNotFoundException("Product not found: " + productId);

        } catch (FeignException ex) {

            if (ex.status() == 409) {

                throw new InsufficientStockException("Insufficient stock for product: " + productId);
            }

            if (ex.status() >= 500 || ex.status() == -1) {

                throw new ProductServiceErrorException("Product Service encountered an error", ex);
            }

            throw ex;
        }
    }

    @Override
    public Order getOrderById(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new OrderNotFoundException("Order not found: " + id));
    }

    @Override
    public List<Order> getAllOrders() {

        return orderRepository.findAll();
    }
}
