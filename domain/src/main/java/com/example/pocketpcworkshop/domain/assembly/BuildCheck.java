package com.example.pocketpcworkshop.domain.assembly;

import com.example.pocketpcworkshop.domain.model.Rank;
import java.util.*;
public final class BuildCheck {
    private final int selectedCount;
    private final List<CompatibilityIssue> issues;
    private final Rank rank;
    public BuildCheck(int selectedCount, List<CompatibilityIssue> issues, Rank rank) {
        this.selectedCount = selectedCount; this.issues = Collections.unmodifiableList(new ArrayList<>(issues)); this.rank = rank;
    }
    public int getSelectedCount() { return selectedCount; }
    public boolean isComplete() { return selectedCount == 9; }
    public boolean isCompatible() { return isComplete() && issues.isEmpty(); }
    public List<CompatibilityIssue> getIssues() { return issues; }
    public Rank getRank() { return rank; }
}
