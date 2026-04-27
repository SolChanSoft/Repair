package javastart.repair.repairform;

import java.time.LocalDate;
import java.util.List;

public record RepairRequestDetailDto(
        Long id,
        LocalDate requestDate,
        String siteName,
        String maintenanceType,
        String paymentType,
        String status,
        LocalDate completedDate,
        List<RepairProductDetailDto> products
) {
}
