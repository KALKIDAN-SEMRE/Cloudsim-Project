package org.cloudbus.cloudsim.examples;

import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.BwProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.PeProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;
import org.cloudbus.cloudsim.VmSchedulerTimeShared;
import org.cloudbus.cloudsim.CloudletSchedulerTimeShared;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MyCloudSimulation {

    private static List<Vm> vmlist;
    private static List<Cloudlet> cloudletList;
    private static DatacenterBroker broker;

    public static void main(String[] args) {

        Log.println("Starting MyCloudSimulation - Modified Version...");

        try {
            // 1. Initialize CloudSim
            int numUsers = 1;
            Calendar calendar = Calendar.getInstance();
            boolean traceFlag = false;
            CloudSim.init(numUsers, calendar, traceFlag);

            // 2. Create Datacenter
            Datacenter datacenter = createDatacenter("Datacenter_Modified");

            // 3. Create Broker
            broker = new DatacenterBroker("Broker_Modified");
            int brokerId = broker.getId();

            // 4. Create VMs (More VMs, different specs)
            vmlist = new ArrayList<>();

            vmlist.add(new Vm(0, brokerId, 500, 1, 512, 1000, 10000, "Xen",
                    new CloudletSchedulerTimeShared()));
            vmlist.add(new Vm(1, brokerId, 1000, 2, 1024, 2000, 20000, "Xen",
                    new CloudletSchedulerTimeShared()));
            vmlist.add(new Vm(2, brokerId, 1500, 2, 2048, 3000, 30000, "Xen",
                    new CloudletSchedulerTimeShared()));
            vmlist.add(new Vm(3, brokerId, 2000, 4, 4096, 4000, 40000, "Xen",
                    new CloudletSchedulerTimeShared()));

            broker.submitGuestList(vmlist);

            // 5. Create Cloudlets (More cloudlets, no manual VM binding)
            cloudletList = new ArrayList<>();
            UtilizationModel utilizationModel = new UtilizationModelFull();

            for (int i = 0; i < 10; i++) {
                Cloudlet cloudlet = new Cloudlet(
                        i,
                        30000 + (i * 5000), // variable length
                        1,
                        300,
                        300,
                        utilizationModel,
                        utilizationModel,
                        utilizationModel
                );
                cloudlet.setUserId(brokerId);
                cloudletList.add(cloudlet);
            }

            broker.submitCloudletList(cloudletList);

            // 6. Start Simulation
            CloudSim.startSimulation();
            CloudSim.stopSimulation();

            // 7. Print Results
            List<Cloudlet> finishedCloudlets = broker.getCloudletReceivedList();
            printCloudletList(finishedCloudlets);

            Log.println("MyCloudSimulation - Modified Version finished!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Datacenter createDatacenter(String name) {

        List<Host> hostList = new ArrayList<>();

        // Create 3 Hosts with different capacities
        for (int i = 0; i < 3; i++) {

            List<Pe> peList = new ArrayList<>();
            peList.add(new Pe(new PeProvisionerSimple(1000)));
            peList.add(new Pe(new PeProvisionerSimple(1000)));
            peList.add(new Pe(new PeProvisionerSimple(2000)));

            int ram = 8192;       // 8 GB RAM
            long storage = 2000000; // 2 TB storage
            int bw = 20000;

            hostList.add(new Host(
                    new RamProvisionerSimple(ram),
                    new BwProvisionerSimple(bw),
                    storage,
                    peList,
                    new VmSchedulerTimeShared(peList)
            ));
        }

        DatacenterCharacteristics characteristics = new DatacenterCharacteristics(
                "x86",
                "Linux",
                "Xen",
                hostList,
                10.0,
                3.0,
                0.05,
                0.001,
                0.0
        );

        try {
            return new Datacenter(
                    name,
                    characteristics,
                    new VmAllocationPolicySimple(hostList),
                    new ArrayList<Storage>(),
                    0
            );
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    private static void printCloudletList(List<Cloudlet> list) {

        String indent = "    ";
        DecimalFormat dft = new DecimalFormat("###.##");

        Log.println();
        Log.println("========== CLOUDLET EXECUTION RESULTS ==========");
        Log.println("Cloudlet ID" + indent + "STATUS" + indent +
                "DataCenter ID" + indent + "VM ID" + indent +
                "Time" + indent + "Start Time" + indent + "Finish Time");

        for (Cloudlet cloudlet : list) {
            Log.print(indent + cloudlet.getCloudletId() + indent);

            if (cloudlet.getStatus() == Cloudlet.SUCCESS) {
                Log.print("SUCCESS");

                Log.println(indent + cloudlet.getResourceId()
                        + indent + cloudlet.getGuestId()
                        + indent + dft.format(cloudlet.getActualCPUTime())
                        + indent + dft.format(cloudlet.getExecStartTime())
                        + indent + dft.format(cloudlet.getFinishTime()));
            }
        }
    }
}