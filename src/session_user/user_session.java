
package session_user;

import java.util.List;
import java.util.Set;
import rbac.Permission;
import rbac.RoleManager;
import rbac.UserRole;

public class user_session {

    private static Integer idPersonal;
    private static String username;
    private static String namaPersonal;
    private static List<Integer> idPeranList;
    private static List<String> peranList;

    // Getter dan Setter
    public static Integer getIdPersonal() {
        return idPersonal;
    }

    public static void setIdPersonal(Integer idPersonal) {
        user_session.idPersonal = idPersonal;
    }

    public static String getUsername() {
        return username;
    }

    public static void setUsername(String username) {
        user_session.username = username;
    }

    public static String getNamaPersonal() {
        return namaPersonal;
    }

    public static void setNamaPersonal(String namaPersonal) {
        user_session.namaPersonal = namaPersonal;
    }

    public static List<Integer> getIdPeranList() {
        return idPeranList;
    }

    public static void setIdPeranList(List<Integer> idPeranList) {
        user_session.idPeranList = idPeranList;
    }

    public static List<String> getPeranList() {
        return peranList;
    }

    public static void setPeranList(List<String> peranList) {
        user_session.peranList = peranList;
    }

    // Method helper untuk cek apakah user punya peran tertentu
    public static boolean hasRole(String roleName) {
        return peranList != null && peranList.contains(roleName);
    }

    public static boolean hasRoleId(Integer roleId) {
        return idPeranList != null && idPeranList.contains(roleId);
    }

    // Clear user_session saat logout
    public static void clearSession() {
        idPersonal = null;
        username = null;
        namaPersonal = null;
        idPeranList = null;
        peranList = null;
    }
    
    // ========== RBAC METHODS ==========
    
    /**
     * Cek apakah user memiliki permission tertentu
     */
    public static boolean hasPermission(Permission permission) {
        return RoleManager.hasPermission(peranList, permission);
    }
    
    /**
     * Cek apakah user bisa CREATE (INSERT)
     */
    public static boolean canCreate() {
        return hasPermission(Permission.CREATE);
    }
    
    /**
     * Cek apakah user bisa READ (SELECT)
     */
    public static boolean canRead() {
        return hasPermission(Permission.READ);
    }
    
    /**
     * Cek apakah user bisa UPDATE
     */
    public static boolean canUpdate() {
        return hasPermission(Permission.UPDATE);
    }
    
    /**
     * Cek apakah user bisa DELETE
     */
    public static boolean canDelete() {
        return hasPermission(Permission.DELETE);
    }
    
    /**
     * Cek apakah user bisa BUY (pembelian)
     */
    public static boolean canBuy() {
        return hasPermission(Permission.BUY);
    }
    
    /**
     * Cek apakah user adalah Admin
     */
    public static boolean isAdmin() {
        return RoleManager.isAdmin(peranList);
    }
    
    /**
     * Cek apakah user adalah Penjual
     */
    public static boolean isPenjual() {
        return RoleManager.isPenjual(peranList);
    }
    
    /**
     * Cek apakah user adalah Pembeli
     */
    public static boolean isPembeli() {
        return RoleManager.isPembeli(peranList);
    }
    
    /**
     * Mendapatkan semua permission user
     */
    public static Set<Permission> getUserPermissions() {
        return RoleManager.getAllPermissions(peranList);
    }
    
    /**
     * Print info user dan permissions (untuk debugging)
     */
    public static void printUserInfo() {
        System.out.println("\n=== USER SESSION INFO ===");
        System.out.println("ID Personal: " + idPersonal);
        System.out.println("Username: " + username);
        System.out.println("Nama: " + namaPersonal);
        System.out.println("Roles: " + (peranList != null ? String.join(", ", peranList) : "None"));
        System.out.println("\nPermissions:");
        Set<Permission> perms = getUserPermissions();
        for (Permission perm : perms) {
            System.out.println("  - " + perm.getPermissionName());
        }
        System.out.println("========================\n");
    }
}
