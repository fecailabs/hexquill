package io.fecailabs.hexquill.protopry.scan;

import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.http.message.responses.HttpResponse;
import burp.api.montoya.scanner.AuditResult;
import burp.api.montoya.scanner.ConsolidationAction;
import burp.api.montoya.scanner.audit.issues.AuditIssue;
import burp.api.montoya.scanner.audit.issues.AuditIssueConfidence;
import burp.api.montoya.scanner.audit.issues.AuditIssueSeverity;
import burp.api.montoya.scanner.scancheck.PassiveScanCheck;
import io.fecailabs.hexquill.protopry.core.GrpcWeb;
import io.fecailabs.hexquill.protopry.core.Protobuf;

import java.util.ArrayList;
import java.util.List;

import static burp.api.montoya.scanner.AuditResult.auditResult;
import static burp.api.montoya.scanner.audit.issues.AuditIssue.auditIssue;

public class ProtopryPassiveScanCheck implements PassiveScanCheck {

    @Override
    public String checkName() {
        return "protopry grpc-web decoding";
    }

    @Override
    public AuditResult doCheck(HttpRequestResponse baseRequestResponse) {
        List<AuditIssue> issues = new ArrayList<>();
        HttpRequest request = baseRequestResponse.request();
        HttpResponse response = baseRequestResponse.response();

        String requestType = request.headerValue("Content-Type");
        String responseType = response == null ? null : response.headerValue("Content-Type");
        String contentType = GrpcWeb.isGrpcWeb(requestType) ? requestType : responseType;
        if (!GrpcWeb.isGrpcWeb(contentType)) {
            return auditResult(issues);
        }

        boolean text = GrpcWeb.isTextVariant(contentType);
        byte[] requestBytes = GrpcWeb.normalize(request.body().getBytes(), text);
        byte[] responseBytes = response == null
                ? new byte[0]
                : GrpcWeb.normalize(response.body().getBytes(), text);

        int requestFields = fieldCount(requestBytes);
        int responseFrames = GrpcWeb.decodeFrames(responseBytes).size();

        issues.add(auditIssue(
                "gRPC-Web endpoint (protopry)",
                "A gRPC-Web message was observed (Content-Type " + contentType + "). The request decoded to "
                        + requestFields + " top-level protobuf field(s) and the response to " + responseFrames
                        + " frame(s). Binary gRPC-Web traffic is opaque to most tooling, so these fields are "
                        + "worth tampering with manually for authorization and validation flaws.",
                "Validate and authorise every gRPC method and field server-side; do not rely on the client "
                        + "being the generated stub.",
                request.url(),
                AuditIssueSeverity.INFORMATION,
                AuditIssueConfidence.CERTAIN,
                null,
                null,
                AuditIssueSeverity.INFORMATION,
                baseRequestResponse));

        return auditResult(issues);
    }

    private int fieldCount(byte[] body) {
        List<GrpcWeb.Frame> frames = GrpcWeb.decodeFrames(body);
        int count = 0;
        for (GrpcWeb.Frame frame : frames) {
            if (!frame.isTrailer()) {
                count += Protobuf.decode(frame.payload()).size();
            }
        }
        return count;
    }

    @Override
    public ConsolidationAction consolidateIssues(AuditIssue newIssue, AuditIssue existingIssue) {
        return existingIssue.name().equals(newIssue.name())
                ? ConsolidationAction.KEEP_EXISTING
                : ConsolidationAction.KEEP_BOTH;
    }
}
