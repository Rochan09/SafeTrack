import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { IncidentService } from '../../core/services/incident.service';
import { IncidentResponse, IncidentStatus, SeverityLevel } from '../../core/models';

@Component({
  selector: 'app-export-reports',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './export-reports.html',
  styleUrl: './export-reports.css'
})
export class ExportReportsComponent implements OnInit {
  private incidentService = inject(IncidentService);

  allIncidents: IncidentResponse[] = [];
  filteredIncidents: IncidentResponse[] = [];
  isLoading = true;

  severityOptions = Object.values(SeverityLevel);
  statusOptions = Object.values(IncidentStatus);

  filters = {
    startDate: '',
    endDate: '',
    severity: '',
    status: '',
    location: ''
  };

  ngOnInit(): void {
    this.incidentService.getAll().subscribe({
      next: (data) => {
        this.allIncidents = data;
        this.filteredIncidents = data;
        this.isLoading = false;
      },
      error: () => { this.isLoading = false; }
    });
  }

  applyFilters(): void {
    let result = [...this.allIncidents];

    if (this.filters.severity) {
      result = result.filter(i => i.severity === this.filters.severity);
    }
    if (this.filters.status) {
      result = result.filter(i => i.status === this.filters.status);
    }
    if (this.filters.location) {
      const loc = this.filters.location.toLowerCase();
      result = result.filter(i => i.location.toLowerCase().includes(loc));
    }
    if (this.filters.startDate) {
      const start = new Date(this.filters.startDate);
      result = result.filter(i => new Date(i.reportedDate) >= start);
    }
    if (this.filters.endDate) {
      const end = new Date(this.filters.endDate);
      end.setHours(23, 59, 59);
      result = result.filter(i => new Date(i.reportedDate) <= end);
    }

    this.filteredIncidents = result;
  }

  clearFilters(): void {
    this.filters = { startDate: '', endDate: '', severity: '', status: '', location: '' };
    this.filteredIncidents = [...this.allIncidents];
  }

  exportCsv(): void {
    const params = {
      searchTerm: undefined,
      location: this.filters.location.trim() || undefined,
      category: undefined,
      type: undefined,
      status: this.filters.status || undefined,
      severity: this.filters.severity || undefined,
      dateFrom: this.filters.startDate || undefined,
      dateTo: this.filters.endDate || undefined
    };

    this.incidentService.exportCsv(params).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `safetrack-incidents-${new Date().toISOString().slice(0, 10)}.csv`;
        a.click();
        window.URL.revokeObjectURL(url);
      }
    });
  }
}



