package javastart.repair.repairform.controller;

import jakarta.validation.Valid;
import javastart.repair.repairform.RepairCompanyInfoForm;
import javastart.repair.repairform.service.RepairCompanyInfoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/repair/company")
public class RepairCompanyInfoController {

    private final RepairCompanyInfoService repairCompanyInfoService;

    public RepairCompanyInfoController(RepairCompanyInfoService repairCompanyInfoService) {
        this.repairCompanyInfoService = repairCompanyInfoService;
    }

    @GetMapping
    public String form(Model model) {
        model.addAttribute("form", repairCompanyInfoService.findForm());
        return "repair-company-form";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("form") RepairCompanyInfoForm form) {
        repairCompanyInfoService.saveOrUpdate(form);
        return "redirect:/repair/company";
    }
}
