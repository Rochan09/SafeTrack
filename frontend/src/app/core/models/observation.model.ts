export interface ObservationResponse {
  id: number;
  referenceId?: string;
  description: string;
  hazardCategory?: string;
  suggestedImprovement?: string;
  location: string;
  observationDateTime?: string;
  reportedDate: string;
  status?: string;
  reportedByName: string;
  reportedByEmail: string;
  reportedById: number;
}

export interface CreateObservationRequest {
  description: string;
  hazardCategory: string;
  suggestedImprovement?: string;
  location: string;
  observationDateTime: string;
}



