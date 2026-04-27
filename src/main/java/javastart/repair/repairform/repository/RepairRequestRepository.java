package javastart.repair.repairform.repository;

import javastart.repair.repairform.RepairRequestListDto;
import javastart.repair.repairform.entity.RepairRequest;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RepairRequestRepository extends JpaRepository<RepairRequest, Long> {

    @Query("""
            select new javastart.repair.repairform.RepairRequestListDto(
                r.id,
                r.siteName,
                r.maintenanceType,
                r.paymentType,
                r.status,
                r.completedDate,
                count(p),
                r.createdAt
            )
            from RepairRequest r
            left join r.products p
            where (:status is null or :status = '' or coalesce(r.status, '접수') = :status)
              and (
                   :keyword is null
                   or :keyword = ''
                   or lower(r.siteName) like lower(concat('%', :keyword, '%'))
                   or exists (
                        select 1
                        from RepairProduct p2
                        where p2.repairRequest = r
                          and (
                              lower(p2.boardName) like lower(concat('%', :keyword, '%'))
                              or lower(p2.serialNo) like lower(concat('%', :keyword, '%'))
                          )
                   )
              )
            group by r.id, r.siteName, r.maintenanceType, r.paymentType, r.status, r.completedDate, r.createdAt
            order by r.id desc
            """)
    List<RepairRequestListDto> findAllListDto(@Param("keyword") String keyword,
                                              @Param("status") String status);

    @EntityGraph(attributePaths = "products")
    Optional<RepairRequest> findWithProductsById(Long id);
}