import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Place, Location, PlaceType } from '../models/models';

@Injectable({
  providedIn: 'root'
})
export class PlaceService {
  private apiUrl = 'http://localhost:8080/api/places';

  constructor(private http: HttpClient) {}

  getNearbyPlaces(location: Location): Observable<Place[]> {
    return this.http.post<Place[]>(`${this.apiUrl}/nearby`, location);
  }

  getNearbyPlacesByType(location: Location, type: PlaceType): Observable<Place[]> {
    return this.http.post<Place[]>(`${this.apiUrl}/nearby/type/${type}`, location);
  }

  getAllPlaces(): Observable<Place[]> {
    return this.http.get<Place[]>(this.apiUrl);
  }

  createPlace(place: Place): Observable<Place> {
    return this.http.post<Place>(this.apiUrl, place);
  }

  updatePlace(id: number, place: Place): Observable<Place> {
    return this.http.put<Place>(`${this.apiUrl}/${id}`, place);
  }

  deletePlace(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
