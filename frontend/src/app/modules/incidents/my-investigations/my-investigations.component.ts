import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { IncidentService } from '../../../core/services/incident.service';
import { IncidentResponse, IncidentStatus, SeverityLevel } from '../../../core/models';

@Component({
  selector: 'app-my-investigations',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './my-investigations.html',
  styleUrl: './my-investigations.css'
})
export class MyInvestigationsComponent implements OnInit {
  private incidentService = inject(IncidentService);

  investigations: IncidentResponse[] = [];
  filteredInvestigations: IncidentResponse[] = [];
  isLoading = true;
  errorMsg = '';
  filterStatus: IncidentStatus | '' = '';
  filterSeverity: SeverityLevel | '' = '';
  searchTerm = '';

  statusOptions = Object.values(IncidentStatus);
  severityOptions = Object.values(SeverityLevel);

  ngOnInit(): void {
    this.fetchMyInvestigations();
  }

  fetchMyInvestigations(): void {
    this.isLoading = true;
    this.errorMsg = '';

    this.incidentService.getMyAssignedInvestigations().subscribe({
      next: (data) => {
        this.investigations = data;
        this.applyFilters();
        this.isLoading = false;
      },
      error: (err) => {
        this.errorMsg = err?.error?.message || 'Failed to load investigations';
        this.isLoading = false;
      }
    });
  }

  applyFilters(): void {
    this.filteredInvestigations = this.investigations.filter(incident => {
      const matchesSearch = !this.searchTerm || 
        incident.title.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        incident.description.toLowerCase().includes(this.searchTerm.toLowerCase()) ||
        incident.referenceId?.toLowerCase().includes(this.searchTerm.toLowerCase());

      const matchesStatus = !this.filterStatus || incident.status === this.filterStatus;
      const matchesSeverity = !this.filterSeverity || incident.severity === this.filterSeverity;

      return matchesSearch && matchesStatus && matchesSeverity;
    });
  }

  onFilterChange(): void {
    this.applyFilters();
  }

  getStatusClass(status: IncidentStatus): string {
    return `status-${status.toLowerCase().replace(/_/g, '-')}`;
  }

  getSeverityClass(severity: SeverityLevel): string {
    return `severity-${severity.toLowerCase()}`;
  }

  canStartInvestigation(incident: IncidentResponse): boolean {
    return incident.status === IncidentStatus.TRIAGED || 
           incident.status === IncidentStatus.INVESTIGATING;
  }

  canViewInvestigation(incident: IncidentResponse): boolean {
    return incident.assignedToId !== null;
  }
}
