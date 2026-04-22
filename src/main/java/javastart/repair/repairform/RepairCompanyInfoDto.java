package javastart.repair.repairform;

public record RepairCompanyInfoDto(
        Long id,
        String companyName,
        String requesterName,
        String phoneNumber,
        String shippingAddress
) {
}