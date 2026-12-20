import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';
import { Observable, tap, BehaviorSubject } from 'rxjs';
import { Router } from '@angular/router';
import { ApiResponse, AuthResponse, LoginRequest, UserResponse } from '../models';

export interface RegisterRequest {
  name: string;
  email: string;
  password: string;
  department: string;
  roleName?: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);

  private tokenKey = 'safetrack_token';
  private currentUserKey = 'safetrack_user';

  private currentUserSubject = new BehaviorSubject<UserResponse | null>(this.getUser());
  public currentUser$ = this.currentUserSubject.asObservable();

  login(credentials: LoginRequest): Observable<ApiResponse<AuthResponse>> {
    return this.http.post<ApiResponse<AuthResponse>>(
      `${environment.apiUrl}/auth/login`, credentials
    ).pipe(
      tap((response) => {
        if (response?.success && response.data) {
          localStorage.setItem(this.tokenKey, response.data.accessToken);
          localStorage.setItem(this.currentUserKey, JSON.stringify(response.data.user));
          this.currentUserSubject.next(response.data.user);
        }
      })
    );
  }

  register(request: RegisterRequest): Observable<ApiResponse<UserResponse>> {
    return this.http.post<ApiResponse<UserResponse>>(
      `${environment.apiUrl}/auth/register`, request
    );
  }

  logout(): void {
    localStorage.removeItem(this.tokenKey);
    localStorage.removeItem(this.currentUserKey);
    this.currentUserSubject.next(null);
    this.router.navigate(['/login']);
  }

  getToken(): string | null {
    return localStorage.getItem(this.tokenKey);
  }

  getUser(): UserResponse | null {
    const user = localStorage.getItem(this.currentUserKey);
    return user ? JSON.parse(user) : null;
  }

  getRole(): string {
    const user = this.getUser();
    return user?.roleName ?? '';
  }

  hasRole(...roles: string[]): boolean {
    const userRole = this.getRole();
    return roles.some(r => userRole === r || userRole === `ROLE_${r}`);
  }

  getUserName(): string {
    return this.getUser()?.name ?? '';
  }

  isAuthenticated(): boolean {
    return !!this.getToken();
  }
}



