/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package app;

import java.util.ArrayList;
import model.Instruktur;
import model.Orang;
import model.Peserta;

public class DemoInheritance {
    public static void main(String[] args) {
        // Instruktur mewarisi Orang -> bisa masuk ArrayList<Orang>
        ArrayList<Orang> daftarOrang = new ArrayList<>();
        daftarOrang.add(new Instruktur(
            101, "Dina Pratama", "081211110001",
            "Java Desktop"));
        daftarOrang.add(new Instruktur(
            102, "Rizal Maulana", "081211110002",
            "Data Science"));

        // Peserta model DAO (tidak extends Orang) -> dicetak terpisah
        ArrayList<Peserta> daftarPeserta = new ArrayList<>();
        daftarPeserta.add(new Peserta(
            "252001", "Alya Rahma", "Perempuan",
            "Informatika", "081234567890", "alya@example.com"));
        daftarPeserta.add(new Peserta(
            "252002", "Rafi Akbar", "Laki-laki",
            "Informatika", "081298765432", "rafi@example.com"));

        System.out.println("=== DATA SIKURSUS ===");
        for (Peserta peserta : daftarPeserta) {
            System.out.println("PESERTA | " + peserta.getNama()
                + " | HP: " + peserta.getNoHp()
                + " | NIM: " + peserta.getNim()
                + " | Prodi: " + peserta.getProdi());
        }
        for (Orang orang : daftarOrang) {
            System.out.println(orang.getInfo());
        }
    }
}
