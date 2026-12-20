import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse, IncidentSummaryResponse, SeverityStatsResponse } from '../models';

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private http = inject(HttpClient);

  getSummary(): Observable<IncidentSummaryResponse> {
    return this.http.get<ApiResponse<IncidentSummaryResponse>>(`${environment.apiUrl}/reports/summary`)
      .pipe(map(r => r.data));
  }

  getSeverityStats(): Observable<SeverityStatsResponse> {
    return this.http.get<ApiResponse<SeverityStatsResponse>>(`${environment.apiUrl}/reports/severity-stats`)
      .pipe(map(r => r.data));
  }

  getGroupedStats(groupBy: 'location' | 'category', dateFrom?: string, dateTo?: string): Observable<any[]> {
    const params: any = { groupBy };
    if (dateFrom) params.dateFrom = dateFrom;
    if (dateTo) params.dateTo = dateTo;
    return this.http.get<ApiResponse<any[]>>(`${environment.apiUrl}/reports/grouped`, { params }).pipe(map(r => r.data));
  }
}



