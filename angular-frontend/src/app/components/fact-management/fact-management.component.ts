import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { environment } from '../../../environments/environment';

export interface Fact {
  id?: number;
  externalId?: string;
  text: string;
  source: string;
  sourceUrl?: string;
  language: string;
  permalink?: string;
  xmlContent?: string;
  validatorType?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface RandomFactResponse {
  fact: Fact;
  message: string;
}

@Component({
  selector: 'app-fact-management',
  templateUrl: './fact-management.component.html',
  styleUrls: ['./fact-management.component.scss'],
  standalone: false
})
export class FactManagementComponent {
  factForm: FormGroup;
  facts: Fact[] = [];
  randomFact: Fact | null = null;
  loading = false;

  constructor(
    private fb: FormBuilder,
    private http: HttpClient,
    private snackBar: MatSnackBar
  ) {
    this.factForm = this.fb.group({
      text: ['', [Validators.required]],
      source: ['', [Validators.required]],
      language: ['en', [Validators.required]],
      sourceUrl: [''],
      permalink: ['']
    });
  }

  createFact(): void {
    if (this.factForm.valid) {
      this.loading = true;
      const formValue = this.factForm.value;
      
      const fact: Fact = {
        ...formValue,
        xmlContent: this.generateFactXml(formValue)
      };

      const headers = new HttpHeaders({
        'Content-Type': 'application/json'
      });

      this.http.post<Fact>(`${environment.apiUrl}/v1/facts`, fact, { headers }).subscribe({
        next: (result) => {
          this.loading = false;
          this.snackBar.open('Fact created successfully!', 'Close', { duration: 3000 });
          this.factForm.reset({ language: 'en' });
          this.loadFacts();
        },
        error: (error) => {
          this.loading = false;
          this.snackBar.open('Error creating fact: ' + error.message, 'Close', { duration: 5000 });
        }
      });
    }
  }

  getRandomFact(): void {
    this.loading = true;
    
    this.http.get<RandomFactResponse>(`${environment.apiUrl}/v1/facts/random`).subscribe({
      next: (response) => {
        this.randomFact = response.fact;
        this.loading = false;
        this.snackBar.open('Random fact retrieved successfully!', 'Close', { duration: 3000 });
      },
      error: (error) => {
        this.loading = false;
        this.snackBar.open('Error getting random fact: ' + error.message, 'Close', { duration: 5000 });
      }
    });
  }

  loadFacts(): void {
    this.loading = true;
    
    const headers = new HttpHeaders({
      'Content-Type': 'application/json'
    });

    this.http.get<Fact[]>(`${environment.apiUrl}/v1/facts`, { headers }).subscribe({
      next: (facts) => {
        this.facts = facts;
        this.loading = false;
      },
      error: (error) => {
        this.loading = false;
        this.snackBar.open('Error loading facts: ' + error.message, 'Close', { duration: 5000 });
      }
    });
  }

  private generateFactXml(fact: any): string {
    return `<?xml version="1.0" encoding="UTF-8"?>
<fact>
    <text>${fact.text}</text>
    <source>${fact.source}</source>
    <language>${fact.language}</language>
    <sourceUrl>${fact.sourceUrl || ''}</sourceUrl>
    <permalink>${fact.permalink || ''}</permalink>
</fact>`;
  }
}
