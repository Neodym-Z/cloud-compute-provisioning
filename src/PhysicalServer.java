public class PhysicalServer {
    private String serverId;
    private String cpuBrand;
    private int totalCpu;
    private int availableCpu;
    private double totalRam;
    private double availableRam;
    private int totalSsd;
    private int availableSsd;

    // Default constructor
    public PhysicalServer() {
        this("", "", 0, 0.0, 0);
    }

    // Parameterized constructor: a new server is completely free, so available = total
    public PhysicalServer(String serverId, String cpuBrand, int totalCpu, double totalRam, int totalSsd) {
        this.serverId = serverId;
        this.cpuBrand = cpuBrand;
        this.totalCpu = totalCpu;
        this.availableCpu = totalCpu;
        this.totalRam = totalRam;
        this.availableRam = totalRam;
        this.totalSsd = totalSsd;
        this.availableSsd = totalSsd;
    }

    // Accessors
    public String getServerId() { return serverId; }
    public String getCpuBrand() { return cpuBrand; }
    public int getTotalCpu() { return totalCpu; }
    public int getAvailableCpu() { return availableCpu; }
    public double getTotalRam() { return totalRam; }
    public double getAvailableRam() { return availableRam; }
    public int getTotalSsd() { return totalSsd; }
    public int getAvailableSsd() { return availableSsd; }

    // Processors
    // true if there is enough free CPU, RAM and SSD
    public boolean canAllocate(int cpu, double ram, int ssd) {
        return (cpu <= availableCpu && ram <= availableRam && ssd <= availableSsd);
    }

    // subtract from the available resources
    public void allocate(int cpu, double ram, int ssd) {
        availableCpu -= cpu;
        availableRam -= ram;
        availableSsd -= ssd;
    }

    // TODO: add back to the available resources
    public void release(int cpu, double ram, int ssd) {
        availableCpu += cpu;
        availableRam += ram;
        availableSsd += ssd;
    }

    // TODO: true if nothing on this server is in use
    public boolean isEmpty() {
        return (availableCpu == totalCpu);
    }

    // TODO: % of CPU in use
    public double calculateCpuAllocation() {
       double inUse = totalCpu - availableCpu;
       return (100.0 * inUse/totalCpu);
    }

    // TODO: % of RAM in use
    public double calculateRamAllocation() {
        double inUse = totalRam - availableRam;
        return (100.0 * inUse/totalRam);
    }

    // TODO: % of SSD in use
    public double calculateSsdAllocation() {
        double inUse = totalSsd - availableSsd;
        return (100.0 * inUse/totalSsd);
    }

    public String toString() {
        return "Server ID: " + serverId + "\nCPU Brand: " + cpuBrand + "\nAvailable CPU: " + availableCpu + "\nAvailable RAM: " + availableRam + "\nAvailable SSD: " + availableSsd;
    }
}
