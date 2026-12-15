package io.fecailabs.hexquill.massforge.scan;

import burp.api.montoya.http.Http;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.http.message.responses.HttpResponse;
import burp.api.montoya.scanner.AuditResult;
import burp.api.montoya.scanner.ConsolidationAction;
import burp.api.montoya.scanner.audit.insertionpoint.AuditInsertionPoint;
import burp.api.montoya.scanner.audit.issues.AuditIssue;
import burp.api.montoya.scanner.audit.issues.AuditIssueConfidence;
import burp.api.montoya.scanner.audit.issues.AuditIssueSeverity;
import burp.api.montoya.scanner.scancheck.ActiveScanCheck;
import io.fecailabs.hexquill.massforge.core.AcceptanceDetector;
import io.fecailabs.hexquill.massforge.core.JsonInjector;
import io.fecailabs.hexquill.massforge.core.SensitiveFields;

import java.util.ArrayList;
import java.util.List;

import static burp.api.montoya.scanner.AuditResult.auditResult;
import static burp.api.montoya.scanner.audit.issues.AuditIssue.auditIssue;

public class MassforgeActiveScanCheck implements ActiveScanCheck {

    private static final String PROBE_VALUE = "true";

    @Override
    public String checkName() {
        return "massforge mass assignment";
    }

    @Override
    public AuditResult doCheck(HttpRequestResponse baseRequestResponse, AuditInsertionPoint auditInsertionPoint, Http http) {
        List<AuditIssue> issues = new ArrayList<>();
        HttpRequest request = baseRequestResponse.request();
        String contentType = request.headerValue("Content-Type");
        String body = request.bodyToString();

        if (contentType == null || !contentType.toLowerCase().contains("json") || !JsonInjector.isJsonObject(body)) {
            return auditResult(issues);
        }

        List<String> accepted = new ArrayList<>();
        for (String field : SensitiveFields.DEFAULT) {
            if (JsonInjector.containsKey(body, field)) {
                continue;
            }
            String mutated = JsonInjector.inject(body, field, PROBE_VALUE);
            HttpRequestResponse result = http.sendRequest(request.withBody(mutated));
            HttpResponse response = result.response();
            if (response != null && AcceptanceDetector.echoed(response.bodyToString(), field, PROBE_VALUE)) {
                accepted.add(field);
            }
        }

        if (!accepted.isEmpty()) {
            issues.add(auditIssue(
                    "Mass assignment: privileged field accepted (massforge)",
                    "Injecting the field(s) " + accepted + " into the JSON request body caused the server to echo "
                            + "them back with the attacker-supplied value. The endpoint appears to bind request "
                            + "fields to its data model without an allow-list, enabling privilege escalation or "
                            + "tampering with protected attributes.",
                    "Bind only an explicit allow-list of fields from the request, and reject or ignore unknown "
                            + "or protected properties.",
                    request.url(),
                    AuditIssueSeverity.HIGH,
                    AuditIssueConfidence.FIRM,
                    "Mass assignment (autobinding) lets a client set object properties the application never "
                            + "intended to expose, such as role or isAdmin.",
                    "Validate inbound fields against a strict allow-list and separate internal attributes from "
                            + "the request-bindable model.",
                    AuditIssueSeverity.HIGH,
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
