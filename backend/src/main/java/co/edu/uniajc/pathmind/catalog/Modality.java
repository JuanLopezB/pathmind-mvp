package co.edu.uniajc.pathmind.catalog;

public enum Modality {
    ONSITE("Presencial"), VIRTUAL("Virtual"), HYBRID("Híbrida");
    private final String label;
    Modality(String label) { this.label = label; }
    public String getLabel() { return label; }
}
