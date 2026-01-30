package com.nearby.config;

import com.nearbyservice.model.Place;
import com.nearbyservice.model.PlaceType;
import com.nearbyservice.repository.PlaceRepository;
import com.nearbyservice.service.RedisGeoService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final PlaceRepository placeRepository;
    private final RedisGeoService redisGeoService;
    
    @Override
    public void run(String... args) {
        if (placeRepository.count() == 0) {
            log.info("Initializing database with Toronto places...");
            
            List<Place> places = Arrays.asList(
                // Restaurants in Downtown Toronto
                createPlace("Canoe Restaurant", "Contemporary Canadian cuisine with stunning city views", 
                    43.6474, -79.3815, "66 Wellington St W, Toronto", PlaceType.RESTAURANT, 
                    "https://example.com/canoe.jpg", 4.5, "$$$", "416-364-0054"),
                
                createPlace("Pai Northern Thai Kitchen", "Authentic Northern Thai street food", 
                    43.6475, -79.4001, "18 Duncan St, Toronto", PlaceType.RESTAURANT, 
                    "https://example.com/pai.jpg", 4.6, "$$", "416-901-4724"),
                
                createPlace("St. Lawrence Market", "Historic market with diverse food vendors", 
                    43.6487, -79.3716, "93 Front St E, Toronto", PlaceType.SHOPPING, 
                    "https://example.com/stlawrence.jpg", 4.7, "$$", "416-392-7219"),
                
                // Cafes
                createPlace("Balzac's Coffee", "European-style coffee roaster and cafe", 
                    43.6426, -79.3871, "1 Market St, Toronto", PlaceType.CAFE, 
                    "https://example.com/balzacs.jpg", 4.4, "$", "416-207-1709"),
                
                createPlace("Jimmy's Coffee", "Local coffee chain with artisan roasts", 
                    43.6533, -79.3997, "191 Baldwin St, Toronto", PlaceType.CAFE, 
                    "https://example.com/jimmys.jpg", 4.3, "$", "647-349-6464"),
                
                // Hotels
                createPlace("Fairmont Royal York", "Iconic luxury hotel in downtown Toronto", 
                    43.6455, -79.3807, "100 Front St W, Toronto", PlaceType.HOTEL, 
                    "https://example.com/royalyork.jpg", 4.4, "$$$$", "416-368-2511"),
                
                createPlace("The Drake Hotel", "Boutique hotel with contemporary design", 
                    43.6430, -79.4243, "1150 Queen St W, Toronto", PlaceType.HOTEL, 
                    "https://example.com/drake.jpg", 4.2, "$$$", "416-531-5042"),
                
                // Parks
                createPlace("High Park", "Large public park with trails and recreational facilities", 
                    43.6465, -79.4637, "1873 Bloor St W, Toronto", PlaceType.PARK, 
                    "https://example.com/highpark.jpg", 4.7, "Free", "416-392-1111"),
                
                createPlace("Toronto Islands", "Chain of small islands with beaches and parks", 
                    43.6229, -79.3786, "Toronto Islands, Toronto", PlaceType.PARK, 
                    "https://example.com/islands.jpg", 4.6, "$", "416-392-8193"),
                
                // Entertainment
                createPlace("CN Tower", "Iconic tower with observation decks and restaurant", 
                    43.6426, -79.3871, "290 Bremner Blvd, Toronto", PlaceType.ENTERTAINMENT, 
                    "https://example.com/cntower.jpg", 4.5, "$$$", "416-868-6937"),
                
                createPlace("Royal Ontario Museum", "Canada's largest museum of world culture and natural history", 
                    43.6677, -79.3948, "100 Queen's Park, Toronto", PlaceType.ENTERTAINMENT, 
                    "https://example.com/rom.jpg", 4.5, "$$", "416-586-8000"),
                
                createPlace("Ripley's Aquarium", "Large aquarium featuring marine life from around the world", 
                    43.6424, -79.3860, "288 Bremner Blvd, Toronto", PlaceType.ENTERTAINMENT, 
                    "https://example.com/aquarium.jpg", 4.4, "$$$", "647-351-3474"),
                
                // Gyms
                createPlace("GoodLife Fitness - Bay Street", "Full-service fitness club", 
                    43.6505, -79.3832, "250 Yonge St, Toronto", PlaceType.GYM, 
                    "https://example.com/goodlife.jpg", 4.0, "$$", "416-599-3348"),
                
                createPlace("Equinox Yorkville", "Luxury fitness club with premium amenities", 
                    43.6704, -79.3933, "2 Avenue Rd, Toronto", PlaceType.GYM, 
                    "https://example.com/equinox.jpg", 4.3, "$$$$", "416-962-9200"),
                
                // Hospitals
                createPlace("Toronto General Hospital", "Major teaching hospital", 
                    43.6596, -79.3876, "200 Elizabeth St, Toronto", PlaceType.HOSPITAL, 
                    "https://example.com/tgh.jpg", 4.2, "N/A", "416-340-4800"),
                
                createPlace("St. Michael's Hospital", "Academic health science centre", 
                    43.6540, -79.3770, "30 Bond St, Toronto", PlaceType.HOSPITAL, 
                    "https://example.com/stmichaels.jpg", 4.0, "N/A", "416-360-4000"),
                
                // Pharmacies
                createPlace("Shoppers Drug Mart - Yonge & Bloor", "Pharmacy and retail store", 
                    43.6708, -79.3860, "2 Bloor St E, Toronto", PlaceType.PHARMACY, 
                    "https://example.com/shoppers.jpg", 3.9, "$", "416-923-8244"),
                
                // Banks
                createPlace("TD Canada Trust - King & Bay", "Major Canadian bank branch", 
                    43.6483, -79.3798, "66 Wellington St W, Toronto", PlaceType.BANK, 
                    "https://example.com/td.jpg", 3.8, "N/A", "416-982-5000"),
                
                createPlace("RBC Royal Bank - Financial District", "Banking services", 
                    43.6484, -79.3804, "200 Bay St, Toronto", PlaceType.BANK, 
                    "https://example.com/rbc.jpg", 3.7, "N/A", "1-800-769-2511"),
                
                // Shopping
                createPlace("Eaton Centre", "Major shopping mall in downtown Toronto", 
                    43.6544, -79.3807, "220 Yonge St, Toronto", PlaceType.SHOPPING, 
                    "https://example.com/eaton.jpg", 4.3, "$$", "416-598-8560"),
                
                createPlace("Yorkville Village", "Upscale shopping district", 
                    43.6708, -79.3935, "55 Avenue Rd, Toronto", PlaceType.SHOPPING, 
                    "https://example.com/yorkville.jpg", 4.2, "$$$", "416-968-3333")
            );
            
            // Save all places to database
            List<Place> savedPlaces = placeRepository.saveAll(places);
            log.info("Saved {} places to database", savedPlaces.size());
            
            // Add all places to Redis GEO
            redisGeoService.addPlaces(savedPlaces);
            log.info("Added {} places to Redis GEO database", savedPlaces.size());
            
            log.info("Data initialization completed successfully");
        } else {
            log.info("Database already contains data, skipping initialization");
            
            // Ensure Redis GEO is populated
            List<Place> places = placeRepository.findByActiveTrue();
            redisGeoService.addPlaces(places);
            log.info("Synchronized {} places with Redis GEO", places.size());
        }
    }
    
    private Place createPlace(String name, String description, Double lat, Double lon,
                             String address, PlaceType type, String imageUrl,
                             Double rating, String priceRange, String phone) {
        Place place = new Place();
        place.setName(name);
        place.setDescription(description);
        place.setLatitude(lat);
        place.setLongitude(lon);
        place.setAddress(address);
        place.setType(type);
        place.setImageUrl(imageUrl);
        place.setRating(rating);
        place.setPriceRange(priceRange);
        place.setPhoneNumber(phone);
        place.setActive(true);
        return place;
    }
}
