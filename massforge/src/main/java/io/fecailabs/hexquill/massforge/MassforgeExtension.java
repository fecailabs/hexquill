package io.fecailabs.hexquill.massforge;

import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;
import burp.api.montoya.scanner.scancheck.ScanCheckType;
import io.fecailabs.hexquill.massforge.scan.MassforgeActiveScanCheck;

public class MassforgeExtension implements BurpExtension {

    @Override
    public void initialize(MontoyaApi api) {
        api.extension().setName("massforge");
        api.scanner().registerActiveScanCheck(new MassforgeActiveScanCheck(), ScanCheckType.PER_REQUEST);
        api.logging().logToOutput("massforge loaded: JSON mass assignment radar");
    }
}
