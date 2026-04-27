package javastart.repair.repairform.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
public class RepairRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate requestDate;

    private String siteName;

    private String maintenanceType;

    private String paymentType;

    private String status = "접수";

    private LocalDate completedDate;

    @Column(columnDefinition = "TEXT")
    private String repairContent;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "repairRequest", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RepairProduct> products = new ArrayList<>();

    public void addProduct(RepairProduct product) {
        products.add(product);
        product.setRepairRequest(this);
    }

    public void clearProducts() {
        products.clear();
    }
}
