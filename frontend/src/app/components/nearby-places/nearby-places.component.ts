import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { Place, PlaceType, Location } from '../../models/models';
import { PlaceService } from '../../services/place.service';
import { GeolocationService } from '../../services/geolocation.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-nearby-places',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './nearby-places.component.html',
  styleUrls: ['./nearby-places.component.css']
})
export class NearbyPlacesComponent implements OnInit {
  places: Place[] = [];
  filteredPlaces: Place[] = [];
  isLoading: boolean = false;
  errorMessage: string = '';
  currentLocation: Location | null = null;
  selectedRadius: number = 5;
  selectedType: PlaceType | 'ALL' = 'ALL';
  userName: string = '';

  placeTypes = [
    { value: 'ALL', label: 'All Places' },
    { value: PlaceType.RESTAURANT, label: 'Restaurants' },
    { value: PlaceType.CAFE, label: 'Cafés' },
    { value: PlaceType.HOTEL, label: 'Hotels' },
    { value: PlaceType.GYM, label: 'Gyms' },
    { value: PlaceType.PARK, label: 'Parks' },
    { value: PlaceType.SHOPPING, label: 'Shopping' },
    { value: PlaceType.ENTERTAINMENT, label: 'Entertainment' },
    { value: PlaceType.HOSPITAL, label: 'Hospitals' },
    { value: PlaceType.PHARMACY, label: 'Pharmacies' },
    { value: PlaceType.BANK, label: 'Banks' }
  ];

  constructor(
    private placeService: PlaceService,
    private geolocationService: GeolocationService,
    private authService: AuthService,
    private router: Router
  ) {
    const user = this.authService.currentUserValue;
    this.userName = user?.name || 'User';
  }

  ngOnInit(): void {
    this.loadUserLocation();
  }

  loadUserLocation(): void {
    this.isLoading = true;
    this.errorMessage = '';

    this.geolocationService.getCurrentPosition().subscribe({
      next: (position) => {
        this.currentLocation = {
          latitude: position.latitude,
          longitude: position.longitude,
          radius: this.selectedRadius
        };
        this.loadNearbyPlaces();
      },
      error: (error) => {
        this.isLoading = false;
        this.errorMessage = 'Unable to get your location. Please enable location services.';
        console.error('Geolocation error:', error);
        
        // Use default Toronto location for demo
        this.currentLocation = {
          latitude: 43.6532,
          longitude: -79.3832,
          radius: this.selectedRadius
        };
        this.loadNearbyPlaces();
      }
    });
  }

  loadNearbyPlaces(): void {
    if (!this.currentLocation) return;

    this.isLoading = true;
    this.errorMessage = '';

    const location = { ...this.currentLocation, radius: this.selectedRadius };

    this.placeService.getNearbyPlaces(location).subscribe({
      next: (places) => {
        this.places = places;
        this.filterPlaces();
        this.isLoading = false;
      },
      error: (error) => {
        this.isLoading = false;
        this.errorMessage = 'Failed to load nearby places. Please try again.';
        console.error('Error loading places:', error);
      }
    });
  }

  filterPlaces(): void {
    if (this.selectedType === 'ALL') {
      this.filteredPlaces = this.places;
    } else {
      this.filteredPlaces = this.places.filter(place => place.type === this.selectedType);
    }
  }

  onRadiusChange(): void {
    this.loadNearbyPlaces();
  }

  onTypeChange(): void {
    this.filterPlaces();
  }

  getTypeLabel(type: PlaceType): string {
    const typeObj = this.placeTypes.find(t => t.value === type);
    return typeObj?.label || type;
  }

  getTypeIcon(type: PlaceType): string {
    const icons: Record<PlaceType, string> = {
      [PlaceType.RESTAURANT]: '🍽️',
      [PlaceType.CAFE]: '☕',
      [PlaceType.HOTEL]: '🏨',
      [PlaceType.GYM]: '💪',
      [PlaceType.PARK]: '🌳',
      [PlaceType.SHOPPING]: '🛍️',
      [PlaceType.ENTERTAINMENT]: '🎭',
      [PlaceType.HOSPITAL]: '🏥',
      [PlaceType.PHARMACY]: '💊',
      [PlaceType.GAS_STATION]: '⛽',
      [PlaceType.BANK]: '🏦',
      [PlaceType.OTHER]: '📍'
    };
    return icons[type] || '📍';
  }

  getRatingStars(rating: number | undefined): string {
    if (!rating) return '';
    const fullStars = Math.floor(rating);
    const hasHalfStar = rating % 1 >= 0.5;
    return '⭐'.repeat(fullStars) + (hasHalfStar ? '⭐' : '');
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
