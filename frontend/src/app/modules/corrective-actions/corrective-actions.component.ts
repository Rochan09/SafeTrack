import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { IncidentService } from '../../core/services/incident.service';
import { IncidentResponse, IncidentStatus } from '../../core/models';
import { CorrectiveActionService, CorrectiveActionResponse } from '../../core/services/corrective-action.service';
import { AttachmentService, AttachmentResponse } from '../../core/services/attachment.service';
import { AuthService } from '../../core/services/auth.service';
import { UserService } from '../../core/services/user.service';
import { UserResponse } from '../../core/models';

interface CorrectiveAction {
  id: number;
  title: string;
  description: string;
  progressNotes?: string;
  dueDate: string;
  completedAt?: string;
  status: 'OPEN' | 'IN_PROGRESS' | 'COMPLETED';
  incidentId: number;
  incidentTitle: string;
  assignedUserName?: string;
}

@Component({
  selector: 'app-corrective-actions',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterModule],
  templateUrl: './corrective-actions.html',
  styleUrl: './corrective-actions.css'
})
export class CorrectiveActionsComponent implements OnInit {
  private fb = inject(FormBuilder);
  private incidentService = inject(IncidentService);
  private correctiveActionService = inject(CorrectiveActionService);
  private attachmentService = inject(AttachmentService);
  private authService = inject(AuthService);
  private userService = inject(UserService);

  incidents: IncidentResponse[] = [];
  assignableUsers: UserResponse[] = [];
  actions: CorrectiveAction[] = [];
  showCreateForm = false;
  successMsg = '';
  errorMsg = '';

  private dueDateValidator = (control: any) => {
    const value = control?.value;
    if (!value) return null;

    const selected = this.parseDateInputValue(value);
    if (!selected) {
      return { pastDate: true };
    }

    const today = new Date();
    const yyyy = today.getFullYear();
    const mm = String(today.getMonth() + 1).padStart(2, '0');
    const dd = String(today.getDate()).padStart(2, '0');
    const todayValue = `${yyyy}-${mm}-${dd}`;

    const selectedValue = `${selected.getFullYear()}-${String(selected.getMonth() + 1).padStart(2, '0')}-${String(selected.getDate()).padStart(2, '0')}`;

    return selectedValue < todayValue ? { pastDate: true } : null;
  };

  // Edit/Progress form
  editingActionId: number | null = null;
  editForm: FormGroup = this.fb.group({
    status: ['', Validators.required],
    progressNotes: ['']
  });

  // File upload
  selectedFiles: File[] = [];
  uploadingActionId: number | null = null;
  uploading = false;
  attachments: Map<number, AttachmentResponse[]> = new Map();

  actionForm: FormGroup = this.fb.group({
    title: ['', Validators.required],
    description: ['', Validators.required],
    dueDate: ['', [Validators.required, this.dueDateValidator]],
    incidentId: ['', Validators.required],
    assignedUserId: ['', Validators.required]
  });

  get canCreateAction(): boolean {
    // Restrict creation of corrective actions to Safety Officer and Admin only
    return this.authService.hasRole('ADMIN', 'SAFETY_OFFICER');
  }

  ngOnInit(): void {
    this.incidentService.getAll().subscribe({
      next: (data) => { this.incidents = data; },
      error: () => {}
    });

    if (this.canCreateAction) {
      this.loadAssignableUsers();
    }

    this.loadActions();
  }

  createAction(): void {
    if (this.actionForm.invalid) {
      this.actionForm.markAllAsTouched();
      return;
    }

    const v = this.actionForm.value;
    this.errorMsg = '';
    this.correctiveActionService.create({
      title: String(v.title || '').trim(),
      description: String(v.description || '').trim(),
      dueDate: this.toDueDateTime(v.dueDate),
      incidentId: Number(v.incidentId),
      assignedUserId: Number(v.assignedUserId)
    }).subscribe({
      next: () => {
        this.actionForm.reset();
        this.showCreateForm = false;
        this.successMsg = 'Corrective action created successfully!';
        this.loadActions();
        setTimeout(() => this.successMsg = '', 3000);
      },
      error: (err) => {
        this.errorMsg = err.error?.message || 'Failed to create corrective action. Please check the inputs and try again.';
      }
    });
  }

  // Edit/Update action
  startEdit(action: CorrectiveAction): void {
    this.editingActionId = action.id;
    this.editForm.patchValue({
      status: action.status,
      progressNotes: action.progressNotes || ''
    });
    this.loadAttachments(action.id);
  }

  cancelEdit(): void {
    this.editingActionId = null;
    this.editForm.reset();
    this.selectedFiles = [];
  }

  saveEdit(action: CorrectiveAction): void {
    if (this.editForm.valid) {
      const updateData = {
        status: this.editForm.get('status')?.value,
        progressNotes: this.editForm.get('progressNotes')?.value || ''
      };

      this.correctiveActionService.update(action.id, updateData).subscribe({
        next: () => {
          this.successMsg = `Action "${action.title}" updated successfully`;
          this.editingActionId = null;
          this.editForm.reset();
          this.selectedFiles = [];
          this.loadActions();
          setTimeout(() => this.successMsg = '', 3000);
        },
        error: (err) => {
          this.errorMsg = err.error?.message || 'Failed to update action';
        }
      });
    }
  }

  updateStatus(action: CorrectiveAction): void {
    if (action.status === 'OPEN') {
      this.correctiveActionService.update(action.id, { status: 'IN_PROGRESS' }).subscribe({
        next: () => {
          this.successMsg = `Action "${action.title}" updated to IN PROGRESS`;
          this.loadActions();
          setTimeout(() => this.successMsg = '', 3000);
        }
      });
      return;
    }

    this.correctiveActionService.complete(action.id).subscribe({
      next: () => {
        this.successMsg = `Action "${action.title}" completed successfully`;
        this.loadActions();
        setTimeout(() => this.successMsg = '', 3000);
      }
    });
  }

  // File upload methods
  onFileSelected(event: any): void {
    this.selectedFiles = Array.from(event.target.files);
  }

  uploadAttachments(actionId: number): void {
    if (!this.selectedFiles || this.selectedFiles.length === 0) {
      this.errorMsg = 'Please select files to upload';
      return;
    }

    const action = this.actions.find(a => a.id === actionId);
    if (!action) {
      this.errorMsg = 'Action not found';
      return;
    }

    // Only allow uploads for completed actions
    if (action.status !== 'COMPLETED') {
      this.errorMsg = 'Attachments can only be uploaded for completed actions.';
      return;
    }

    this.uploading = true;
    this.uploadingActionId = actionId;
    this.errorMsg = '';

    this.attachmentService.uploadAttachmentsForAction(actionId, this.selectedFiles).subscribe({
      next: (response) => {
        this.successMsg = 'Attachments uploaded successfully!';
        this.selectedFiles = [];
        this.uploading = false;
        this.uploadingActionId = null;
        this.loadAttachments(actionId);
        setTimeout(() => this.successMsg = '', 3000);
      },
      error: (err) => {
        this.errorMsg = err.error?.message || 'Failed to upload attachments';
        this.uploading = false;
        this.uploadingActionId = null;
      }
    });
  }

  loadAttachments(actionId: number): void {
    this.attachmentService.getAttachmentsByAction(actionId).subscribe({
      next: (response) => {
        this.attachments.set(actionId, response.data || []);
      },
      error: () => {
        this.attachments.set(actionId, []);
      }
    });
  }

  getActionAttachments(actionId: number): AttachmentResponse[] {
    return this.attachments.get(actionId) || [];
  }

  downloadAttachment(attachment: AttachmentResponse): void {
    this.attachmentService.downloadAttachment(attachment.id).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = attachment.fileName;
        a.click();
        window.URL.revokeObjectURL(url);
      },
      error: () => {
        this.errorMsg = 'Failed to download attachment';
      }
    });
  }

  deleteAttachment(attachment: AttachmentResponse): void {
    if (confirm('Are you sure you want to delete this attachment?')) {
      this.attachmentService.deleteAttachment(attachment.id).subscribe({
        next: () => {
          this.successMsg = 'Attachment deleted successfully';
          if (attachment.correctiveActionId) {
            this.loadAttachments(attachment.correctiveActionId);
          }
          setTimeout(() => this.successMsg = '', 3000);
        },
        error: () => {
          this.errorMsg = 'Failed to delete attachment';
        }
      });
    }
  }

  isOverdue(action: CorrectiveAction): boolean {
    if (action.status === 'COMPLETED') return false;
    return new Date(action.dueDate) < new Date();
  }

  private loadActions(): void {
    this.correctiveActionService.getMy().subscribe({
      next: (data) => {
        this.actions = data.map(action => ({
          ...action,
          status: action.status as CorrectiveAction['status'],
          incidentTitle: this.incidents.find(incident => incident.id === action.incidentId)?.title || ''
        }));
        // Load attachments for all actions
        this.actions.forEach(action => {
          this.loadAttachments(action.id);
        });
      }
    });
  }

  private loadAssignableUsers(): void {
    this.userService.getAll().subscribe({
      next: (users) => {
        this.assignableUsers = users.filter(user =>
          user.roleName === 'ROLE_EMPLOYEE' || user.roleName === 'ROLE_SAFETY_OFFICER'
        );
      },
      error: () => {
        this.assignableUsers = [];
      }
    });
  }

  private toDueDateTime(value: string): string {
    if (!value) {
      return value;
    }

    return `${value}T23:59:00`;
  }

  private parseDateInputValue(value: string): Date | null {
    const raw = String(value).trim();
    if (!raw) {
      return null;
    }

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
    if (!control) {
      return false;
    }

    if (errorName) {
      return !!control.errors?.[errorName] && (control.touched || control.dirty);
    }

    return control.invalid && (control.touched || control.dirty);
  }
}




