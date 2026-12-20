import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { ApiResponse, ObservationResponse, CreateObservationRequest } from '../models';

@Injectable({ providedIn: 'root' })
export class ObservationService {
  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/observations`;

  getAll(): Observable<ObservationResponse[]> {
    return this.http.get<ApiResponse<ObservationResponse[]>>(this.baseUrl)
      .pipe(map(r => r.data));
  }

  getMy(): Observable<ObservationResponse[]> {
    return this.http.get<ApiResponse<ObservationResponse[]>>(`${this.baseUrl}/my`)
      .pipe(map(r => r.data));
  }

  getById(id: number): Observable<ObservationResponse> {
    return this.http.get<ApiResponse<ObservationResponse>>(`${this.baseUrl}/${id}`)
      .pipe(map(r => r.data));
  }

  create(request: CreateObservationRequest): Observable<ObservationResponse> {
    return this.http.post<ApiResponse<ObservationResponse>>(this.baseUrl, request)
      .pipe(map(r => r.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${id}`)
      .pipe(map(r => r.data));
  }
}



