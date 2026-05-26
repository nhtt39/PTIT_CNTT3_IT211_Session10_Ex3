package btvn.it211_ss10_ex3.service;

import btvn.it211_ss10_ex3.dto.*;
import btvn.it211_ss10_ex3.entity.*;
import btvn.it211_ss10_ex3.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class InventoryService {

    @Autowired private ProductRepository productRepository;
    @Autowired private WarehouseKeeperRepository keeperRepository;

    public Product createProduct(ProductRequest req) {
        Product p = new Product();
        p.setName(req.getName()); p.setSku(req.getSku()); p.setQuantity(req.getQuantity());
        return productRepository.save(p);
    }

    public WarehouseKeeper createKeeper(KeeperRequest req) {
        WarehouseKeeper k = new WarehouseKeeper();
        k.setFullName(req.getFullName()); k.setStaffCode(req.getStaffCode());
        return keeperRepository.save(k);
    }

    @Transactional
    public String importStock(InventoryRequest req) {
        checkKeeperExists(req.getKeeperId());

        Product product = productRepository.findBySku(req.getSku())
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy mã SKU: " + req.getSku()));

        product.setQuantity(product.getQuantity() + req.getQuantity());
        productRepository.save(product);

        return "Nhập kho thành công SKU " + req.getSku() + ", số lượng mới: " + product.getQuantity();
    }

    @Transactional
    public String exportStock(InventoryRequest req) {
        try {
            checkKeeperExists(req.getKeeperId());

            Product product = productRepository.findBySku(req.getSku())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy mã SKU: " + req.getSku()));

            // Giả lập chậm hệ thống 600ms để test AOP Performance Alert
            if ("SLOW_TEST".equals(req.getSku())) {
                Thread.sleep(600);
            }

            // Bẫy dữ liệu: Xuất lố hàng
            if (product.getQuantity() < req.getQuantity()) {
                throw new IllegalArgumentException("Số lượng xuất hàng vượt quá tồn kho hiện tại!");
            }

            // Sử dụng Query tối ưu @Modifying đã viết trong Repository
            int updatedRows = productRepository.deductQuantity(req.getSku(), req.getQuantity());

            if (updatedRows > 0) {
                return "Xuất kho thành công SKU " + req.getSku();
            } else {
                throw new RuntimeException("Cập nhật xuất kho thất bại, không có dòng nào bị ảnh hưởng.");
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Tiến trình bị gián đoạn", e);
        } catch (DataAccessException e) {
            // Đẩy lỗi Database lên để AOP bắt thành ERROR
            log.error("Lỗi tương tác Database khi xuất kho SKU {}: {}", req.getSku(), e.getMessage());
            throw e;
        }
    }

    public List<Product> getLowStockAlert() {
        return productRepository.findByQuantityLessThan(5L);
    }

    private void checkKeeperExists(Long keeperId) {
        if (!keeperRepository.existsById(keeperId)) {
            throw new IllegalArgumentException("Không tìm thấy nhân viên kho có ID: " + keeperId);
        }
    }
}