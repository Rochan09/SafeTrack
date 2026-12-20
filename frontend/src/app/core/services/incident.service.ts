import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import {
  ApiResponse,
  AttachmentResponse,
  IncidentResponse,
  CreateIncidentRequest,
  UpdateIncidentRequest,
  ChangeStatusRequest,
  IncidentFilterResult
} from '../models';

@Injectable({ providedIn: 'root' })
export class IncidentService {
  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/incidents`;

  getAll(): Observable<IncidentResponse[]> {
    return this.http.get<ApiResponse<IncidentResponse[]>>(this.baseUrl)
      .pipe(map(r => r.data));
  }

  getMy(): Observable<IncidentResponse[]> {
    return this.http.get<ApiResponse<IncidentResponse[]>>(`${this.baseUrl}/my`)
      .pipe(map(r => r.data));
  }

  getMyAssignedInvestigations(): Observable<IncidentResponse[]> {
    return this.http.get<ApiResponse<IncidentResponse[]>>(`${this.baseUrl}/assigned/to-me`)
      .pipe(map(r => r.data));
  }

  getById(id: number): Observable<IncidentResponse> {
    return this.http.get<ApiResponse<IncidentResponse>>(`${this.baseUrl}/${id}`)
      .pipe(map(r => r.data));
  }

  create(request: CreateIncidentRequest): Observable<IncidentResponse> {
    return this.http.post<ApiResponse<IncidentResponse>>(this.baseUrl, request)
      .pipe(map(r => r.data));
  }

  uploadAttachments(incidentId: number, files: File[]): Observable<AttachmentResponse[]> {
    const formData = new FormData();
    files.forEach(file => formData.append('files', file));

    return this.http.post<ApiResponse<AttachmentResponse[]>>(
      `${environment.apiUrl}/attachments/incidents/${incidentId}`,
      formData
    ).pipe(map(r => r.data));
  }

  downloadAttachment(attachmentId: number): Observable<Blob> {
    return this.http.get(`${environment.apiUrl}/attachments/${attachmentId}/download`, {
      responseType: 'blob'
    });
  }

  update(id: number, request: UpdateIncidentRequest): Observable<IncidentResponse> {
    return this.http.put<ApiResponse<IncidentResponse>>(`${this.baseUrl}/${id}`, request)
      .pipe(map(r => r.data));
  }

  changeStatus(id: number, request: ChangeStatusRequest): Observable<IncidentResponse> {
    return this.http.patch<ApiResponse<IncidentResponse>>(`${this.baseUrl}/${id}/status`, request)
      .pipe(map(r => r.data));
  }

  assignIncident(id: number, request: { assignedToUserId: number; investigationDueDate?: string }): Observable<IncidentResponse> {
    return this.http.post<ApiResponse<IncidentResponse>>(`${this.baseUrl}/${id}/assign`, request)
      .pipe(map(r => r.data));
  }

  search(params: {
    searchTerm?: string;
    location?: string;
    category?: string;
    type?: string;
    status?: string;
    severity?: string;
    dateFrom?: string;
    dateTo?: string;
    sortBy?: string;
    sortDirection?: string;
    page?: number;
    pageSize?: number;
  }): Observable<IncidentFilterResult<IncidentResponse>> {
    let httpParams = new HttpParams();
    if (params.searchTerm) httpParams = httpParams.set('searchTerm', params.searchTerm);
    if (params.location) httpParams = httpParams.set('location', params.location);
    if (params.category) httpParams = httpParams.set('category', params.category);
    if (params.type) httpParams = httpParams.set('type', params.type);
    if (params.status) httpParams = httpParams.set('status', params.status);
    if (params.severity) httpParams = httpParams.set('severity', params.severity);
    if (params.dateFrom) httpParams = httpParams.set('dateFrom', params.dateFrom);
    if (params.dateTo) httpParams = httpParams.set('dateTo', params.dateTo);
    if (params.sortBy) httpParams = httpParams.set('sortBy', params.sortBy);
    if (params.sortDirection) httpParams = httpParams.set('sortDirection', params.sortDirection);
    if (params.page !== undefined) httpParams = httpParams.set('page', params.page.toString());
    if (params.pageSize !== undefined) httpParams = httpParams.set('pageSize', params.pageSize.toString());

    return this.http.get<ApiResponse<IncidentFilterResult<IncidentResponse>>>(`${this.baseUrl}/search`, {
      params: httpParams
    }).pipe(map(r => r.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${id}`)
      .pipe(map(r => r.data));
  }

  exportCsv(params: {
    searchTerm?: string;
    location?: string;
    category?: string;
    type?: string;
    status?: string;
    severity?: string;
    dateFrom?: string;
    dateTo?: string;
  } = {}): Observable<Blob> {
    let httpParams = new HttpParams();
    if (params.searchTerm) httpParams = httpParams.set('searchTerm', params.searchTerm);
    if (params.location) httpParams = httpParams.set('location', params.location);
    if (params.category) httpParams = httpParams.set('category', params.category);
    if (params.type) httpParams = httpParams.set('type', params.type);
    if (params.status) httpParams = httpParams.set('status', params.status);
    if (params.severity) httpParams = httpParams.set('severity', params.severity);
    if (params.dateFrom) httpParams = httpParams.set('dateFrom', params.dateFrom);
    if (params.dateTo) httpParams = httpParams.set('dateTo', params.dateTo);

    return this.http.get(`${environment.apiUrl}/export/incidents-csv`, {
      params: httpParams,
      responseType: 'blob'
    });
  }
}



