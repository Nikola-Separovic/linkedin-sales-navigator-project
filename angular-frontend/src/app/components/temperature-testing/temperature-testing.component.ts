import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { TemperatureService, TemperatureResponse } from '../../services/temperature.service';

@Component({
  selector: 'app-temperature-testing',
  templateUrl: './temperature-testing.component.html',
  styleUrls: ['./temperature-testing.component.scss'],
  standalone: false
})
export class TemperatureTestingComponent {
  temperatureForm: FormGroup;
  temperatureResult: TemperatureResponse | null = null;
  loading = false;

  constructor(
    private fb: FormBuilder,
    private temperatureService: TemperatureService,
    private snackBar: MatSnackBar
  ) {
    this.temperatureForm = this.fb.group({
      cityName: ['Zagreb', [Validators.required]]
    });
  }

  getTemperature(): void {
    if (this.temperatureForm.valid) {
      this.loading = true;
      const cityName = this.temperatureForm.get('cityName')?.value;
      
      this.temperatureService.getTemperatureByCity(cityName).subscribe({
        next: (result) => {
          this.temperatureResult = result;
          this.loading = false;
          this.snackBar.open(`Temperature data retrieved for ${cityName}. Found ${result.resultCount} cities.`, 'Close', { duration: 3000 });
        },
        error: (error) => {
          this.loading = false;
          this.snackBar.open('Temperature service error: ' + error.message, 'Close', { duration: 5000 });
        }
      });
    }
  }
}
