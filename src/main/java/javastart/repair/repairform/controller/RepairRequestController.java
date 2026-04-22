package javastart.repair.repairform.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import javastart.repair.repairform.RepairProductRow;
import javastart.repair.repairform.RepairRequestDetailDto;
import javastart.repair.repairform.RepairRequestForm;
import javastart.repair.repairform.entity.RepairCompanyInfo;
import javastart.repair.repairform.service.RepairCompanyInfoService;
import javastart.repair.repairform.service.RepairExcelService;
import javastart.repair.repairform.service.RepairPdfService;
import javastart.repair.repairform.service.RepairRequestService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/repair")
public class RepairRequestController {

    private final RepairRequestService repairRequestService;
    private final RepairExcelService repairExcelService;
    private final RepairPdfService repairPdfService;
    private final RepairCompanyInfoService repairCompanyInfoService;

    public RepairRequestController(RepairRequestService repairRequestService,
                                   RepairExcelService repairExcelService,
                                   RepairPdfService repairPdfService,
                                   RepairCompanyInfoService repairCompanyInfoService) {
        this.repairRequestService = repairRequestService;
        this.repairExcelService = repairExcelService;
        this.repairPdfService = repairPdfService;
        this.repairCompanyInfoService = repairCompanyInfoService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Long selectedId,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        model.addAttribute("requests", repairRequestService.findAllList(keyword));
        model.addAttribute("keyword", keyword);

        if (selectedId != null) {
            RepairRequestDetailDto selectedRequest = repairRequestService.findDetailById(selectedId);
            model.addAttribute("selectedRequest", selectedRequest);
        } else {
            model.addAttribute("selectedRequest", null);
        }

        model.addAttribute("companyInfo", repairCompanyInfoService.findCurrent());
        return "repair-list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        RepairRequestForm form = new RepairRequestForm();
        form.getProducts().add(new RepairProductRow());
        model.addAttribute("form", form);
        model.addAttribute("companyInfo", repairCompanyInfoService.findCurrent());
        return "repair-form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("form") RepairRequestForm form) {
        repairRequestService.save(form);
        return "redirect:/repair/new";
    }

    @GetMapping("/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        RepairRequestForm form = repairRequestService.findFormById(id);
        model.addAttribute("form", form);
        model.addAttribute("companyInfo", repairCompanyInfoService.findCurrent());
        return "repair-form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("form") RepairRequestForm form) {
        form.setId(id);
        repairRequestService.update(form);
        return "redirect:/repair/" + id;
    }

    @GetMapping("/{id}/excel")
    public void downloadExcel(@PathVariable Long id, HttpServletResponse response) throws Exception {
        RepairCompanyInfo companyInfo = repairCompanyInfoService.findEntity();
        repairExcelService.writeExcel(repairRequestService.findEntityById(id), companyInfo, response);
    }

    @GetMapping("/{id}/pdf")
    public void downloadPdf(@PathVariable Long id, HttpServletResponse response) throws Exception {
        RepairCompanyInfo companyInfo = repairCompanyInfoService.findEntity();
        repairPdfService.writePdf(repairRequestService.findEntityById(id), companyInfo, response);
    }
}
