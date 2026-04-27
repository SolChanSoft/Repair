package javastart.repair.repairform;

import lombok.Data;

@Data
public class RepairProductRow {
    private Long id;
    private String boardName;
    private String serialNo;
    private String defectContent;

    public void setSerialNo(String serialNo) {
        this.serialNo = serialNo == null ? null : serialNo.toUpperCase();
    }
}
