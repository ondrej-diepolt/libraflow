package cz.cvut.fel.nss.libraflow.order.rest;

import cz.cvut.fel.nss.libraflow.common.dto.OrderCreateDto;
import cz.cvut.fel.nss.libraflow.common.dto.OrderDto;
import cz.cvut.fel.nss.libraflow.common.exception.ForbiddenException;
import cz.cvut.fel.nss.libraflow.common.security.JwtClaimsUtils;
import cz.cvut.fel.nss.libraflow.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // UC-01: výpůjčka knihy – pouze MEMBER
    @PostMapping
    public ResponseEntity<OrderDto> borrowBook(@Valid @RequestBody OrderCreateDto dto) {
        Long userId = JwtClaimsUtils.currentUserId();
        OrderDto created = orderService.createOrder(userId, dto);
        return ResponseEntity
                .created(URI.create("/api/v1/orders/" + created.getId()))
                .body(created);
    }

    // FR-09: historie vlastních výpůjček
    @GetMapping("/my")
    public List<OrderDto> myOrders() {
        Long userId = JwtClaimsUtils.currentUserId();
        return orderService.getOrdersByUser(userId);
    }

    // UC-03: vrácení knihy
    @PatchMapping("/{orderId}/return")
    public ResponseEntity<OrderDto> returnBook(@PathVariable Long orderId) {
        Long userId = JwtClaimsUtils.currentUserId();
        OrderDto returned = orderService.returnBook(orderId, userId);
        return ResponseEntity.ok(returned);
    }

    // FR-10: admin vidí všechny výpůjčky
    @GetMapping
    public List<OrderDto> getAllOrders() {
        requireAdmin();
        return orderService.getAllOrders();
    }

    // FR-10: admin vidí detail výpůjčky
    @GetMapping("/{orderId}")
    public OrderDto getById(@PathVariable Long orderId) {
        requireAdmin();
        return orderService.toDto(orderService.findById(orderId));
    }

    private void requireAdmin() {
        if (!JwtClaimsUtils.isAdmin()) throw new ForbiddenException("Admin role required");
    }
}
