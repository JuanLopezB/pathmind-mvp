package co.edu.uniajc.pathmind.profile;

public enum Dimension {
    REALISTIC("Realista"), INVESTIGATIVE("Investigador"), ARTISTIC("Artístico"),
    SOCIAL("Social"), ENTERPRISING("Emprendedor"), CONVENTIONAL("Convencional");
    private final String label;
    Dimension(String label) { this.label = label; }
    public String getLabel() { return label; }
}
