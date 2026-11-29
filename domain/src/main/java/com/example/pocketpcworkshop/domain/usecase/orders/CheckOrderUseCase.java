package com.example.pocketpcworkshop.domain.usecase.orders;

import com.example.pocketpcworkshop.domain.orders.*;
import com.example.pocketpcworkshop.domain.assembly.PcBuild;
import com.example.pocketpcworkshop.domain.hardware.*;
import com.example.pocketpcworkshop.domain.model.*;
import java.util.*;
public final class CheckOrderUseCase {
    public List<OrderIssue> execute(CustomerOrder order, PcBuild build) {
        List<OrderIssue> issues = new ArrayList<>();
        if (build == null || !order.getOwnerId().equals(build.getOwnerId()) || order.isCompleted()) {
            issues.add(new OrderIssue(OrderIssue.Code.UNAVAILABLE)); return Collections.unmodifiableList(issues);
        }
        OrderRequirements req = order.getRequirements();
        if (build.getRank().ordinal() < req.getMinimumRank().ordinal()) issues.add(new OrderIssue(OrderIssue.Code.RANK,req.getMinimumRank().getLabel(),build.getRank().getLabel()));
        long price = SalePrice.forMarketValue(build.getMarketValue());
        if (req.getBudget() != null && price > req.getBudget()) issues.add(new OrderIssue(OrderIssue.Code.BUDGET,Long.toString(req.getBudget()),Long.toString(price)));
        HardwareProfile ram = build.getParts().get(ComponentCategory.RAM).getComponent().getHardware();
        HardwareProfile drive = build.getParts().get(ComponentCategory.STORAGE).getComponent().getHardware();
        if (req.getMinimumRamGb() != null && ram.number(Metric.RAM_GB) < req.getMinimumRamGb())
            issues.add(new OrderIssue(OrderIssue.Code.RAM,req.getMinimumRamGb().toString(),Long.toString((long)ram.number(Metric.RAM_GB))));
        if (req.getMinimumStorageGb() != null && drive.number(Metric.STORAGE_GB) < req.getMinimumStorageGb())
            issues.add(new OrderIssue(OrderIssue.Code.STORAGE_CAPACITY,req.getMinimumStorageGb().toString(),Long.toString((long)drive.number(Metric.STORAGE_GB))));
        if (req.getStorageKind() != null && !drive.supports(Feature.STORAGE_TYPES,req.getStorageKind().name()))
            issues.add(new OrderIssue(OrderIssue.Code.STORAGE_KIND,req.getStorageKind().name()));
        req.getComponents().forEach((slot,part) -> {
            if (!build.getParts().get(slot).getComponent().getId().equals(part.getId())) issues.add(new OrderIssue(OrderIssue.Code.COMPONENT,slot,part.getName(),build.getParts().get(slot).getComponent().getName()));
        });
        return Collections.unmodifiableList(issues);
    }
}
