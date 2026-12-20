export interface AuditLogResponse {
  id: number;
  entityType: string;
  entityId: number;
  action: string;
  actorEmail: string;
  actorName: string;
  details: string;
  createdAt: string;
}


