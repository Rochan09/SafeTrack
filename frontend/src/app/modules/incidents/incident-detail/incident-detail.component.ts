import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { IncidentService } from '../../../core/services/incident.service';
import { CorrectiveActionService, CorrectiveActionResponse } from '../../../core/services/corrective-action.service';
import { AuthService } from '../../../core/services/auth.service';
import { AuditLogService } from '../../../core/services/audit-log.service';
import { UserService } from '../../../core/services/user.service';
import { ClosureApprovalService } from '../../dashboard/services/closure-approval.service';
import { environment } from '../../../../environments/environment';
import { AuditLogResponse, IncidentResponse, UserResponse } from '../../../core/models';
import { IncidentStatus } from '../../../core/models';

@Component({
  selector: 'app-incident-detail',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './incident-detail.html',
  styleUrl: './incident-detail.css'
})
export class IncidentDetailComponent implements OnInit {
  private fb = inject(FormBuilder);
  private route = inject(ActivatedRoute);
  private incidentService = inject(IncidentService);
  private correctiveActionService = inject(CorrectiveActionService);
  private authService = inject(AuthService);
  private auditLogService = inject(AuditLogService);
  private userService = inject(UserService);
  private closureApprovalService = inject(ClosureApprovalService);

  incident: IncidentResponse | null = null;
  auditLogs: AuditLogResponse[] = [];
  assignableUsers: UserResponse[] = [];
  correctiveActions: CorrectiveActionResponse[] = [];
  isLoading = true;
  isAuditLoading = false;
  isAssigning = false;
  assignmentError = '';
  assignmentSuccess = '';
  showAssignmentForm = false;
  showActionForm = false;
  actionError = '';
  actionSuccess = '';
  isCreatingAction = false;

  closureApprovalForm = this.fb.group({
    approvalType: ['approve', Validators.required],
    comments: [''],
    rejectionReason: ['']
  });

  isSubmittingClosure = false;
  closureError = '';
  closureSuccess = '';
  showClosureForm = false;

  // Validator: investigation due date must be today or a future date (no past dates)
  private futureOrPresentDateValidator = (control: any) => {
    const value = control?.value;
    if (!value) return null;
    const selected = this.parseDateInputValue(value);
    if (!selected) return { pastDate: true };
    // normalize to start of day for comparison
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    selected.setHours(0, 0, 0, 0);
    return selected.getTime() < today.getTime() ? { pastDate: true } : null;
  };

  assignmentForm = this.fb.group({
    assignedToUserId: ['', Validators.required],
    investigationDueDate: ['', [Validators.required, this.futureOrPresentDateValidator]]
  });

  actionForm = this.fb.group({
    title: ['', Validators.required],
    description: ['', Validators.required],
    dueDate: ['', [Validators.required, this.futureOrPresentDateValidator]],
    assignedUserId: ['', Validators.required]
  });

  private statusOrder = ['NEW', 'TRIAGED', 'INVESTIGATING', 'ACTIONS_IN_PROGRESS', 'PENDING_CLOSURE', 'CLOSED'];

  get canManage(): boolean {
    return this.authService.hasRole('SAFETY_OFFICER', 'ADMIN');
  }

  get canTriage(): boolean {
    return this.authService.hasRole('SAFETY_OFFICER', 'ADMIN');
  }

  get canViewAuditLogs(): boolean {
    // Safety Officers, Admins and Managers may view audit logs for any incident.
    // Additionally, allow the user who reported the incident to view its timeline.
    const user = this.authService.getUser();
    if (!user) return false;
    if (this.authService.hasRole('SAFETY_OFFICER', 'ADMIN', 'MANAGER')) return true;
    if (this.incident && user.id === this.incident.reportedById) return true;
    return false;
  }

  get canAssignIncident(): boolean {
    return this.authService.hasRole('SAFETY_OFFICER', 'ADMIN')
      && !!this.incident
      && this.incident.status === 'TRIAGED'
      && !this.incident.assignedToId;
  }

  get canCreateAction(): boolean {
    return this.authService.hasRole('SAFETY_OFFICER', 'ADMIN')
      && !!this.incident
      && !!this.incident.assignedToId
      && this.incident.status === 'ACTIONS_IN_PROGRESS';
  }

  get canInvestigate(): boolean {
    if (!this.incident) {
      return false;
    }

    const user = this.authService.getUser();
    if (!user) {
      return false;
    }

    return this.incident.assignedToId === user.id;
  }

  get canApproveClosureApproval(): boolean {
    return this.authService.hasRole('MANAGER');
  }

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.incidentService.getById(id).subscribe({
      next: (data) => {
        this.incident = data;
        this.patchAssignmentForm(data);
        this.showAssignmentForm = this.canAssignIncident;
        this.isLoading = false;
        if (this.canAssignIncident || this.canCreateAction) {
          this.loadAssignableUsers();
        }
        this.loadCorrectiveActions(id);
        if (this.canViewAuditLogs) {
          this.loadAuditLogs(id);
        }
      },
      error: () => { this.isLoading = false; }
    });
  }

  isStatusReached(status: string): boolean {
    if (!this.incident) return false;
    const current = this.statusOrder.indexOf(this.incident.status);
    const check = this.statusOrder.indexOf(status);
    return check <= current;
  }

  getAttachmentUrl(relativeUrl: string): string {
    return `${environment.apiUrl}${relativeUrl}`;
  }

  submitAssignment(): void {
    if (!this.incident || !this.canAssignIncident || this.assignmentForm.invalid) {
      this.assignmentForm.markAllAsTouched();
      return;
    }

    const values = this.assignmentForm.value;
    if (!values.assignedToUserId || !values.investigationDueDate) {
      return;
    }

    this.isAssigning = true;
    this.assignmentError = '';
    this.assignmentSuccess = '';

    this.incidentService.assignIncident(this.incident.id, {
      assignedToUserId: Number(values.assignedToUserId),
      investigationDueDate: this.toDateTime(values.investigationDueDate)
    }).subscribe({
      next: (updated) => {
        this.incident = updated;
        this.patchAssignmentForm(updated);
        this.assignmentSuccess = 'Investigator assigned successfully.';
        this.showAssignmentForm = false;
        this.isAssigning = false;
        if (this.canViewAuditLogs) {
          this.loadAuditLogs(updated.id);
        }
        setTimeout(() => this.assignmentSuccess = '', 3000);
      },
      error: (err) => {
        this.assignmentError = err.error?.message || 'Unable to assign investigator.';
        this.isAssigning = false;
      }
    });
  }

  private loadAuditLogs(id: number): void {
    this.isAuditLoading = true;
    this.auditLogService.getForEntity('INCIDENT', id).subscribe({
      next: (logs) => {
        this.auditLogs = [...logs].sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime());
        this.isAuditLoading = false;
      },
      error: () => {
        this.isAuditLoading = false;
      }
    });
  }

  private loadAssignableUsers(): void {
    this.userService.getAll().subscribe({
      next: (users) => {
        this.assignableUsers = users.filter(user =>
          user.roleName === 'ROLE_EMPLOYEE' || user.roleName === 'ROLE_SAFETY_OFFICER'
        );
      }
    });
  }

  private patchAssignmentForm(incident: IncidentResponse): void {
    this.assignmentForm.patchValue({
      assignedToUserId: incident.assignedToId ? String(incident.assignedToId) : '',
      investigationDueDate: this.toDateInputValue(incident.investigationDueDate)
    });
  }

  toggleAssignmentForm(): void {
    this.showAssignmentForm = !this.showAssignmentForm;
  }

  private toDateInputValue(value?: string): string {
    if (!value) {
      return '';
    }

    return value.slice(0, 10);
  }

  private toDateTime(value: string): string {
    return `${value}T23:59:00`;
  }

  private loadCorrectiveActions(incidentId: number): void {
    this.correctiveActionService.getByIncident(incidentId).subscribe({
      next: (actions) => {
        this.correctiveActions = actions;
      },
      error: (err) => {
        console.error('Failed to load corrective actions:', err);
      }
    });
  }

  createCorrectiveAction(): void {
    if (!this.incident || this.actionForm.invalid) {
      this.actionForm.markAllAsTouched();
      return;
    }

    const values = this.actionForm.value;
    this.isCreatingAction = true;
    this.actionError = '';
    this.actionSuccess = '';

    this.correctiveActionService.create({
      title: String(values.title || '').trim(),
      description: String(values.description || '').trim(),
      incidentId: this.incident.id,
      assignedUserId: Number(values.assignedUserId),
      dueDate: this.toDueDateTime(values.dueDate || '')
    }).subscribe({
      next: () => {
        this.actionForm.reset();
        this.showActionForm = false;
        this.actionSuccess = 'Corrective action created successfully!';
        this.loadCorrectiveActions(this.incident!.id);
        this.isCreatingAction = false;
        setTimeout(() => this.actionSuccess = '', 3000);
      },
      error: (err) => {
        this.actionError = err.error?.message || 'Failed to create corrective action.';
        this.isCreatingAction = false;
      }
    });
  }

  private toDueDateTime(value: string): string {
    if (!value) return new Date().toISOString();
    return `${value}T23:59:00`;
  }

  private parseDateInputValue(value: string): Date | null {
    const raw = String(value).trim();
    if (!raw) return null;

    if (/^\d{4}-\d{2}-\d{2}$/.test(raw)) {
      const [year, month, day] = raw.split('-').map(Number);
      return new Date(year, month - 1, day);
    }

    if (/^\d{2}-\d{2}-\d{4}$/.test(raw)) {
      const [day, month, year] = raw.split('-').map(Number);
      return new Date(year, month - 1, day);
    }

    const parsed = new Date(raw);
    return isNaN(parsed.getTime()) ? null : parsed;
  }

  isActionFieldInvalid(fieldName: string, errorName?: string): boolean {
    const control = this.actionForm.get(fieldName);
    if (!control) return false;

    if (errorName) {
      return !!control.errors?.[errorName] && (control.touched || control.dirty);
    }

    return control.invalid && (control.touched || control.dirty);
  }

  submitClosureApproval(): void {
    if (!this.incident || this.closureApprovalForm.invalid) {
      this.closureApprovalForm.markAllAsTouched();
      return;
    }

    const values = this.closureApprovalForm.value;
    const approvalType = values.approvalType || 'approve';

    this.isSubmittingClosure = true;
    this.closureError = '';
    this.closureSuccess = '';

    if (approvalType === 'approve') {
      this.closureApprovalService.approveClosure(this.incident.id, {
        comments: values.comments || ''
      }).subscribe({
        next: (response) => {
          if (response.data) {
            this.incident = response.data;
            this.closureSuccess = 'Incident closure approved successfully.';
            this.showClosureForm = false;
            this.closureApprovalForm.reset({ approvalType: 'approve' });
            if (this.canViewAuditLogs) {
              this.loadAuditLogs(response.data.id);
            }
            setTimeout(() => this.closureSuccess = '', 3000);
          }
          this.isSubmittingClosure = false;
        },
        error: (err) => {
          this.closureError = err.error?.message || 'Unable to approve closure.';
          this.isSubmittingClosure = false;
        }
      });
    } else {
      // Reject closure
      if (!values.rejectionReason) {
        this.closureError = 'Rejection reason is required.';
        this.isSubmittingClosure = false;
        return;
      }

      this.closureApprovalService.rejectClosure(this.incident.id, {
        reason: values.rejectionReason
      }).subscribe({
        next: (response) => {
          if (response.data) {
            this.incident = response.data;
            this.closureSuccess = 'Incident closure rejected successfully.';
            this.showClosureForm = false;
            this.closureApprovalForm.reset({ approvalType: 'approve' });
            if (this.canViewAuditLogs) {
              this.loadAuditLogs(response.data.id);
            }
            setTimeout(() => this.closureSuccess = '', 3000);
          }
          this.isSubmittingClosure = false;
        },
        error: (err) => {
          this.closureError = err.error?.message || 'Unable to reject closure.';
          this.isSubmittingClosure = false;
        }
      });
    }
  }

  toggleClosureForm(): void {
    this.showClosureForm = !this.showClosureForm;
    if (!this.showClosureForm) {
      this.closureApprovalForm.reset({ approvalType: 'approve' });
      this.closureError = '';
      this.closureSuccess = '';
    }
  }

  returnToRework(): void {
    if (!this.incident) {
      return;
    }

    this.closureError = '';
    this.closureSuccess = '';

    this.incidentService.changeStatus(this.incident.id, {
      status: IncidentStatus.ACTIONS_IN_PROGRESS,
      comment: 'Returned to rework after closure rejection'
    }).subscribe({
      next: (updated) => {
        this.incident = updated;
        this.closureSuccess = 'Incident moved back to Actions In Progress for rework.';
        if (this.canViewAuditLogs) {
          this.loadAuditLogs(updated.id);
        }
      },
      error: (err) => {
        this.closureError = err.error?.message || 'Unable to move incident back to rework.';
      }
    });
  }

  submitForClosureApproval(): void {
    if (!this.incident) {
      return;
    }

    this.actionError = '';
    this.actionSuccess = '';

    this.incidentService.changeStatus(this.incident.id, {
      status: IncidentStatus.PENDING_CLOSURE,
      comment: 'Submitted for manager closure approval'
    }).subscribe({
      next: (updated) => {
        this.incident = updated;
        this.actionSuccess = 'Incident submitted for closure approval.';
        if (this.canViewAuditLogs) {
          this.loadAuditLogs(updated.id);
        }
      },
      error: (err) => {
        this.actionError = err.error?.message || 'Unable to submit incident for closure approval.';
      }
    });
  }
}



