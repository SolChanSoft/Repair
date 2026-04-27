package javastart.repair.repairform.service;

import javastart.repair.repairform.*;
import javastart.repair.repairform.entity.RepairProduct;
import javastart.repair.repairform.entity.RepairRequest;
import javastart.repair.repairform.repository.RepairProductRepository;
import javastart.repair.repairform.repository.RepairRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class RepairRequestService {

    private final RepairRequestRepository repairRequestRepository;
    private final RepairProductRepository repairProductRepository;

    public RepairRequestService(RepairRequestRepository repairRequestRepository,
                                RepairProductRepository repairProductRepository) {
        this.repairRequestRepository = repairRequestRepository;
        this.repairProductRepository = repairProductRepository;
    }

    public Long save(RepairRequestForm form) {
        validateDuplicateSerialNo(form);

        RepairRequest request = toEntity(form);
        request.setCreatedAt(LocalDateTime.now());
        request.setUpdatedAt(LocalDateTime.now());
        return repairRequestRepository.save(request).getId();
    }

    public void update(RepairRequestForm form) {
        validateDuplicateSerialNo(form);

        RepairRequest request = repairRequestRepository.findById(form.getId())
                .orElseThrow(() -> new IllegalArgumentException("수리의뢰서를 찾을 수 없습니다."));

        request.setRequestDate(form.getRequestDate());
        request.setSiteName(form.getSiteName());
        request.setMaintenanceType(form.getMaintenanceType());
        request.setPaymentType(form.getPaymentType());
        request.setStatus(defaultStatus(form.getStatus()));
        request.setCompletedDate(form.getCompletedDate());
        request.setRepairContent(form.getRepairContent());
        request.setUpdatedAt(LocalDateTime.now());

        request.clearProducts();
        for (RepairProductRow row : form.getProducts()) {
            if (isBlank(row)) {
                continue;
            }
            RepairProduct product = new RepairProduct();
            product.setBoardName(normalizeBoardName(row.getBoardName()));
            product.setSerialNo(row.getSerialNo());
            product.setDefectContent(row.getDefectContent());
            request.addProduct(product);
        }
    }

    @Transactional(readOnly = true)
    public List<RepairRequestListDto> findAllList(String keyword, String status) {
        return repairRequestRepository.findAllListDto(keyword, status);
    }

    @Transactional(readOnly = true)
    public RepairRequestDetailDto findDetailById(Long id) {
        RepairRequest request = repairRequestRepository.findWithProductsById(id)
                .orElseThrow(() -> new IllegalArgumentException("수리의뢰서를 찾을 수 없습니다."));

        List<RepairProductDetailDto> products = request.getProducts().stream()
                .map(product -> new RepairProductDetailDto(
                        product.getId(),
                        product.getBoardName(),
                        product.getSerialNo(),
                        product.getDefectContent()
                ))
                .toList();

        return new RepairRequestDetailDto(
                request.getId(),
                request.getRequestDate(),
                request.getSiteName(),
                request.getMaintenanceType(),
                request.getPaymentType(),
                defaultStatus(request.getStatus()),
                request.getCompletedDate(),
                products
        );
    }

    @Transactional(readOnly = true)
    public RepairRequestForm findFormById(Long id) {
        RepairRequest request = repairRequestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("수리의뢰서를 찾을 수 없습니다."));
        return toForm(request);
    }

    @Transactional(readOnly = true)
    public RepairRequest findEntityById(Long id) {
        return repairRequestRepository.findWithProductsById(id)
                .orElseThrow(() -> new IllegalArgumentException("수리의뢰서를 찾을 수 없습니다."));
    }

    public void delete(Long id) {
        if (!repairRequestRepository.existsById(id)) {
            throw new IllegalArgumentException("수리의뢰서를 찾을 수 없습니다.");
        }

        repairRequestRepository.deleteById(id);
    }

    private RepairRequest toEntity(RepairRequestForm form) {
        RepairRequest request = new RepairRequest();
        request.setRequestDate(form.getRequestDate());
        request.setSiteName(form.getSiteName());
        request.setMaintenanceType(form.getMaintenanceType());
        request.setPaymentType(form.getPaymentType());
        request.setStatus(defaultStatus(form.getStatus()));
        request.setCompletedDate(form.getCompletedDate());
        request.setRepairContent(form.getRepairContent());

        for (RepairProductRow row : form.getProducts()) {
            if (isBlank(row)) {
                continue;
            }
            RepairProduct product = new RepairProduct();
            product.setBoardName(normalizeBoardName(row.getBoardName()));
            product.setSerialNo(row.getSerialNo());
            product.setDefectContent(row.getDefectContent());
            request.addProduct(product);
        }
        return request;
    }

    private RepairRequestForm toForm(RepairRequest request) {
        RepairRequestForm form = new RepairRequestForm();
        form.setId(request.getId());
        form.setRequestDate(request.getRequestDate());
        form.setSiteName(request.getSiteName());
        form.setMaintenanceType(request.getMaintenanceType());
        form.setPaymentType(request.getPaymentType());
        form.setStatus(defaultStatus(request.getStatus()));
        form.setCompletedDate(request.getCompletedDate());
        form.setRepairContent(request.getRepairContent());

        for (RepairProduct product : request.getProducts()) {
            RepairProductRow row = new RepairProductRow();
            row.setId(product.getId());
            row.setBoardName(product.getBoardName());
            row.setSerialNo(product.getSerialNo());
            row.setDefectContent(product.getDefectContent());
            form.getProducts().add(row);
        }

        if (form.getProducts().isEmpty()) {
            form.getProducts().add(new RepairProductRow());
        }

        return form;
    }

    private String normalizeBoardName(String value) {

        return value == null ? null : value.trim().toUpperCase();
    }

    private void validateDuplicateSerialNo(RepairRequestForm form) {
        Set<String> serialNosInForm = new HashSet<>();

        for (RepairProductRow row : form.getProducts()) {
            if (row == null || isEmpty(row.getSerialNo())) {
                continue;
            }

            String serialNo = normalizeSerialNo(row.getSerialNo());

            if (!serialNosInForm.add(serialNo)) {
                throw new IllegalArgumentException("같은 의뢰서 안에 중복된 시리얼번호가 있습니다: " + serialNo);
            }

            boolean duplicated = row.getId() == null
                    ? repairProductRepository.existsBySerialNoIgnoreCase(serialNo)
                    : repairProductRepository.existsBySerialNoIgnoreCaseAndIdNot(serialNo, row.getId());

            if (duplicated) {
                throw new IllegalArgumentException("이미 등록된 시리얼번호입니다: " + serialNo);
            }

            row.setSerialNo(serialNo);
        }
    }

    private String normalizeSerialNo(String value) {
        return value == null ? null : value.trim().toUpperCase();
    }

    private String defaultStatus(String status) {
        return status == null || status.isBlank() ? "접수" : status;
    }

    private boolean isBlank(RepairProductRow row) {
        return row == null
                || (isEmpty(row.getBoardName())
                && isEmpty(row.getSerialNo())
                && isEmpty(row.getDefectContent()));
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

}