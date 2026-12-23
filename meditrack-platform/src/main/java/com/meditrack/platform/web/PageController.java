package com.meditrack.platform.web;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class PageController {

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("queueCount", 0);
        model.addAttribute("pendingLabs", 0);
        return "dashboard";
    }

    @GetMapping("/patients")
    public String patients(Model model) {
        model.addAttribute("patients", List.of());
        return "patients";
    }

    @GetMapping("/doctors")
    public String doctors(Model model) {
        model.addAttribute("doctors", List.of());
        return "doctors";
    }

    @GetMapping("/appointments")
    public String appointments(Model model) {
        model.addAttribute("appointments", List.of());
        return "appointments";
    }

    @GetMapping("/triage")
    public String triage() {
        return "triage";
    }

    @GetMapping("/records")
    public String records() {
        return "records";
    }

    @GetMapping("/lab")
    public String lab(Model model) {
        model.addAttribute("labOrders", List.of());
        return "lab";
    }

    @GetMapping("/pharmacy")
    public String pharmacy(Model model) {
        model.addAttribute("items", List.of());
        return "pharmacy";
    }

    @GetMapping("/billing")
    public String billing(Model model) {
        model.addAttribute("invoices", List.of());
        return "billing";
    }

    @GetMapping("/audit")
    public String audit(Model model) {
        model.addAttribute("logs", List.of());
        return "audit";
    }

    @GetMapping("/print/{type}/{id}")
    public String printDoc(@PathVariable String type, @PathVariable String id, Model model) {
        model.addAttribute("docTitle", type.toUpperCase() + " #" + id);
        model.addAttribute("docSubtitle", "MediTrack Clinical Printout");
        model.addAttribute("docBody", "Document ID: " + id);
        return "print";
    }

    @GetMapping("/print/prescription")
    public String printPrescription(Model model) {
        model.addAttribute("docTitle", "Prescription Slip");
        model.addAttribute("docSubtitle", "MediTrack Pharmacy");
        model.addAttribute("docBody", "No active prescription selected.");
        return "print";
    }
}
