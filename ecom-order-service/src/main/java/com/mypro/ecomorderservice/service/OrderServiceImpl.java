
package com.mypro.ecomorderservice.service;

import com.mypro.ecomorderservice.client.ProductClient;
import com.mypro.ecomorderservice.dto.CreateOrderRequest;
import com.mypro.ecomorderservice.dto.ProductDto;
import com.mypro.ecomorderservice.entity.Order;
import com.mypro.ecomorderservice.exception.InsufficientStockException;
import com.mypro.ecomorderservice.exception.OrderNotFoundException;
import com.mypro.ecomorderservice.exception.ProductNotFoundException;
import com.mypro.ecomorderservice.exception.ProductServiceUnavailableException;
import com.mypro.ecomorderservice.exception.ProductServiceErrorException;
import com.mypro.ecomorderservice.repository.OrderRepository;

import feign.FeignException;
import feign.RetryableException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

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
    public Order placeOrder(CreateOrderRequest request) {

        // Step 1: Fetch product details through Retry + Circuit Breaker.
        ProductDto product;

        try {
            product = productServiceCaller.getProductById(
                    request.getProductId()
            );

        } catch (RetryableException ex) {

            throw new ProductServiceUnavailableException(
                    "Product Service is unavailable or timed out", ex
            );

        } catch (FeignException.NotFound ex) {

            throw new ProductNotFoundException(
                    "Product not found with id: " + request.getProductId()
            );

        } catch (FeignException ex) {

            if (ex.status() >= 500 || ex.status() == -1) {
                throw new ProductServiceErrorException(
                        "Product Service returned an error", ex
                );
            }

            throw ex;
        }

        // Step 2: Calculate order amount.
        BigDecimal totalAmount = product.getPrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()));

        // Step 3: Deduct stock from Product Service.
        deductProductStock(
                request.getProductId(),
                request.getQuantity()
        );

        // Step 4: Prepare order.
        Order order = new Order();
        order.setProductId(product.getId());
        order.setProductName(product.getProductName());
        order.setPrice(product.getPrice());
        order.setQuantity(request.getQuantity());
        order.setTotalAmount(totalAmount);
        order.setOrderDate(LocalDateTime.now());

        // Step 5: Save order.
        return orderRepository.save(order);
    }

    private void deductProductStock(Long productId, Long quantity) {

        try {

            productClient.deductStock(productId, quantity);

            log.info(
                    "Stock deducted successfully. Product ID: {}, Quantity: {}",
                    productId,
                    quantity
            );

        } catch (RetryableException ex) {

            log.error(
                    "Stock deduction communication failure. Product ID: {}, Quantity: {}",
                    productId,
                    quantity,
                    ex
            );

            throw new ProductServiceUnavailableException(
                    "Product Service is unavailable while deducting stock",
                    ex
            );

        } catch (FeignException.NotFound ex) {

            throw new ProductNotFoundException(
                    "Product not found with id: " + productId
            );

        } catch (FeignException ex) {

            if (ex.status() == 409) {

                throw new InsufficientStockException(
                        "Insufficient stock for product: " + productId
                );
            }

            if (ex.status() >= 500 || ex.status() == -1) {

                log.error(
                        "Product Service error during stock deduction. Product ID: {}",
                        productId,
                        ex
                );

                throw new ProductServiceErrorException(
                        "Product Service failed while deducting stock",
                        ex
                );
            }

            throw ex;
        }
    }

    @Override
    public Order getOrderById(Long id) {

        return orderRepository.findById(id)
                .orElseThrow(() ->
                        new OrderNotFoundException("Order not found: " + id)
                );
    }

    @Override
    public List<Order> getAllOrders() {

        return orderRepository.findAll();
    }
}
