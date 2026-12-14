package util;

import Model.User;

public class UserSession {

    private static User currentUser;

    private UserSession() {
        // Mencegah instansiasi langsung karena session bersifat statis/global
    }

    // Panggil method ini saat proses login berhasil
    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    // Mengambil objek User yang sedang login
    public static User getCurrentUser() {
        return currentUser;
    }

    // Mengambil username user yang sedang login (mudah dipakai di ProfilSayaFrame & UserDAO)
    public static String getUsername() {
        return (currentUser != null) ? currentUser.getUsername() : null;
    }

    // Mengambil role user yang sedang login jika diperlukan
    public static String getRole() {
        return (currentUser != null) ? currentUser.getRole() : null;
    }

    // Mengecek apakah ada user yang sedang login
    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    // Panggil method ini saat logout untuk menghapus session
    public static void clear() {
        currentUser = null;
    }
}