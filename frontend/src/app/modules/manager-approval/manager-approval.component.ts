import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { IncidentService } from '../../core/services/incident.service';
import { IncidentResponse, IncidentStatus } from '../../core/models';
import { ClosureApprovalService } from '../dashboard/services/closure-approval.service';
import { CorrectiveActionService } from '../../core/services/corrective-action.service';
import { forkJoin } from 'rxjs';
import { map } from 'rxjs/operators';

@Component({
  selector: 'app-manager-approval',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './manager-approval.html',
  styleUrl: './manager-approval.css'
})
export class ManagerApprovalComponent implements OnInit {
  private incidentService = inject(IncidentService);
  private closureApprovalService = inject(ClosureApprovalService);
  private correctiveActionService = inject(CorrectiveActionService);
  private fb = inject(FormBuilder);

  incidents: IncidentResponse[] = [];
  isLoading = true;
  successMsg = '';
  errorMsg = '';
  rejectingId = 0;

  rejectForm: FormGroup = this.fb.group({
    reason: ['', Validators.required]
  });

  ngOnInit(): void {
    this.loadIncidents();
  }

  loadIncidents(): void {
    this.isLoading = true;

    forkJoin({
      pending: this.incidentService.search({
        status: IncidentStatus.PENDING_CLOSURE,
        page: 0,
        pageSize: 100
      }),
      inProgress: this.incidentService.search({
        status: IncidentStatus.ACTIONS_IN_PROGRESS,
        page: 0,
        pageSize: 100
      })
    }).subscribe({
      next: ({ pending, inProgress }) => {
        const inProgressIncidents = inProgress.content;
        if (inProgressIncidents.length === 0) {
          this.incidents = pending.content;
          this.isLoading = false;
          return;
        }

        const readinessChecks = inProgressIncidents.map(incident =>
          this.correctiveActionService.getByIncident(incident.id).pipe(
            map(actions => ({
              incident,
              ready: actions.length > 0 && actions.every(a => a.status === 'COMPLETED')
            }))
          )
        );

        forkJoin(readinessChecks).subscribe({
          next: (checks) => {
            const readyIncidents = checks.filter(c => c.ready).map(c => c.incident);
            this.incidents = [...pending.content, ...readyIncidents];
            this.isLoading = false;
          },
          error: () => {
            this.incidents = pending.content;
            this.isLoading = false;
          }
        });
      },
      error: () => {
        this.isLoading = false;
      }
    });
  }

  approveClose(incident: IncidentResponse): void {
    this.errorMsg = '';

    const approveRequest = {
      comments: 'Approved and closed by manager'
    };

    const approve = () => this.closureApprovalService.approveClosure(incident.id, approveRequest).subscribe({
      next: () => {
        this.successMsg = `Incident INC-${incident.id} has been approved and closed.`;
        this.incidents = this.incidents.filter(i => i.id !== incident.id);
        setTimeout(() => this.successMsg = '', 4000);
      },
      error: (err) => {
        this.errorMsg = err.error?.message || 'Unable to approve closure. Please try again.';
      }
    });

    if (incident.status === IncidentStatus.ACTIONS_IN_PROGRESS) {
      this.incidentService.changeStatus(incident.id, {
        status: IncidentStatus.PENDING_CLOSURE,
        comment: 'Submitted for manager closure approval from closure approvals list'
      }).subscribe({
        next: () => approve(),
        error: (err) => {
          this.errorMsg = err.error?.message || 'Unable to submit incident for closure approval.';
        }
      });
      return;
    }

    approve();
  }

  openReject(incident: IncidentResponse): void {
    this.rejectingId = incident.id;
    this.rejectForm.reset();
  }

  confirmReject(incident: IncidentResponse): void {
    if (this.rejectForm.valid) {
      this.errorMsg = '';
      this.closureApprovalService.rejectClosure(incident.id, {
        reason: this.rejectForm.value.reason
      }).subscribe({
        next: () => {
          this.successMsg = `Incident INC-${incident.id} has been rejected.`;
          this.incidents = this.incidents.filter(i => i.id !== incident.id);
          this.rejectingId = 0;
          setTimeout(() => this.successMsg = '', 4000);
        },
        error: (err) => {
          this.errorMsg = err.error?.message || 'Unable to reject closure. Please try again.';
        }
      });
    }
  }
}



