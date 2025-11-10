package com.christian.kigali.controller;

import com.christian.kigali.model.User;
import com.christian.kigali.service.PropertyService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private PropertyService propertyService;

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.getRole().name().equals("ADMIN")) {
            return "redirect:/auth/login";
        }

        model.addAttribute("pendingProperties", propertyService.getPendingProperties());
        return "admin_dashboard";
    }

    @PostMapping("/property/approve/{id}")
    public String approveProperty(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.getRole().name().equals("ADMIN")) {
            return "redirect:/auth/login";
        }

        try {
            propertyService.approveProperty(id);
            redirectAttributes.addFlashAttribute("success", "Property approved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to approve property: " + e.getMessage());
        }

        return "redirect:/admin/dashboard";
    }

    @PostMapping("/property/delete/{id}")
    public String deleteProperty(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.getRole().name().equals("ADMIN")) {
            return "redirect:/auth/login";
        }

        try {
            propertyService.deleteProperty(id);
            redirectAttributes.addFlashAttribute("success", "Property deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete property: " + e.getMessage());
        }

        return "redirect:/admin/dashboard";
    }
}