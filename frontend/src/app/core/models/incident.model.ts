export enum IncidentStatus {
  NEW = 'NEW',
  TRIAGED = 'TRIAGED',
  INVESTIGATING = 'INVESTIGATING',
  ACTIONS_IN_PROGRESS = 'ACTIONS_IN_PROGRESS',
  PENDING_CLOSURE = 'PENDING_CLOSURE',
  CLOSED = 'CLOSED',
  REJECTED = 'REJECTED'
}

export enum SeverityLevel {
  LOW = 'LOW',
  MEDIUM = 'MEDIUM',
  HIGH = 'HIGH',
  CRITICAL = 'CRITICAL'
}

export interface AttachmentResponse {
  id: number;
  fileName: string;
  fileUrl: string;
  fileType: string;
  fileSize?: number;
}

export interface IncidentResponse {
  id: number;
  referenceId?: string;
  title: string;
  description: string;
  category?: string;
  location: string;
  incidentDateTime?: string;
  immediateActionTaken?: string;
  severity: SeverityLevel;
  status: IncidentStatus;
  reportedDate: string;
  reportedByName: string;
  reportedByEmail: string;
  reportedById: number;
  assignedToId?: number;
  assignedToName?: string;
  investigationDueDate?: string;
  rootCause?: string;
  investigationNotes?: string;
  closureRejectionReason?: string;
  attachments: AttachmentResponse[];
}

export interface CreateIncidentRequest {
  title: string;
  description: string;
  category: string;
  location: string;
  incidentDateTime: string;
  immediateActionTaken?: string;
  severity: SeverityLevel;
}

export interface UpdateIncidentRequest {
  title?: string;
  description?: string;
  category?: string;
  location?: string;
  incidentDateTime?: string;
  immediateActionTaken?: string;
  severity?: SeverityLevel;
  rootCause?: string;
  investigationNotes?: string;
}

export interface ChangeStatusRequest {
  status: IncidentStatus;
  comment?: string;
}

export interface IncidentFilterResult<T> {
  content: T[];
  pageNumber: number;
  pageSize: number;
  totalElements: number;
  totalPages: number;
  hasNext: boolean;
  hasPrevious: boolean;
}



