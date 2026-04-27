package javastart.repair.repairform.repository;

import javastart.repair.repairform.entity.RepairProduct;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RepairProductRepository extends JpaRepository<RepairProduct, Long> {

    boolean existsBySerialNoIgnoreCase(String serialNo);

    boolean existsBySerialNoIgnoreCaseAndIdNot(String serialNo, Long id);
}
