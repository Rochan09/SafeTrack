import { Component, inject, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { IncidentService } from '../../../core/services/incident.service';
import { AuthService } from '../../../core/services/auth.service';
import { IncidentResponse, IncidentStatus, ObservationResponse, SeverityLevel } from '../../../core/models';
import { ObservationService } from '../../../core/services/observation.service';

@Component({
  selector: 'app-incident-list',
  standalone: true,
  imports: [CommonModule, RouterModule, FormsModule],
  templateUrl: './incident-list.html',
  styleUrl: './incident-list.css'
})
export class IncidentListComponent implements OnInit, OnDestroy {
  private incidentService = inject(IncidentService);
  private authService = inject(AuthService);
  private observationService = inject(ObservationService);

  filteredIncidents: IncidentResponse[] = [];
  observations: ObservationResponse[] = [];
  filteredObservations: ObservationResponse[] = [];
  previewUrls: Record<number, string> = {};
  isLoading = true;
  isObservationsLoading = true;
  totalElements = 0;
  totalPages = 0;
  page = 0;
  pageSize = 10;

  searchTerm = '';
  filterLocation = '';
  filterCategory = '';
  filterType = '';
  filterStatus = '';
  filterSeverity = '';
  dateFrom = '';
  dateTo = '';
  sortBy = 'date';
  sortDirection: 'ASC' | 'DESC' = 'DESC';

  statusOptions = Object.values(IncidentStatus);
  severityOptions = Object.values(SeverityLevel);
  private objectUrls: string[] = [];

  get canTriage(): boolean {
    return this.authService.hasRole('SAFETY_OFFICER', 'MANAGER', 'ADMIN');
  }

  ngOnInit(): void {
    this.fetchIncidents();
    this.fetchObservations();
  }

  exportCsv(): void {
    const params = {
      searchTerm: this.searchTerm.trim() || undefined,
      location: this.filterLocation.trim() || undefined,
      category: this.filterCategory.trim() || undefined,
      type: this.filterType.trim() || undefined,
      status: this.filterStatus || undefined,
      severity: this.filterSeverity || undefined,
      dateFrom: this.dateFrom || undefined,
      dateTo: this.dateTo || undefined
    };

    this.incidentService.exportCsv(params).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `incidents-${new Date().toISOString().slice(0,10)}.csv`;
        document.body.appendChild(a);
        a.click();
        a.remove();
        window.URL.revokeObjectURL(url);
      },
      error: () => {
        // optionally show notification
      }
    });
  }

  ngOnDestroy(): void {
    this.revokePreviewUrls();
  }

  fetchIncidents(): void {
    this.isLoading = true;

    this.incidentService.search({
      searchTerm: this.searchTerm.trim() || undefined,
      location: this.filterLocation.trim() || undefined,
      category: this.filterCategory.trim() || undefined,
      type: this.filterType.trim() || undefined,
      status: this.filterStatus || undefined,
      severity: this.filterSeverity || undefined,
      dateFrom: this.dateFrom || undefined,
      dateTo: this.dateTo || undefined,
      sortBy: this.sortBy,
      sortDirection: this.sortDirection,
      page: this.page,
      pageSize: this.pageSize
    }).subscribe({
      next: (data) => {
        this.filteredIncidents = data.content;
        this.loadImagePreviews(data.content);
        this.totalElements = data.totalElements;
        this.totalPages = data.totalPages;
        this.isLoading = false;
      },
      error: () => { this.isLoading = false; }
    });
  }

  applyFilters(): void {
    this.page = 0;
    this.fetchIncidents();
    this.applyObservationFilters();
  }

  clearFilters(): void {
    this.searchTerm = '';
    this.filterLocation = '';
    this.filterCategory = '';
    this.filterType = '';
    this.filterStatus = '';
    this.filterSeverity = '';
    this.dateFrom = '';
    this.dateTo = '';
    this.sortBy = 'date';
    this.sortDirection = 'DESC';
    this.page = 0;
    this.fetchIncidents();
    this.applyObservationFilters();
  }

  prevPage(): void {
    if (this.page > 0) {
      this.page--;
      this.fetchIncidents();
    }
  }

  nextPage(): void {
    if (this.page < this.totalPages - 1) {
      this.page++;
      this.fetchIncidents();
    }
  }

  getPreviewUrl(incidentId: number): string | null {
    return this.previewUrls[incidentId] ?? null;
  }

  hasImageAttachment(incident: IncidentResponse): boolean {
    return incident.attachments?.some(a => a.fileType?.startsWith('image/')) ?? false;
  }

  private fetchObservations(): void {
    this.isObservationsLoading = true;
    this.observationService.getAll().subscribe({
      next: (data) => {
        this.observations = data;
        this.applyObservationFilters();
        this.isObservationsLoading = false;
      },
      error: () => {
        this.observations = [];
        this.filteredObservations = [];
        this.isObservationsLoading = false;
      }
    });
  }

  private applyObservationFilters(): void {
    const search = this.searchTerm.trim().toLowerCase();
    const location = this.filterLocation.trim().toLowerCase();

    this.filteredObservations = this.observations.filter((obs) => {
      const matchesSearch = !search
        || obs.description?.toLowerCase().includes(search)
        || obs.hazardCategory?.toLowerCase().includes(search)
        || obs.location?.toLowerCase().includes(search)
        || obs.referenceId?.toLowerCase().includes(search);

      const matchesLocation = !location || obs.location?.toLowerCase().includes(location);

      return matchesSearch && matchesLocation;
    });
  }

  private loadImagePreviews(incidents: IncidentResponse[]): void {
    this.revokePreviewUrls();
    this.previewUrls = {};

    incidents.forEach((incident) => {
      const imageAttachment = incident.attachments?.find(a => a.fileType?.startsWith('image/'));
      if (!imageAttachment) {
        return;
      }

      const attachmentId = imageAttachment.id || this.extractAttachmentId(imageAttachment.fileUrl);
      if (!attachmentId) {
        return;
      }

      this.incidentService.downloadAttachment(attachmentId).subscribe({
        next: (blob) => {
          const typedBlob = imageAttachment.fileType
            ? new Blob([blob], { type: imageAttachment.fileType })
            : blob;
          const objectUrl = URL.createObjectURL(typedBlob);
          this.objectUrls.push(objectUrl);
          this.previewUrls[incident.id] = objectUrl;
        },
        error: () => {
          // Keep card functional even when preview download fails.
        }
      });
    });
  }

  private extractAttachmentId(fileUrl: string): number | null {
    const match = fileUrl?.match(/\/attachments\/(\d+)\/download/);
    if (!match) {
      return null;
    }

    const id = Number(match[1]);
    return Number.isNaN(id) ? null : id;
  }

  private revokePreviewUrls(): void {
    this.objectUrls.forEach(url => URL.revokeObjectURL(url));
    this.objectUrls = [];
  }
}



