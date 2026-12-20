import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApproveClosureRequest, RejectClosureRequest } from './closure.models';
import { ApiResponse, IncidentResponse } from '../../../core/models';

@Injectable({
  providedIn: 'root'
})
export class ClosureApprovalService {

  private apiUrl = `${environment.apiUrl}/incidents`;

  constructor(private http: HttpClient) { }

  /**
   * Approve incident closure (Manager only)
   */
  approveClosure(id: number, request: ApproveClosureRequest): Observable<ApiResponse<IncidentResponse>> {
    return this.http.post<ApiResponse<IncidentResponse>>(
      `${this.apiUrl}/${id}/approve-closure`,
      request
    );
  }

  /**
   * Reject incident closure with reason (Manager only)
   */
  rejectClosure(id: number, request: RejectClosureRequest): Observable<ApiResponse<IncidentResponse>> {
    return this.http.post<ApiResponse<IncidentResponse>>(
      `${this.apiUrl}/${id}/reject-closure`,
      request
    );
  }
}
