package io.fecailabs.hexquill.graphreach.scan;

import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.http.message.responses.HttpResponse;
import burp.api.montoya.scanner.AuditResult;
import burp.api.montoya.scanner.ConsolidationAction;
import burp.api.montoya.scanner.audit.issues.AuditIssue;
import burp.api.montoya.scanner.audit.issues.AuditIssueConfidence;
import burp.api.montoya.scanner.audit.issues.AuditIssueSeverity;
import burp.api.montoya.scanner.scancheck.PassiveScanCheck;
import io.fecailabs.hexquill.graphreach.core.Graphql;

import java.util.ArrayList;
import java.util.List;

import static burp.api.montoya.scanner.AuditResult.auditResult;
import static burp.api.montoya.scanner.audit.issues.AuditIssue.auditIssue;

public class GraphreachPassiveScanCheck implements PassiveScanCheck {

    @Override
    public String checkName() {
        return "graphreach graphql exposure";
    }

    @Override
    public AuditResult doCheck(HttpRequestResponse baseRequestResponse) {
        List<AuditIssue> issues = new ArrayList<>();
        HttpRequest request = baseRequestResponse.request();
        HttpResponse response = baseRequestResponse.response();
        String requestBody = request.bodyToString();

        if (!Graphql.isRequest(request.url(), requestBody)) {
            return auditResult(issues);
        }

        String responseBody = response == null ? "" : response.bodyToString();

        issues.add(auditIssue(
                "GraphQL endpoint (graphreach)",
                "A GraphQL operation was observed. GraphQL multiplexes many fields behind one endpoint, so "
                        + "object- and field-level authorization must be tested per field and per role.",
                "Enforce authorization at the resolver/field level and disable introspection in production.",
                request.url(),
                AuditIssueSeverity.INFORMATION,
                AuditIssueConfidence.CERTAIN,
                null,
                null,
                AuditIssueSeverity.INFORMATION,
                baseRequestResponse));

        if (Graphql.isIntrospectionQuery(requestBody) && Graphql.introspectionExposed(responseBody)) {
            issues.add(auditIssue(
                    "GraphQL introspection enabled (graphreach)",
                    "The endpoint answered an introspection query with its schema. This hands an attacker the full "
                            + "type system, including fields that may be unintentionally reachable.",
                    "Disable introspection in production environments or restrict it to authenticated operators.",
                    request.url(),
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
