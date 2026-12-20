import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { IncidentService } from '../../../core/services/incident.service';
import { IncidentResponse, SeverityLevel, IncidentStatus } from '../../../core/models';

@Component({
  selector: 'app-triage',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './triage.html',
  styleUrl: './triage.css'
})
export class TriageComponent implements OnInit {
  private fb = inject(FormBuilder);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private incidentService = inject(IncidentService);

  incidentId = 0;
  incident: IncidentResponse | null = null;
  isSubmitting = false;
  successMsg = '';
  severityLevels = Object.values(SeverityLevel);

  triageForm: FormGroup = this.fb.group({
    severity: ['MEDIUM', Validators.required],
    priority: ['P3'],
    notes: ['']
  });

  ngOnInit(): void {
    this.incidentId = Number(this.route.snapshot.paramMap.get('id'));
    this.incidentService.getById(this.incidentId).subscribe({
      next: (data) => {
        this.incident = data;
        this.triageForm.patchValue({ severity: data.severity });
      }
    });
  }

  onSubmit(): void {
    if (this.triageForm.valid) {
      this.isSubmitting = true;

      // First update severity if changed
      const updateRequest = { severity: this.triageForm.value.severity };
      this.incidentService.update(this.incidentId, updateRequest).subscribe({
        next: () => {
          // Then change status to TRIAGED
          this.incidentService.changeStatus(this.incidentId, {
            status: IncidentStatus.TRIAGED,
            comment: this.triageForm.value.notes || 'Triaged'
          }).subscribe({
            next: () => {
              this.isSubmitting = false;
              this.successMsg = 'Incident triaged successfully. Status changed to TRIAGED.';
              setTimeout(() => this.router.navigate(['/incidents', this.incidentId]), 1500);
            },
            error: () => { this.isSubmitting = false; }
          });
        },
        error: () => { this.isSubmitting = false; }
      });
    }
  }
}



