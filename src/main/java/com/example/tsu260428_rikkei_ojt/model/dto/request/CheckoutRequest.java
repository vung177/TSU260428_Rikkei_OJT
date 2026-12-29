package com.example.tsu260428_rikkei_ojt.model.dto.request;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Thông tin người nhận khi đặt hàng (nếu để trống sẽ lấy mặc định từ hồ sơ user)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CheckoutRequest {
    @Size(max=100,message="Recipient name cannot exceed 100 characters")
    private String receiveName;

    @Size(max=255,message="Shipping address cannot exceed 255 characters")
    private String receiveAddress;

    // Cho phép bỏ trống (^$), hoặc nếu nhập phải đúng định dạng số điện thoại 10 số
    @Pattern(regexp="^$|^(0|\\+84)(3|5|7|8|9)[0-9]{8}$",message="Invalid recipient phone number")
    private String receivePhone;

    @Size(max=100,message="Notes cannot exceed 100 characters")
    private String note;
}
