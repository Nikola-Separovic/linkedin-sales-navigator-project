import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { SoapService, SoapSearchResponse } from '../../services/soap.service';

@Component({
  selector: 'app-soap-testing',
  templateUrl: './soap-testing.component.html',
  styleUrls: ['./soap-testing.component.scss'],
  standalone: false
})
export class SoapTestingComponent {
  searchForm: FormGroup;
  searchResult: SoapSearchResponse | null = null;
  loading = false;

  constructor(
    private fb: FormBuilder,
    private soapService: SoapService,
    private snackBar: MatSnackBar
  ) {
    this.searchForm = this.fb.group({
      searchTerm: ['engineer', [Validators.required]]
    });
  }

  searchProfiles(): void {
    if (this.searchForm.valid) {
      this.loading = true;
      const searchTerm = this.searchForm.get('searchTerm')?.value;
      
      this.soapService.searchProfiles(searchTerm).subscribe({
        next: (result) => {
          this.searchResult = result;
          this.loading = false;
          this.snackBar.open(`Search completed. Found ${result.resultCount} results.`, 'Close', { duration: 3000 });
        },
        error: (error) => {
          this.loading = false;
          this.snackBar.open('SOAP search error: ' + error.message, 'Close', { duration: 5000 });
        }
      });
    }
  }
}
