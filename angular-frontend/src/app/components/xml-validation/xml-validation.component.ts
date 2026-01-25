import { Component } from '@angular/core';
import { MatSnackBar } from '@angular/material/snack-bar';
import { ValidationService } from '../../services/validation.service';

@Component({
  selector: 'app-xml-validation',
  templateUrl: './xml-validation.component.html',
  styleUrls: ['./xml-validation.component.scss'],
  standalone: false
})
export class XmlValidationComponent {
  xmlContent: string = `<?xml version="1.0" encoding="UTF-8"?>
<linkedinProfile>
    <fullName>John Doe</fullName>
    <headline>Software Engineer</headline>
    <company>Tech Corp</company>
    <location>New York, NY</location>
    <profileUrl>https://linkedin.com/in/johndoe</profileUrl>
</linkedinProfile>`;

  validationResults: any[] = [];
  wsdlContent: string = '';

  constructor(
    private validationService: ValidationService,
    private snackBar: MatSnackBar
  ) {}

  validateXml(validationType: string) {
    if (!this.xmlContent.trim()) {
      this.snackBar.open('Please enter XML content to validate', 'Close', { duration: 3000 });
      return;
    }

    this.validationService.validateXml(this.xmlContent, validationType).subscribe({
      next: (result) => {
        this.validationResults.push({
          ...result,
          validationType: validationType
        });
        this.snackBar.open(`${validationType} validation completed`, 'Close', { duration: 2000 });
      },
      error: (error) => {
        this.snackBar.open(`Validation failed: ${error.error?.message || error.message}`, 'Close', { duration: 5000 });
      }
    });
  }

  getWSDL() {
    this.validationService.getWSDL().subscribe({
      next: (wsdl) => {
        this.wsdlContent = wsdl;
        this.snackBar.open('WSDL content loaded successfully', 'Close', { duration: 2000 });
      },
      error: (error) => {
        this.snackBar.open(`Failed to load WSDL: ${error.error?.message || error.message}`, 'Close', { duration: 5000 });
      }
    });
  }

  clearResults() {
    this.validationResults = [];
    this.wsdlContent = '';
  }
}
