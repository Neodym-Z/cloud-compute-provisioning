public class ComputeInstance {
    private String requestId;
    private String cpuBrand;
    private String osType;
    private int cpuCores;
    private double ramGB;
    private int ssdGB;
    private boolean isBareMetal;
    private String assignedServerId;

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
    // TODO: monthly fee from cores, RAM, SSD, CPU brand and VM / Bare Metal (decide the rates first)
    public double calculateMonthlyCost() {
        throw new UnsupportedOperationException("calculateMonthlyCost not written yet");
    }

    public String toString() {
        return "Request ID: " + requestId + "\nCPU Brand: " + cpuBrand + "\nOS: " + osType + "\nCPU Cores: " + cpuCores + "\nRAM (GB): " + ramGB + "\nSSD (GB): " + ssdGB + "\nBare Metal: " + isBareMetal + "\nServer ID: " + assignedServerId;
    }
}
