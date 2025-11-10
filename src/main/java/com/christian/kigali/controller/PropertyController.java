package com.christian.kigali.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.christian.kigali.model.Property;
import com.christian.kigali.model.User;
import com.christian.kigali.service.EmailService;
import com.christian.kigali.service.PropertyService;

import jakarta.servlet.http.HttpSession;

@Controller
public class PropertyController {

    @Autowired
    private PropertyService propertyService;

    @Autowired
    private EmailService emailService;

    @GetMapping("/")
    public String homepage(@RequestParam(required = false) String location,
            @RequestParam(required = false) Property.PropertyCategory category,
            @RequestParam(required = false) Double maxPrice,
            Model model) {
        try {
            List<Property> properties = propertyService.searchHomepageProperties(location, category, maxPrice);
            
            // Get premium properties (approved premium properties)
            List<Property> premiumProperties = propertyService.getAllPremiumProperties();

            model.addAttribute("properties", properties);
            model.addAttribute("premiumProperties", premiumProperties);
            model.addAttribute("categories", Property.PropertyCategory.values());
            model.addAttribute("location", location);
            model.addAttribute("category", category);
            model.addAttribute("maxPrice", maxPrice);
            return "index";
        } catch (Exception e) {
            e.printStackTrace(); // Log the error
            // Return empty lists to prevent complete failure
            model.addAttribute("properties", List.of());
            model.addAttribute("premiumProperties", List.of());
            model.addAttribute("categories", Property.PropertyCategory.values());
            model.addAttribute("error", "Unable to load properties. Please try again.");
            return "index";
        }
    }

    @GetMapping("/premium-search")
    public String premiumSearchPage(
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Property.PropertyCategory category,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice,
            @RequestParam(required = false) Integer bedrooms,
            Model model) {
        try {
            List<Property> premiumProperties;
            
            // If search parameters are provided, filter premium properties
            if (location != null || category != null || minPrice != null || maxPrice != null || bedrooms != null) {
                premiumProperties = propertyService.searchPremiumProperties(location, category, minPrice, maxPrice);
                // Apply bedroom filter on the results
                if (bedrooms != null) {
                    premiumProperties = premiumProperties.stream()
                        .filter(p -> p.getBedrooms() >= bedrooms)
                        .collect(Collectors.toList());
                }
            } else {
                // Show all premium properties by default
                premiumProperties = propertyService.getAllPremiumProperties();
            }
            
            model.addAttribute("premiumProperties", premiumProperties);
            model.addAttribute("categories", Property.PropertyCategory.values());
            model.addAttribute("location", location);
            model.addAttribute("category", category);
            model.addAttribute("minPrice", minPrice);
            model.addAttribute("maxPrice", maxPrice);
            model.addAttribute("bedrooms", bedrooms);
            
            return "premium-properties";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("premiumProperties", List.of());
            model.addAttribute("categories", Property.PropertyCategory.values());
            model.addAttribute("error", "Unable to load premium properties. Please try again.");
            return "premium-properties";
        }
    }

    @GetMapping("/properties")
    public String allPropertiesPage(@RequestParam(required = false) String location,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer minBedrooms,
            @RequestParam(required = false) Integer maxBedrooms,
            @RequestParam(required = false) Boolean hasWifi,
            @RequestParam(required = false) Boolean hasParking,
            @RequestParam(required = false) Boolean isFurnished,
            Model model) {
        try {
            List<Property> properties;

            // If any search parameters are provided, use advanced search
            if (location != null || minPrice != null || maxPrice != null ||
                    category != null || minBedrooms != null || maxBedrooms != null ||
                    hasWifi != null || hasParking != null || isFurnished != null) {
                properties = propertyService.searchProperties(location, minPrice, maxPrice,
                        category, minBedrooms, maxBedrooms, hasWifi, hasParking, isFurnished);
            } else {
                properties = propertyService.getAllApprovedProperties();
            }

            model.addAttribute("properties", properties);
            model.addAttribute("categories", Property.PropertyCategory.values());
            return "properties";
        } catch (Exception e) {
            model.addAttribute("properties", List.of());
            model.addAttribute("categories", Property.PropertyCategory.values());
            model.addAttribute("error", "Unable to load properties. Please try again.");
            return "properties";
        }
    }

    @PostMapping("/property/{id}/contact")
    public String contactLandlord(
            @PathVariable Long id,
            @RequestParam("fromEmail") String fromEmail,
            @RequestParam("message") String message,
            RedirectAttributes redirectAttributes) {
        try {
            var propertyOpt = propertyService.findById(id);
            if (propertyOpt.isEmpty() || !propertyOpt.get().getApproved()) {
                redirectAttributes.addFlashAttribute("error", "Property not found");
                return "redirect:/";
            }
            var property = propertyOpt.get();
            String landlordEmail = property.getUser().getEmail();
            String subject = "Inquiry about: " + property.getTitle();
            boolean sent = emailService.sendToLandlord(landlordEmail, fromEmail, subject, message);
            if (sent) {
                redirectAttributes.addFlashAttribute("success", "Message sent successfully to the landlord.");
            } else {
                redirectAttributes.addFlashAttribute("error",
                        "Unable to send email. Please verify mail settings or try again later.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to send message: " + e.getMessage());
        }
        return "redirect:/property/" + id;
    }

    @GetMapping("/property/add")
    public String showAddPropertyForm(HttpSession session, Model model) {
        if (session.getAttribute("user") == null) {
            return "redirect:/auth/login";
        }
        model.addAttribute("property", new Property());
        model.addAttribute("categories", Property.PropertyCategory.values());
        return "add_property";
    }

    @PostMapping("/property/add")
    public String addProperty(@ModelAttribute Property property,
            @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
            @RequestParam(value = "hasWifi", required = false) Boolean hasWifi,
            @RequestParam(value = "hasParking", required = false) Boolean hasParking,
            @RequestParam(value = "isFurnished", required = false) Boolean isFurnished,
            @RequestParam(value = "hasAirConditioning", required = false) Boolean hasAirConditioning,
            @RequestParam(value = "premium", required = false) Boolean premium,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        try {
            User user = (User) session.getAttribute("user");
            if (user == null) {
                return "redirect:/auth/login";
            }

            // Set amenities (checkboxes return null if unchecked, so we set to false)
            property.setHasWifi(hasWifi != null ? hasWifi : false);
            property.setHasParking(hasParking != null ? hasParking : false);
            property.setIsFurnished(isFurnished != null ? isFurnished : false);
            property.setHasAirConditioning(hasAirConditioning != null ? hasAirConditioning : false);
            
            // Set premium status (only admins can set premium)
            if (user.getRole().name().equals("ADMIN")) {
                property.setPremium(premium != null ? premium : false);
            } else {
                property.setPremium(false); // Non-admins can't create premium properties
            }

            property.setUser(user);
            propertyService.saveProperty(property, imageFile);

            redirectAttributes.addFlashAttribute("success", "Property added successfully! Waiting for admin approval.");
            return "redirect:/";
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Failed to add property: " + e.getMessage());
            return "redirect:/property/add";
        }
    }

    @GetMapping("/property/{id}")
    public String propertyDetails(@PathVariable Long id, Model model) {
        try {
            var property = propertyService.findById(id);
            if (property.isPresent() && property.get().getApproved()) {
                model.addAttribute("property", property.get());
                model.addAttribute("images", propertyService.getImagesForProperty(id));
                return "property_details";
            }
            return "redirect:/";
        } catch (Exception e) {
            e.printStackTrace();
            return "redirect:/";
        }
    }

    // Add a test endpoint for debugging
    @GetMapping("/test")
    @ResponseBody
    public String testEndpoint() {
        return "Application is running! PropertyService is working.";
    }
}