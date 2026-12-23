
### **1.1 Sustainable Development Goal (SDG) Alignment**

This project aligns with Sustainable Development Goal 9(SDG 9): Industry,  
Innovation and Infrastructure, which aims to promote resilient infrastructure, sustainable industrial development, and technological innovation (United Nations, n.d.)

Cloud computing is very important in modern digital infrastructure, it allows individuals and companies to access computing resources without owning many expensive servers that require constant maintenance.Virtual Machines (VMs) allow multiple users to share the resources of a physical server, while Bare Metal servers provide dedicated hardware for users who require greater performance or isolation. These services are widely used in modern industries to host websites, applications, databases, and other digital services.  
 By enabling flexible resource allocation, this project supports efficient hardware use and reduces unnecessary physical infrastructure waste.

### **1.2 Scenario/Case Study**

Cloud service providers have challenges in managing computing resources and many customer requests. Fixed Virtual Machine configurations may force customers to purchase more resources than what they actually need, leading to unnecessary costs and hardware waste. Providers must ensure that available CPU, RAM and storage are allocated properly to prevent over-allocation and unused server capacity.

The proposed Cloud Compute Provisioning System allows customers to request customizable Virtual Machines (VMs) or Bare Metal servers. VM customers can customize their CPU, RAM, storage capacity and operating system, while Bare Metal customers can choose an entire physical server from a list of available servers. Physical servers are stored in three separate LinkedLists representing AMD, Intel and Ampere server racks. The system uses another LinkedList to manage active compute instances and a Queue to manage incoming customer requests.

### **1.3 Objectives**

* To manage incoming customer compute requests inside a First In, First Out (FIFO) order using a Queue data structure.  
* To dynamically store, search, update and remove provisioned virtual machine and bare metal instances using a LinkedList.  
* To prevent server over-allocation by tracking available CPU cores, RAM, and SSD storage of individual physical servers across the AMD, Intel and Ampere server racks.  
* To automate monthly cost calculation for active instances based on hardware specifications, processor architecture, and deployment mode.  
* To calculate resource allocation percentages, server availability and active instance statistics by traversing the LinkedLists.

**2.0  Class Definitions**  
**ComputeInstance**

* Attributes:  
  * String requestId  
  * String cpuBrand  
  * String osType  
  * int cpuCores  
  * double ramGB  
  * int ssdGB  
  * boolean isBareMetal  
  * String assignedServerId  
* Methods:  
  * Default and Parameterized Constructors  
  * Accessors  
  * Mutators  
  * Processors: calculateMonthlyCost()  
  * toString()

**PhysicalServer**

* Attributes:  
  * String serverId  
  * String cpuBrand  
  * int totalCpu  
  * int availableCpu  
  * double totalRam  
  * double availableRam  
  * int totalSsd  
  * int availableSsd  
* Methods:  
  * Default and Parameterized Constructors  
  * Accessors  
  * Processors: canAllocate(), allocate(), release(), isEmpty(), calculateCpuAllocation(), calculateRamAllocation(), calculateSsdAllocation()  
  * toString()

**3.0 Sample Input Records**  
The system loads physical server records from servers.txt at startup and stores them in amdRack, intelRack or ampereRack based on their CPU brand. 

serverId;cpuBrand;totalCpu;totalRam;totalSsd

All physical servers are initially free, with their available resources equal to their total resources.

```
AMD-001;AMD;16;64.0;2000
AMD-002;AMD;24;128.0;4000
AMD-003;AMD;32;256.0;8000
AMD-004;AMD;64;512.0;16000
AMD-005;AMD;96;768.0;32000
AMD-006;AMD;128;1024.0;64000
AMD-007;AMD;192;1536.0;64000
INT-001;Intel;16;64.0;2000
INT-002;Intel;24;128.0;4000
INT-003;Intel;32;256.0;8000
INT-004;Intel;48;384.0;16000
INT-005;Intel;64;512.0;24000
INT-006;Intel;96;768.0;32000
INT-007;Intel;128;1024.0;64000
AMP-001;Ampere;32;64.0;2000
AMP-002;Ampere;32;128.0;4000
AMP-003;Ampere;64;256.0;8000
AMP-004;Ampere;80;512.0;16000
AMP-005;Ampere;128;768.0;32000
AMP-006;Ampere;192;1024.0;64000
```

## **4.0 Data Operations**

The system performs five main data operations across the Queue (pending requests) and LinkedLists (active instances and physical server racks):

**1\. Submit & Provision Request (Queue and LinkedList Insertion)**

* Users can choose between a Virtual Machine (VM) or Bare Metal server.  
* VM customers can customize their CPU brand, CPU cores, RAM and SSD storage, while Bare Metal customers choose from a list of completely free physical servers.  
* Users select a compatible operating system before submitting their request.  
* Incoming requests are instantiated as ComputeInstance objects and added into the back of pendingQueue using enqueue().  
* The system inspects the front request in pendingQueue and traverses the matching server rack using canAllocate(). VM requests prioritize servers already hosting VMs and select the suitable server with the least available CPU cores. If none are suitable, the system searches completely free servers using the same method. For Bare Metal requests, the system checks if the selected server is still completely free using isEmpty().  
* If the server has enough resources, the request is removed via dequeue(), the required resources are deducted using allocate(), assignedServerId is updated, and the instance is inserted into activeList using insertAtBack().  
* If no suitable server is available, the request remains at the front of pendingQueue until resources are freed.  
* The administrator can also add new physical servers into their respective server racks using insertAtBack().

**2\. Search & Filter Instances and Servers**

* The system goes through activeList from head to tail to find a specific instance using requestId or filter currently running instances by cpuBrand, osType, or deployment mode (VM vs Bare Metal).  
* The system also traverses the server racks to find a physical server using serverId or filter servers based on their available resources.

**3\. Scale / Update Active Instance (LinkedList Modification)**

* Users can locate an active Virtual Machine in activeList by requestId to upgrade or downgrade its CPU cores, RAM, SSD storage, or change its OS type.  
* The system locates the assigned physical server using assignedServerId, calculates the difference between the current and requested resource allocations, verifies enough capacity and adjusts the server resources using allocate() or release().  
* Hardware resizing is blocked for Bare Metal instances since they occupy entire physical servers. If a user wants different hardware specifications, they must terminate the current instance and submit a new request for another available server.

**4\. Terminate Instance & Remove Server (LinkedList Deletion)**

* When a customer terminates an active instance, the system searches activeList by requestId, locates its assigned physical server, unlinks the matching Node from the LinkedList and calls release() to return its CPU cores, RAM and SSD back to the physical server.  
* The administrator can also remove a physical server from its server rack if the server is completely free and is not selected by any pending Bare Metal request.

**5\. Calculations & Traversal**

* The system traverses activeList and the three server racks from head to tail using getFirst() and getNext() to perform calculations.  
* **Monthly Fees & Revenue:** Uses calculateMonthlyCost() to calculate total, average, highest and lowest monthly fees, including revenue breakdowns by CPU brand and deployment mode.  
* **Above-Average Monthly Fees:** Performs a second traversal to identify and display instances with monthly fees above the calculated average.  
* **Hardware Summary:** Calculates total, available and allocated CPU, RAM and SSD resources for each server rack.  
* **Resource Allocation Summary:** Calculates CPU, RAM and SSD allocation percentages, including average, highest and lowest allocation percentages across physical servers.  
* **Instance & Resource Quantities:** Counts active instances by deployment mode and OS type, and calculates the total and average allocated CPU cores, RAM and SSD storage.  
* **Server Availability:** Counts completely free, partially allocated and fully allocated physical servers, including servers available for Bare Metal requests.

**5.0 Technical Analysis & Justification**

This system uses Queue and LinkedList Abstract Data Types to manage incoming customer requests, active compute instances and physical servers.

**1\. Queue (FIFO Request Scheduling)**

* Incoming cloud requests are processed in arrival order, meaning customers who submit their requests earlier are prioritized.  
* The Queue separates request submission from provisioning, allowing multiple customers to submit requests before resources are allocated.

**2\. LinkedList (Dynamic Sizing & Easy Insertion/Deletion)**

* Active compute instances are constantly being created and terminated, while physical servers can be added or removed. A LinkedList grows and shrinks at runtime without requiring a fixed size.  
* Inserting and removing records is done by updating node references, avoiding the need to shift items like in an array.  
* Separate LinkedLists for AMD, Intel and Ampere server racks allow the system to search for suitable physical servers without traversing unrelated CPU brands.  
* LinkedList traversal allows the system to calculate monthly revenue, resource allocation percentages, server availability and active instance statistics.




**References**

United Nations. (n.d.). Goal 9: Build resilient infrastructure, promote inclusive and sustainable industrialization and foster innovation. [https\://sdgs.un.org/goals/goal9](https://sdgs.un.org/goals/goal9)

Oracle. (2026). The Java tutorials: Object-oriented programming concepts. Oracle Java Documentation. [https\://docs.oracle.com/javase/tutorial/java/concepts/](https://docs.oracle.com/javase/tutorial/java/concepts/)

Silberschatz, A., Galvin, P. B., & Gagne, G. (2018). Operating system concepts (10th ed.). Wiley.

Oracle. (n.d.). Compute shapes. Oracle Cloud Infrastructure Documentation. [https\://docs.oracle.com/en-us/iaas/Content/Compute/References/computeshapes.htm](https://docs.oracle.com/en-us/iaas/Content/Compute/References/computeshapes.htm)

Oracle. (n.d.). Interface Queue\<E\> \[Java SE 25 API documentation\]. [https\://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/Queue.html](https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/Queue.html)

[image1]: <data:image/png;base64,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>