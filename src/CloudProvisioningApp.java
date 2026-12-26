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
            if (!in.hasNextLine())
                break;
            choice = in.nextLine().trim();

            switch (choice) {
                case "1":
                    submitRequest();
                    break;
                case "2":
                    processNextRequest();
                    break;
                case "3":
                    searchInstances();
                    break;
                case "4":
                    searchServers();
                    break;
                case "5":
                    updateInstance();
                    break;
                case "6":
                    terminateInstance();
                    break;
                case "7":
                    addServer();
                    break;
                case "8":
                    removeServer();
                    break;
                case "9":
                    showReports();
                    break;
                case "0":
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // read each line, split(";"), create a PhysicalServer, addLast() to the right
    // rack (3.0)
    static void loadServers(String fileName) {
        try {
            Scanner file = new Scanner(new File(fileName));
            while (file.hasNextLine()) {
                String[] data = file.nextLine().split(";");
                String serverId = data[0];
                String cpuBrand = data[1];
                int totalCpu = Integer.parseInt(data[2]);
                double totalRam = Double.parseDouble(data[3]);
                int totalSsd = Integer.parseInt(data[4]);

                PhysicalServer p = new PhysicalServer(serverId, cpuBrand, totalCpu, totalRam, totalSsd);
                if (cpuBrand.equals("AMD")) {
                    amdRack.addLast(p);
                } else if (cpuBrand.equals("Intel")) {
                    intelRack.addLast(p);
                } else if (cpuBrand.equals("Ampere")) {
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
        if (cpuBrand.equalsIgnoreCase("AMD")) {
            cpuBrand = "AMD";
        } else if (cpuBrand.equalsIgnoreCase("Intel")) {
            cpuBrand = "Intel";
        } else if (cpuBrand.equalsIgnoreCase("Ampere")) {
            cpuBrand = "Ampere";
        } else {
            System.out.println("Unknown CPU brand.");
            return;
        }
        System.out.print("OS (Ubuntu/Debian/Windows): ");
        String osType = in.nextLine();
        int cpuCores = 0;
        double ramGB = 0;
        int ssdGB = 0;
        String serverId = "";
        if (isBareMetal) {
            LinkedList<PhysicalServer> rack = amdRack;
            if (cpuBrand.equalsIgnoreCase("Intel")) {
                rack = intelRack;
            } else if (cpuBrand.equalsIgnoreCase("Ampere")) {
                rack = ampereRack;
            }
            System.out.println("Free Servers: ");
            PhysicalServer server = rack.getFirst();
            while (server != null) {
                if (server.isEmpty()) {
                    System.out.println(server + "\n");
                }
                server = rack.getNext();
            }

            System.out.println("Enter a ServerID: ");
            serverId = in.nextLine();

            PhysicalServer chosen = null;
            server = rack.getFirst();
            while (server != null) {
                if (server.getServerId().equals(serverId) && server.isEmpty()) {
                    chosen = server;
                }
                server = rack.getNext();
            }
            if (chosen == null) {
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
            if (cpuCores < 1 || ramGB <= 0 || ssdGB < 1) {
                System.out.println("CPU, RAM and SSD must be more than 0.");
                return;
            }
        }

        ComputeInstance rq = new ComputeInstance(requestId, cpuBrand, osType, cpuCores, ramGB, ssdGB, isBareMetal,
                serverId);
        pendingQueue.enqueue(rq);
        System.out.println("Request " + requestId + " submitted.");
    }

    // pendingQueue.getFront(), find a server, allocate(), dequeue(),
    // activeList.addLast() (4.1)
    static void processNextRequest() {
        // get the request, check if null
        ComputeInstance rq = pendingQueue.getFront();
        if (pendingQueue.getFront() == null) {
            System.out.println("No pending requests.");
            return;
        }
        // find desired cpu for rack
        LinkedList<PhysicalServer> rack = amdRack;
        if (rq.getCpuBrand().equals("Intel")) {
            rack = intelRack;
        } else if (rq.getCpuBrand().equals("Ampere")) {
            rack = ampereRack;
        }
        // round 1: servers already in use, fewest free cores
        PhysicalServer best = null;
        PhysicalServer server = rack.getFirst();
        if (rq.isBareMetal()) {
            while (server != null) {
                if (server.getServerId().equals(rq.getAssignedServerId()) && server.isEmpty()) {
                    best = server;
                }
                server = rack.getNext();
            }
        } else {
            while (server != null) {
                if (!server.isEmpty() && server.canAllocate(rq.getCpuCores(), rq.getRamGB(), rq.getSsdGB())) {
                    if (best == null || server.getAvailableCpu() < best.getAvailableCpu()) {
                        best = server;
                    }
                }
                server = rack.getNext();
            }
            if (best == null) {
                server = rack.getFirst();
                while (server != null) {
                    if (server.isEmpty() && server.canAllocate(rq.getCpuCores(), rq.getRamGB(), rq.getSsdGB())) {
                        if (best == null || server.getAvailableCpu() < best.getAvailableCpu()) {
                            best = server;
                        }
                    }
                    server = rack.getNext();
                }
            }
        }

        if (best == null) {
            System.out.println("No Available Servers...");
            return;
        } else {
            best.allocate(rq.getCpuCores(), rq.getRamGB(), rq.getSsdGB());
            rq.setAssignedServerId(best.getServerId());
            pendingQueue.dequeue();
            activeList.addLast(rq);
            System.out.println(rq.getRequestId() + " is now running on " + best.getServerId());
        }

    }

    // TODO: show all, or search by id / brand / os / vm or bare metal (4.2)
    static void searchInstances() {
        System.out.println("1. Show all instances");
        System.out.println("2. Search by instance ID");
        System.out.println("3. Search by brand");
        System.out.println("4. Search by OS");
        System.out.println("5. Search by VM");
        System.out.println("6. Search by Bare Metal");
        System.out.println("0. Exit");
        String choice = "";
        while (!choice.equals("0")) {
            ComputeInstance temp;
            if (!in.hasNextLine())
                break;
            choice = in.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.println("Showing all instances: ");
                    temp = activeList.getFirst();
                    while (temp != null) {
                        System.out.println(temp + "\n");
                        temp = activeList.getNext();
                    }
                    return;

                case "2":
                    System.out.println("Enter instance/request ID: ");
                    choice = in.nextLine();
                    System.out.println("Searching by ID " + choice + ":");
                    temp = activeList.getFirst();
                    while (temp != null) {
                        if (temp.getRequestId().equalsIgnoreCase(choice)) {
                            System.out.println(temp + "\n");
                        }
                        temp = activeList.getNext();
                    }
                    return;

                case "3":
                    System.out.println("Enter CPU brand: ");
                    choice = in.nextLine();
                    System.out.println("Searching by CPU brand  " + choice + ":");
                    temp = activeList.getFirst();
                    while (temp != null) {
                        if (temp.getCpuBrand().equalsIgnoreCase(choice)) {
                            System.out.println(temp + "\n");
                        }
                        temp = activeList.getNext();
                    }
                    return;

                case "4":
                    System.out.println("Enter OS: ");
                    choice = in.nextLine();
                    System.out.println("Searching by OS " + choice + ":");
                    temp = activeList.getFirst();
                    while (temp != null) {
                        if (temp.getOsType().equalsIgnoreCase(choice)) {
                            System.out.println(temp + "\n");
                        }
                        temp = activeList.getNext();
                    }
                    return;

                case "5":
                    System.out.println("Searching by VM: ");
                    temp = activeList.getFirst();
                    while (temp != null) {
                        if (!temp.isBareMetal()) {
                            System.out.println(temp + "\n");
                        }
                        temp = activeList.getNext();
                    }
                    return;

                case "6":
                    System.out.println("Searching by bare metal: ");
                    temp = activeList.getFirst();
                    while (temp != null) {
                        if (temp.isBareMetal()) {
                            System.out.println(temp + "\n");
                        }
                        temp = activeList.getNext();
                    }
                    return;

                case "0":
                    return;
                default:
                    System.out.println("Invalid choice.");
                    return;
            }
        }
    }

    // TODO: show all, or search by id / free cpu ram ssd, all 3 racks (4.2)
    static void searchServers() {
        System.out.println("1. Show all servers");
        System.out.println("2. Search by server ID");
        System.out.println("3. Search by available CPU");
        System.out.println("4. Search by available RAM");
        System.out.println("5. Search by available SSD");
        System.out.println("0. Exit");
        String choice = "";
        int intchoice = -1;
        double doublechoice = 0.0;
        while (!choice.equals("0")) {
            PhysicalServer temp;
            if (!in.hasNextLine())
                break;
            choice = in.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.println("Showing all servers:");
                    // AMD RACK
                    temp = amdRack.getFirst();
                    while (temp != null) {
                        System.out.println(temp + "\n");
                        temp = amdRack.getNext();
                    }

                    // INTEL RACK
                    temp = intelRack.getFirst();
                    while (temp != null) {
                        System.out.println(temp + "\n");
                        temp = intelRack.getNext();
                    }

                    // AMPERE RACK
                    temp = ampereRack.getFirst();
                    while (temp != null) {
                        System.out.println(temp + "\n");
                        temp = ampereRack.getNext();
                    }

                    return;

                case "2":
                    System.out.println("Enter Server ID: ");
                    choice = in.nextLine();
                    System.out.println("Searching by ID " + choice + ":");
                    // AMD RACK
                    temp = amdRack.getFirst();
                    while (temp != null) {
                        if (choice.equalsIgnoreCase(temp.getServerId())) {
                            System.out.println("Search found!\n");
                            System.out.println(temp + "\n");
                            return;
                        }
                        temp = amdRack.getNext();
                    }

                    // INTEL RACK
                    temp = intelRack.getFirst();
                    while (temp != null) {
                        if (choice.equalsIgnoreCase(temp.getServerId())) {
                            System.out.println("Search found!\n");
                            System.out.println(temp + "\n");
                            return;
                        }
                        temp = intelRack.getNext();
                    }

                    // AMPERE RACK
                    temp = ampereRack.getFirst();
                    while (temp != null) {
                        if (choice.equalsIgnoreCase(temp.getServerId())) {
                            System.out.println("Search found!\n");
                            System.out.println(temp + "\n");
                            return;
                        }
                        temp = ampereRack.getNext();
                    }
                    System.out.println("Search not found.");
                    return;

                case "3":
                    System.out.println("Enter available CPU amount: ");
                    intchoice = in.nextInt();
                    in.nextLine();
                    System.out.println("Searching by CPU amount " + choice + ":");
                    // AMD RACK
                    temp = amdRack.getFirst();
                    while (temp != null) {
                        if (intchoice == temp.getAvailableCpu()) {
                            System.out.println("Search found!\n");
                            System.out.println(temp + "\n");
                            return;
                        }
                        temp = amdRack.getNext();
                    }

                    // INTEL RACK
                    temp = intelRack.getFirst();
                    while (temp != null) {
                        if (intchoice == temp.getAvailableCpu()) {
                            System.out.println("Search found!\n");
                            System.out.println(temp + "\n");
                            return;
                        }
                        temp = intelRack.getNext();
                    }

                    // AMPERE RACK
                    temp = ampereRack.getFirst();
                    while (temp != null) {
                        if (intchoice == temp.getAvailableCpu()) {
                            System.out.println("Search found!\n");
                            System.out.println(temp + "\n");
                            return;
                        }
                        temp = ampereRack.getNext();
                    }
                    System.out.println("Search not found.");
                    return;

                case "4":
                    System.out.println("Enter available RAM amount: ");
                    doublechoice = in.nextDouble();
                    in.nextLine();
                    System.out.println("Searching by RAM amount " + choice + ":");
                    // AMD RACK
                    temp = amdRack.getFirst();
                    while (temp != null) {
                        if (doublechoice == temp.getAvailableRam()) {
                            System.out.println("Search found!\n");
                            System.out.println(temp + "\n");
                            return;
                        }
                        temp = amdRack.getNext();
                    }

                    // INTEL RACK
                    temp = intelRack.getFirst();
                    while (temp != null) {
                        if (doublechoice == temp.getAvailableRam()) {
                            System.out.println("Search found!\n");
                            System.out.println(temp + "\n");
                            return;
                        }
                        temp = intelRack.getNext();
                    }

                    // AMPERE RACK
                    temp = ampereRack.getFirst();
                    while (temp != null) {
                        if (doublechoice == temp.getAvailableRam()) {
                            System.out.println("Search found!\n");
                            System.out.println(temp + "\n");
                            return;
                        }
                        temp = ampereRack.getNext();
                    }
                    System.out.println("Search not found.");
                    return;

                case "5":
                    System.out.println("Enter available SSD amount: ");
                    intchoice = in.nextInt();
                    in.nextLine();
                    System.out.println("Searching by SSD amount " + choice + ":");
                    // AMD RACK
                    temp = amdRack.getFirst();
                    while (temp != null) {
                        if (intchoice == temp.getAvailableSsd()) {
                            System.out.println("Search found!\n");
                            System.out.println(temp + "\n");
                            return;
                        }
                        temp = amdRack.getNext();
                    }

                    // INTEL RACK
                    temp = intelRack.getFirst();
                    while (temp != null) {
                        if (intchoice == temp.getAvailableSsd()) {
                            System.out.println("Search found!\n");
                            System.out.println(temp + "\n");
                            return;
                        }
                        temp = intelRack.getNext();
                    }

                    // AMPERE RACK
                    temp = ampereRack.getFirst();
                    while (temp != null) {
                        if (intchoice == temp.getAvailableSsd()) {
                            System.out.println("Search found!\n");
                            System.out.println(temp + "\n");
                            return;
                        }
                        temp = ampereRack.getNext();
                    }
                    System.out.println("Search not found.");
                    return;

                case "0":
                    return;
                default:
                    System.out.println("Invalid choice.");
                    return;
            }
        }

    }

    // TODO: resize a VM or change its OS, no resizing for Bare Metal (4.3)
    static void updateInstance() {
        System.out.print("Request ID: ");
        String requestId = in.nextLine();

        ComputeInstance instanceFound = null;
        ComputeInstance instance = activeList.getFirst();
        while (instance != null){
            if (instance.getRequestId().equalsIgnoreCase(requestId)){
                instanceFound = instance;
            }
            instance = activeList.getNext();
        }
            if (instanceFound == null){
                System.out.println("Instance not found...");
                return;
            }
            System.out.println(instanceFound);
        
        if (instanceFound.isBareMetal()){
            System.out.println("Updating a Bare Metal Instance is not allowed.");
            System.out.println("Please terminate the Instance and submit a new Request.");
        } else{
            System.out.print("Change: (1 = OS, 2 = CPU/RAM/SSD");
            int choice = Integer.parseInt(in.nextLine());
            if (choice == 1){
                System.out.print("Choose new OS (1: Ubuntu/2: Debian/3: Windows): ");
                int osChoice = Integer.parseInt(in.nextLine());
                if (osChoice == 1){
                    instanceFound.setOsType("Ubuntu");
                } else if(osChoice == 2){
                    instanceFound.setOsType("Debian");
                } else if(osChoice == 3){
                    instanceFound.setOsType("Windows");
                } else{
                    System.out.println("OS not supported..");
                    return;
                }
                System.out.println("OS updated to " + instanceFound.getOsType());
            } else if (choice == 2){
                System.out.print("CPU Cores:");
                int newCpu = Integer.parseInt(in.nextLine());
                System.out.print("Ram in GB: ");
                double newRam = Double.parseDouble(in.nextLine());
                System.out.print("SSD in GB: ");
                int newSSD = Integer.parseInt(in.nextLine());
                if (newCpu < 1 || newRam <= 0 || newSSD < 1){
                    System.out.println("CPU, RAM and SSD must be more than 0.");
                    return;
                }
                LinkedList<PhysicalServer> rack = amdRack;
                if (instanceFound.getCpuBrand().equals("Intel")){
                    rack = intelRack;
                } else if (instanceFound.getCpuBrand().equals("Ampere")){
                    rack = ampereRack;
                }
                PhysicalServer server = rack.getFirst();
                PhysicalServer serverFound = null;
                while (server != null){
                    if (server.getServerId().equals(instanceFound.getAssignedServerId())){
                        serverFound = server;
                    }
                    server = rack.getNext();
                }
                int cpuDiff = newCpu - instanceFound.getCpuCores();
                double ramDiff = newRam - instanceFound.getRamGB();
                int ssdDiff = newSSD - instanceFound.getSsdGB();
                if (serverFound.canAllocate(cpuDiff, ramDiff, ssdDiff)){
                    serverFound.allocate(cpuDiff, ramDiff, ssdDiff);
                    instanceFound.setCpuCores(newCpu);
                    instanceFound.setRamGB(newRam);
                    instanceFound.setSsdGB(newSSD);
                    System.out.println("Instance Updated.");
                } else{
                    System.out.print("Not enough resources on " + serverFound.getServerId());
                }


            }
        }
    }

    // TODO: find it, release() the server, remove from activeList (4.4)
    static void terminateInstance() {
        System.out.println("Enter request ID: ");
        String choice = "";
        choice = in.nextLine();
        System.out.println("Terminating " + choice + ":");
        ComputeInstance temp;
        LinkedList<ComputeInstance> tempList = new LinkedList<>();
        boolean deleted = false;
        temp = activeList.removeLast();
        while (temp != null) {
            System.out.println(temp + "\n");
            if (temp.getRequestId().equalsIgnoreCase(choice)) {
                String assignedServer = temp.getAssignedServerId();

                // AMD RACK
                PhysicalServer temp2 = amdRack.getFirst();
                while (temp2 != null) {
                    if (assignedServer.equalsIgnoreCase(temp2.getServerId())) {
                        temp2.release(temp.getCpuCores(), temp.getRamGB(), temp.getSsdGB());
                    }
                    temp2 = amdRack.getNext();
                    deleted = true;
                }

                // INTEL RACK
                temp2 = intelRack.getFirst();
                while (temp2 != null) {
                    if (assignedServer.equalsIgnoreCase(temp2.getServerId())) {
                        temp2.release(temp.getCpuCores(), temp.getRamGB(), temp.getSsdGB());
                    }
                    temp2 = intelRack.getNext();
                    deleted = true;
                }

                // INTEL RACK
                temp2 = ampereRack.getFirst();
                while (temp2 != null) {
                    if (assignedServer.equalsIgnoreCase(temp2.getServerId())) {
                        temp2.release(temp.getCpuCores(), temp.getRamGB(), temp.getSsdGB());
                    }
                    temp2 = ampereRack.getNext();
                    deleted = true;
                }
            } else {
                tempList.addFirst(temp);
            }
            temp = activeList.removeLast();
        }
        activeList = tempList;
        if (deleted) {
            System.out.println("Termination successful.");
        } else {
            System.out.println("Termination failed. Please try again.");
        }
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

        if (p.getCpuBrand().equalsIgnoreCase("Intel")) {
            intelRack.addLast(p);
        } else if (p.getCpuBrand().equalsIgnoreCase("AMD")) {
            amdRack.addLast(p);
        } else if (p.getCpuBrand().equalsIgnoreCase("Ampere")) {
            ampereRack.addLast(p);
        } else {
            System.out.println("Unknown CPU Brand");
            return;
        }
        System.out.println("Server " + serverId + " added successfully.");

    }

    // TODO: only remove if isEmpty() (4.4)
    static void removeServer() {
        System.out.println("Enter server ID to remove.");
        String choice = in.nextLine();
        String[] cpu = choice.split("-");
        PhysicalServer temp;
        LinkedList<PhysicalServer> tempList = new LinkedList<>();
        boolean deleted = false;
        if (cpu[0].equalsIgnoreCase("AMD")) {
            temp = amdRack.removeLast();
            while (temp != null) {
                if (!temp.getServerId().equalsIgnoreCase(choice) || (temp.getServerId().equalsIgnoreCase(choice) && !temp.isEmpty())) {
                    tempList.addFirst(temp);
                } else {
                    deleted = true;
                }
                temp = amdRack.removeLast();
            }
            amdRack = tempList;
        } 
        if (cpu[0].equalsIgnoreCase("INT")) {
            temp = intelRack.removeLast();
            while (temp != null) {

                if (!temp.getServerId().equalsIgnoreCase(choice) || (temp.getServerId().equalsIgnoreCase(choice) && !temp.isEmpty())) {
                    tempList.addFirst(temp);
                } else {
                    deleted = true;
                }
                temp = intelRack.removeLast();
            }
            intelRack = tempList;
        }
        if (cpu[0].equalsIgnoreCase("AMP")) {
            temp = ampereRack.removeLast();
            while (temp != null) {
                if (!temp.getServerId().equalsIgnoreCase(choice) || (temp.getServerId().equalsIgnoreCase(choice) && !temp.isEmpty())) {
                    tempList.addFirst(temp);
                } else {
                    deleted = true;
                }
                temp = ampereRack.removeLast();
            }
        }

         ampereRack = tempList;
            if (deleted) {
                System.out.println("Removal successful.");
            } else {
                System.out.println("Removal failed. Check if there were any instances running on the server still or check the ID properly.");
            }


    }

    // TODO: fees, above-average fees, hardware, allocation, quantities,
    // availability (4.5)
    static void showReports() {
        System.out.println("showReports: not written yet");
    }
}
