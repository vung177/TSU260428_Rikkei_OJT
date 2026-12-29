package com.example.tsu260428_rikkei_ojt.controller;

import com.example.tsu260428_rikkei_ojt.model.dto.response.ApiResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.PageResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.UserSummaryResponse;
import com.example.tsu260428_rikkei_ojt.model.entity.Role;
import com.example.tsu260428_rikkei_ojt.repository.RoleRepository;
import com.example.tsu260428_rikkei_ojt.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Các API quản lý tài khoản người dùng và phân quyền dành cho ROLE_ADMIN
@RestController
@RequestMapping("/api.myservice.com/v1/admin")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;
    private final RoleRepository roleRepository;

    // Lấy danh sách người dùng (có phân trang và sắp xếp)
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<PageResponse<UserSummaryResponse>>>getUsers(
            @RequestParam(defaultValue="0")int page,
            @RequestParam(defaultValue="10")int size,
            @RequestParam(defaultValue="userId")String sortBy,
            @RequestParam(defaultValue="asc")String direction
    ){
        return ResponseEntity.ok(ApiResponse.ok(userService.getUsers(page,size,sortBy,direction)));
    }

    // Tìm kiếm người dùng theo họ tên
    @GetMapping("/users/search")
    public ResponseEntity<ApiResponse<PageResponse<UserSummaryResponse>>>searchUsers(
            @RequestParam(defaultValue="")String keyword,
            @RequestParam(defaultValue="0")int page,
            @RequestParam(defaultValue="10")int size
    ){
        return ResponseEntity.ok(ApiResponse.ok(userService.searchUsers(keyword,page,size)));
    }

    // Khóa hoặc mở khóa tài khoản người dùng
    @PutMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<UserSummaryResponse>> toggleUserStatus(@PathVariable Long userId, Authentication authentication){
        UserSummaryResponse updated=userService.toggleUserStatus(userId,authentication.getName());
        String msg=Boolean.TRUE.equals(updated.getStatus())?"The username was unlocked":"The username was locked";
        return ResponseEntity.ok(ApiResponse.success(200,msg,updated));
    }

    // Xóa mềm tài khoản người dùng
    @DeleteMapping("/users/{userId}")
    public ResponseEntity<ApiResponse<Void>>deleteUser(@PathVariable Long userId, Authentication authentication){
        userService.deleteUser(userId,authentication.getName());
        return ResponseEntity.ok(ApiResponse.success(200,"User deleted successfully",null));
    }

    // Gán thêm quyền cho người dùng
    @PostMapping("/users/{userId}/role/{roleId}")
    public ResponseEntity<ApiResponse<UserSummaryResponse>>addRoleToUser(@PathVariable Long userId,@PathVariable Long roleId){
        return ResponseEntity.ok(ApiResponse.success(200, "The role was added to user",userService.addRoleToUser(userId,roleId)));
    }

    // Gỡ quyền của người dùng
    @DeleteMapping("/users/{userId}/role/{roleId}")
    public ResponseEntity<ApiResponse<UserSummaryResponse>>removeRoleFromUser(@PathVariable Long userId,@PathVariable Long roleId,Authentication authentication){
        return ResponseEntity.ok(ApiResponse.success(200,"The user's role was removed",userService.removeRoleFromUser(userId,roleId,authentication.getName())));
    }

    // Lấy danh sách toàn bộ quyền trong hệ thống
    @GetMapping("/roles")
    public ResponseEntity<ApiResponse<List<Role>>>getAllRoles(){
        return ResponseEntity.ok(ApiResponse.ok(roleRepository.findAll()));
    }
}
