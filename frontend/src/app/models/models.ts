export interface User {
  id: number;
  email: string;
  name: string;
  lastLatitude?: number;
  lastLongitude?: number;
}

export interface AuthResponse {
  token: string;
  type: string;
  id: number;
  email: string;
  name: string;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface SignupRequest {
  name: string;
  email: string;
  password: string;
}

export enum PlaceType {
  RESTAURANT = 'RESTAURANT',
  CAFE = 'CAFE',
  HOTEL = 'HOTEL',
  GYM = 'GYM',
  PARK = 'PARK',
  SHOPPING = 'SHOPPING',
  ENTERTAINMENT = 'ENTERTAINMENT',
  HOSPITAL = 'HOSPITAL',
  PHARMACY = 'PHARMACY',
  GAS_STATION = 'GAS_STATION',
  BANK = 'BANK',
  OTHER = 'OTHER'
}

export interface Place {
  id: number;
  name: string;
  description: string;
  latitude: number;
  longitude: number;
  address: string;
  type: PlaceType;
  imageUrl?: string;
  rating?: number;
  priceRange?: string;
  phoneNumber?: string;
  distance?: number;
}

export interface Location {
  latitude: number;
  longitude: number;
  radius?: number;
}
