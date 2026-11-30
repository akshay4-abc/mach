package com.mashup.mach.Controller;

import com.mashup.mach.Models.Medicine;
import com.mashup.mach.dto.MedicineRequest;
import com.mashup.mach.service.MedicineService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
public class MedicineController {

    private final MedicineService medicineService;

    public MedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    @GetMapping("/medicines")
    public String showMedicines(@RequestParam(defaultValue = "0") int page,
                                @RequestParam(required = false) String search,
                                Model model, Principal principal) {
        model.addAttribute("medicineRequest", new MedicineRequest());
        loadMedicines(model, principal, page, search);
        return "medicines";
    }

    @PostMapping("/medicines")
    public String addMedicine(@Valid @ModelAttribute("medicineRequest") MedicineRequest request,
                              BindingResult result,
                              Model model,
                              Principal principal,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            loadMedicines(model, principal, 0, null);
            return "medicines";
        }

        try {
            medicineService.addMedicine(request, principal.getName());
        } catch (ResponseStatusException ex) {
            String text = HttpStatus.FORBIDDEN.equals(ex.getStatusCode())
                    ? "Maximum Medicines added!"
                    : ex.getReason();
            model.addAttribute("error", text);
            loadMedicines(model, principal, 0, null);
            return "medicines";
        }

        redirectAttributes.addFlashAttribute("success", "Medicine added!");
        return "redirect:/medicines";
    }

    @GetMapping("/medicines/{id}/edit")
    public String editPage(@PathVariable Long id,
                           Model model,
                           Principal principal,
                           RedirectAttributes redirectAttributes) {
        try {
            Medicine medicine = medicineService.getMedicine(id, principal.getName());
            MedicineRequest request = new MedicineRequest();
            request.setName(medicine.getName());
            request.setQuantity(medicine.getQuantity());
            model.addAttribute("medicineRequest", request);
            model.addAttribute("medicineId", id);
            return "edit-medicine";
        } catch (ResponseStatusException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getReason());
            return "redirect:/medicines";
        }
    }

    @PostMapping("/medicines/{id}/edit")
    public String updateMedicine(@PathVariable Long id,
                                 @Valid @ModelAttribute("medicineRequest") MedicineRequest request,
                                 BindingResult result,
                                 Model model,
                                 Principal principal,
                                 RedirectAttributes redirectAttributes) {
        model.addAttribute("medicineId", id);
        if (result.hasErrors()) {
            return "edit-medicine";
        }

        try {
            medicineService.updateMedicine(id, request, principal.getName());
        } catch (ResponseStatusException ex) {
            if (HttpStatus.NOT_FOUND.equals(ex.getStatusCode())) {
                redirectAttributes.addFlashAttribute("error", ex.getReason());
                return "redirect:/medicines";
            }
            result.rejectValue("name", "duplicate", ex.getReason());
            return "edit-medicine";
        }

        redirectAttributes.addFlashAttribute("success", "Medicine updated!");
        return "redirect:/medicines";
    }

    @PostMapping("/medicines/{id}/delete")
    public String deleteMedicine(@PathVariable Long id,
                                 Principal principal,
                                 RedirectAttributes redirectAttributes) {
        try {
            medicineService.deleteMedicine(id, principal.getName());
            redirectAttributes.addFlashAttribute("success", "Medicine deleted!");
        } catch (ResponseStatusException ex) {
            redirectAttributes.addFlashAttribute("error", ex.getReason());
        }
        return "redirect:/medicines";
    }

    private void loadMedicines(Model model, Principal principal, int page, String search) {
        String email = principal.getName();
        Page<Medicine> medicinePage = medicineService.getMedicines(email, page, search);

        // if someone types a page number that's too high, show the last page instead
        if (medicinePage.getTotalPages() > 0 && page >= medicinePage.getTotalPages()) {
            page = medicinePage.getTotalPages() - 1;
            medicinePage = medicineService.getMedicines(email, page, search);
        }

        model.addAttribute("medicines", medicinePage.getContent());
        model.addAttribute("currentPage", medicinePage.getNumber());
        model.addAttribute("totalPages", medicinePage.getTotalPages());
        model.addAttribute("matchCount", medicinePage.getTotalElements());
        model.addAttribute("totalMedicines", medicineService.countMedicines(email));
        model.addAttribute("maxMedicines", MedicineService.MAX_MEDICINES);
        model.addAttribute("search", search == null ? "" : search.trim());
    }
}