package com.nearby.service;

import com.nearby.dto.LocationDTO;
import com.nearby.dto.PlaceDTO;
import com.nearby.model.Place;
import com.nearby.model.PlaceType;
import com.nearby.repository.PlaceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlaceService {
    
    private final PlaceRepository placeRepository;
    private final RedisGeoService redisGeoService;
    
    @Value("${geohash.default-radius}")
    private Double defaultRadius;
    
    /**
     * Find nearby places based on user location
     */
    public List<PlaceDTO> findNearbyPlaces(LocationDTO locationDTO) {
        Double radius = locationDTO.getRadius() != null ? 
            locationDTO.getRadius() : defaultRadius;
        
        log.info("Finding places within {} km of location: {}, {}", 
            radius, locationDTO.getLatitude(), locationDTO.getLongitude());
        
        // Get nearby place IDs with distances from Redis GEO
        List<RedisGeoService.PlaceDistanceInfo> nearbyPlaces = 
            redisGeoService.findNearbyPlacesWithDistance(
                locationDTO.getLatitude(), 
                locationDTO.getLongitude(), 
                radius
            );
        
        if (nearbyPlaces.isEmpty()) {
            log.info("No places found nearby");
            return new ArrayList<>();
        }
        
        // Create a map of placeId -> distance
        Map<String, Double> distanceMap = nearbyPlaces.stream()
            .collect(Collectors.toMap(
                RedisGeoService.PlaceDistanceInfo::getPlaceId,
                RedisGeoService.PlaceDistanceInfo::getDistance
            ));
        
        // Get place IDs
        List<Long> placeIds = nearbyPlaces.stream()
            .map(info -> Long.parseLong(info.getPlaceId()))
            .collect(Collectors.toList());
        
        // Fetch place details from database
        List<Place> places = placeRepository.findAllById(placeIds);
        
        // Convert to DTOs with distance information
        return places.stream()
            .filter(Place::isActive)
            .map(place -> {
                PlaceDTO dto = convertToDTO(place);
                dto.setDistance(distanceMap.get(String.valueOf(place.getId())));
                return dto;
            })
            .sorted((p1, p2) -> Double.compare(p1.getDistance(), p2.getDistance()))
            .collect(Collectors.toList());
    }
    
    /**
     * Find nearby places by type
     */
    public List<PlaceDTO> findNearbyPlacesByType(LocationDTO locationDTO, PlaceType type) {
        List<PlaceDTO> nearbyPlaces = findNearbyPlaces(locationDTO);
        return nearbyPlaces.stream()
            .filter(place -> place.getType() == type)
            .collect(Collectors.toList());
    }
    
    /**
     * Create a new place and add to Redis GEO
     */
    @Transactional
    public Place createPlace(Place place) {
        Place savedPlace = placeRepository.save(place);
        redisGeoService.addPlace(savedPlace);
        log.info("Created new place: {}", savedPlace.getName());
        return savedPlace;
    }
    
    /**
     * Update an existing place
     */
    @Transactional
    public Place updatePlace(Long id, Place placeDetails) {
        Place place = placeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Place not found with id: " + id));
        
        // Update place details
        place.setName(placeDetails.getName());
        place.setDescription(placeDetails.getDescription());
        place.setLatitude(placeDetails.getLatitude());
        place.setLongitude(placeDetails.getLongitude());
        place.setAddress(placeDetails.getAddress());
        place.setType(placeDetails.getType());
        place.setImageUrl(placeDetails.getImageUrl());
        place.setRating(placeDetails.getRating());
        place.setPriceRange(placeDetails.getPriceRange());
        place.setPhoneNumber(placeDetails.getPhoneNumber());
        
        Place updatedPlace = placeRepository.save(place);
        
        // Update in Redis GEO
        redisGeoService.removePlace(id);
        redisGeoService.addPlace(updatedPlace);
        
        log.info("Updated place: {}", updatedPlace.getName());
        return updatedPlace;
    }
    
    /**
     * Delete a place
     */
    @Transactional
    public void deletePlace(Long id) {
        Place place = placeRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Place not found with id: " + id));
        
        place.setActive(false);
        placeRepository.save(place);
        redisGeoService.removePlace(id);
        
        log.info("Deleted place: {}", place.getName());
    }
    
    /**
     * Get all places
     */
    public List<PlaceDTO> getAllPlaces() {
        return placeRepository.findByActiveTrue().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
    }
    
    /**
     * Initialize Redis GEO database with existing places
     */
    @Transactional(readOnly = true)
    public void initializeRedisGeo() {
        log.info("Initializing Redis GEO database with existing places");
        List<Place> places = placeRepository.findByActiveTrue();
        redisGeoService.addPlaces(places);
        log.info("Initialized Redis GEO with {} places", places.size());
    }
    
    /**
     * Convert Place entity to PlaceDTO
     */
    private PlaceDTO convertToDTO(Place place) {
        PlaceDTO dto = new PlaceDTO();
        dto.setId(place.getId());
        dto.setName(place.getName());
        dto.setDescription(place.getDescription());
        dto.setLatitude(place.getLatitude());
        dto.setLongitude(place.getLongitude());
        dto.setAddress(place.getAddress());
        dto.setType(place.getType());
        dto.setImageUrl(place.getImageUrl());
        dto.setRating(place.getRating());
        dto.setPriceRange(place.getPriceRange());
        dto.setPhoneNumber(place.getPhoneNumber());
        return dto;
    }
}
