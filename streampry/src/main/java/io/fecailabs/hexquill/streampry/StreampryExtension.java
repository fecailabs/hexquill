package io.fecailabs.hexquill.streampry;

import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;
import burp.api.montoya.scanner.scancheck.ScanCheckType;
import io.fecailabs.hexquill.streampry.scan.StreampryPassiveScanCheck;

public class StreampryExtension implements BurpExtension {

    @Override
    public void initialize(MontoyaApi api) {
        api.extension().setName("streampry");
        api.scanner().registerPassiveScanCheck(new StreampryPassiveScanCheck(), ScanCheckType.PER_REQUEST);
        api.logging().logToOutput("streampry loaded: Server-Sent Events parsing and risk surfacing");
    }
}
