package com.example.tsu260428_rikkei_ojt.repository;

import com.example.tsu260428_rikkei_ojt.model.entity.OrderStatus;
import com.example.tsu260428_rikkei_ojt.model.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {
    /**
     * Public Queries
     */

    @Query(
            value="select p from Product p join fetch p.category c where p.isDeleted = false and c.status = true",
            countQuery="select count(p) from Product p where p.isDeleted = false and p.category.status = true"
    )
    Page<Product> findAllPublicProducts(Pageable pageable);

    @Query(
            "select p from Product p join fetch p.category c where p.productId = :productId and p.isDeleted = false and c.status = true"
    )
    Optional<Product> findPublicProductById(@Param("productId") Long productId);

    @Query(
            value= """
                select p from Product p join fetch p.category c
                where p.isDeleted=false and c.status = true
                and (lower(p.productName) like lower(concat('%', :keyword, '%'))
                        or lower(coalesce(p.description,'') ) like lower(concat('%', :keyword,'%')))
                """,
            countQuery= """
                select count(p) from Product p
                where p.isDeleted = false and p.category.status = true
                and (lower(p.productName) like lower(concat('%', :keyword, '%'))
                                or lower(coalesce(p.description, '')) like lower(concat('%', :keyword, '%'))) 
                """
    )
    Page<Product> searchPublicProducts(@Param("keyword") String keyword, Pageable pageable);

    @Query(
            value = "select p from Product p join fetch p.category c where p.isDeleted=false and c.status = true and c.categoryId= :categoryId",
            countQuery = "select count(p) from Product p where p.isDeleted = false and p.category.status = true and p.category.categoryId = :categoryId"
    )
    Page<Product> findPublicProductsByCategoryId(@Param("categoryId") Long categoryId, Pageable pageable);

    @Query("select p from Product p join fetch p.category c where p.isDeleted = false and c.status = true and p.isFeatured = true order by p.createdAt desc, p.productId desc ")
    List<Product> findFeaturedProducts(Pageable gapeable);

    @Query("select p from Product p join fetch p.category c where p.isDeleted = false and c.status = true order by p.createdAt desc, p.productId desc")
    List<Product> findNewProducts(Pageable pageable);

    @Query("""
            select p from OrderDetail od
            join od.order o
            join od.product p
            join fetch p.category c
            where o.status = :status AND p.isDeleted = false and c.status = true
            group by p,c
            order by sum(od.orderQuantity) desc
            """)
            List<Product> findBestSellerProducts(@Param("status") OrderStatus status, Pageable pageable);
}
