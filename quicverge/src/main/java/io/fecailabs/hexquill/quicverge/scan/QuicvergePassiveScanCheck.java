package io.fecailabs.hexquill.quicverge.scan;

import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.responses.HttpResponse;
import burp.api.montoya.scanner.AuditResult;
import burp.api.montoya.scanner.ConsolidationAction;
import burp.api.montoya.scanner.audit.issues.AuditIssue;
import burp.api.montoya.scanner.audit.issues.AuditIssueConfidence;
import burp.api.montoya.scanner.audit.issues.AuditIssueSeverity;
import burp.api.montoya.scanner.scancheck.PassiveScanCheck;
import io.fecailabs.hexquill.quicverge.core.AltSvc;

import java.util.ArrayList;
import java.util.List;

import static burp.api.montoya.scanner.AuditResult.auditResult;
import static burp.api.montoya.scanner.audit.issues.AuditIssue.auditIssue;

public class QuicvergePassiveScanCheck implements PassiveScanCheck {

    private static final String ISSUE_NAME = "HTTP/3 advertised: test downgrade desync (quicverge)";

    @Override
    public String checkName() {
        return "quicverge http3 advertisement";
    }

    @Override
    public AuditResult doCheck(HttpRequestResponse baseRequestResponse) {
        List<AuditIssue> issues = new ArrayList<>();
        HttpResponse response = baseRequestResponse.response();
        if (response != null) {
            String altSvc = response.headerValue("Alt-Svc");
            if (AltSvc.advertisesHttp3(altSvc)) {
                issues.add(auditIssue(
                        ISSUE_NAME,
                        "The server advertises HTTP/3 via Alt-Svc (" + altSvc + "). Where a front end speaks "
                                + "HTTP/3 but downgrades to HTTP/1.1 for the back end, HTTP/3-forbidden headers such "
                                + "as Transfer-Encoding can be smuggled across the translation boundary.",
                        "Ensure the HTTP/3 front end strips connection-specific and Transfer-Encoding headers before "
                                + "forwarding, and that the back end rejects ambiguous message framing.",
                        baseRequestResponse.request().url(),
                        AuditIssueSeverity.INFORMATION,
                        AuditIssueConfidence.CERTAIN,
                        "HTTP/3 runs over QUIC and forbids connection-level headers; desync risk arises in the "
                                + "downgrade from HTTP/3 to older HTTP versions.",
                        "Verify framing is unambiguous end to end after any protocol downgrade.",
                        AuditIssueSeverity.INFORMATION,
                        baseRequestResponse));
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
