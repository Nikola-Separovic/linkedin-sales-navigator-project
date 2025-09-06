import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';

export interface CityTemperature {
  cityName: string;
  temperature: string;
  humidity: string;
  description: string;
}

export interface TemperatureResponse {
  serviceType: string;
  resultCount: number;
  city: string;
  matchingCities: CityTemperature[];
  timestamp: number;
}

@Injectable({
  providedIn: 'root'
})
export class TemperatureService {
  private readonly API_URL = environment.apiUrl;

  constructor(private http: HttpClient) {}

  getTemperatureByCity(city: string): Observable<TemperatureResponse> {
    return this.http.get<TemperatureResponse>(`${this.API_URL}/v1/xmlrpc/temperature?city=${encodeURIComponent(city)}`);
  }
}
