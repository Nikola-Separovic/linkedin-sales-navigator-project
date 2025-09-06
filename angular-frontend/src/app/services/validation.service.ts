import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';

export interface ValidationResult {
  valid: boolean;
  validationType: string;
  message: string;
  errors: string[];
  info?: string[];
}

@Injectable({
  providedIn: 'root'
})
export class ValidationService {
  private readonly API_URL = environment.apiUrl;

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  private getHeaders(): HttpHeaders {
    const token = this.authService.getAccessToken();
    return new HttpHeaders({
      'Content-Type': 'application/xml',
      'Authorization': `Bearer ${token}`
    });
  }

  validateXmlWithXsd(xmlContent: string): Observable<ValidationResult> {
    return this.http.post<ValidationResult>(
      `${this.API_URL}/v1/validation/xsd`, 
      xmlContent, 
      { headers: this.getHeaders() }
    );
  }

  validateXmlWithRng(xmlContent: string): Observable<ValidationResult> {
    return this.http.post<ValidationResult>(
      `${this.API_URL}/v1/validation/rng`, 
      xmlContent, 
      { headers: this.getHeaders() }
    );
  }

  validateXmlWithJaxb(xmlContent: string): Observable<ValidationResult> {
    return this.http.post<ValidationResult>(
      `${this.API_URL}/v1/validation/jaxb`, 
      xmlContent, 
      { headers: this.getHeaders() }
    );
  }

  validateXml(xmlContent: string, validationType: string): Observable<ValidationResult> {
    switch (validationType) {
      case 'XSD':
        return this.validateXmlWithXsd(xmlContent);
      case 'RNG':
        return this.validateXmlWithRng(xmlContent);
      case 'JAXB':
        return this.validateXmlWithJaxb(xmlContent);
      default:
        throw new Error(`Unsupported validation type: ${validationType}`);
    }
  }

  getWSDL(): Observable<string> {
    return this.http.get(`${this.API_URL}/v1/validation/wsdl`, { 
      responseType: 'text',
      headers: this.getHeaders()
    });
  }
}
