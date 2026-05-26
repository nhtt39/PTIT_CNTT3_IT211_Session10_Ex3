package btvn.it211_ss10_ex3.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "warehouse_keepers")
@Data
public class WarehouseKeeper {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;

    @Column(unique = true, nullable = false)
    private String staffCode;
}