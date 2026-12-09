package com.example.fasteattania.data.repository;

import android.content.Context;
import android.content.SharedPreferences;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;

/** Registro local de alumnos para demostración. Para producción usar Firebase Authentication. */
public class StudentAccountStore {
    private final SharedPreferences prefs;
    public StudentAccountStore(Context context) {
        prefs = context.getSharedPreferences("fasteat_students", Context.MODE_PRIVATE);
    }
    public synchronized boolean register(String name, String studentId, String email, String password) {
        String key = email.trim().toLowerCase(Locale.ROOT);
        if (key.isEmpty() || password.length() < 6 || prefs.contains(key)) return false;
        byte[] salt = new byte[16]; new SecureRandom().nextBytes(salt);
        String saltHex = hex(salt);
        String hash = hash(password, saltHex);
        prefs.edit().putString(key + ".name", name.trim())
                .putString(key + ".id", studentId.trim())
                .putString(key + ".salt", saltHex)
                .putString(key + ".hash", hash).apply();
        prefs.edit().putBoolean(key, true).apply();
        return true;
    }
    public synchronized String login(String email, String password) {
        String key = email.trim().toLowerCase(Locale.ROOT);
        if (!prefs.getBoolean(key, false)) return null;
        String salt = prefs.getString(key + ".salt", "");
        String expected = prefs.getString(key + ".hash", "");
        return expected.equals(hash(password, salt)) ? prefs.getString(key + ".name", null) : null;
    }
    private String hash(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return hex(md.digest((salt + password).getBytes("UTF-8")));
        } catch (Exception e) { throw new IllegalStateException(e); }
    }
    private String hex(byte[] bytes) {
        StringBuilder b = new StringBuilder();
        for (byte x : bytes) b.append(String.format(Locale.ROOT, "%02x", x & 255));
        return b.toString();
    }
}
