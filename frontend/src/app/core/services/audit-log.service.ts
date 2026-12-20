import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse, AuditLogResponse } from '../models';

@Injectable({ providedIn: 'root' })
export class AuditLogService {
  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/audit-logs`;

  getForEntity(entityType: string, entityId: number): Observable<AuditLogResponse[]> {
    return this.http.get<ApiResponse<AuditLogResponse[]>>(this.baseUrl, {
      params: { entityType, entityId }
    }).pipe(map(response => response.data));
  }

  search(entityType: string, opts: { entityId?: number; referenceId?: string; dateFrom?: string; dateTo?: string } = {}): Observable<AuditLogResponse[]> {
    const params: any = { entityType };
    if (opts.entityId) params.entityId = String(opts.entityId);
    if (opts.referenceId) params.referenceId = opts.referenceId;
    if (opts.dateFrom) params.dateFrom = opts.dateFrom;
    if (opts.dateTo) params.dateTo = opts.dateTo;
    return this.http.get<ApiResponse<AuditLogResponse[]>>(`${this.baseUrl}/search`, { params }).pipe(map(r => r.data));
  }
}


