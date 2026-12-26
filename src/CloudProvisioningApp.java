import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

public class CloudProvisioningApp {
    static LinkedList<PhysicalServer> amdRack = new LinkedList<>();
    static LinkedList<PhysicalServer> intelRack = new LinkedList<>();
    static LinkedList<PhysicalServer> ampereRack = new LinkedList<>();
    static LinkedList<ComputeInstance> activeList = new LinkedList<>();
    static Queue<ComputeInstance> pendingQueue = new Queue<>();
    static Scanner in = new Scanner(System.in);
    static int nextRequestNo = 1;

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

    // read each line, split(";"), create a PhysicalServer, addLast() to the right rack (3.0)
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

    // build a ComputeInstance and pendingQueue.enqueue() it (4.1)
    static void submitRequest() {
        String requestId = "REQ-" + nextRequestNo;
        nextRequestNo++;
        
        System.out.print("Type (1 = VM, 2 = Bare Metal): ");
        boolean isBareMetal = in.nextLine().equals("2");
        System.out.print("CPU brand (AMD/Intel/Ampere): ");
        String cpuBrand = in.nextLine();
        if (cpuBrand.equalsIgnoreCase("AMD")){
            cpuBrand = "AMD";
        } else if (cpuBrand.equalsIgnoreCase("Intel")){
            cpuBrand = "Intel";
        } else if (cpuBrand.equalsIgnoreCase("Ampere")){
            cpuBrand = "Ampere";
        } else{
            System.out.println("Unknown CPU brand.");
            return;
        }
        System.out.print("OS (Ubuntu/Debian/Windows): ");
        String osType = in.nextLine();
        int cpuCores = 0;
        double ramGB = 0;
        int ssdGB = 0;
        String serverId = "";
        if (isBareMetal){
            LinkedList<PhysicalServer> rack = amdRack;
            if (cpuBrand.equalsIgnoreCase("Intel")){
                rack = intelRack;
            }
            else if (cpuBrand.equalsIgnoreCase("Ampere")){
                rack = ampereRack;
            }
            System.out.println("Free Servers: ");
            PhysicalServer server = rack.getFirst();
            while (server != null){
                if (server.isEmpty()){
                    System.out.println(server + "\n");
                }
                server = rack.getNext();
            }

            System.out.println("Enter a ServerID: ");
            serverId = in.nextLine();

            PhysicalServer chosen = null;
            server = rack.getFirst();
            while (server != null){
                if (server.getServerId().equals(serverId) && server.isEmpty()){
                    chosen = server;
                }
                server = rack.getNext();
            }
            if (chosen == null){
                System.out.println("Server Not Found...");
                return;
            } else {
                cpuCores = chosen.getAvailableCpu();
                ramGB = chosen.getAvailableRam();
                ssdGB = chosen.getAvailableSsd();
                serverId = chosen.getServerId();
            }

        } else {
                System.out.print("CPU Cores: ");
                cpuCores = Integer.parseInt(in.nextLine());
                System.out.print("RAM: ");
                ramGB = Double.parseDouble(in.nextLine());
                System.out.print("SSD: ");
                ssdGB = Integer.parseInt(in.nextLine());
                if (cpuCores < 1 || ramGB <= 0 || ssdGB < 1){
                    System.out.println("CPU, RAM and SSD must be more than 0.");
                    return;
                }
        }


        ComputeInstance rq = new ComputeInstance(requestId, cpuBrand, osType, cpuCores, ramGB, ssdGB, isBareMetal, serverId);
        pendingQueue.enqueue(rq);
        System.out.println("Request " + requestId + " submitted.");
    }

    // pendingQueue.getFront(), find a server, allocate(), dequeue(), activeList.addLast() (4.1)
    static void processNextRequest() {
        // get the request, check if null
        ComputeInstance rq = pendingQueue.getFront();
        if (pendingQueue.getFront() == null){
            System.out.println("No pending requests.");
            return;
        }
        // find desired cpu for rack
        LinkedList<PhysicalServer> rack = amdRack;
        if (rq.getCpuBrand().equals("Intel")){
            rack = intelRack;
        } else if (rq.getCpuBrand().equals("Ampere")){
            rack = ampereRack;
        }
        // round 1: servers already in use, fewest free cores
        PhysicalServer best = null;
        PhysicalServer server = rack.getFirst();
        if (rq.isBareMetal()){
            while (server != null){
                if (server.getServerId().equals(rq.getAssignedServerId()) && server.isEmpty()){
                    best = server;
                }
                server = rack.getNext();
            }
        } else {
                while (server != null){
                if (!server.isEmpty() && server.canAllocate(rq.getCpuCores(), rq.getRamGB(), rq.getSsdGB())){
                    if (best == null || server.getAvailableCpu() < best.getAvailableCpu()){
                        best = server;
                }
            }
            server = rack.getNext();
        }
        if (best == null){
            server = rack.getFirst();
            while (server != null){
                if (server.isEmpty() && server.canAllocate(rq.getCpuCores(), rq.getRamGB(), rq.getSsdGB())){
                    if (best == null || server.getAvailableCpu() < best.getAvailableCpu()){
                        best = server;
                    }
                }
                server = rack.getNext();
            }
        }
        }


        if (best == null){
            System.out.println("No Available Servers...");
            return;
        } else{
            best.allocate(rq.getCpuCores(), rq.getRamGB(),rq.getSsdGB());
            rq.setAssignedServerId(best.getServerId());
            pendingQueue.dequeue();
            activeList.addLast(rq);
            System.out.println(rq.getRequestId() + " is now running on " + best.getServerId());
        }

    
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
        System.out.print("Server ID: ");
        String serverId = in.nextLine();
        System.out.print("CPU brand (AMD/Intel/Ampere): ");
        String cpuBrand = in.nextLine();
        System.out.print("CPU Cores: ");
        int totalCpu = Integer.parseInt(in.nextLine());
        System.out.print("Ram in GB: ");
        double totalRam = Double.parseDouble(in.nextLine());      
        System.out.print("SSD in GB: ");
        int totalSsd = Integer.parseInt(in.nextLine());

        PhysicalServer p = new PhysicalServer(serverId, cpuBrand, totalCpu, totalRam, totalSsd);

        if (p.getCpuBrand().equalsIgnoreCase("Intel")){
            intelRack.addLast(p);
        } else if(p.getCpuBrand().equalsIgnoreCase("AMD")){
            amdRack.addLast(p);
        } else if(p.getCpuBrand().equalsIgnoreCase("Ampere")){
            ampereRack.addLast(p);
        } else{
            System.out.println("Unknown CPU Brand");
            return;
        }
        System.out.println("Server " + serverId + " added successfully.");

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
