package org.carbonaware;

import org.cloudbus.cloudsim.brokers.DatacenterBroker;
import org.cloudbus.cloudsim.brokers.DatacenterBrokerSimple;
import org.cloudbus.cloudsim.cloudlets.Cloudlet;
import org.cloudbus.cloudsim.cloudlets.CloudletSimple;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.datacenters.Datacenter;
import org.cloudbus.cloudsim.datacenters.DatacenterSimple;
import org.cloudbus.cloudsim.hosts.Host;
import org.cloudbus.cloudsim.hosts.HostSimple;
import org.cloudbus.cloudsim.resources.Pe;
import org.cloudbus.cloudsim.resources.PeSimple;
import org.cloudbus.cloudsim.utilizationmodels.UtilizationModelDynamic;
import org.cloudbus.cloudsim.utilizationmodels.UtilizationModelFull;
import org.cloudbus.cloudsim.vms.Vm;
import org.cloudbus.cloudsim.vms.VmSimple;
import org.cloudsimplus.builders.tables.CloudletsTableBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SimulationRunner {

    private static final int HOSTS = 2;
    private static final int HOST_PES = 8;
    private static final int VMS = 4;
    private static final int VM_PES = 2;
    private static final int CLOUDLETS = 8;
    private static final int CLOUDLET_PES = 2;
    private static final int CLOUDLET_LENGTH = 80000; // Increased length for mid-execution migration

    public static void main(String[] args) {
        new SimulationRunner();
    }

    private SimulationRunner() {
        // 1. Initialize CloudSim
        CloudSim simulation = new CloudSim();

        // 2. Create dirty Datacenter
        Datacenter datacenter0 = createDatacenter(simulation, "Datacenter_Dirty_Grid");

        // 3. Setup Metrics Server and hook it to GreenAllocationPolicy
        MetricsServer metricsServer = new MetricsServer();
        GreenAllocationPolicy greenPolicy = new GreenAllocationPolicy(metricsServer);

        // Create clean Datacenter with the Green policy
        Datacenter datacenter1 = createDatacenter(simulation, "Datacenter_Clean_Grid", greenPolicy);
        
        // Update MetricsServer with correct Datacenters
        metricsServer.setDatacenters(datacenter0, datacenter1);

        // 4. Create Broker to manage VMs and Cloudlets
        DatacenterBroker broker = new DatacenterBrokerSimple(simulation);

        // 5. Create VMs and assign to broker
        List<Vm> vmList = createVms();
        broker.submitVmList(vmList);

        // 6. Create Cloudlets (Tasks) and map to VMs
        List<Cloudlet> cloudletList = createCloudlets();
        broker.submitCloudletList(cloudletList);

        // 7. Execute Simulation with periodic carbon checks
        final boolean[] flag = {false};
        simulation.addOnClockTickListener(info -> {
            if (info.getTime() >= 80.0 && !flag[0]) {
                flag[0] = true;
                System.out.println("\n---------------------------------------------------------");
                System.out.println("*** CARBON SPIKE DETECTED at T=" + info.getTime() + "s in US-West! ***");
                System.out.println("*** Initiating Dynamic Live Migration of VMs...       ***");
                System.out.println("---------------------------------------------------------\n");

                for (Vm vm : vmList) {
                    Host targetHost = datacenter0.getHostList().get((int) (vm.getId() % HOSTS)); // Find host in alternate datacetner safely
                    
                    if (targetHost != null) {
                        try {
                            // Request migration manually across nodes
                            vm.getHost().getDatacenter().requestVmMigration(vm, targetHost);
                        } catch (Exception e) {
                            System.out.println("Could not migrate Vm " + vm.getId());
                        }
                    }
                }
            }
        });

        simulation.start();

        // 8. Output results
        List<Cloudlet> finishedCloudlets = broker.getCloudletFinishedList();
        new CloudletsTableBuilder(finishedCloudlets).build();
    }

    private Datacenter createDatacenter(CloudSim simulation, String name, org.cloudbus.cloudsim.allocationpolicies.VmAllocationPolicy policy) {
        List<Host> hostList = new ArrayList<>(HOSTS);
        for (int i = 0; i < HOSTS; i++) {
            List<Pe> peList = new ArrayList<>(HOST_PES);
            for (int j = 0; j < HOST_PES; j++) {
                peList.add(new PeSimple(1000)); // 1000 MIPS
            }
            Host host = new HostSimple(10000, 1000000, 1000000, peList);
            hostList.add(host);
        }
        Datacenter dc = new DatacenterSimple(simulation, hostList, policy);
        dc.setName(name);
        return dc;
    }

    private Datacenter createDatacenter(CloudSim simulation, String name) {
        return createDatacenter(simulation, name, new org.cloudbus.cloudsim.allocationpolicies.VmAllocationPolicySimple());
    }

    private List<Vm> createVms() {
        List<Vm> list = new ArrayList<>(VMS);
        for (int i = 0; i < VMS; i++) {
            Vm vm = new VmSimple(1000, VM_PES);
            vm.setRam(1000).setBw(1000).setSize(10000);
            list.add(vm);
        }
        return list;
    }

    private List<Cloudlet> createCloudlets() {
        List<Cloudlet> list = new ArrayList<>(CLOUDLETS);
        UtilizationModelFull fullUtilization = new UtilizationModelFull();
        UtilizationModelDynamic dynamicUtilization = new UtilizationModelDynamic(0.5);

        for (int i = 0; i < CLOUDLETS; i++) {
            Cloudlet cloudlet = new CloudletSimple(CLOUDLET_LENGTH, CLOUDLET_PES);
            cloudlet.setUtilizationModelCpu(fullUtilization);
            cloudlet.setUtilizationModelRam(dynamicUtilization);
            cloudlet.setUtilizationModelBw(dynamicUtilization);
            list.add(cloudlet);
        }
        return list;
    }
}
