package com.nearby.service;

import com.nearby.dto.PlaceDTO;
import com.nearby.model.Place;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.geo.Circle;
import org.springframework.data.geo.Distance;
import org.springframework.data.geo.GeoResults;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisGeoService {
    
    private final RedisTemplate<String, String> redisTemplate;
    
    @Value("${geohash.redis-key}")
    private String redisKey;
    
    @Value("${geohash.default-radius}")
    private Double defaultRadius;
    
    /**
     * Add a place to Redis GEO database with geohashing
     */
    public void addPlace(Place place) {
        try {
            Point point = new Point(place.getLongitude(), place.getLatitude());
            redisTemplate.opsForGeo().add(
                redisKey, 
                point, 
                String.valueOf(place.getId())
            );
            log.info("Added place {} to Redis GEO at coordinates: {}, {}", 
                place.getName(), place.getLatitude(), place.getLongitude());
        } catch (Exception e) {
            log.error("Error adding place to Redis GEO: {}", e.getMessage());
        }
    }
    
    /**
     * Bulk add places to Redis GEO database
     */
    public void addPlaces(List<Place> places) {
        try {
            for (Place place : places) {
                addPlace(place);
            }
            log.info("Added {} places to Redis GEO", places.size());
        } catch (Exception e) {
            log.error("Error bulk adding places to Redis GEO: {}", e.getMessage());
        }
    }
    
    /**
     * Find nearby places within a radius using geohashing
     */
    public List<String> findNearbyPlaceIds(Double latitude, Double longitude, Double radiusInKm) {
        try {
            Point userLocation = new Point(longitude, latitude);
            Distance radius = new Distance(radiusInKm, RedisGeoCommands.DistanceUnit.KILOMETERS);
            Circle searchArea = new Circle(userLocation, radius);
            
            GeoResults<RedisGeoCommands.GeoLocation<String>> results = 
                redisTemplate.opsForGeo().radius(redisKey, searchArea);
            
            if (results == null) {
                return new ArrayList<>();
            }
            
            return results.getContent().stream()
                .map(result -> result.getContent().getName())
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            log.error("Error finding nearby places: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Find nearby places with distance information
     */
    public List<PlaceDistanceInfo> findNearbyPlacesWithDistance(
            Double latitude, Double longitude, Double radiusInKm) {
        try {
            Point userLocation = new Point(longitude, latitude);
            Distance radius = new Distance(radiusInKm, RedisGeoCommands.DistanceUnit.KILOMETERS);
            Circle searchArea = new Circle(userLocation, radius);
            
            GeoResults<RedisGeoCommands.GeoLocation<String>> results = 
                redisTemplate.opsForGeo().radius(redisKey, searchArea);
            
            if (results == null) {
                return new ArrayList<>();
            }
            
            return results.getContent().stream()
                .map(result -> new PlaceDistanceInfo(
                    result.getContent().getName(),
                    result.getDistance().getValue()
                ))
                .collect(Collectors.toList());
                
        } catch (Exception e) {
            log.error("Error finding nearby places with distance: {}", e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Remove a place from Redis GEO database
     */
    public void removePlace(Long placeId) {
        try {
            redisTemplate.opsForGeo().remove(redisKey, String.valueOf(placeId));
            log.info("Removed place {} from Redis GEO", placeId);
        } catch (Exception e) {
            log.error("Error removing place from Redis GEO: {}", e.getMessage());
        }
    }
    
    /**
     * Clear all places from Redis GEO database
     */
    public void clearAllPlaces() {
        try {
            redisTemplate.delete(redisKey);
            log.info("Cleared all places from Redis GEO");
        } catch (Exception e) {
            log.error("Error clearing Redis GEO: {}", e.getMessage());
        }
    }
    
    /**
     * Calculate distance between two coordinates using Haversine formula
     */
    public Double calculateDistance(Double lat1, Double lon1, Double lat2, Double lon2) {
        final int R = 6371; // Radius of the earth in km
        
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }
    
    /**
     * Inner class to hold place ID and distance information
     */
    public static class PlaceDistanceInfo {
        private final String placeId;
        private final Double distance;
        
        public PlaceDistanceInfo(String placeId, Double distance) {
            this.placeId = placeId;
            this.distance = distance;
        }
        
        public String getPlaceId() {
            return placeId;
        }
        
        public Double getDistance() {
            return distance;
        }
    }
}
