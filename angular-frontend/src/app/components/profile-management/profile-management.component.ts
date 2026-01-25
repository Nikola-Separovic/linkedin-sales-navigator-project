import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { MatSnackBar } from '@angular/material/snack-bar';
import { LinkedInProfileService, LinkedInProfile, ProfileCreationRequest } from '../../services/linkedin-profile.service';

@Component({
  selector: 'app-profile-management',
  templateUrl: './profile-management.component.html',
  styleUrls: ['./profile-management.component.scss'],
  standalone: false
})
export class ProfileManagementComponent implements OnInit {
  profileForm: FormGroup;
  profiles: LinkedInProfile[] = [];
  loading = false;
  selectedValidationType = 'basic';
  editingProfile: LinkedInProfile | null = null;
  isEditMode = false;

  constructor(
    private fb: FormBuilder,
    private profileService: LinkedInProfileService,
    private snackBar: MatSnackBar
  ) {
    this.profileForm = this.fb.group({
      fullName: ['', [Validators.required]],
      headline: ['', [Validators.required]],
      company: ['', [Validators.required]],
      location: ['', [Validators.required]],
      industry: [''],
      profileUrl: ['', [Validators.required, Validators.pattern('https?://.*')]]
    });
  }

  ngOnInit(): void {
    this.loadProfiles();
  }

  loadProfiles(): void {
    this.loading = true;
    this.profileService.getAllProfiles().subscribe({
      next: (profiles) => {
        this.profiles = profiles;
        this.loading = false;
      },
      error: (error) => {
        this.snackBar.open('Error loading profiles: ' + error.message, 'Close', { duration: 5000 });
        this.loading = false;
      }
    });
  }

  onSubmit(): void {
    if (this.profileForm.valid) {
      this.loading = true;
      const formValue = this.profileForm.value;
      
      if (this.isEditMode && this.editingProfile) {
        // Update existing profile
        const updatedProfile: LinkedInProfile = {
          ...this.editingProfile,
          ...formValue,
          xmlContent: this.generateXmlContent(formValue)
        };

        this.profileService.updateProfile(this.editingProfile.id!, updatedProfile).subscribe({
          next: (response) => {
            this.loading = false;
            this.snackBar.open('Profile updated successfully!', 'Close', { duration: 3000 });
            this.cancelEdit();
            this.loadProfiles();
          },
          error: (error) => {
            this.loading = false;
            const errorMessage = error.error?.message || error.message || 'Unknown error';
            this.snackBar.open('Error updating profile: ' + errorMessage, 'Close', { duration: 5000 });
          }
        });
      } else {
        // Create new profile
        const request: ProfileCreationRequest = {
          ...formValue,
          xmlContent: this.generateXmlContent(formValue)
        };

        let createObservable;
        switch (this.selectedValidationType) {
          case 'xsd':
            createObservable = this.profileService.createProfileWithXsdValidation(request);
            break;
          case 'rng':
            createObservable = this.profileService.createProfileWithRngValidation(request);
            break;
          default:
            createObservable = this.profileService.createProfile(request);
        }

        createObservable.subscribe({
          next: (response) => {
            this.loading = false;
            this.snackBar.open('Profile created successfully!', 'Close', { duration: 3000 });
            this.profileForm.reset();
            this.loadProfiles();
          },
          error: (error) => {
            this.loading = false;
            const errorMessage = error.error?.message || error.message || 'Unknown error';
            this.snackBar.open('Error creating profile: ' + errorMessage, 'Close', { duration: 5000 });
          }
        });
      }
    }
  }

  private generateXmlContent(profile: any): string {
    return `<?xml version="1.0" encoding="UTF-8"?>
<linkedinProfile>
    <fullName>${profile.fullName}</fullName>
    <headline>${profile.headline}</headline>
    <company>${profile.company}</company>
    <location>${profile.location}</location>
    <industry>${profile.industry || ''}</industry>
    <profileUrl>${profile.profileUrl}</profileUrl>
</linkedinProfile>`;
  }

  editProfile(profile: LinkedInProfile): void {
    this.editingProfile = profile;
    this.isEditMode = true;
    this.profileForm.patchValue({
      fullName: profile.fullName,
      headline: profile.headline,
      company: profile.company,
      location: profile.location,
      industry: profile.industry || '',
      profileUrl: profile.profileUrl
    });
    this.selectedValidationType = profile.validatorType || 'basic';
  }

  cancelEdit(): void {
    this.isEditMode = false;
    this.editingProfile = null;
    this.profileForm.reset();
    this.selectedValidationType = 'basic';
  }

  deleteProfile(id: number): void {
    if (confirm('Are you sure you want to delete this profile?')) {
      this.profileService.deleteProfile(id).subscribe({
        next: () => {
          this.snackBar.open('Profile deleted successfully!', 'Close', { duration: 3000 });
          this.loadProfiles();
        },
        error: (error) => {
          this.snackBar.open('Error deleting profile: ' + error.message, 'Close', { duration: 5000 });
        }
      });
    }
  }
}
