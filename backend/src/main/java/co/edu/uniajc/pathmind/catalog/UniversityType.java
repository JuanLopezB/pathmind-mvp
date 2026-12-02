package co.edu.uniajc.pathmind.catalog;

public enum UniversityType {
    PUBLIC("Pública"), PRIVATE("Privada");
    private final String label;
    UniversityType(String label) { this.label = label; }
    public String getLabel() { return label; }
}
