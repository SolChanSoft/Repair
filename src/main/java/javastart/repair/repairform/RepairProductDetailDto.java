package javastart.repair.repairform;

public record RepairProductDetailDto(
        Long id,
        String boardName,
        String serialNo,
        String defectContent
) {
}
