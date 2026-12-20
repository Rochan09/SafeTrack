package com.safetrack.dto.request;

import com.safetrack.entity.IncidentStatus;
import com.safetrack.entity.SeverityLevel;
import lombok.Data;

import java.time.LocalDate;

@Data
public class IncidentFilterRequest {

    /** Search term for title, description, or location (optional) */
    private String searchTerm;

    /** Filter by incident status (optional) */
    private IncidentStatus status;

    /** Filter by severity level (optional) */
    private SeverityLevel severity;

    /** Filter by location/site (optional) */
    private String location;

    /** Filter by category (optional) */
    private String category;

    /** Alias for category/type-style filtering (optional) */
    private String type;

    /** Filter by report date range start (optional) */
    private LocalDate dateFrom;

    /** Filter by report date range end (optional) */
    private LocalDate dateTo;

    /** Sort field: date or severity (optional) */
    private String sortBy = "date";

    /** Sort direction: ASC or DESC (optional) */
    private String sortDirection = "DESC";

    /** Pagination page number (0-indexed, default: 0) */
    private Integer page = 0;

    /** Number of records per page (default: 10, max: 100) */
    private Integer pageSize = 10;
}
