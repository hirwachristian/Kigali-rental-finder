package com.christian.kigali.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.christian.kigali.model.Favorite;
import com.christian.kigali.model.Property;
import com.christian.kigali.model.User;
import com.christian.kigali.repository.FavoriteRepository;

@Service
@Transactional
public class FavoritesService {

    @Autowired
    private FavoriteRepository favoriteRepository;

    // Toggle favorite - add if not exists, remove if exists
    public boolean toggleFavorite(Long userId, Long propertyId) {
        boolean isCurrentlyFavorite = favoriteRepository.existsByUserIdAndPropertyId(userId, propertyId);

        if (isCurrentlyFavorite) {
            // Remove from favorites
            favoriteRepository.deleteByUserIdAndPropertyId(userId, propertyId);
            return false;
        } else {
            // Add to favorites
            Favorite favorite = new Favorite();
            User userRef = new User();
            userRef.setId(userId);
            Property propertyRef = new Property();
            propertyRef.setId(propertyId);
            favorite.setUser(userRef);
            favorite.setProperty(propertyRef);
            favoriteRepository.save(favorite);
            return true;
        }
    }

    // Check if property is in user's favorites
    public boolean isPropertyInFavorites(Long userId, Long propertyId) {
        return favoriteRepository.existsByUserIdAndPropertyId(userId, propertyId);
    }

    // Get all favorite properties for a user
    public List<Property> getUserFavorites(Long userId) {
        return favoriteRepository.findFavoritePropertiesByUserId(userId);
    }

    // Remove specific property from user's favorites
    public void removeFromFavorites(Long userId, Long propertyId) {
        favoriteRepository.deleteByUserIdAndPropertyId(userId, propertyId);
    }

    // Get favorite count for a user
    public long getFavoriteCount(Long userId) {
        return favoriteRepository.countByUserId(userId);
    }

    // Get all favorites with details for a user
    public List<Favorite> getUserFavoritesWithDetails(Long userId) {
        return favoriteRepository.findByUserIdWithProperties(userId);
    }

    // Add property to favorites
    public void addToFavorites(Long userId, Long propertyId) {
        if (!favoriteRepository.existsByUserIdAndPropertyId(userId, propertyId)) {
            Favorite favorite = new Favorite();
            User userRef = new User();
            userRef.setId(userId);
            Property propertyRef = new Property();
            propertyRef.setId(propertyId);
            favorite.setUser(userRef);
            favorite.setProperty(propertyRef);
            favoriteRepository.save(favorite);
        }
    }
}