package com.example.tsu260428_rikkei_ojt.service;

import com.example.tsu260428_rikkei_ojt.exception.BadRequestException;
import com.example.tsu260428_rikkei_ojt.exception.DuplicateResourceException;
import com.example.tsu260428_rikkei_ojt.exception.ResourceNotFoundException;
import com.example.tsu260428_rikkei_ojt.model.dto.request.ChangePasswordRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.request.UpdateAccountRequest;
import com.example.tsu260428_rikkei_ojt.model.dto.response.PageResponse;
import com.example.tsu260428_rikkei_ojt.model.dto.response.UserSummaryResponse;
import com.example.tsu260428_rikkei_ojt.model.entity.Role;
import com.example.tsu260428_rikkei_ojt.model.entity.User;
import com.example.tsu260428_rikkei_ojt.repository.RoleRepository;
import com.example.tsu260428_rikkei_ojt.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly=true)
    public PageResponse<UserSummaryResponse>getUsers(int page,int size,String sortBy,String direction){
        Sort.Direction sortDirection="desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC:Sort.Direction.ASC;
        Pageable pageable= PageRequest.of(page,size,Sort.by(sortDirection,sortBy));
        Page<UserSummaryResponse>result=userRepository.findAllByIsDeletedFalse(pageable).map(UserSummaryResponse::from);
        return PageResponse.from(result);
    }

    @Transactional(readOnly=true)
    public PageResponse<UserSummaryResponse>searchUsers(String keyword,int page,int size){
        String safeKeyword=keyword==null?"":keyword.trim();
        Pageable pageable=PageRequest.of(page,size,Sort.by(Sort.Direction.ASC,"userId"));
        Page<UserSummaryResponse>result=userRepository.findAllByIsDeletedFalseAndFullnameContainingIgnoreCase(safeKeyword,pageable).map(UserSummaryResponse::from);
        return PageResponse.from(result);
    }

    @Transactional
    public UserSummaryResponse toggleUserStatus(Long userId,String currentAdminUsername){
        User user=userRepository.findById(userId)
                .filter(u->!Boolean.TRUE.equals(u.getIsDeleted()))
                .orElseThrow(()->new ResourceNotFoundException("Cannot find username with this Id: "+userId));
        if(user.getUsername().equalsIgnoreCase(currentAdminUsername)) throw new BadRequestException("Cannot lock the admin account");
        user.setStatus(!Boolean.TRUE.equals(user.getStatus()));
        return UserSummaryResponse.from(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long userId,String currentAdminUsername){
        User user=userRepository.findById(userId).filter(u->!Boolean.TRUE.equals(u.getIsDeleted())).orElseThrow(()->new ResourceNotFoundException("Cannot find username with this Id: "+userId));
        if(user.getUsername().equalsIgnoreCase(currentAdminUsername)){
            throw new BadRequestException("Cannot delete your own admin account");
        }
        user.setIsDeleted(true);
        user.setStatus(false);
        userRepository.save(user);
    }

    @Transactional
    public UserSummaryResponse addRoleToUser(Long userId,Long roleId){
        User user=userRepository.findById(userId)
                .filter(u->!Boolean.TRUE.equals(u.getIsDeleted()))
                .orElseThrow(()->new ResourceNotFoundException("Cannot find username with this Id: "+userId));
        Role role=roleRepository.findById(roleId).orElseThrow(()->new ResourceNotFoundException("Cantnot find role with this Id: "+roleId));
        boolean alreadyHasRole=user.getRoles().stream().anyMatch(r->r.getRoleId().equals(roleId));
        if(alreadyHasRole) throw new BadRequestException("The user already had the role "+role.getRoleName());
        user.getRoles().add(role);
        return UserSummaryResponse.from(userRepository.save(user));
    }

    @Transactional
    public UserSummaryResponse removeRoleFromUser(Long userId,Long roleId,String currentAdminUsername){
        User user=userRepository.findById(userId)
                .filter(u->!Boolean.TRUE.equals(u.getIsDeleted())).orElseThrow(()->new ResourceNotFoundException("Cannot find username with this Id: "+userId));
        Role role=roleRepository.findById(roleId).orElseThrow(()->new ResourceNotFoundException("Cantnot find role with this Id: "+roleId));
        boolean hasRole=user.getRoles().stream().anyMatch(r->r.getRoleId().equals(roleId));
        if(!hasRole) throw new BadRequestException("The user has no role "+role.getRoleName());
        if(user.getRoles().size()<=1) throw new BadRequestException("The user has to have at least 1 role, cannot delete the last role "+role.getRoleName());

        // Chặn admin tự gỡ role của mình
        if (user.getUsername().equalsIgnoreCase(currentAdminUsername)) {
            throw new BadRequestException("Cannot remove role from your own account");
        }
        user.getRoles().removeIf(r->r.getRoleId().equals(roleId));
        return UserSummaryResponse.from(userRepository.save(user));
    }

    @Transactional(readOnly=true)
    public UserSummaryResponse getAccount(Long userId){
        User user=userRepository.findById(userId).filter(u->!Boolean.TRUE.equals(u.getIsDeleted())).orElseThrow(()->new ResourceNotFoundException("Cannot find this account"));
        return UserSummaryResponse.from(user);
    }

    @Transactional
    public UserSummaryResponse updateAccount(Long userId, UpdateAccountRequest request){
        User user=userRepository.findById(userId).filter(u->!Boolean.TRUE.equals(u.getIsDeleted())).orElseThrow(()->new ResourceNotFoundException("Cannot find this account"));
        String email=request.getEmail().trim();
        String phone=request.getPhone().trim();

        if(userRepository.existsByEmailAndUserIdNot(email,userId))throw new DuplicateResourceException("Email or Phone number already exists"+email);
        if(userRepository.existsByPhoneAndUserIdNot(phone,userId))throw new DuplicateResourceException("Phone number already exists"+phone);
        user.setEmail(email);
        user.setFullname(request.getFullname().trim());
        user.setPhone(phone);
        user.setAddress(request.getAddress().trim());
        user.setAvatar(request.getAvatar());
        return UserSummaryResponse.from(userRepository.save(user));

    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request){
        User user=userRepository.findById(userId).filter(u->!Boolean.TRUE.equals(u.getIsDeleted())).orElseThrow(()->new ResourceNotFoundException("Cannot find this account"));
        if(!passwordEncoder.matches(request.getOldPass(),user.getPassword())) throw new BadRequestException("Old password doesn't match");
        if(!request.getNewPass().equals(request.getConfirmNewPass())) throw new BadRequestException("Confirm password doesn't match");
        if(request.getOldPass().equals(request.getNewPass())) throw new BadRequestException("New password have to be different old password");
        user.setPassword(passwordEncoder.encode(request.getNewPass()));
        user.setPasswordChangedAt(Instant.now().truncatedTo(ChronoUnit.SECONDS));
        userRepository.save(user);
    }
}
