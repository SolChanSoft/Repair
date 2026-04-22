package javastart.repair.repairform.repository;

import javastart.repair.repairform.entity.RepairCompanyInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RepairCompanyInfoRepository extends JpaRepository<RepairCompanyInfo, Long> {

    Optional<RepairCompanyInfo> findTopByOrderByIdDesc();
}
