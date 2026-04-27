package javastart.repair.repairform;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record RepairRequestListDto(
        Long id,
        String siteName,
        String maintenanceType,
        String paymentType,
        String status,
        LocalDate completedDate,
        Long productCount,
        LocalDateTime createdAt
) {
}
