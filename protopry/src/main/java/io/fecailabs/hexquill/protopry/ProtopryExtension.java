package io.fecailabs.hexquill.protopry;

import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;
import burp.api.montoya.scanner.scancheck.ScanCheckType;
import io.fecailabs.hexquill.protopry.scan.ProtopryPassiveScanCheck;

public class ProtopryExtension implements BurpExtension {

    @Override
    public void initialize(MontoyaApi api) {
        api.extension().setName("protopry");
        api.scanner().registerPassiveScanCheck(new ProtopryPassiveScanCheck(), ScanCheckType.PER_REQUEST);
        api.logging().logToOutput("protopry loaded: gRPC-Web framing and protobuf wire decoding");
    }
}
