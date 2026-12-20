import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { IncidentService } from '../../../core/services/incident.service';
import { SeverityLevel } from '../../../core/models';
import { of } from 'rxjs';
import { map, switchMap } from 'rxjs/operators';

@Component({
  selector: 'app-incident-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './incident-form.html',
  styleUrl: './incident-form.css'
})
export class IncidentFormComponent {
  private fb = inject(FormBuilder);
  private incidentService = inject(IncidentService);
  private router = inject(Router);

  severityLevels = Object.values(SeverityLevel);
  selectedFiles: File[] = [];
  isSubmitting = false;
  successMsg = '';
  errorMsg = '';
  private readonly allowedFileTypes = new Set([
    'image/jpg',
    'image/jpeg',
    'image/png',
    'image/gif',
    'image/webp',
    'image/bmp',
    'image/svg+xml',
    'image/tiff',
    'image/heic',
    'image/heif',
    'image/avif',
    'application/pdf',
    'application/msword',
    'application/vnd.openxmlformats-officedocument.wordprocessingml.document'
  ]);

  // Validator: incident date/time must be in the past or present (not in the future)
  private pastOrPresentDateTimeValidator = (control: any) => {
    const value = control?.value;
    if (!value) return null;
    const selected = new Date(value);
    const now = new Date();
    if (isNaN(selected.getTime())) return null;
    return selected.getTime() > now.getTime() ? { futureDate: true } : null;
  };

  incidentForm: FormGroup = this.fb.group({
    title: ['', [Validators.required, Validators.maxLength(200)]],
    description: ['', Validators.required],
    location: ['', [Validators.required, Validators.maxLength(200)]],
    severity: ['', Validators.required],
    category: ['', Validators.required],
    incidentDateTime: ['', [Validators.required, this.pastOrPresentDateTimeValidator]],
    immediateAction: ['']
  });

  onFileSelect(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files) {
      const files = Array.from(input.files);
      const validFiles = files.filter(file => this.isValidFile(file));
      this.selectedFiles.push(...validFiles);
    }
  }

  private isValidFile(file: File): boolean {
    if (!this.allowedFileTypes.has(file.type)) {
      this.errorMsg = `Unsupported file type: ${file.name}`;
      return false;
    }

    if (file.size > 10 * 1024 * 1024) {
      this.errorMsg = `File is too large: ${file.name}`;
      return false;
    }

    return true;
  }

  removeFile(file: File): void {
    this.selectedFiles = this.selectedFiles.filter(f => f !== file);
  }

  onSubmit(): void {
    if (this.incidentForm.valid) {
      this.isSubmitting = true;
      this.successMsg = '';
      this.errorMsg = '';

      const request = {
        title: this.incidentForm.value.title,
        description: this.incidentForm.value.description,
        category: this.incidentForm.value.category,
        location: this.incidentForm.value.location,
        incidentDateTime: this.incidentForm.value.incidentDateTime,
        immediateActionTaken: this.incidentForm.value.immediateAction,
        severity: this.incidentForm.value.severity
      };

      this.incidentService.create(request).pipe(
        switchMap(incident => {
          if (!this.selectedFiles.length) {
            return of(incident);
          }

          return this.incidentService.uploadAttachments(incident.id, this.selectedFiles).pipe(
            map(() => incident)
          );
        })
      ).subscribe({
        next: () => {
          this.isSubmitting = false;
          this.successMsg = 'Incident reported successfully! A safety officer will review it shortly.';
          this.resetForm();
        },
        error: (err) => {
          this.isSubmitting = false;
          this.errorMsg = err.error?.message || 'Failed to submit incident. Please try again.';
        }
      });
    }
  }

  resetForm(): void {
    this.incidentForm.reset();
    this.selectedFiles = [];
  }
}



