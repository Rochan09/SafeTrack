import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { DashboardService } from '../../core/services/dashboard.service';
import { IncidentSummaryResponse, SeverityStatsResponse } from '../../core/models';
import { BaseChartDirective } from 'ng2-charts';
import { ChartConfiguration, ChartData } from 'chart.js';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-analytics',
  standalone: true,
  imports: [CommonModule, BaseChartDirective, FormsModule],
  templateUrl: './analytics.html',
  styleUrl: './analytics.css'
})
export class AnalyticsComponent implements OnInit {
  private dashboardService = inject(DashboardService);

  summary: IncidentSummaryResponse | null = null;

  statusBarData: ChartData<'bar'> = { labels: [], datasets: [] };
  severityPieData: ChartData<'pie'> = { labels: [], datasets: [] };
  statusDoughnutData: ChartData<'doughnut'> = { labels: [], datasets: [] };

  // grouping controls
  groupBy: 'location' | 'category' = 'location';
  dateFrom = '';
  dateTo = '';
  groupedStats: any[] = [];

  barOptions: ChartConfiguration<'bar'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { display: false }
    },
    scales: {
      x: { grid: { display: false } },
      y: { beginAtZero: true, grid: { color: '#F1F5F9' } }
    }
  };

  pieOptions: ChartConfiguration<'pie'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        position: 'bottom',
        labels: { padding: 16, usePointStyle: true, pointStyle: 'circle', font: { size: 12, family: 'Inter' } }
      }
    }
  };

  doughnutOptions: ChartConfiguration<'doughnut'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        position: 'bottom',
        labels: { padding: 16, usePointStyle: true, pointStyle: 'circle', font: { size: 12, family: 'Inter' } }
      }
    }
  };

  get closureRate(): number {
    if (!this.summary || !this.summary.totalIncidents) return 0;
    return Math.round((this.summary.closedIncidents / this.summary.totalIncidents) * 100);
  }

  ngOnInit(): void {
    this.dashboardService.getSummary().subscribe({
      next: (data) => {
        this.summary = data;
        this.buildCharts(data);
      },
      error: () => {}
    });

    // load initial grouped stats (last 30 days)
    const to = new Date();
    const from = new Date();
    from.setDate(to.getDate() - 30);
    this.dateFrom = from.toISOString().slice(0,10);
    this.dateTo = to.toISOString().slice(0,10);
    this.loadGrouped();
  }

  loadGrouped(): void {
    this.dashboardService.getGroupedStats(this.groupBy, this.dateFrom, this.dateTo).subscribe({
      next: (res) => { this.groupedStats = [...res].sort((a, b) => b.total - a.total); },
      error: () => { this.groupedStats = []; }
    });
  }

  private buildCharts(data: IncidentSummaryResponse): void {
    // Status bar chart
    this.statusBarData = {
      labels: ['New', 'Triaged', 'Investigating', 'Actions In Progress', 'Closed', 'Rejected'],
      datasets: [{
        data: [
          data.openIncidents,
          data.underReviewIncidents,
          data.inProgressIncidents,
          data.resolvedIncidents,
          data.closedIncidents,
          data.rejectedIncidents
        ],
        backgroundColor: ['#3B82F6', '#F59E0B', '#6366F1', '#10B981', '#94A3B8', '#EF4444'],
        borderRadius: 6,
        borderSkipped: false
      }]
    };

    // Severity pie
    if (data.incidentsBySeverity) {
      this.severityPieData = {
        labels: Object.keys(data.incidentsBySeverity),
        datasets: [{
          data: Object.values(data.incidentsBySeverity),
          backgroundColor: ['#10B981', '#F59E0B', '#F97316', '#EF4444'],
          borderWidth: 0,
          hoverOffset: 8
        }]
      };
    }

    // Status doughnut
    if (data.incidentsByStatus) {
      this.statusDoughnutData = {
        labels: Object.keys(data.incidentsByStatus).map(s => s.replace('_', ' ')),
        datasets: [{
          data: Object.values(data.incidentsByStatus),
          backgroundColor: ['#3B82F6', '#F59E0B', '#6366F1', '#10B981', '#94A3B8', '#EF4444'],
          borderWidth: 0,
          hoverOffset: 8
        }]
      };
    }
  }
}



