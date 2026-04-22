package javastart.repair.repairform.service;

import javastart.repair.repairform.*;
import javastart.repair.repairform.entity.RepairProduct;
import javastart.repair.repairform.entity.RepairRequest;
import javastart.repair.repairform.repository.RepairRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class RepairRequestService {

    private final RepairRequestRepository repairRequestRepository;

    public RepairRequestService(RepairRequestRepository repairRequestRepository) {
        this.repairRequestRepository = repairRequestRepository;
    }

    public Long save(RepairRequestForm form) {
        RepairRequest request = toEntity(form);
        request.setCreatedAt(LocalDateTime.now());
        request.setUpdatedAt(LocalDateTime.now());
        return repairRequestRepository.save(request).getId();
    }

    public void update(RepairRequestForm form) {
        RepairRequest request = repairRequestRepository.findById(form.getId())
                .orElseThrow(() -> new IllegalArgumentException("수리의뢰서를 찾을 수 없습니다."));

        request.setRequestDate(form.getRequestDate());
        request.setSiteName(form.getSiteName());
        request.setMaintenanceType(form.getMaintenanceType());
        request.setPaymentType(form.getPaymentType());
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
    public List<RepairRequestListDto> findAllList(String keyword) {
        return repairRequestRepository.findAllListDto(keyword);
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

    private RepairRequest toEntity(RepairRequestForm form) {
        RepairRequest request = new RepairRequest();
        request.setRequestDate(form.getRequestDate());
        request.setSiteName(form.getSiteName());
        request.setMaintenanceType(form.getMaintenanceType());
        request.setPaymentType(form.getPaymentType());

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