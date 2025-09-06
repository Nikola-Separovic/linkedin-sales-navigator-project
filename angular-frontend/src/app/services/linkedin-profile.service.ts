import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';

export interface LinkedInProfile {
  id?: number;
  fullName: string;
  headline: string;
  company: string;
  location: string;
  industry?: string;
  profileUrl: string;
  xmlContent?: string;
  validatorType?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface ProfileCreationRequest {
  fullName: string;
  headline: string;
  company: string;
  location: string;
  industry?: string;
  profileUrl: string;
  xmlContent?: string;
  xsdSchema?: string;
  rngSchema?: string;
}

export interface ValidationErrorResponse {
  message: string;
  errors: string[];
}

@Injectable({
  providedIn: 'root'
})
export class LinkedInProfileService {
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

  getAllProfiles(): Observable<LinkedInProfile[]> {
    return this.http.get<LinkedInProfile[]>(`${this.API_URL}/v1/profiles`, { headers: this.getHeaders() });
  }

  getProfileById(id: number): Observable<LinkedInProfile> {
    return this.http.get<LinkedInProfile>(`${this.API_URL}/v1/profiles/${id}`, { headers: this.getHeaders() });
  }

  createProfile(request: ProfileCreationRequest): Observable<LinkedInProfile> {
    return this.http.post<LinkedInProfile>(`${this.API_URL}/v1/profiles`, request, { headers: this.getHeaders() });
  }

  createProfileWithXsdValidation(request: ProfileCreationRequest): Observable<LinkedInProfile | ValidationErrorResponse> {
    return this.http.post<LinkedInProfile | ValidationErrorResponse>(
      `${this.API_URL}/v1/profiles/xsd-validation`, 
      request, 
      { headers: this.getHeaders() }
    );
  }

  createProfileWithRngValidation(request: ProfileCreationRequest): Observable<LinkedInProfile | ValidationErrorResponse> {
    return this.http.post<LinkedInProfile | ValidationErrorResponse>(
      `${this.API_URL}/v1/profiles/rng-validation`, 
      request, 
      { headers: this.getHeaders() }
    );
  }

  updateProfile(id: number, profile: LinkedInProfile): Observable<LinkedInProfile> {
    return this.http.put<LinkedInProfile>(`${this.API_URL}/v1/profiles/${id}`, profile, { headers: this.getHeaders() });
  }

  deleteProfile(id: number): Observable<void> {
    return this.http.delete<void>(`${this.API_URL}/v1/profiles/${id}`, { headers: this.getHeaders() });
  }

  searchProfiles(company?: string, location?: string, industry?: string): Observable<LinkedInProfile[]> {
    let params = '';
    if (company) params += `company=${company}&`;
    if (location) params += `location=${location}&`;
    if (industry) params += `industry=${industry}&`;
    
    const url = `${this.API_URL}/v1/profiles/search?${params}`.replace(/&$/, '');
    return this.http.get<LinkedInProfile[]>(url, { headers: this.getHeaders() });
  }
}
