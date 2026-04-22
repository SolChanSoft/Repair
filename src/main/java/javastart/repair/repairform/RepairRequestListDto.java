package javastart.repair.repairform;

import java.time.LocalDateTime;

public record RepairRequestListDto(
        Long id,
        String siteName,
        String maintenanceType,
        String paymentType,
        Long productCount,
        LocalDateTime createdAt
) {
}
