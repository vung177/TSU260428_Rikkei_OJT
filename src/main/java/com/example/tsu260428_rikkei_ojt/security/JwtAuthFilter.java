package com.example.tsu260428_rikkei_ojt.security;


import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;

// Bộ lọc chạy đầu mỗi request để kiểm tra JWT token trên header và gắn thông tin đăng nhập
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtProvider jwtProvider;
    private final UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        // Tách chuỗi token phía sau tiền tố "Bearer " (7 ký tự) trong header Authorization
        String bearer = request.getHeader("Authorization");
        String token = (StringUtils.hasText(bearer) && bearer.startsWith("Bearer ")) ? bearer.substring(7) : null;

        if(StringUtils.hasText(token)&&jwtProvider.validateToken(token)){
            String username = jwtProvider.getUsernameFromToken(token);
            UserDetailsImpl userDetails = (UserDetailsImpl)userDetailsService.loadUserByUsername(username);
            // Từ chối các token cũ được cấp trước thời điểm người dùng đổi mật khẩu gần nhất
            Instant changedAt=userDetails.getPasswordChangedAt();
            boolean tokenStillGood=changedAt==null||!jwtProvider.getIssuedAt(token).isBefore(changedAt);

            // Chỉ lưu thông tin xác thực vào SecurityContext khi tài khoản còn hoạt động và không bị khóa
            if(userDetails.isEnabled()&&userDetails.isAccountNonLocked()&&tokenStillGood){
                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,userDetails.getAuthorities()
                        );
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }
        // Cho phép request tiếp tục đi qua các chốt kiểm tra tiếp theo
        filterChain.doFilter(request,response);
    }
}
