package rbac;

import javax.swing.*;
import java.awt.*;
import session_user.user_session;

public class UIPermissionHelper {
    
    /**
     * Set komponen enabled/disabled berdasarkan permission
     */
    public static void setComponentPermission(Component component, Permission permission) {
        boolean hasPermission = user_session.hasPermission(permission);
        component.setEnabled(hasPermission);
    }
    
    /**
     * Set komponen visible/hidden berdasarkan permission
     */
    public static void setComponentVisible(Component component, Permission permission) {
        boolean hasPermission = user_session.hasPermission(permission);
        component.setVisible(hasPermission);
    }
    
    /**
     * Set tombol CREATE (Insert/Tambah) berdasarkan permission
     */
    public static void setCreateButton(JButton button) {
        button.setEnabled(user_session.canCreate());
        if (!user_session.canCreate()) {
            button.setToolTipText("Anda tidak memiliki akses untuk menambah data");
        }
    }
    
    /**
     * Set tombol UPDATE (Edit/Ubah) berdasarkan permission
     */
    public static void setUpdateButton(JButton button) {
        button.setEnabled(user_session.canUpdate());
        if (!user_session.canUpdate()) {
            button.setToolTipText("Anda tidak memiliki akses untuk mengubah data");
        }
    }
    
    /**
     * Set tombol DELETE (Hapus) berdasarkan permission
     */
    public static void setDeleteButton(JButton button) {
        button.setEnabled(user_session.canDelete());
        if (!user_session.canDelete()) {
            button.setToolTipText("Anda tidak memiliki akses untuk menghapus data");
        }
    }
    
    /**
     * Set tombol BUY (Beli) berdasarkan permission
     */
    public static void setBuyButton(JButton button) {
        button.setEnabled(user_session.canBuy());
        if (!user_session.canBuy()) {
            button.setToolTipText("Anda tidak memiliki akses untuk melakukan pembelian");
        }
    }
    
    /**
     * Hide komponen jika tidak punya permission
     */
    public static void hideIfNoPermission(Component component, Permission permission) {
        if (!user_session.hasPermission(permission)) {
            component.setVisible(false);
        }
    }
    
    /**
     * Disable komponen jika tidak punya permission
     */
    public static void disableIfNoPermission(Component component, Permission permission) {
        if (!user_session.hasPermission(permission)) {
            component.setEnabled(false);
        }
    }
    
    /**
     * Show alert jika user tidak punya permission
     */
    public static void showNoPermissionAlert(Component parent, String action) {
        JOptionPane.showMessageDialog(
            parent,
            "Anda tidak memiliki akses untuk " + action + ".\n" +
            "Hubungi administrator jika diperlukan.",
            "Akses Ditolak",
            JOptionPane.WARNING_MESSAGE
        );
    }
    
    /**
     * Cek permission sebelum eksekusi action
     * Return true jika ada permission, false jika tidak (dan tampilkan alert)
     */
    public static boolean checkPermission(Component parent, Permission permission, String actionName) {
        if (user_session.hasPermission(permission)) {
            return true;
        }
        showNoPermissionAlert(parent, actionName);
        return false;
    }
    
    /**
     * Setup menu berdasarkan role
     * Hide menu items yang tidak sesuai dengan permission
     */
    public static void setupMenuPermissions(JMenu menu, Permission requiredPermission) {
        if (!user_session.hasPermission(requiredPermission)) {
            menu.setVisible(false);
        }
    }
    
    /**
     * Setup panel admin only
     */
    public static void setAdminOnly(Component component) {
        if (!user_session.isAdmin()) {
            component.setVisible(false);
        }
    }
    
    /**
     * Setup panel penjual only
     */
    public static void setPenjualOnly(Component component) {
        if (!user_session.isPenjual()) {
            component.setVisible(false);
        }
    }
    
    /**
     * Setup panel pembeli only
     */
    public static void setPembeliOnly(Component component) {
        if (!user_session.isPembeli()) {
            component.setVisible(false);
        }
    }
    
    /**
     * Disable text field untuk user yang tidak bisa edit
     */
    public static void setTextFieldPermission(JTextField textField, Permission permission) {
        textField.setEditable(user_session.hasPermission(permission));
        if (!user_session.hasPermission(permission)) {
            textField.setBackground(new Color(240, 240, 240));
        }
    }
    
    /**
     * Setup CRUD buttons group
     */
    public static void setupCRUDButtons(JButton btnCreate, JButton btnUpdate, JButton btnDelete) {
        if (btnCreate != null) setCreateButton(btnCreate);
        if (btnUpdate != null) setUpdateButton(btnUpdate);
        if (btnDelete != null) setDeleteButton(btnDelete);
    }
    
    /**
     * Get role badge color untuk UI
     */
    public static Color getRoleBadgeColor() {
        if (user_session.isAdmin()) {
            return new Color(220, 53, 69); // Red untuk Admin
        } else if (user_session.isPenjual()) {
            return new Color(0, 123, 255); // Blue untuk Penjual
        } else if (user_session.isPembeli()) {
            return new Color(40, 167, 69); // Green untuk Pembeli
        }
        return Color.GRAY;
    }
    
    /**
     * Get role badge text
     */
    public static String getRoleBadgeText() {
        if (user_session.getPeranList() != null && !user_session.getPeranList().isEmpty()) {
            return user_session.getPeranList().get(0); // Ambil role pertama
        }
        return "Unknown";
    }
}
