package com.christian.kigali.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.christian.kigali.model.Property;
import com.christian.kigali.model.User;
import com.christian.kigali.service.FavoritesService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/favorites")
public class FavoritesController {

    @Autowired
    private FavoritesService favoritesService;

    @PostMapping("/toggle/{propertyId}")
    @ResponseBody
    public String toggleFavorite(@PathVariable Long propertyId, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "login_required";
        }

        try {
            boolean isNowFavorite = favoritesService.toggleFavorite(user.getId(), propertyId);
            return isNowFavorite ? "added" : "removed";
        } catch (Exception e) {
            return "error";
        }
    }

    @GetMapping
    public String favoritesList(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        List<Property> favoriteProperties = favoritesService.getUserFavorites(user.getId());
        long favoriteCount = favoritesService.getFavoriteCount(user.getId());
        
        model.addAttribute("favorites", favoriteProperties);
        model.addAttribute("favoriteCount", favoriteCount);
        model.addAttribute("user", user);
        
        return "favorites";
    }

    @PostMapping("/remove/{propertyId}")
    public String removeFromFavorites(@PathVariable Long propertyId, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/auth/login";
        }

        try {
            favoritesService.removeFromFavorites(user.getId(), propertyId);
            redirectAttributes.addFlashAttribute("success", "Property removed from favorites");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to remove from favorites");
        }

        return "redirect:/favorites";
    }

    // Check if property is in user's favorites (for AJAX calls)
    @GetMapping("/check/{propertyId}")
    @ResponseBody
    public boolean checkFavorite(@PathVariable Long propertyId, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return false;
        }
        return favoritesService.isPropertyInFavorites(user.getId(), propertyId);
    }

    // Get favorite count for the current user
    @GetMapping("/count")
    @ResponseBody
    public long getFavoriteCount(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return 0;
        }
        return favoritesService.getFavoriteCount(user.getId());
    }
}