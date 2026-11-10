import { API_BASE_URL } from '../shared/api.config';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Property } from '../models/property.model';

/**
 * All HTTP calls for properties.
 *
 * The JWT is added to every request by JwtInterceptor, so this service
 * does not build an Authorization header itself.
 */
@Injectable({
  providedIn: 'root'
})
export class PropertyService {

  private readonly apiUrl = API_BASE_URL;

  constructor(private http: HttpClient) {}

  /** Loads every property. */
  getAllProperties(): Observable<Property[]> {
    return this.http.get<Property[]>(`${this.apiUrl}/api/properties`);
  }

  /** Loads one property. */
  getPropertyById(propertyId: number): Observable<Property> {
    return this.http.get<Property>(`${this.apiUrl}/api/properties/${propertyId}`);
  }

  /** Creates a property (admin). */
  addProperty(property: Property): Observable<Property> {
    return this.http.post<Property>(`${this.apiUrl}/api/properties`, property);
  }

  /** Updates a property (admin). */
  updateProperty(propertyId: number, property: Property): Observable<Property> {
    return this.http.put<Property>(`${this.apiUrl}/api/properties/${propertyId}`, property);
  }

  /** Deletes a property (admin). */
  deleteProperty(propertyId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/api/properties/${propertyId}`);
  }

  /** Loads one page of properties; empty filters are not sent. */
  searchProperties(keyword: string, type: string, status: string, page: number = 0, size: number = 10, sortBy: string = 'propertyId', sortDir: string = 'desc'): Observable<any> {
    let params = `?page=${page}&size=${size}&sortBy=${sortBy}&sortDir=${sortDir}`;
    if (keyword) params += `&keyword=${encodeURIComponent(keyword)}`;
    if (type) params += `&type=${encodeURIComponent(type)}`;
    if (status) params += `&status=${encodeURIComponent(status)}`;

    return this.http.get<any>(`${this.apiUrl}/api/properties/search${params}`);
  }
}