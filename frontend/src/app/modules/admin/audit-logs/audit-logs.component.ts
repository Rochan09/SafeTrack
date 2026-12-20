import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { AuditLogService } from '../../../core/services/audit-log.service';
import { AuditLogResponse } from '../../../core/models';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-audit-logs',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './audit-logs.component.html',
  styleUrls: ['./audit-logs.component.css']
})
export class AuditLogsComponent {
  private fb = inject(FormBuilder);
  private auditLogService = inject(AuditLogService);
  private authService = inject(AuthService);

  isLoading = false;
  results: AuditLogResponse[] = [];

  form = this.fb.group({
    entityType: ['INCIDENT'],
    referenceId: [''],
    dateFrom: [''],
    dateTo: ['']
  });

  get canView(): boolean {
    return this.authService.hasRole('SAFETY_OFFICER', 'ADMIN');
  }

  submit(): void {
    if (!this.canView) return;
    this.isLoading = true;
    const v = this.form.value;
    const entityType = (v.entityType || 'INCIDENT') as string;
    const opts: any = {};
    if (v.referenceId) opts.referenceId = v.referenceId;
    if (v.dateFrom) opts.dateFrom = v.dateFrom;
    if (v.dateTo) opts.dateTo = v.dateTo;

    this.auditLogService.search(entityType, opts).subscribe({
      next: (res) => {
        // ensure newest entries appear first
        res.sort((a: any, b: any) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime());
        this.results = res;
        this.isLoading = false;
      },
      error: () => { this.results = []; this.isLoading = false; }
    });
  }
}
