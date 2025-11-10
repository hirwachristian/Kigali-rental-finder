package com.christian.kigali.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.christian.kigali.model.Property;
import com.christian.kigali.model.User;
import com.christian.kigali.service.PropertyService;
import com.christian.kigali.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
// REMOVE this line to fix the dashboard routing issue
// @RequestMapping("/dashboard")
public class UserController {

    @Autowired
    private PropertyService propertyService;

    @Autowired
    private UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        // Refresh user data from database
        User currentUser = userService.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Property> userProperties = propertyService.getPropertiesByUser(currentUser);

        model.addAttribute("user", currentUser);
        model.addAttribute("properties", userProperties);
        session.setAttribute("user", currentUser); // Update session

        return "dashboard";
    }

    @GetMapping("/dashboard/profile")
    public String profileForm(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        // Refresh user data
        User currentUser = userService.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("user", currentUser);
        return "profile_edit";
    }

    @PostMapping("/dashboard/profile")
    public String updateProfile(
            @RequestParam String name,
            @RequestParam(required = false) String bio,
            @RequestParam(required = false) MultipartFile profilePicture,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        try {
            User updatedUser = userService.updateProfile(user.getId(), name, bio, profilePicture);
            session.setAttribute("user", updatedUser);
            redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update profile: " + e.getMessage());
        }

        return "redirect:/dashboard/profile";
    }

    @GetMapping("/dashboard/property/edit/{id}")
    public String editPropertyForm(@PathVariable Long id, HttpSession session, Model model,
            RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        var property = propertyService.findById(id);
        if (property.isEmpty() || !property.get().getUser().getId().equals(user.getId())) {
            redirectAttributes.addFlashAttribute("error", "Property not found or access denied");
            return "redirect:/dashboard";
        }

        model.addAttribute("property", property.get());
        model.addAttribute("categories", Property.PropertyCategory.values());
        return "property_edit";
    }

    @PostMapping("/dashboard/property/edit/{id}")
    public String updateProperty(
            @PathVariable Long id,
            @ModelAttribute Property formProperty,
            @RequestParam(required = false) MultipartFile imageFile,
            @RequestParam(value = "hasWifi", required = false) Boolean hasWifi,
            @RequestParam(value = "hasParking", required = false) Boolean hasParking,
            @RequestParam(value = "isFurnished", required = false) Boolean isFurnished,
            @RequestParam(value = "hasAirConditioning", required = false) Boolean hasAirConditioning,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        try {
            var existingOpt = propertyService.findById(id);
            if (existingOpt.isEmpty() || !existingOpt.get().getUser().getId().equals(user.getId())) {
                redirectAttributes.addFlashAttribute("error", "Property not found or access denied");
                return "redirect:/dashboard";
            }

            // Merge changes into the existing entity, preserving image if not replaced
            Property existing = existingOpt.get();
            existing.setTitle(formProperty.getTitle());
            existing.setDescription(formProperty.getDescription());
            existing.setLocation(formProperty.getLocation());
            existing.setPrice(formProperty.getPrice());
            existing.setContactInfo(formProperty.getContactInfo());
            existing.setCategory(formProperty.getCategory());
            existing.setBedrooms(formProperty.getBedrooms());
            existing.setBathrooms(formProperty.getBathrooms());
            existing.setAreaSqm(formProperty.getAreaSqm());

            // Amenities (checkboxes may be null)
            existing.setHasWifi(hasWifi != null ? hasWifi : false);
            existing.setHasParking(hasParking != null ? hasParking : false);
            existing.setIsFurnished(isFurnished != null ? isFurnished : false);
            existing.setHasAirConditioning(hasAirConditioning != null ? hasAirConditioning : false);

            existing.setUser(user);
            existing.setApproved(false); // require re-approval after edits

            propertyService.saveProperty(existing, imageFile); // keeps old image if imageFile is empty

            redirectAttributes.addFlashAttribute("success",
                    "Property updated successfully! Waiting for admin approval.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update property: " + e.getMessage());
        }

        return "redirect:/dashboard";
    }

    @PostMapping("/dashboard/property/delete/{id}")
    public String deleteProperty(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        try {
            var property = propertyService.findById(id);
            if (property.isPresent() && property.get().getUser().getId().equals(user.getId())) {
                propertyService.deleteProperty(id);
                redirectAttributes.addFlashAttribute("success", "Property deleted successfully!");
            } else {
                redirectAttributes.addFlashAttribute("error", "Property not found or access denied");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete property: " + e.getMessage());
        }

        return "redirect:/dashboard";
    }
}