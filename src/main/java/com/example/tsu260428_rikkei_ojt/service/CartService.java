package com.example.tsu260428_rikkei_ojt.service;

import com.example.tsu260428_rikkei_ojt.exception.BadRequestException;
import com.example.tsu260428_rikkei_ojt.exception.ResourceNotFoundException;
import com.example.tsu260428_rikkei_ojt.model.dto.request.AddToCartRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.request.CheckoutRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.request.UpdateCartItemRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.response.CartItemResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.OrderResponse;
import com.example.tsu260428_rikkei_ojt.model.entity.*;
import com.example.tsu260428_rikkei_ojt.repository.OrderRepository;
import com.example.tsu260428_rikkei_ojt.repository.ProductRepository;
import com.example.tsu260428_rikkei_ojt.repository.ShoppingCartRepository;
import com.example.tsu260428_rikkei_ojt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// Xử lý toàn bộ nghiệp vụ giỏ hàng và giao dịch đặt hàng (checkout) của người dùng
@Service @RequiredArgsConstructor
public class CartService {
    private final ShoppingCartRepository shoppingCartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    // Lấy danh sách các sản phẩm hiện có trong giỏ hàng của user
    @Transactional(readOnly=true)
    public List<CartItemResponse>getCartItems(Long userId){
        return shoppingCartRepository.findAllByUserIdWithProduct(userId).stream()
                .map(CartItemResponse::from)
                .toList();
    }

    // Thêm sản phẩm vào giỏ (nếu đã có sẵn trong giỏ thì cộng dồn số lượng)
    @Transactional
    public CartItemResponse addToCart(Long userId, AddToCartRequest request){
        User user=userRepository.findById(userId)
                .filter(u->!Boolean.TRUE.equals(u.getIsDeleted()))
                .orElseThrow(()->new ResourceNotFoundException("User not found"));

        Product product=productRepository.findById(request.getProductId())
                .filter(p->!Boolean.TRUE.equals(p.getIsDeleted())&&Boolean.TRUE.equals(p.getCategory().getStatus()))
                .orElseThrow(()->new ResourceNotFoundException("Active product not found with this Id: "+request.getProductId()));

        // Kiểm tra sản phẩm đã nằm trong giỏ của user chưa để cộng dồn số lượng
        ShoppingCart cartItem=shoppingCartRepository.findByUserUserIdAndProductProductId(userId,product.getProductId()).orElse(null);

        int newQuantity=request.getQuantity()+(cartItem!=null ? cartItem.getOrderQuantity():0);

        if(newQuantity>product.getStockQuantity()) throw new BadRequestException("Quantity exceeds available stock ("+product.getStockQuantity()+")");
        if(cartItem==null){
            cartItem=ShoppingCart.builder()
                    .user(user)
                    .product(product)
                    .orderQuantity(newQuantity)
                    .build();
        } else cartItem.setOrderQuantity(newQuantity);
        return  CartItemResponse.from(shoppingCartRepository.save(cartItem));
    }

    // Cập nhật số lượng đặt mua của 1 món hàng trong giỏ
    @Transactional
    public CartItemResponse updateCartItemQuantity(Long userId,Long cartItemId,UpdateCartItemRequest request){
        ShoppingCart cartItem=shoppingCartRepository.findByIdAndUserId(cartItemId,userId).orElseThrow(()->new ResourceNotFoundException("Product not found in cart with ID: "+cartItemId));

        Product product=cartItem.getProduct();
        if(Boolean.TRUE.equals(product.getIsDeleted())) throw new BadRequestException("This product has been discontinue");
        if(request.getQuantity()>product.getStockQuantity()) throw new BadRequestException("Quantity exceeds available stock ("+product.getStockQuantity()+")");
        cartItem.setOrderQuantity(request.getQuantity());
        return CartItemResponse.from(shoppingCartRepository.save(cartItem));
    }

    // Xóa 1 sản phẩm khỏi giỏ hàng (chỉ xóa được món thuộc về chính user đó)
    @Transactional
    public void removeCartItem(Long userId,Long cartItemId){
        ShoppingCart cartItem=shoppingCartRepository.findByIdAndUserId(cartItemId,userId).orElseThrow(()->new ResourceNotFoundException("Product not found in cart with ID: "+cartItemId));
        shoppingCartRepository.delete(cartItem);
    }

    // Xóa toàn bộ sản phẩm trong giỏ hàng của user
    @Transactional
    public void clearCart(Long userId) {shoppingCartRepository.deleteAllByUserId(userId);}

    // Đặt hàng từ giỏ hiện tại: tính tổng tiền, tạo đơn WAITING, trừ tồn kho và làm trống giỏ
    @Transactional
    public OrderResponse checkout(Long userId, CheckoutRequest request){
        User user=userRepository.findById(userId).orElseThrow(()->new ResourceNotFoundException("User not found"));
        List<ShoppingCart>cartItems=shoppingCartRepository.findAllByUserIdWithProduct(userId);

        if(cartItems.isEmpty()) throw new BadRequestException("Your cart is empty. Unable to place order");
        BigDecimal totalPrice=BigDecimal.ZERO;

        for(ShoppingCart item:cartItems){
            Product product=item.getProduct();
            if(Boolean.TRUE.equals(product.getIsDeleted())||!Boolean.TRUE.equals(product.getCategory().getStatus())){
                throw new BadRequestException("Product is unavailable: " + product.getProductName());
            }
            if(item.getOrderQuantity()>product.getStockQuantity()) throw new BadRequestException("Not enough stock for " + product.getProductName() + " (left: "+product.getStockQuantity()+")");
            BigDecimal lineTotal=product.getUnitPrice().multiply(BigDecimal.valueOf(item.getOrderQuantity()));
            totalPrice=totalPrice.add(lineTotal);
        }

        // Nếu khách để trống thông tin người nhận thì lấy mặc định từ hồ sơ tài khoản
        String receiveName=(request!=null && StringUtils.hasText(request.getReceiveName())) ? request.getReceiveName().trim() : user.getFullname();
        String receiveAddress=(request!=null && StringUtils.hasText(request.getReceiveAddress())) ? request.getReceiveAddress().trim() : user.getAddress();
        String receivePhone=(request!=null && StringUtils.hasText(request.getReceivePhone())) ?request.getReceivePhone().trim() : user.getPhone();
        String note=request!=null ? request.getNote():null;

        Order order= Order.builder()
                .serialNumber(UUID.randomUUID().toString())
                .user(user)
                .totalPrice((totalPrice))
                .status(OrderStatus.WAITING)
                .note(note)
                .receiveName(receiveName)
                .receiveAddress(receiveAddress)
                .receivePhone(receivePhone)
                .receivedAt(LocalDateTime.now().plusDays(4))
                .orderDetails(new ArrayList<>())
                .build();

        // Lưu đơn hàng trước để lấy mã orderId gán cho chi tiết đơn hàng
        Order savedOrder=orderRepository.save(order);
        for(ShoppingCart item:cartItems){
            Product product=item.getProduct();
            // Trừ kho trực tiếp bằng câu UPDATE để tránh bán lố khi nhiều người đặt cùng lúc
            if(productRepository.decreaseStock(product.getProductId(),item.getOrderQuantity())==0){
                throw new BadRequestException("Not enough stock for "+product.getProductName()+" (left: "+product.getStockQuantity()+")");
            }
            // Chốt cứng tên và giá sản phẩm tại thời điểm mua vào chi tiết hóa đơn
            OrderDetail detail=OrderDetail.builder()
                    .id(new OrderDetailId(savedOrder.getOrderId(),product.getProductId()))
                    .order(savedOrder)
                    .product(product)
                    .name(product.getProductName())
                    .unitPrice(product.getUnitPrice())
                    .orderQuantity(item.getOrderQuantity())
                    .build();

            savedOrder.getOrderDetails().add(detail);
        }
            savedOrder=orderRepository.save(savedOrder);
            shoppingCartRepository.deleteAllByUserId(userId);
            return OrderResponse.from(savedOrder);
    }
}
