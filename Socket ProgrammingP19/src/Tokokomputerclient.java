/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
import java.net.*;
import java.io.*;
import java.util.Scanner;
/**
 *
 * @author Andika
 */
public class Tokokomputerclient {
 
   static Scanner scanner = new Scanner(System.in);
 
    public static void main(String[] args) {
        String host = "localhost";
        int port = 5000;
 
        try (Socket socket = new Socket(host, port)) {
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream()));
 
            System.out.println("Terhubung ke Server Toko Komputer Jaya.");
 
            while (true) {
                tampilkanMenu();
                String pilihan = scanner.nextLine().trim();
 
                switch (pilihan) {
                    case "1": tambahProduk(out, in); break;
                    case "2": hapusProduk(out, in); break;
                    case "3": kirimSederhana(out, in, "UNDO"); break;
                    case "4": cariProduk(out, in); break;
                    case "5": kirimSederhana(out, in, "TAMPIL"); break;
                    case "6": tambahAntrian(out, in); break;
                    case "7": kirimSederhana(out, in, "PANGGIL"); break;
                    case "8": kirimSederhana(out, in, "ANTRIAN"); break;
                    case "9": kirimSederhana(out, in, "INORDER"); break;
                    case "0":
                        out.println("EXIT");
                        System.out.println("\nTerima kasih telah menggunakan Sistem Toko Komputer.");
                        System.out.println("Sampai jumpa!");
                        return;
                    default:
                        System.out.println("Pilihan tidak valid. Silakan coba lagi.");
                }
            }
 
        } catch (IOException e) {
            System.out.println("Tidak dapat terhubung ke server: " + e.getMessage());
        }
    }
 
    public static void tampilkanMenu() {
        System.out.println("\n=====================================");
        System.out.println("=       SISTEM TOKO KOMPUTER        =");
        System.out.println("=====================================");
        System.out.println("=  [1] Tambah Produk                   =");
        System.out.println("=  [2] Hapus Produk                    =");
        System.out.println("=  [3] Undo Hapus Produk               =");
        System.out.println("=  [4] Cari Produk                     =");
        System.out.println("=  [5] Tampilkan Semua Produk          =");
        System.out.println("=  [6] Tambah Antrian Servis           =");
        System.out.println("=  [7] Panggil Pelanggan Servis        =");
        System.out.println("=  [8] Tampilkan Antrian Servis        =");
        System.out.println("=  [9] Tampilkan Produk (Inorder BST)  =");
        System.out.println("=  [0] Keluar                          =");
        System.out.println("======================================");
        System.out.print("  Pilih menu: ");
    }
 
    // ---- Aksi-aksi yang butuh input tambahan dari user ----
 
    private static void tambahProduk(PrintWriter out, BufferedReader in) throws IOException {
        System.out.println("\n--- TAMBAH PRODUK BARU ---");
        try {
            System.out.print("ID Produk    : ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Nama Produk  : ");
            String nama = scanner.nextLine().trim();
            System.out.print("Merek        : ");
            String merek = scanner.nextLine().trim();
            System.out.print("Harga (Rp)   : ");
            double harga = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Stok         : ");
            int stok = Integer.parseInt(scanner.nextLine().trim());
 
            String perintah = String.join("|", "TAMBAH",
                    String.valueOf(id), nama, merek, String.valueOf(harga), String.valueOf(stok));
            out.println(perintah);
            terimaRespon(in);
        } catch (NumberFormatException e) {
            System.out.println("Input tidak valid. ID/Harga/Stok harus berupa angka.");
        }
    }
 
    private static void hapusProduk(PrintWriter out, BufferedReader in) throws IOException {
        System.out.println("\n--- HAPUS PRODUK ---");
        try {
            System.out.print("Masukkan ID Produk yang dihapus: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            out.println("HAPUS|" + id);
            terimaRespon(in);
        } catch (NumberFormatException e) {
            System.out.println("ID harus berupa angka.");
        }
    }
 
    private static void cariProduk(PrintWriter out, BufferedReader in) throws IOException {
        System.out.println("\n--- CARI PRODUK ---");
        try {
            System.out.print("Masukkan ID Produk: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            out.println("CARI|" + id);
            terimaRespon(in);
        } catch (NumberFormatException e) {
            System.out.println("ID harus berupa angka.");
        }
    }
 
    private static void tambahAntrian(PrintWriter out, BufferedReader in) throws IOException {
        System.out.println("\n--- TAMBAH ANTRIAN SERVIS ---");
        System.out.print("Nama Pelanggan: ");
        String nama = scanner.nextLine().trim();
        out.println("ANTRI|" + nama);
        terimaRespon(in);
    }
 
    // Untuk perintah tanpa input tambahan: UNDO, TAMPIL, PANGGIL, ANTRIAN, INORDER
    private static void kirimSederhana(PrintWriter out, BufferedReader in, String perintah) throws IOException {
        out.println(perintah);
        terimaRespon(in);
    }
 
    // Baca balasan dari server baris demi baris sampai ketemu penanda <<END>>
    private static void terimaRespon(BufferedReader in) throws IOException {
        System.out.println();
        String baris;
        while ((baris = in.readLine()) != null && !baris.equals("<<END>>")) {
            System.out.println(baris);
        }
    }
}