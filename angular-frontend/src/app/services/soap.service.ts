import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';
import { LinkedInProfile } from './linkedin-profile.service';

export interface SoapSearchRequest {
  searchTerm: string;
}

export interface SoapSearchResponse {
  serviceType: string;
  resultCount: number;
  searchTerm: string;
  xmlGenerated: string;
  results: LinkedInProfile[];
  timestamp: number;
}

@Injectable({
  providedIn: 'root'
})
export class SoapService {
  private readonly API_URL = environment.apiUrl;

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  private getHeaders(): HttpHeaders {
    const token = this.authService.getAccessToken();
    return new HttpHeaders({
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${token}`
    });
  }

  searchProfiles(searchTerm: string): Observable<SoapSearchResponse> {
    const request: SoapSearchRequest = { searchTerm };
    return this.http.post<SoapSearchResponse>(
      `${this.API_URL}/v1/soap/search`, 
      request, 
      { headers: this.getHeaders() }
    );
  }
}
