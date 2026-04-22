package javastart.repair.repairform;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
public class RepairRequestForm {

    private Long id;

    private LocalDate requestDate;

    @NotBlank
    private String siteName;

    @NotBlank
    private String maintenanceType; // 하자 / 유지보수

    @NotBlank
    private String paymentType; // 유상 / 무상

    @Valid
    private List<RepairProductRow> products = new ArrayList<>();
}
