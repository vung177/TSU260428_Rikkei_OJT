package com.example.tsu260428_rikkei_ojt.repository;

import com.example.tsu260428_rikkei_ojt.model.entity.ShoppingCart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ShoppingCartRepository extends JpaRepository<ShoppingCart, Long> {
    @Query("""
    select sc from ShoppingCart sc
        join fetch sc.product p
            join fetch p.category c
                where sc.user.userId=:userId
                    order by sc.shoppingCartId asc
    """)
    List<ShoppingCart> findAllByUserIdWithProduct(@Param("userId")Long userId);
    Optional<ShoppingCart> findByUserUserIdAndProductProductId(Long userId, Long productId);

    @Query("""
    select sc from ShoppingCart sc
        join fetch sc.product p
            where sc.shoppingCartId=:cartItemId and sc.user.userId=:userId
    """)
    Optional<ShoppingCart>findByIdAndUserId(@Param("cartItemId")Long cartItemId,@Param("userId")Long userId);

    @Modifying
    @Query("delete from ShoppingCart sc where sc.user.userId=:userId")
    void deleteAllByUserId(@Param("userId")Long userId);

}
