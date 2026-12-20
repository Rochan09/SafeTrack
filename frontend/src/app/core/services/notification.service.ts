import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject } from 'rxjs';
import { tap } from 'rxjs/operators';
import { environment } from '../../../environments/environment';

export interface NotificationResponse {
  id: number;
  title: string;
  message: string;
  type: string;
  actionUrl?: string;
  isRead: boolean;
  createdAt: string;
  readAt?: string;
}

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private http = inject(HttpClient);
  private apiUrl = `${environment.apiUrl}/notifications`;

  private notificationsSubject = new BehaviorSubject<NotificationResponse[]>([]);
  public notifications$ = this.notificationsSubject.asObservable();

  private unreadCountSubject = new BehaviorSubject<number>(0);
  public unreadCount$ = this.unreadCountSubject.asObservable();

  constructor() {
    this.loadNotifications();
    this.loadUnreadCount();
  }

  loadNotifications(): void {
    this.http.get<any>(`${this.apiUrl}`).subscribe({
      next: (response) => {
        this.notificationsSubject.next(response.data || []);
      },
      error: () => {
        this.notificationsSubject.next([]);
      }
    });
  }

  loadUnreadCount(): void {
    this.http.get<any>(`${this.apiUrl}/unread-count`).subscribe({
      next: (response) => {
        this.unreadCountSubject.next(response.data?.unreadCount || 0);
      },
      error: () => {
        this.unreadCountSubject.next(0);
      }
    });
  }

  getNotifications(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}`).pipe(
      tap((response) => {
        this.notificationsSubject.next(response.data || []);
      })
    );
  }

  getUnreadCount(): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/unread-count`).pipe(
      tap((response) => {
        this.unreadCountSubject.next(response.data?.unreadCount || 0);
      })
    );
  }

  markAsRead(notificationId: number): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/${notificationId}/read`, {}).pipe(
      tap(() => {
        this.loadNotifications();
        this.loadUnreadCount();
      })
    );
  }

  markAllAsRead(): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/read-all`, {}).pipe(
      tap(() => {
        this.loadNotifications();
        this.loadUnreadCount();
      })
    );
  }

  deleteNotification(notificationId: number): Observable<any> {
    return this.http.delete<any>(`${this.apiUrl}/${notificationId}`).pipe(
      tap(() => {
        this.loadNotifications();
        this.loadUnreadCount();
      })
    );
  }
}
