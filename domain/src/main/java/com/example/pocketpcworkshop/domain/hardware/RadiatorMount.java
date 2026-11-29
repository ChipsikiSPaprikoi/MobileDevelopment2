package com.example.pocketpcworkshop.domain.hardware;

/** A documented mounting position; GPU clearance already accounts for the case's supplied front fans. */
public final class RadiatorMount {
    private final String position;
    private final double maxLength, maxStack, gpuClearance, ramClearance;
    public RadiatorMount(String position, double maxLength, double maxStack, double gpuClearance, double ramClearance) {
        if (!java.util.Arrays.asList("FRONT", "TOP", "SIDE", "BOTTOM").contains(position)
                || !Double.isFinite(maxLength) || !Double.isFinite(maxStack) || !Double.isFinite(gpuClearance) || !Double.isFinite(ramClearance)
                || maxLength <= 0 || maxStack <= 0 || gpuClearance <= 0 || ramClearance <= 0)
            throw new IllegalArgumentException("Invalid radiator mount");
        this.position = position; this.maxLength = maxLength; this.maxStack = maxStack;
        this.gpuClearance = gpuClearance; this.ramClearance = ramClearance;
    }
    public String getPosition() { return position; }
    public double getMaxLength() { return maxLength; }
    public double getMaxStack() { return maxStack; }
    public double getGpuClearance() { return gpuClearance; }
    public double getRamClearance() { return ramClearance; }
    public boolean isFront() { return "FRONT".equals(position); }
}
