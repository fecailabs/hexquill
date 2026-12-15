package io.fecailabs.hexquill.streampry.scan;

import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.http.message.responses.HttpResponse;
import burp.api.montoya.scanner.AuditResult;
import burp.api.montoya.scanner.ConsolidationAction;
import burp.api.montoya.scanner.audit.issues.AuditIssue;
import burp.api.montoya.scanner.audit.issues.AuditIssueConfidence;
import burp.api.montoya.scanner.audit.issues.AuditIssueSeverity;
import burp.api.montoya.scanner.scancheck.PassiveScanCheck;
import io.fecailabs.hexquill.streampry.core.SseAnalyzer;
import io.fecailabs.hexquill.streampry.core.SseEvent;
import io.fecailabs.hexquill.streampry.core.SseParser;

import java.util.ArrayList;
import java.util.List;

import static burp.api.montoya.scanner.AuditResult.auditResult;
import static burp.api.montoya.scanner.audit.issues.AuditIssue.auditIssue;

public class StreampryPassiveScanCheck implements PassiveScanCheck {

    @Override
    public String checkName() {
        return "streampry sse analysis";
    }

    @Override
    public AuditResult doCheck(HttpRequestResponse baseRequestResponse) {
        List<AuditIssue> issues = new ArrayList<>();
        HttpResponse response = baseRequestResponse.response();
        if (response == null || !SseAnalyzer.isEventStream(response.headerValue("Content-Type"))) {
            return auditResult(issues);
        }

        HttpRequest request = baseRequestResponse.request();
        List<SseEvent> events = SseParser.parse(response.bodyToString());
        String url = request.url();

        issues.add(auditIssue(
                "Server-Sent Events endpoint (streampry)",
                "This endpoint streams Server-Sent Events (text/event-stream). It parsed to " + events.size()
                        + " event(s). SSE endpoints are often missed by scanners and can leak data or accept "
                        + "injected content consumed by EventSource clients.",
                "Authenticate and authorise SSE endpoints, restrict cross-origin reads, and encode any reflected "
                        + "data placed into the stream.",
                url,
                AuditIssueSeverity.INFORMATION,
                AuditIssueConfidence.CERTAIN,
                null,
                null,
                AuditIssueSeverity.INFORMATION,
                baseRequestResponse));

        if (SseAnalyzer.readableCrossOrigin(response.headerValue("Access-Control-Allow-Origin"))) {
            issues.add(auditIssue(
                    "SSE stream readable cross-origin (streampry)",
                    "The event stream is served with Access-Control-Allow-Origin: *, allowing any origin to read "
                            + "the stream via EventSource and exfiltrate streamed data.",
                    "Restrict Access-Control-Allow-Origin to trusted origins for streaming endpoints.",
                    url,
                    AuditIssueSeverity.MEDIUM,
                    AuditIssueConfidence.FIRM,
                    null,
                    null,
                    AuditIssueSeverity.MEDIUM,
                    baseRequestResponse));
        }

        List<String> candidates = SseAnalyzer.tokens(request.query(), 6);
        candidates.addAll(SseAnalyzer.tokens(request.bodyToString(), 6));
        List<String> reflected = SseAnalyzer.reflectedTokens(events, candidates);
        if (!reflected.isEmpty()) {
            issues.add(auditIssue(
                    "Reflected input in SSE stream (streampry)",
                    "Request-controlled value(s) " + reflected + " were reflected into the event stream. If an "
                            + "EventSource consumer renders this data, it may enable cross-site scripting or client "
                            + "message injection.",
                    "Encode reflected values for their client-side sink and validate inputs that reach the stream.",
                    url,
                    AuditIssueSeverity.MEDIUM,
                    AuditIssueConfidence.FIRM,
                    null,
                    null,
                    AuditIssueSeverity.MEDIUM,
                    baseRequestResponse));
        }

        return auditResult(issues);
    }

    @Override
    public ConsolidationAction consolidateIssues(AuditIssue newIssue, AuditIssue existingIssue) {
        return existingIssue.name().equals(newIssue.name())
                ? ConsolidationAction.KEEP_EXISTING
                : ConsolidationAction.KEEP_BOTH;
    }
}
