package javastart.repair.repairform.service;

import javastart.repair.repairform.RepairCompanyInfoDto;
import javastart.repair.repairform.RepairCompanyInfoForm;
import javastart.repair.repairform.entity.RepairCompanyInfo;
import javastart.repair.repairform.repository.RepairCompanyInfoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class RepairCompanyInfoService {

    private final RepairCompanyInfoRepository repairCompanyInfoRepository;

    public RepairCompanyInfoService(RepairCompanyInfoRepository repairCompanyInfoRepository) {
        this.repairCompanyInfoRepository = repairCompanyInfoRepository;
    }

    public RepairCompanyInfoDto saveOrUpdate(RepairCompanyInfoForm form) {
        RepairCompanyInfo info = repairCompanyInfoRepository.findTopByOrderByIdDesc()
                .orElseGet(RepairCompanyInfo::new);

        info.setCompanyName(form.getCompanyName());
        info.setRequesterName(form.getRequesterName());
        info.setPhoneNumber(form.getPhoneNumber());
        info.setShippingAddress(form.getShippingAddress());

        if (info.getId() == null) {
            info.setCreatedAt(LocalDateTime.now());
        }
        info.setUpdatedAt(LocalDateTime.now());

        RepairCompanyInfo saved = repairCompanyInfoRepository.save(info);
        return new RepairCompanyInfoDto(
                saved.getId(),
                saved.getCompanyName(),
                saved.getRequesterName(),
                saved.getPhoneNumber(),
                saved.getShippingAddress()
        );
    }

    @Transactional(readOnly = true)
    public RepairCompanyInfoDto findCurrent() {
        return repairCompanyInfoRepository.findTopByOrderByIdDesc()
                .map(info -> new RepairCompanyInfoDto(
                        info.getId(),
                        info.getCompanyName(),
                        info.getRequesterName(),
                        info.getPhoneNumber(),
                        info.getShippingAddress()
                ))
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public RepairCompanyInfo findEntity() {
        return repairCompanyInfoRepository.findTopByOrderByIdDesc()
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public RepairCompanyInfoForm findForm() {
        RepairCompanyInfo info = repairCompanyInfoRepository.findTopByOrderByIdDesc()
                .orElse(new RepairCompanyInfo());

        RepairCompanyInfoForm form = new RepairCompanyInfoForm();
        form.setId(info.getId());
        form.setCompanyName(info.getCompanyName());
        form.setRequesterName(info.getRequesterName());
        form.setPhoneNumber(info.getPhoneNumber());
        form.setShippingAddress(info.getShippingAddress());
        return form;
    }
}
