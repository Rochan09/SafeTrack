package com.safetrack.controller;

import com.safetrack.dto.request.IncidentFilterRequest;
import com.safetrack.dto.response.IncidentResponse;
import com.safetrack.service.IncidentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/export")
@RequiredArgsConstructor
@Tag(name = "Export", description = "Export endpoints")
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasAnyRole('ADMIN','SAFETY_OFFICER')")
public class ExportController {

    private final IncidentService incidentService;

    @GetMapping(value = "/incidents-csv", produces = "text/csv")
    @Operation(summary = "Export incidents to CSV (Admin/Safety Officer only)")
    public ResponseEntity<byte[]> exportIncidentsCsv(
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo
    ) {

        IncidentFilterRequest filter = new IncidentFilterRequest();
        filter.setSearchTerm(searchTerm);
        filter.setLocation(location);
        filter.setCategory(category);
        filter.setType(type);
        filter.setDateFrom(dateFrom);
        filter.setDateTo(dateTo);

        // optional parsing for enums if supplied
        try {
            if (status != null && !status.isBlank()) filter.setStatus(com.safetrack.entity.IncidentStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException ignored) {}
        try {
            if (severity != null && !severity.isBlank()) filter.setSeverity(com.safetrack.entity.SeverityLevel.valueOf(severity.toUpperCase()));
        } catch (IllegalArgumentException ignored) {}

        List<IncidentResponse> incidents = incidentService.getIncidentsForExport(filter);

        StringBuilder sb = new StringBuilder();
        sb.append("Reference ID,Type,Site,Category,Severity,Status,Created Date,Owner\n");
        DateTimeFormatter dtf = DateTimeFormatter.ISO_LOCAL_DATE;
        for (IncidentResponse ir : incidents) {
            String reference = safeCsv(ir.getReferenceId());
            String typeVal = safeCsv(ir.getCategory() == null ? "" : ir.getCategory());
            String site = safeCsv(ir.getLocation());
            String categoryVal = safeCsv(ir.getCategory());
            String severityVal = safeCsv(ir.getSeverity() == null ? "" : ir.getSeverity().name());
            String statusVal = safeCsv(ir.getStatus() == null ? "" : ir.getStatus().name());
            String created = ir.getReportedDate() == null ? "" : dtf.format(ir.getReportedDate().toLocalDate());
            String owner = safeCsv((ir.getReportedByName() == null ? "" : ir.getReportedByName()) + " <" + (ir.getReportedByEmail() == null ? "" : ir.getReportedByEmail()) + ">");

            sb.append(String.join(",", reference, typeVal, site, categoryVal, severityVal, statusVal, created, owner));
            sb.append("\n");
        }

        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        String fileName = "incidents-" + java.time.LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".csv";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType("text/csv; charset=UTF-8"));
        headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));

        return ResponseEntity.ok().headers(headers).body(bytes);
    }

    private String safeCsv(String v) {
        if (v == null) return "";
        String out = v.replace("\"", "\"\"");
        if (out.contains(",") || out.contains("\n") || out.contains("\"")) {
            return "\"" + out + "\"";
        }
        return out;
    }
}
