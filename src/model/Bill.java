package model;

/**
 * Represents the final bill/invoice generated for a completed vehicle service.
 */
public class Bill {
    private String invoiceId;
    private String vehicleNumber;
    private String serviceId;
    private String serviceType;
    private double serviceCharge;
    private double partsCost;
    private double labourCost;
    private double discount;
    private double tax; // e.g., 18% GST
    private double totalAmount;

    public Bill(String invoiceId, String vehicleNumber, String serviceId, String serviceType,
                double serviceCharge, double partsCost, double labourCost, double discount) {
        this.invoiceId = invoiceId;
        this.vehicleNumber = vehicleNumber;
        this.serviceId = serviceId;
        this.serviceType = serviceType;
        this.serviceCharge = serviceCharge;
        this.partsCost = partsCost;
        this.labourCost = labourCost;
        this.discount = discount;

        double subtotal = (serviceCharge + partsCost + labourCost) - discount;
        if (subtotal < 0) subtotal = 0;
        this.tax = subtotal * 0.18; // 18% GST
        this.totalAmount = subtotal + this.tax;
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public String getServiceId() {
        return serviceId;
    }

    public String getServiceType() {
        return serviceType;
    }

    public double getServiceCharge() {
        return serviceCharge;
    }

    public double getPartsCost() {
        return partsCost;
    }

    public double getLabourCost() {
        return labourCost;
    }

    public double getDiscount() {
        return discount;
    }

    public double getTax() {
        return tax;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void printInvoice() {
        System.out.println("=================================================");
        System.out.println("             SERVICE TAX INVOICE                 ");
        System.out.println("=================================================");
        System.out.printf(" Invoice ID     : %s%n", invoiceId);
        System.out.printf(" Vehicle Reg No : %s%n", vehicleNumber);
        System.out.printf(" Service Ref ID : %s%n", serviceId);
        System.out.printf(" Service Type   : %s%n", serviceType);
        System.out.println("-------------------------------------------------");
        System.out.printf(" Base Service Charge : ₹%,10.2f%n", serviceCharge);
        System.out.printf(" Spare Parts Cost    : ₹%,10.2f%n", partsCost);
        System.out.printf(" Labour Charges      : ₹%,10.2f%n", labourCost);
        System.out.printf(" Discount Applied    : ₹%,10.2f%n", discount);
        System.out.println("-------------------------------------------------");
        System.out.printf(" GST (18%%)           : ₹%,10.2f%n", tax);
        System.out.println("=================================================");
        System.out.printf(" FINAL PAYABLE TOTAL : ₹%,10.2f%n", totalAmount);
        System.out.println("=================================================");
    }

    @Override
    public String toString() {
        return String.format("[Invoice: %s | Vehicle: %s | Total: ₹%,.2f]", invoiceId, vehicleNumber, totalAmount);
    }
}
