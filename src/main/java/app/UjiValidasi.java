/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package app;

import model.Instruktur;
import model.Peserta;

public class UjiValidasi {
    public static void main(String[] args) {
        // Uji validasi lewat Instruktur (mewarisi Orang),
        // karena Peserta model DAO tidak punya validasi.
        try {
            Instruktur instrukturTidakValid = new Instruktur(
                1, "", "081234567890", "Java Desktop");
            System.out.println(instrukturTidakValid.getNama());
        } catch (IllegalArgumentException ex) {
            System.out.println("DITOLAK: " + ex.getMessage());
        }

        Peserta peserta = new Peserta(
            "252001", "Ahmad Fauzan", "Laki-laki",
            "Informatika", "081234567801", "ahmad@example.com");
        Instruktur instruktur = new Instruktur(
            2, "Dina Pratama", "081211110001",
            "Java Desktop");

        System.out.println("PESERTA | " + peserta.getNama()
            + " | HP: " + peserta.getNoHp()
            + " | NIM: " + peserta.getNim()
            + " | Prodi: " + peserta.getProdi());
        System.out.println(instruktur.getInfo());
    }
}
