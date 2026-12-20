import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

interface NavItem {
  label: string;
  icon: string;
  route: string;
  roles: string[];
}

interface NavGroup {
  title: string;
  items: NavItem[];
}

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.css'
})
export class SidebarComponent {
  private authService = inject(AuthService);

  private navGroups: NavGroup[] = [
    {
      title: 'Main',
      items: [
        { label: 'Dashboard', icon: 'bi-speedometer2', route: '/dashboard', roles: [] }
      ]
    },
    {
      title: 'Employee',
      items: [
        { label: 'Report Incident', icon: 'bi-exclamation-triangle', route: '/report-incident', roles: ['ROLE_EMPLOYEE', 'ROLE_SAFETY_OFFICER', 'ROLE_MANAGER', 'ROLE_ADMIN'] },
        { label: 'Report Observation', icon: 'bi-eye', route: '/report-observation', roles: ['ROLE_EMPLOYEE', 'ROLE_SAFETY_OFFICER', 'ROLE_MANAGER', 'ROLE_ADMIN'] },
        { label: 'My Investigations', icon: 'bi-pencil-square', route: '/my-investigations', roles: ['ROLE_EMPLOYEE', 'ROLE_SAFETY_OFFICER', 'ROLE_MANAGER', 'ROLE_ADMIN'] }
      ]
    },
    {
      title: 'Safety Officer',
      items: [
        { label: 'All Incidents', icon: 'bi-list-check', route: '/incidents', roles: ['ROLE_SAFETY_OFFICER', 'ROLE_MANAGER', 'ROLE_ADMIN'] },
        { label: 'Investigations', icon: 'bi-search', route: '/investigations', roles: ['ROLE_SAFETY_OFFICER', 'ROLE_MANAGER', 'ROLE_ADMIN'] }
      ]
    },
    {
      title: 'Actions',
      items: [
        { label: 'Corrective Actions', icon: 'bi-clipboard-check', route: '/corrective-actions', roles: ['ROLE_SAFETY_OFFICER', 'ROLE_MANAGER', 'ROLE_ADMIN', 'ROLE_EMPLOYEE'] }
      ]
    },
    {
      title: 'Management',
      items: [
        { label: 'Closure Approvals', icon: 'bi-check2-square', route: '/manager-approval', roles: ['ROLE_MANAGER'] }
      ]
    },
    {
      title: 'Administration',
      items: [
        { label: 'Analytics', icon: 'bi-bar-chart-line', route: '/analytics', roles: ['ROLE_ADMIN'] },
        { label: 'Export Reports', icon: 'bi-download', route: '/export-reports', roles: ['ROLE_ADMIN'] }
      ]
    }
  ];

  get filteredGroups(): NavGroup[] {
    const userRole = this.authService.getRole();
    return this.navGroups
      .map(group => ({
        ...group,
        items: group.items.filter(item =>
          item.roles.length === 0 || item.roles.includes(userRole)
        )
      }))
      .filter(group => group.items.length > 0);
  }
}



