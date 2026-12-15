package io.fecailabs.hexquill.charwarp;

import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;
import burp.api.montoya.scanner.scancheck.ScanCheckType;
import io.fecailabs.hexquill.charwarp.scan.CharwarpActiveScanCheck;

public class CharwarpExtension implements BurpExtension {

    @Override
    public void initialize(MontoyaApi api) {
        api.extension().setName("charwarp");
        api.scanner().registerActiveScanCheck(new CharwarpActiveScanCheck(), ScanCheckType.PER_INSERTION_POINT);
        api.logging().logToOutput("charwarp loaded: charset best-fit and Unicode normalization injection");
    }
}
