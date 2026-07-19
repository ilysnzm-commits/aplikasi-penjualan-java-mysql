package penjualan.model;

/**
 * Model data User (dipakai untuk Login & CRUD Data User).
 * Mewarisi (extends) Entitas -> contoh INHERITANCE.
 */
public class User extends Entitas {

    private String username;
    private String password; // ENKAPSULASI: private, tidak boleh diakses langsung dari luar
    private String role;     // "ADMIN" atau "KASIR"

    public User() {
        super();
    }

    public User(int id, String username, String password, String nama, String role) {
        super(id, nama);
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    // POLIMORFISME: implementasi getInfo() versi User
    @Override
    public String getInfo() {
        return "User #" + id + " - " + nama + " (" + username + ") - Role: " + role;
    }

    @Override
    public String toString() {
        return nama + " (" + username + ")";
    }
}
