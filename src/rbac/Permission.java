package rbac;

public enum Permission {
    // CRUD Operations
    CREATE("Create", "Dapat menambah data baru"),
    READ("Read", "Dapat melihat data"),
    UPDATE("Update", "Dapat mengubah data"),
    DELETE("Delete", "Dapat menghapus data"),
    
    // Transaction Operations
    BUY("Buy", "Dapat melakukan pembelian"),
    SELL("Sell", "Dapat menjual produk"),
    
    // Management Operations
    MANAGE_USERS("Manage Users", "Dapat mengelola user"),
    MANAGE_PRODUCTS("Manage Products", "Dapat mengelola produk"),
    MANAGE_ORDERS("Manage Orders", "Dapat mengelola pesanan"),
    MANAGE_DISCOUNTS("Manage Discounts", "Dapat mengelola diskon"),
    
    // View Operations
    VIEW_DASHBOARD("View Dashboard", "Dapat melihat dashboard"),
    VIEW_REPORTS("View Reports", "Dapat melihat laporan"),
    VIEW_TRANSACTION_HISTORY("View Transaction History", "Dapat melihat riwayat transaksi");
    
    private final String permissionName;
    private final String description;
    
    Permission(String permissionName, String description) {
        this.permissionName = permissionName;
        this.description = description;
    }
    
    public String getPermissionName() {
        return permissionName;
    }
    
    public String getDescription() {
        return description;
    }
    
    @Override
    public String toString() {
        return permissionName;
    }
}
