package rbac;

public enum UserRole {
    ADMIN("Admin", "Pemilik Sistem"),
    PENJUAL("Penjual", "Penjual Token Game"),
    PEMBELI("Pembeli", "Pembeli/Customer");
    
    private final String roleName;
    private final String description;
    
    UserRole(String roleName, String description) {
        this.roleName = roleName;
        this.description = description;
    }
    
    public String getRoleName() {
        return roleName;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * Mendapatkan UserRole dari string nama role
     */
    public static UserRole fromString(String roleName) {
        for (UserRole role : UserRole.values()) {
            if (role.roleName.equalsIgnoreCase(roleName)) {
                return role;
            }
        }
        return null;
    }
    
    @Override
    public String toString() {
        return roleName;
    }
}
