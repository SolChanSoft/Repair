package javastart.repair.login;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("employees", employeeService.findAll());
        model.addAttribute("form", new EmployeeForm());
        return "employee-list";
    }

    @PostMapping
    public String save(@Valid @ModelAttribute("form") EmployeeForm form,
                       BindingResult bindingResult,
                       Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("employees", employeeService.findAll());
            return "employee-list";
        }

        try {
            employeeService.save(form);
        } catch (IllegalArgumentException e) {
            bindingResult.reject("employee.save.failed", e.getMessage());
            model.addAttribute("employees", employeeService.findAll());
            return "employee-list";
        }

        return "redirect:/employees";
    }

    @PostMapping("/{id}/toggle")
    public String toggleActive(@PathVariable Long id) {
        employeeService.toggleActive(id);
        return "redirect:/employees";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        employeeService.delete(id);
        return "redirect:/employees";
    }
}