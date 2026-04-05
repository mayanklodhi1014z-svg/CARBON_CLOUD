package org.carbonaware;

import org.cloudbus.cloudsim.datacenters.Datacenter;
import org.cloudbus.cloudsim.hosts.Host;
import org.cloudbus.cloudsim.vms.Vm;
import org.cloudbus.cloudsim.allocationpolicies.VmAllocationPolicyAbstract;
import java.util.Optional;

public class GreenAllocationPolicy extends VmAllocationPolicyAbstract {

    private MetricsServer metricsServer;

    public GreenAllocationPolicy(MetricsServer metricsServer) {
        this.metricsServer = metricsServer;
    }

    /**
     * Overrides the defaultFindHostForVm method to implement carbon-aware scheduling logic.
     * Selects the greenest datacenter and finds a suitable host within it.
     */
    @Override
    protected Optional<Host> defaultFindHostForVm(Vm vm) {
        // Query the metrics server for the greenest datacenter available
        Datacenter greenestDC = metricsServer.getGreenestDatacenter();

        if (greenestDC != null) {
            return greenestDC.getHostList().stream()
                    .filter(host -> host.isSuitableForVm(vm))
                    .findFirst();
        }

        // Fallback to default if no green datacenter can accommodate the VM
        return Optional.empty();
    }
}
