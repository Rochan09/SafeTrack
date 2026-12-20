import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models';

export interface CorrectiveActionResponse {
  id: number;
  title: string;
  description: string;
  status: string;
  progressNotes: string;
  dueDate: string;
  completedAt: string;
  createdAt: string;
  incidentId: number;
  assignedUserId: number;
  assignedUserName: string;
}

export interface CreateCorrectiveActionRequest {
  title: string;
  description: string;
  dueDate: string;
  incidentId: number;
  assignedUserId?: number;
}

export interface UpdateCorrectiveActionRequest {
  title?: string;
  description?: string;
  progressNotes?: string;
  dueDate?: string;
  status?: string;
}

@Injectable({ providedIn: 'root' })
export class CorrectiveActionService {
  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/corrective-actions`;

  create(request: CreateCorrectiveActionRequest): Observable<CorrectiveActionResponse> {
    return this.http.post<ApiResponse<CorrectiveActionResponse>>(this.baseUrl, request)
      .pipe(map(r => r.data));
  }

  getById(id: number): Observable<CorrectiveActionResponse> {
    return this.http.get<ApiResponse<CorrectiveActionResponse>>(`${this.baseUrl}/${id}`)
      .pipe(map(r => r.data));
  }

  getByIncident(incidentId: number): Observable<CorrectiveActionResponse[]> {
    return this.http.get<ApiResponse<CorrectiveActionResponse[]>>(`${this.baseUrl}/incident/${incidentId}`)
      .pipe(map(r => r.data));
  }

  getMy(): Observable<CorrectiveActionResponse[]> {
    return this.http.get<ApiResponse<CorrectiveActionResponse[]>>(`${this.baseUrl}/my-actions`)
      .pipe(map(r => r.data));
  }

  update(id: number, request: UpdateCorrectiveActionRequest): Observable<CorrectiveActionResponse> {
    return this.http.put<ApiResponse<CorrectiveActionResponse>>(`${this.baseUrl}/${id}`, request)
      .pipe(map(r => r.data));
  }

  complete(id: number): Observable<CorrectiveActionResponse> {
    return this.http.post<ApiResponse<CorrectiveActionResponse>>(`${this.baseUrl}/${id}/complete`, {})
      .pipe(map(r => r.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${id}`)
      .pipe(map(r => r.data));
  }
}



