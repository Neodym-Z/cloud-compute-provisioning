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
    // TODO: true if there is enough free CPU, RAM and SSD
    public boolean canAllocate(int cpu, double ram, int ssd) {
        throw new UnsupportedOperationException("canAllocate not written yet");
    }

    // TODO: subtract from the available resources
    public void allocate(int cpu, double ram, int ssd) {
        throw new UnsupportedOperationException("allocate not written yet");
    }

    // TODO: add back to the available resources
    public void release(int cpu, double ram, int ssd) {
        throw new UnsupportedOperationException("release not written yet");
    }

    // TODO: true if nothing on this server is in use
    public boolean isEmpty() {
        throw new UnsupportedOperationException("isEmpty not written yet");
    }

    // TODO: % of CPU in use
    public double calculateCpuAllocation() {
        throw new UnsupportedOperationException("calculateCpuAllocation not written yet");
    }

    // TODO: % of RAM in use
    public double calculateRamAllocation() {
        throw new UnsupportedOperationException("calculateRamAllocation not written yet");
    }

    // TODO: % of SSD in use
    public double calculateSsdAllocation() {
        throw new UnsupportedOperationException("calculateSsdAllocation not written yet");
    }

    public String toString() {
        return "Server ID: " + serverId + "\nCPU Brand: " + cpuBrand + "\nAvailable CPU: " + availableCpu + "\nAvailable RAM: " + availableRam + "\nAvailable SSD: " + availableSsd;
    }
}
