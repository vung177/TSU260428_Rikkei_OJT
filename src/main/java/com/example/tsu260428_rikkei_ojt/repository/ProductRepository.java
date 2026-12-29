package com.example.tsu260428_rikkei_ojt.repository;

import com.example.tsu260428_rikkei_ojt.model.entity.OrderStatus;
import com.example.tsu260428_rikkei_ojt.model.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

// Giao tiếp DB và các truy vấn tìm kiếm, thống kê, trừ kho cho bảng sản phẩm (products)
public interface ProductRepository extends JpaRepository<Product, Long> {
    boolean existsByProductNameIgnoreCase(String productName);
    boolean existsByProductNameIgnoreCaseAndProductIdNot(String productName,Long productId);

    // Lấy danh sách sản phẩm cho Admin (kèm danh mục, bỏ qua sản phẩm đã xóa mềm)
    @Query(
            value = "select p from Product p join fetch p.category where p.isDeleted = false",
            countQuery = "select count(p) from Product p where p.isDeleted = false"
    )
    Page<Product> findAllAdminProducts(Pageable pageable);

    // Lấy danh sách sản phẩm đang bán cho khách (chưa xóa mềm và danh mục đang mở)
    @Query(
            value = "select p from Product p join fetch p.category c where p.isDeleted = false and c.status = true",
            countQuery = "select count(p) from Product p where p.isDeleted = false and p.category.status = true"
    )
    Page<Product> findAllUserProducts(Pageable pageable);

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
    Page<Product> searchUserProducts(@Param("keyword") String keyword, Pageable pageable);

    @Query(
            value = "select p from Product p join fetch p.category c where p.isDeleted=false and c.status = true and c.categoryId= :categoryId",
            countQuery = "select count(p) from Product p where p.isDeleted = false and p.category.status = true and p.category.categoryId = :categoryId"
    )
    Page<Product> findUserProductsByCategoryId(@Param("categoryId") Long categoryId, Pageable pageable);

    @Query("select p from Product p join fetch p.category c where p.isDeleted = false and c.status = true and p.isFeatured = true order by p.createdAt desc, p.productId desc ")
    List<Product> findFeaturedProducts(Pageable pageable);

    @Query("select p from Product p join fetch p.category c where p.isDeleted = false and c.status = true order by p.createdAt desc, p.productId desc")
    List<Product> findNewProducts(Pageable pageable);

    // Thống kê sản phẩm bán chạy theo tổng số lượng bán trên các đơn hàng thành công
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

    // Trừ tồn kho trực tiếp dưới DB khi đặt hàng (chỉ trừ khi số lượng tồn >= số lượng mua)
    @Modifying
    @Query("update Product p set p.stockQuantity=p.stockQuantity-:qty where p.productId=:id and p.stockQuantity>=:qty")
    int decreaseStock(@Param("id")Long id,@Param("qty")int qty);
}
