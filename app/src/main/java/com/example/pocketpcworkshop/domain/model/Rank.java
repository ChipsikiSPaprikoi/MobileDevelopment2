package com.example.pocketpcworkshop.domain.model;

public enum Rank {
    C("C"), B("B"), A("A"), S("S"), S_PLUS("S+");

    private final String label;
    Rank(String label) { this.label = label; }
    public String getLabel() { return label; }
}
