export interface IncidentSummaryResponse {
  totalIncidents: number;
  openIncidents: number;
  resolvedIncidents: number;
  closedIncidents: number;
  underReviewIncidents: number;
  inProgressIncidents: number;
  rejectedIncidents: number;
  totalObservations: number;
  totalUsers: number;
  incidentsByStatus: Record<string, number>;
  incidentsBySeverity: Record<string, number>;
}

export interface SeverityStatsResponse {
  totalIncidents: number;
  countBySeverity: Record<string, number>;
  percentageBySeverity: Record<string, number>;
}



