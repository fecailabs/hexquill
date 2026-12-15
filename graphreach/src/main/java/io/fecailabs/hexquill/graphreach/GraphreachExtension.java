package io.fecailabs.hexquill.graphreach;

import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;
import burp.api.montoya.scanner.scancheck.ScanCheckType;
import io.fecailabs.hexquill.graphreach.scan.GraphreachPassiveScanCheck;

public class GraphreachExtension implements BurpExtension {

    @Override
    public void initialize(MontoyaApi api) {
        api.extension().setName("graphreach");
        api.scanner().registerPassiveScanCheck(new GraphreachPassiveScanCheck(), ScanCheckType.PER_REQUEST);
        api.logging().logToOutput("graphreach loaded: GraphQL endpoint, introspection and field exposure surfacing");
    }
}
