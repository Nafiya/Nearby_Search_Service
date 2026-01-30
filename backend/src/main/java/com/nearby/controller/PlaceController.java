package com.nearby.controller;

import com.nearbyservice.dto.LocationDTO;
import com.nearbyservice.dto.PlaceDTO;
import com.nearbyservice.model.Place;
import com.nearbyservice.model.PlaceType;
import com.nearbyservice.service.AuthService;
import com.nearbyservice.service.PlaceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/places")
@RequiredArgsConstructor
public class PlaceController {
    
    private final PlaceService placeService;
    private final AuthService authService;
    
    @PostMapping("/nearby")
    public ResponseEntity<List<PlaceDTO>> getNearbyPlaces(
            @RequestBody LocationDTO locationDTO,
            Authentication authentication) {
        
        // Update user's last known location
        if (authentication != null) {
            String email = authentication.getName();
            authService.updateUserLocation(email, 
                locationDTO.getLatitude(), locationDTO.getLongitude());
        }
        
        List<PlaceDTO> nearbyPlaces = placeService.findNearbyPlaces(locationDTO);
        return ResponseEntity.ok(nearbyPlaces);
    }
    
    @PostMapping("/nearby/type/{type}")
    public ResponseEntity<List<PlaceDTO>> getNearbyPlacesByType(
            @PathVariable PlaceType type,
            @RequestBody LocationDTO locationDTO,
            Authentication authentication) {
        
        // Update user's last known location
        if (authentication != null) {
            String email = authentication.getName();
            authService.updateUserLocation(email, 
                locationDTO.getLatitude(), locationDTO.getLongitude());
        }
        
        List<PlaceDTO> nearbyPlaces = placeService.findNearbyPlacesByType(locationDTO, type);
        return ResponseEntity.ok(nearbyPlaces);
    }
    
    @GetMapping
    public ResponseEntity<List<PlaceDTO>> getAllPlaces() {
        return ResponseEntity.ok(placeService.getAllPlaces());
    }
    
    @PostMapping
    public ResponseEntity<Place> createPlace(@RequestBody Place place) {
        return ResponseEntity.ok(placeService.createPlace(place));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Place> updatePlace(
            @PathVariable Long id, 
            @RequestBody Place place) {
        return ResponseEntity.ok(placeService.updatePlace(id, place));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlace(@PathVariable Long id) {
        placeService.deletePlace(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/init-redis")
    public ResponseEntity<String> initializeRedisGeo() {
        placeService.initializeRedisGeo();
        return ResponseEntity.ok("Redis GEO initialized successfully");
    }
}
