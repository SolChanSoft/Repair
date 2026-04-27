package javastart.repair.repairform;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
public class RepairRequestForm {

    private Long id;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate requestDate;

    @NotBlank
    private String siteName;

    @NotBlank
    private String maintenanceType; // 하자 / 유지보수

    @NotBlank
    private String paymentType; // 유상 / 무상

    @NotBlank
    private String status = "접수"; // 접수 / 수리중 / 수리완료 / 출고완료 / 보류 / 대여

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate completedDate;

    private String repairContent;

    @Valid
    private List<RepairProductRow> products = new ArrayList<>();
}
