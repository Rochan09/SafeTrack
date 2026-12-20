import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { IncidentService } from '../../core/services/incident.service';
import { ObservationService } from '../../core/services/observation.service';
import { DashboardService } from '../../core/services/dashboard.service';
import { IncidentResponse, IncidentSummaryResponse, SeverityStatsResponse } from '../../core/models';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration, ChartData } from 'chart.js';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterModule, BaseChartDirective],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class DashboardComponent implements OnInit {
  private authService = inject(AuthService);
  private incidentService = inject(IncidentService);
  private observationService = inject(ObservationService);
  private dashboardService = inject(DashboardService);

  userName = '';
  myIncidentCount = 0;
  myObservationCount = 0;
  openReportsCount = 0;
  resolvedCount = 0;
  recentIncidents: IncidentResponse[] = [];
  summary: IncidentSummaryResponse | null = null;

  get isAdmin(): boolean { return this.authService.hasRole('ADMIN'); }
  get isOfficer(): boolean { return this.authService.hasRole('SAFETY_OFFICER'); }

  // Chart Data
  statusChartData: ChartData = { labels: [], datasets: [{ data: [] }] };
  severityChartData: ChartData = { labels: [], datasets: [{ data: [] }] };

  chartOptions: ChartConfiguration['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        position: 'bottom' as const,
        labels: { padding: 16, usePointStyle: true, pointStyle: 'circle' as const, font: { size: 12, family: 'Inter' } }
      }
    }
  };

  ngOnInit(): void {
    this.userName = this.authService.getUserName();

    this.incidentService.getMy().subscribe({
      next: (incidents) => {
        this.myIncidentCount = incidents.length;
        this.openReportsCount = incidents.filter(i =>
          i.status === 'NEW' || i.status === 'TRIAGED' || i.status === 'INVESTIGATING' || i.status === 'ACTIONS_IN_PROGRESS' || i.status === 'PENDING_CLOSURE'
        ).length;
        this.resolvedCount = incidents.filter(i =>
          i.status === 'CLOSED'
        ).length;
        this.recentIncidents = incidents.slice(0, 5);
      },
      error: () => {}
    });

    this.observationService.getMy().subscribe({
      next: (obs) => { this.myObservationCount = obs.length; },
      error: () => {}
    });

    if (this.isAdmin || this.isOfficer) {
      this.dashboardService.getSummary().subscribe({
        next: (data) => {
          this.summary = data;
          this.buildStatusChart(data);
        },
        error: () => {}
      });

      this.dashboardService.getSeverityStats().subscribe({
        next: (data) => {
          this.buildSeverityChart(data);
        },
        error: () => {}
      });

      this.incidentService.getAll().subscribe({
        next: (all) => { this.recentIncidents = all.slice(0, 8); },
        error: () => {}
      });
    }
  }

  private buildStatusChart(data: IncidentSummaryResponse): void {
    if (!data.incidentsByStatus) return;
    const labels = Object.keys(data.incidentsByStatus).map(s => s.replace('_', ' '));
    const values = Object.values(data.incidentsByStatus);
    const colors = ['#3B82F6', '#F59E0B', '#6366F1', '#10B981', '#94A3B8', '#EF4444'];

    this.statusChartData = {
      labels,
      datasets: [{
        data: values,
        backgroundColor: colors.slice(0, labels.length),
        borderWidth: 0,
        hoverOffset: 6
      }]
    };
  }

  private buildSeverityChart(data: SeverityStatsResponse): void {
    if (!data.countBySeverity) return;
    const labels = Object.keys(data.countBySeverity);
    const values = Object.values(data.countBySeverity);
    const colors = ['#10B981', '#F59E0B', '#F97316', '#EF4444'];

    this.severityChartData = {
      labels,
      datasets: [{
        data: values,
        backgroundColor: colors.slice(0, labels.length),
        borderWidth: 0,
        hoverOffset: 6
      }]
    };
  }
}



