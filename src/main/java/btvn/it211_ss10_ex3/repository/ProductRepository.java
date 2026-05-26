package btvn.it211_ss10_ex3.repository;

import btvn.it211_ss10_ex3.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findBySku(String sku);

    // Truy vấn lấy danh sách cảnh báo tồn kho < 5
    List<Product> findByQuantityLessThan(Long threshold);

    // Tối ưu hóa Database: Cập nhật thẳng vào DB, không cần lấy Object lên RAM
    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.quantity = p.quantity - :deductAmount WHERE p.sku = :sku")
    int deductQuantity(@Param("sku") String sku, @Param("deductAmount") Long deductAmount);
}