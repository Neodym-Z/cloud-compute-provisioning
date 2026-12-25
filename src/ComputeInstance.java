public class ComputeInstance {
    private String requestId;
    private String cpuBrand;
    private String osType;
    private int cpuCores;
    private double ramGB;
    private int ssdGB;
    private boolean isBareMetal;
    private String assignedServerId;
    private static final double CPU_RATE = 20.0;   // RM per core
    private static final double RAM_RATE = 10.0;   // RM per GB
    private static final double SSD_RATE = 0.20;   // RM per GB

    // Default constructor
    public ComputeInstance() {
        this("", "", "", 0, 0.0, 0, false, "");
    }

    // Parameterized constructor
    public ComputeInstance(String requestId, String cpuBrand, String osType, int cpuCores, double ramGB, int ssdGB, boolean isBareMetal, String assignedServerId) {
        this.requestId = requestId;
        this.cpuBrand = cpuBrand;
        this.osType = osType;
        this.cpuCores = cpuCores;
        this.ramGB = ramGB;
        this.ssdGB = ssdGB;
        this.isBareMetal = isBareMetal;
        this.assignedServerId = assignedServerId;
    }

    // Accessors
    public String getRequestId() { return requestId; }
    public String getCpuBrand() { return cpuBrand; }
    public String getOsType() { return osType; }
    public int getCpuCores() { return cpuCores; }
    public double getRamGB() { return ramGB; }
    public int getSsdGB() { return ssdGB; }
    public boolean isBareMetal() { return isBareMetal; }
    public String getAssignedServerId() { return assignedServerId; }

    // Mutators
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public void setCpuBrand(String cpuBrand) { this.cpuBrand = cpuBrand; }
    public void setOsType(String osType) { this.osType = osType; }
    public void setCpuCores(int cpuCores) { this.cpuCores = cpuCores; }
    public void setRamGB(double ramGB) { this.ramGB = ramGB; }
    public void setSsdGB(int ssdGB) { this.ssdGB = ssdGB; }
    public void setBareMetal(boolean isBareMetal) { this.isBareMetal = isBareMetal; }
    public void setAssignedServerId(String assignedServerId) { this.assignedServerId = assignedServerId; }

    // Processors
    // monthly fee from cores, RAM, SSD, CPU brand and VM / Bare Metal (decide the rates first)
    public double calculateMonthlyCost() {
        double fee = 0.00;
        fee += cpuCores * CPU_RATE;
        fee += ramGB * RAM_RATE;
        fee += ssdGB * SSD_RATE;
        if (cpuBrand.equals("Intel")){
            fee *= 1.1;
        }else if (cpuBrand.equals("Ampere")){
            fee *= 0.8;
        }
        if (isBareMetal){
            fee *= 1.2;
        }
        return fee;
    }

    public String toString() {
        return "Request ID: " + requestId + "\nCPU Brand: " + cpuBrand + "\nOS: " + osType + "\nCPU Cores: " + cpuCores + "\nRAM (GB): " + ramGB + "\nSSD (GB): " + ssdGB + "\nBare Metal: " + isBareMetal + "\nServer ID: " + assignedServerId;
    }
}
