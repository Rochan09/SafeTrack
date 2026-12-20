import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { IncidentService } from '../../../core/services/incident.service';
import { IncidentResponse, IncidentStatus } from '../../../core/models';

@Component({
  selector: 'app-investigation',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './investigation.html',
  styleUrl: './investigation.css'
})
export class InvestigationComponent implements OnInit {
  private fb = inject(FormBuilder);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private authService = inject(AuthService);
  private incidentService = inject(IncidentService);

  incidentId = 0;
  incident: IncidentResponse | null = null;
  isSubmitting = false;
  successMsg = '';
  errorMsg = '';

  investigationForm: FormGroup = this.fb.group({
    investigationNotes: ['', Validators.required],
    rootCause: ['', Validators.required],
    contributingFactors: ['']
  });

  ngOnInit(): void {
    this.incidentId = Number(this.route.snapshot.paramMap.get('id'));
    this.incidentService.getById(this.incidentId).subscribe({
      next: (data) => {
        this.incident = data;

        const currentUser = this.authService.getUser();
        if (!currentUser || data.assignedToId !== currentUser.id) {
          this.errorMsg = 'Only the assigned investigator can fill this form.';
          setTimeout(() => this.router.navigate(['/dashboard']), 1500);
          return;
        }

        // If still TRIAGED, advance to INVESTIGATING now that the investigator has opened the form
        if (data.status === IncidentStatus.TRIAGED) {
          this.incidentService.changeStatus(this.incidentId, {
            status: IncidentStatus.INVESTIGATING,
            comment: 'Investigation started'
          }).subscribe({
            next: (updated) => { this.incident = updated; },
            error: () => { /* non-fatal; status may already be INVESTIGATING */ }
          });
        }
      }
    });
  }

  onSubmit(): void {
    if (this.investigationForm.valid) {
      this.isSubmitting = true;
      this.errorMsg = '';
      this.successMsg = '';
      const v = this.investigationForm.value;

      const ensureInvestigating = this.incident?.status === IncidentStatus.TRIAGED
        ? this.incidentService.changeStatus(this.incidentId, {
            status: IncidentStatus.INVESTIGATING,
            comment: 'Investigation started'
          })
        : null;

      const saveInvestigation = () => this.incidentService.update(this.incidentId, {
        rootCause: v.rootCause,
        investigationNotes: `${v.investigationNotes}\nContributing Factors: ${v.contributingFactors || 'N/A'}`
      });

      const proceedToCompletion = () => {
        saveInvestigation().subscribe({
          next: () => {
            // INVESTIGATING → ACTIONS_IN_PROGRESS is the correct next transition
            this.incidentService.changeStatus(this.incidentId, {
              status: IncidentStatus.ACTIONS_IN_PROGRESS,
              comment: 'Investigation completed – corrective actions now in progress'
            }).subscribe({
              next: () => {
                this.isSubmitting = false;
                this.successMsg = 'Investigation submitted. Status advanced to ACTIONS IN PROGRESS.';
                setTimeout(() => this.router.navigate(['/incidents', this.incidentId]), 1500);
              },
              error: (err) => {
                this.isSubmitting = false;
                this.errorMsg = err?.error?.message || 'Failed to advance status. Please try again.';
              }
            });
          },
          error: (err) => {
            this.isSubmitting = false;
            this.errorMsg = err?.error?.message || 'Failed to save investigation notes. Please try again.';
          }
        });
      };

      if (ensureInvestigating) {
        ensureInvestigating.subscribe({
          next: (updated) => {
            this.incident = updated;
            proceedToCompletion();
          },
          error: (err) => {
            this.isSubmitting = false;
            this.errorMsg = err?.error?.message || 'Failed to start investigation. Please try again.';
          }
        });
        return;
      }

      proceedToCompletion();
    }
  }
}



