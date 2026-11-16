/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package model;

/**
 *
 * @author Asus
 */
public class User {
    private final int idUser;
    private final String username;
    private final String role;
    private final boolean aktif;

    public User(int idUser, String username, String role, boolean aktif) {
        this.idUser = idUser;
        this.username = username;
        this.role = role;
        this.aktif = aktif;
    }

    public int getIdUser() {
        return idUser;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public boolean isAktif() {
        return aktif;
    }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }
}
