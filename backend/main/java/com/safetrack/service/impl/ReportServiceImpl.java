package com.safetrack.service.impl;

import com.safetrack.dto.response.IncidentSummaryResponse;
import com.safetrack.dto.response.SeverityStatsResponse;
import com.safetrack.entity.IncidentStatus;
import com.safetrack.entity.SeverityLevel;
import com.safetrack.repository.IncidentRepository;
import com.safetrack.repository.ObservationRepository;
import com.safetrack.repository.UserRepository;
import com.safetrack.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportServiceImpl implements ReportService {

    private final IncidentRepository incidentRepository;
    private final ObservationRepository observationRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public IncidentSummaryResponse getIncidentSummary() {
        log.info("Generating incident summary report");

        long total = incidentRepository.count();

        // Status breakdown via individual counts
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (IncidentStatus status : IncidentStatus.values()) {
            byStatus.put(status.name(), incidentRepository.countByStatus(status));
        }

        // Severity breakdown
        Map<String, Long> bySeverity = buildSeverityCountMap();

        return IncidentSummaryResponse.builder()
                .totalIncidents(total)
                .openIncidents(incidentRepository.countByStatus(IncidentStatus.NEW))
                .underReviewIncidents(incidentRepository.countByStatus(IncidentStatus.TRIAGED))
                .inProgressIncidents(incidentRepository.countByStatus(IncidentStatus.INVESTIGATING))
                .resolvedIncidents(incidentRepository.countByStatus(IncidentStatus.ACTIONS_IN_PROGRESS))
                .closedIncidents(incidentRepository.countByStatus(IncidentStatus.CLOSED))
                .rejectedIncidents(incidentRepository.countByStatus(IncidentStatus.REJECTED))
                .totalObservations(observationRepository.count())
                .totalUsers(userRepository.count())
                .incidentsByStatus(byStatus)
                .incidentsBySeverity(bySeverity)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<com.safetrack.dto.response.GroupedStatsResponse> getGroupedStats(String groupBy, LocalDate dateFrom, LocalDate dateTo) {
        log.info("Generating grouped stats by {} for {} - {}", groupBy, dateFrom, dateTo);

        LocalDateTime from = (dateFrom == null) ? null : dateFrom.atStartOfDay();
        LocalDateTime toExclusive = (dateTo == null) ? null : dateTo.plusDays(1).atStartOfDay();

        List<com.safetrack.entity.Incident> incidents = incidentRepository.findByReportedDateBetween(from, toExclusive);

        java.util.function.Function<com.safetrack.entity.Incident, String> classifier = i -> {
            if ("category".equalsIgnoreCase(groupBy)) return i.getCategory() == null ? "(Unspecified)" : i.getCategory();
            // default -> location
            return i.getLocation() == null ? "(Unspecified)" : i.getLocation();
        };

        Map<String, List<com.safetrack.entity.Incident>> grouped = incidents.stream().collect(Collectors.groupingBy(classifier));

        return grouped.entrySet().stream().map(entry -> {
            String key = entry.getKey();
            List<com.safetrack.entity.Incident> list = entry.getValue();
            long total = list.size();
            long closed = list.stream().filter(it -> it.getStatus() == com.safetrack.entity.IncidentStatus.CLOSED).count();
            long open = total - closed;
            Map<String, Long> severityCounts = list.stream().collect(Collectors.groupingBy(i -> i.getSeverity() == null ? "UNSPECIFIED" : i.getSeverity().name(), Collectors.counting()));

            return com.safetrack.dto.response.GroupedStatsResponse.builder()
                    .groupKey(key)
                    .total(total)
                    .closedCount(closed)
                    .openCount(open)
                    .severityCounts(severityCounts)
                    .build();
        }).sorted((a,b) -> Long.compare(b.getTotal(), a.getTotal())).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SeverityStatsResponse getSeverityStatistics() {
        log.info("Generating severity statistics report");

        long total = incidentRepository.count();
        Map<String, Long> counts = buildSeverityCountMap();

        Map<String, Double> percentages = new LinkedHashMap<>();
        counts.forEach((severity, count) -> {
            double pct = (total == 0) ? 0.0 : Math.round((count * 100.0 / total) * 100.0) / 100.0;
            percentages.put(severity, pct);
        });

        return SeverityStatsResponse.builder()
                .totalIncidents(total)
                .countBySeverity(counts)
                .percentageBySeverity(percentages)
                .build();
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private Map<String, Long> buildSeverityCountMap() {
        Map<String, Long> map = new LinkedHashMap<>();
        for (SeverityLevel level : SeverityLevel.values()) {
            map.put(level.name(), incidentRepository.countBySeverity(level));
        }
        return map;
    }
}
