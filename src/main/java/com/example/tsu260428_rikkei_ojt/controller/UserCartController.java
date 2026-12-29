package com.example.tsu260428_rikkei_ojt.controller;

import com.example.tsu260428_rikkei_ojt.model.dto.request.AddToCartRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.request.CheckoutRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.request.UpdateCartItemRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.response.ApiResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.CartItemResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.OrderResponse;
import com.example.tsu260428_rikkei_ojt.security.UserDetailsImpl;
import com.example.tsu260428_rikkei_ojt.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Các API quản lý giỏ hàng và đặt hàng (checkout) dành cho khách hàng ROLE_USER
@RestController
@RequestMapping("/api.myservice.com/v1/user/cart")
@RequiredArgsConstructor
public class UserCartController {
    private final CartService cartService;

    // Danh sách sản phẩm trong giỏ hàng hiện tại
    @GetMapping("/list")
    public ResponseEntity<ApiResponse<List<CartItemResponse>>> getCartItems(@AuthenticationPrincipal UserDetailsImpl currentUser){
        return ResponseEntity.ok(ApiResponse.ok(cartService.getCartItems(currentUser.getUserId())));
    }

    // Thêm sản phẩm vào giỏ hàng
    @PostMapping("/add")
    public ResponseEntity<ApiResponse<CartItemResponse>>addToCart(@AuthenticationPrincipal UserDetailsImpl currentUser,@Valid @RequestBody AddToCartRequest request){
        CartItemResponse item=cartService.addToCart(currentUser.getUserId(),request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(201,"Product added successfully",item));
    }

    // Thay đổi số lượng đặt mua của 1 sản phẩm trong giỏ
    @PutMapping("/items/{cartItemId}")
    public ResponseEntity<ApiResponse<CartItemResponse>>updateCartItemQuantity(@AuthenticationPrincipal UserDetailsImpl currentUser, @PathVariable Long cartItemId, @Valid @RequestBody UpdateCartItemRequest request){
        CartItemResponse updated=cartService.updateCartItemQuantity(currentUser.getUserId(),cartItemId,request);
        return ResponseEntity.ok(ApiResponse.success(200,"Product updated successfully",updated));
    }

    // Xóa 1 sản phẩm khỏi giỏ hàng
    @DeleteMapping("/items/{cartItemId}")
    public ResponseEntity<ApiResponse<Void>>removeCartItem(@AuthenticationPrincipal UserDetailsImpl currentUser, @PathVariable Long cartItemId){
        cartService.removeCartItem(currentUser.getUserId(),cartItemId);
        return ResponseEntity.ok(ApiResponse.success(200,"Product deleted successfully",null));
    }

    // Xóa sạch toàn bộ sản phẩm trong giỏ hàng
    @DeleteMapping("/clear")
    public ResponseEntity<ApiResponse<Void>>clearCart(@AuthenticationPrincipal UserDetailsImpl currentUser){
        cartService.clearCart(currentUser.getUserId());
        return ResponseEntity.ok(ApiResponse.success(200,"All products deleted successfully",null));
    }

    // Đặt hàng (nếu không truyền thông tin nhận hàng thì lấy mặc định từ tài khoản user)
    @PostMapping("/checkout")
    public ResponseEntity<ApiResponse<OrderResponse>>checkOut(@AuthenticationPrincipal UserDetailsImpl currentUser,@Valid @RequestBody(required = false) CheckoutRequest request){
        OrderResponse order=cartService.checkout(currentUser.getUserId(),request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(201,"Order placed successfully",order));
    }
}
