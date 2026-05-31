package SpringBootBE.BackEnd.controller;

import SpringBootBE.BackEnd.Service.OrderDetailService;
import SpringBootBE.BackEnd.Service.OrderService;
import SpringBootBE.BackEnd.config.JwtTokenService;
import SpringBootBE.BackEnd.model.Order;
import SpringBootBE.BackEnd.model.OrderDetail;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/order-details")
@CrossOrigin
@Transactional
public class OrderDetailController {

    private final OrderDetailService orderDetailService;
    private final OrderService orderService;
    private final JwtTokenService jwtTokenService;

    public OrderDetailController(OrderDetailService orderDetailService,
                                 OrderService orderService,
                                 JwtTokenService jwtTokenService) {
        this.orderDetailService = orderDetailService;
        this.orderService = orderService;
        this.jwtTokenService = jwtTokenService;
    }

    @GetMapping
    public ResponseEntity<?> getAllOrderDetails(@RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!authPrincipal.isAdmin()) {
            return forbidden("Chỉ Admin được xem toàn bộ chi tiết đơn hàng.");
        }
        return ResponseEntity.ok(orderDetailService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOrderDetailById(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                                @PathVariable Integer id) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }

        OrderDetail orderDetail = orderDetailService.findById(id);
        if (orderDetail == null) {
            return ResponseEntity.notFound().build();
        }
        if (!canAccessOrder(authPrincipal, orderDetail.getOrder())) {
            return forbidden("Bạn không có quyền xem chi tiết đơn hàng này.");
        }
        return ResponseEntity.ok(orderDetail);
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<?> getOrderDetailsByOrder(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                                    @PathVariable Integer orderId) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }

        Order order = orderService.findById(orderId);
        if (order == null) {
            return ResponseEntity.notFound().build();
        }
        if (!canAccessOrder(authPrincipal, order)) {
            return forbidden("Bạn không có quyền xem chi tiết đơn hàng này.");
        }
        return ResponseEntity.ok(orderDetailService.findByOrderId(orderId));
    }

    @GetMapping("/course/{courseId}")
    public ResponseEntity<?> getOrderDetailsByCourse(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                                     @PathVariable Integer courseId) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!authPrincipal.isAdmin()) {
            return forbidden("Chỉ Admin được xem chi tiết đơn hàng theo khóa học.");
        }
        return ResponseEntity.ok(orderDetailService.findByCourseId(courseId));
    }

    @PostMapping
    public ResponseEntity<?> createOrderDetail(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                               @Valid @RequestBody OrderDetail orderDetail) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!authPrincipal.isAdmin()) {
            return forbidden("Chỉ Admin được tạo chi tiết đơn hàng thủ công.");
        }
        return ResponseEntity.ok(orderDetailService.save(orderDetail));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateOrderDetail(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                               @PathVariable Integer id,
                                               @Valid @RequestBody OrderDetail orderDetail) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!authPrincipal.isAdmin()) {
            return forbidden("Chỉ Admin được cập nhật chi tiết đơn hàng.");
        }

        OrderDetail existingOrderDetail = orderDetailService.findById(id);
        if (existingOrderDetail == null) {
            return ResponseEntity.notFound().build();
        }
        orderDetail.setId(id);
        return ResponseEntity.ok(orderDetailService.update(orderDetail));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteOrderDetail(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                               @PathVariable Integer id) {
        JwtTokenService.AuthPrincipal authPrincipal = requireAuthenticatedUser(authorizationHeader);
        if (authPrincipal == null) {
            return unauthorized("Token không hợp lệ hoặc đã hết hạn.");
        }
        if (!authPrincipal.isAdmin()) {
            return forbidden("Chỉ Admin được xóa chi tiết đơn hàng.");
        }

        orderDetailService.delete(id);
        return ResponseEntity.ok().build();
    }

    private boolean canAccessOrder(JwtTokenService.AuthPrincipal authPrincipal, Order order) {
        if (authPrincipal.isAdmin()) {
            return true;
        }
        Integer ownerId = order != null && order.getUser() != null ? order.getUser().getId() : null;
        return Objects.equals(authPrincipal.userId(), ownerId);
    }

    private JwtTokenService.AuthPrincipal requireAuthenticatedUser(String authorizationHeader) {
        try {
            return jwtTokenService.parseAuthorizationHeader(authorizationHeader);
        } catch (IllegalArgumentException exception) {
            return null;
        }
    }

    private ResponseEntity<Map<String, Object>> unauthorized(String message) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorBody(message));
    }

    private ResponseEntity<Map<String, Object>> forbidden(String message) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorBody(message));
    }

    private Map<String, Object> errorBody(String message) {
        LinkedHashMap<String, Object> body = new LinkedHashMap<>();
        body.put("message", message);
        body.put("success", false);
        return body;
    }
}
