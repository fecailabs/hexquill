package io.fecailabs.hexquill.quicverge;

import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;
import burp.api.montoya.scanner.scancheck.ScanCheckType;
import io.fecailabs.hexquill.quicverge.scan.QuicvergePassiveScanCheck;

public class QuicvergeExtension implements BurpExtension {

    @Override
    public void initialize(MontoyaApi api) {
        api.extension().setName("quicverge");
        api.scanner().registerPassiveScanCheck(new QuicvergePassiveScanCheck(), ScanCheckType.PER_HOST);
        api.logging().logToOutput("quicverge loaded: HTTP/3 advertisement and downgrade-desync surfacing");
    }
}
