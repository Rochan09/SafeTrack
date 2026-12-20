import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ObservationService } from '../../../core/services/observation.service';

@Component({
  selector: 'app-observation-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './observation-form.html',
  styleUrl: './observation-form.css'
})
export class ObservationFormComponent {
  private fb = inject(FormBuilder);
  private observationService = inject(ObservationService);

  isSubmitting = false;
  successMsg = '';
  errorMsg = '';

  observationForm: FormGroup = this.fb.group({
    description: ['', Validators.required],
    location: ['', [Validators.required, Validators.maxLength(200)]],
    hazardCategory: ['', Validators.required],
    suggestedImprovement: [''],
    observationDateTime: ['', Validators.required]
  });

  constructor() {
    this.observationForm.patchValue({
      observationDateTime: this.getCurrentDateTimeLocalValue()
    });
  }

  onSubmit(): void {
    if (this.observationForm.valid) {
      this.isSubmitting = true;
      this.successMsg = '';
      this.errorMsg = '';

      const request = {
        description: this.observationForm.value.description,
        hazardCategory: this.observationForm.value.hazardCategory,
        suggestedImprovement: this.observationForm.value.suggestedImprovement,
        location: this.observationForm.value.location,
        observationDateTime: this.observationForm.value.observationDateTime
      };

      this.observationService.create(request).subscribe({
        next: () => {
          this.isSubmitting = false;
          this.successMsg = 'Safety observation submitted successfully!';
          this.observationForm.reset();
          this.observationForm.patchValue({
            observationDateTime: this.getCurrentDateTimeLocalValue()
          });
        },
        error: (err) => {
          this.isSubmitting = false;
          const validationMessages = err.error?.data ? Object.values(err.error.data) : [];
          this.errorMsg = validationMessages[0] as string || err.error?.message || 'Failed to submit observation. Please try again.';
        }
      });
    }
  }

  private getCurrentDateTimeLocalValue(): string {
    const now = new Date();
    now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
    return now.toISOString().slice(0, 16);
  }
}



