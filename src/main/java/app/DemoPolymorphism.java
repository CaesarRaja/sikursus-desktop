/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package app;

import java.util.ArrayList;
import java.util.List;
import model.Admin;
import model.Instruktur;
import model.Orang;
import model.Peserta;

/**
 *
 * @author Asus
 */
public class DemoPolymorphism {
    public static void main(String[] args) {
        // Peserta model DAO (bukan turunan Orang) -> dibuat terpisah
        Peserta peserta = new Peserta(
            "252001", "Ahmad Fauzan", "Laki-laki",
            "Informatika", "081234567801", "ahmad@example.com");

        Instruktur instruktur = new Instruktur(2, "Dina Pratama", "081211110001",
                "Java Desktop");
        Admin admin = new Admin(3, "Rani Putri", "081233334444",
                "Operator Akademik");

        // Polimorfisme: Instruktur dan Admin adalah Orang
        List<Orang> daftarOrang = new ArrayList<>();
        daftarOrang.add(instruktur);
        daftarOrang.add(admin);

        System.out.println("Jumlah item: " + daftarOrang.size());

        // Tahap 13: loop tanpa if tipe
        daftarOrang.forEach((o) -> {
            System.out.println(o.getInfo());
        });

        System.out.println("--- tampilkanInfo ---");
        tampilkanInfo(instruktur);
        tampilkanInfo(admin);
        tampilkanInfoPeserta(peserta);

        System.out.println("--- cetakSemua ---");
        cetakSemua(daftarOrang);

        System.out.println("--- instanceof ---");
        for (Orang o : daftarOrang) {
            if (o instanceof Instruktur) {
                Instruktur i = (Instruktur) o;
                System.out.println("Keahlian khusus instruktur: " + i.getKeahlian());
            } else if (o instanceof Admin) {
                Admin a = (Admin) o;
                System.out.println("Role khusus admin: " + a.getRole());
            }
        }
    }

    public static void tampilkanInfo(Orang orang) {
        System.out.println(orang.getInfo());
    }

    public static void tampilkanInfoPeserta(Peserta peserta) {
        System.out.println("PESERTA | " + peserta.getNama()
            + " | HP: " + peserta.getNoHp()
            + " | NIM: " + peserta.getNim()
            + " | Prodi: " + peserta.getProdi());
    }

    public static void cetakSemua(List<Orang> daftar) {
        for (Orang o : daftar) {
            System.out.println(o.getInfo());
        }
    }
}
