package io.fecailabs.hexquill.charwarp.scan;

import burp.api.montoya.core.ByteArray;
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
import io.fecailabs.hexquill.charwarp.core.PayloadMangler;
import io.fecailabs.hexquill.charwarp.core.ReflectionDetector;

import java.util.ArrayList;
import java.util.List;

import static burp.api.montoya.scanner.AuditResult.auditResult;
import static burp.api.montoya.scanner.audit.issues.AuditIssue.auditIssue;

public class CharwarpActiveScanCheck implements ActiveScanCheck {

    private static final String ISSUE_NAME = "Charset normalization filter bypass (charwarp)";

    @Override
    public String checkName() {
        return "charwarp charset normalization";
    }

    @Override
    public AuditResult doCheck(HttpRequestResponse baseRequestResponse, AuditInsertionPoint auditInsertionPoint, Http http) {
        List<AuditIssue> issues = new ArrayList<>();
        for (String payload : PayloadMangler.probePayloads()) {
            HttpRequest request = auditInsertionPoint.buildHttpRequestWithPayload(ByteArray.byteArray(payload));
            HttpRequestResponse result = http.sendRequest(request);
            HttpResponse response = result.response();
            String body = response == null ? "" : response.bodyToString();
            if (ReflectionDetector.transformedReflected(payload, body)) {
                issues.add(auditIssue(
                        ISSUE_NAME,
                        "The application transformed a non-ASCII Unicode payload into its dangerous ASCII "
                                + "equivalent and reflected it in the response. A filter or WAF that inspects the raw "
                                + "input before this transformation can be bypassed.",
                        "Normalize and canonicalise all input before validation, and re-apply output encoding "
                                + "after any charset conversion rather than before.",
                        baseRequestResponse.request().url(),
                        AuditIssueSeverity.HIGH,
                        AuditIssueConfidence.FIRM,
                        "Best-fit charset mappings and Unicode compatibility normalization (NFKC/NFKD) can turn "
                                + "benign-looking characters into structural metacharacters such as < > \" ' and /.",
                        "Validate after canonicalisation; prefer strict allow-lists over metacharacter blocklists.",
                        AuditIssueSeverity.HIGH,
                        result));
                break;
            }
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
