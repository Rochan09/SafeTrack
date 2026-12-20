import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface AttachmentResponse {
  id: number;
  fileName: string;
  fileType: string;
  fileSize: number;
  fileUrl: string;
  incidentId?: number;
  correctiveActionId?: number;
}

@Injectable({
  providedIn: 'root'
})
export class AttachmentService {
  private http = inject(HttpClient);
  private apiUrl = `${environment.apiUrl}/attachments`;

  /**
   * Upload attachments for a corrective action
   */
  uploadAttachmentsForAction(correctiveActionId: number, files: File[]): Observable<any> {
    const formData = new FormData();
    files.forEach(file => {
      formData.append('files', file);
    });

    return this.http.post<any>(
      `${this.apiUrl}/corrective-action/${correctiveActionId}`,
      formData
    );
  }

  /**
   * Get all attachments for a corrective action
   */
  getAttachmentsByAction(correctiveActionId: number): Observable<any> {
    return this.http.get<any>(
      `${this.apiUrl}/corrective-action/${correctiveActionId}`
    );
  }

  /**
   * Download an attachment
   */
  downloadAttachment(attachmentId: number): Observable<Blob> {
    return this.http.get(
      `${this.apiUrl}/${attachmentId}/download`,
      { responseType: 'blob' }
    );
  }

  /**
   * Delete an attachment
   */
  deleteAttachment(attachmentId: number): Observable<any> {
    return this.http.delete<any>(`${this.apiUrl}/${attachmentId}`);
  }
}
