import { Component, inject, signal, OnInit, OnDestroy, ElementRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { NotificationService, NotificationResponse } from '../../core/services/notification.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './navbar.html',
  styleUrl: './navbar.css'
})
export class NavbarComponent implements OnInit {
  private el = inject(ElementRef);
  private documentClickHandler = (ev: MouseEvent) => this.onDocumentClick(ev);
  private keydownHandler = (ev: KeyboardEvent) => this.onKeydown(ev);
  private authService = inject(AuthService);
  private notificationService = inject(NotificationService);

  menuOpen = signal(false);
  notificationOpen = signal(false);
  notifications: NotificationResponse[] = [];
  unreadCount = 0;

  get userName(): string { return this.authService.getUserName() || 'User'; }
  get userEmail(): string { return this.authService.getUser()?.email || ''; }
  get userRoleDisplay(): string {
    const role = this.authService.getRole();
    return role.replace('ROLE_', '').replace(/_/g, ' ');
  }
  get userInitials(): string {
    const name = this.userName;
    const parts = name.split(' ');
    return parts.length >= 2
      ? (parts[0][0] + parts[parts.length - 1][0]).toUpperCase()
      : name.substring(0, 2).toUpperCase();
  }

  ngOnInit(): void {
    // Load notifications on component init
    this.loadNotifications();
    this.loadUnreadCount();

    // Subscribe to notification updates
    this.notificationService.notifications$.subscribe(notifications => {
      this.notifications = notifications;
    });

    this.notificationService.unreadCount$.subscribe(count => {
      this.unreadCount = count;
    });

    // Close dropdowns when clicking outside or pressing Escape
    document.addEventListener('click', this.documentClickHandler);
    document.addEventListener('keydown', this.keydownHandler);
  }

  ngOnDestroy(): void {
    document.removeEventListener('click', this.documentClickHandler);
    document.removeEventListener('keydown', this.keydownHandler);
  }

  loadNotifications(): void {
    this.notificationService.getNotifications().subscribe();
  }

  loadUnreadCount(): void {
    this.notificationService.getUnreadCount().subscribe();
  }

  toggleNotifications(): void {
    this.notificationOpen.set(!this.notificationOpen());
    if (this.notificationOpen()) {
      this.loadNotifications();
      this.loadUnreadCount();
    }
  }

  markAsRead(notificationId: number, event: Event): void {
    event.stopPropagation();
    this.notificationService.markAsRead(notificationId).subscribe();
  }

  markAllAsRead(): void {
    this.notificationService.markAllAsRead().subscribe();
  }

  deleteNotification(notificationId: number, event: Event): void {
    event.stopPropagation();
    this.notificationService.deleteNotification(notificationId).subscribe();
  }

  toggleSidebar(): void {
    document.body.classList.toggle('sidebar-open');
  }

  private onDocumentClick(event: MouseEvent): void {
    // If click is outside this navbar component, close menus
    const target = event.target as Node | null;
    if (!target) return;
    if (!this.el.nativeElement.contains(target)) {
      if (this.notificationOpen()) this.notificationOpen.set(false);
      if (this.menuOpen()) this.menuOpen.set(false);
    }
  }

  private onKeydown(event: KeyboardEvent): void {
    if (event.key === 'Escape' || event.key === 'Esc') {
      if (this.notificationOpen()) this.notificationOpen.set(false);
      if (this.menuOpen()) this.menuOpen.set(false);
    }
  }

  logout(): void {
    this.authService.logout();
  }
}




