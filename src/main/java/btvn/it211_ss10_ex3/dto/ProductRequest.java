package btvn.it211_ss10_ex3.dto;
import lombok.Data;

@Data
public class ProductRequest {
    private String name;
    private String sku;
    private Long quantity;
}