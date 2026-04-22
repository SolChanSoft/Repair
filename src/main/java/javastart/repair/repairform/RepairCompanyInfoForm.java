package javastart.repair.repairform;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RepairCompanyInfoForm {

    private Long id;

    @NotBlank
    private String companyName;

    @NotBlank
    private String requesterName;

    @NotBlank
    private String phoneNumber;

    @NotBlank
    private String shippingAddress;
}
