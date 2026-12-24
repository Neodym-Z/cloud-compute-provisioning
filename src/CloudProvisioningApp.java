import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.util.Scanner;

public class CloudProvisioningApp {
    static LinkedList<PhysicalServer> amdRack = new LinkedList<>();
    static LinkedList<PhysicalServer> intelRack = new LinkedList<>();
    static LinkedList<PhysicalServer> ampereRack = new LinkedList<>();
    static LinkedList<ComputeInstance> activeList = new LinkedList<>();
    static Queue<ComputeInstance> pendingQueue = new Queue<>();
    static Scanner in = new Scanner(System.in);

    public static void main(String[] args) {
        loadServers("servers.txt");

        String choice = "";
        while (!choice.equals("0")) {
            System.out.println("\n=== Cloud Compute Provisioning System ===");
            System.out.println("1. Submit request");
            System.out.println("2. Process next request");
            System.out.println("3. Search / filter instances");
            System.out.println("4. Search / filter servers");
            System.out.println("5. Update instance");
            System.out.println("6. Terminate instance");
            System.out.println("7. Add server");
            System.out.println("8. Remove server");
            System.out.println("9. Reports");
            System.out.println("0. Exit");
            System.out.print("Choice: ");
            if (!in.hasNextLine()) break;
            choice = in.nextLine().trim();

            switch (choice) {
                case "1": submitRequest(); break;
                case "2": processNextRequest(); break;
                case "3": searchInstances(); break;
                case "4": searchServers(); break;
                case "5": updateInstance(); break;
                case "6": terminateInstance(); break;
                case "7": addServer(); break;
                case "8": removeServer(); break;
                case "9": showReports(); break;
                case "0": break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    // TODO: read each line, split(";"), create a PhysicalServer, addLast() to the right rack (3.0)
    static void loadServers(String fileName) {
        try {
            Scanner file = new Scanner(new File(fileName));
            while (file.hasNextLine()){
                String[] data = file.nextLine().split(";");
                String serverId= data[0];
                String cpuBrand = data[1];
                int totalCpu = Integer.parseInt(data[2]);
                double totalRam = Double.parseDouble(data[3]);
                int totalSsd = Integer.parseInt(data[4]);

            PhysicalServer p = new PhysicalServer(serverId, cpuBrand, totalCpu, totalRam, totalSsd);
            if (cpuBrand.equals("AMD")){
                amdRack.addLast(p);
            } else if (cpuBrand.equals("Intel")){
                intelRack.addLast(p);
            } else if (cpuBrand.equals("Ampere")){
                ampereRack.addLast(p);
            }
        }
            file.close();

        } catch (FileNotFoundException e) {
            System.out.println("File not found!");
        }

    }

    // TODO: build a ComputeInstance and pendingQueue.enqueue() it (4.1)
    static void submitRequest() {
        System.out.println("submitRequest: not written yet");
    }

    // TODO: pendingQueue.getFront(), find a server, allocate(), dequeue(), activeList.addLast() (4.1)
    static void processNextRequest() {
        System.out.println("processNextRequest: not written yet");
    }

    // TODO: by requestId, cpuBrand, osType or VM / Bare Metal (4.2)
    static void searchInstances() {
        System.out.println("searchInstances: not written yet");
    }

    // TODO: by serverId or available resources (4.2)
    static void searchServers() {
        System.out.println("searchServers: not written yet");
    }

    // TODO: resize a VM or change its OS, no resizing for Bare Metal (4.3)
    static void updateInstance() {
        System.out.println("updateInstance: not written yet");
    }

    // TODO: release() the server's resources and remove from activeList (4.4)
    static void terminateInstance() {
        System.out.println("terminateInstance: not written yet");
    }

    // TODO: add to the matching rack (4.1)
    static void addServer() {
        System.out.println("addServer: not written yet");
    }

    // TODO: only if empty and not picked by a pending Bare Metal request (4.4)
    static void removeServer() {
        System.out.println("removeServer: not written yet");
    }

    // TODO: fees, above-average fees, hardware, allocation, quantities, availability (4.5)
    static void showReports() {
        System.out.println("showReports: not written yet");
    }
}
