package co.edu.uniajc.pathmind.user;

public enum Role {
    STUDENT("Estudiante"), COUNSELOR("Orientador"), ADMIN("Administrador");
    private final String label;
    Role(String label) { this.label = label; }
    public String getLabel() { return label; }
}
