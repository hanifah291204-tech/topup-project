package rbac;

import java.util.*;

public class RoleManager {
    
    // Map untuk menyimpan permission setiap role
    private static final Map<UserRole, Set<Permission>> rolePermissions = new HashMap<>();
    
    // Static initializer untuk setup permission
    static {
        // Admin
        // Admin punya semua akses (full CRUD + management)
        Set<Permission> adminPerms = new HashSet<>();
        adminPerms.add(Permission.CREATE);
        adminPerms.add(Permission.READ);
        adminPerms.add(Permission.UPDATE);
        adminPerms.add(Permission.DELETE);
        adminPerms.add(Permission.BUY);
        adminPerms.add(Permission.SELL);
        adminPerms.add(Permission.MANAGE_USERS);
        adminPerms.add(Permission.MANAGE_PRODUCTS);
        adminPerms.add(Permission.MANAGE_ORDERS);
        adminPerms.add(Permission.MANAGE_DISCOUNTS);
        adminPerms.add(Permission.VIEW_DASHBOARD);
        adminPerms.add(Permission.VIEW_REPORTS);
        adminPerms.add(Permission.VIEW_TRANSACTION_HISTORY);
        rolePermissions.put(UserRole.ADMIN, adminPerms);
        
        // Penjual
        // Penjual hanya bisa READ dan UPDATE, tidak bisa INSERT dan DELETE
        Set<Permission> penjualPerms = new HashSet<>();
        penjualPerms.add(Permission.READ);
        penjualPerms.add(Permission.UPDATE);
        penjualPerms.add(Permission.SELL);
        penjualPerms.add(Permission.MANAGE_ORDERS);
        penjualPerms.add(Permission.VIEW_DASHBOARD);
        penjualPerms.add(Permission.VIEW_TRANSACTION_HISTORY);
        rolePermissions.put(UserRole.PENJUAL, penjualPerms);
        
        // Pembeli
        // Pembeli hanya bisa READ dan BUY (melakukan pembelian)
        Set<Permission> pembeliPerms = new HashSet<>();
        pembeliPerms.add(Permission.READ);
        pembeliPerms.add(Permission.BUY);
        pembeliPerms.add(Permission.VIEW_DASHBOARD);
        pembeliPerms.add(Permission.VIEW_TRANSACTION_HISTORY);
        rolePermissions.put(UserRole.PEMBELI, pembeliPerms);
    }
    
    /**
     * Cek apakah role memiliki permission tertentu
     */
    public static boolean hasPermission(UserRole role, Permission permission) {
        Set<Permission> permissions = rolePermissions.get(role);
        return permissions != null && permissions.contains(permission);
    }
    
    /**
     * Cek apakah role memiliki permission tertentu (by String)
     */
    public static boolean hasPermission(String roleName, Permission permission) {
        UserRole role = UserRole.fromString(roleName);
        if (role == null) return false;
        return hasPermission(role, permission);
    }
    
    /**
     * Cek apakah salah satu role dalam list memiliki permission
     */
    public static boolean hasPermission(List<String> roleNames, Permission permission) {
        if (roleNames == null || roleNames.isEmpty()) return false;
        
        for (String roleName : roleNames) {
            if (hasPermission(roleName, permission)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Mendapatkan semua permission untuk role tertentu
     */
    public static Set<Permission> getPermissions(UserRole role) {
        Set<Permission> permissions = rolePermissions.get(role);
        return permissions != null ? new HashSet<>(permissions) : new HashSet<>();
    }
    
    /**
     * Mendapatkan semua permission untuk role tertentu (by String)
     */
    public static Set<Permission> getPermissions(String roleName) {
        UserRole role = UserRole.fromString(roleName);
        if (role == null) return new HashSet<>();
        return getPermissions(role);
    }
    
    /**
     * Mendapatkan gabungan semua permission dari list role
     */
    public static Set<Permission> getAllPermissions(List<String> roleNames) {
        Set<Permission> allPermissions = new HashSet<>();
        if (roleNames == null || roleNames.isEmpty()) return allPermissions;
        
        for (String roleName : roleNames) {
            allPermissions.addAll(getPermissions(roleName));
        }
        return allPermissions;
    }
    
    /**
     * Cek apakah user adalah Admin
     */
    public static boolean isAdmin(List<String> roleNames) {
        return roleNames != null && roleNames.contains(UserRole.ADMIN.getRoleName());
    }
    
    /**
     * Cek apakah user adalah Penjual
     */
    public static boolean isPenjual(List<String> roleNames) {
        return roleNames != null && roleNames.contains(UserRole.PENJUAL.getRoleName());
    }
    
    /**
     * Cek apakah user adalah Pembeli
     */
    public static boolean isPembeli(List<String> roleNames) {
        return roleNames != null && roleNames.contains(UserRole.PEMBELI.getRoleName());
    }
    
    /**
     * Print semua permission untuk debugging
     */
    public static void printRolePermissions(UserRole role) {
        System.out.println("=== Permissions for " + role.getRoleName() + " ===");
        Set<Permission> permissions = getPermissions(role);
        for (Permission perm : permissions) {
            System.out.println("- " + perm.getPermissionName() + ": " + perm.getDescription());
        }
    }
}
