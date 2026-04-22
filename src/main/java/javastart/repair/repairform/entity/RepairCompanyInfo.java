package javastart.repair.repairform.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
public class RepairCompanyInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String companyName;

    private String requesterName;

    private String phoneNumber;

    private String shippingAddress;  //택배 발송 주소

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
