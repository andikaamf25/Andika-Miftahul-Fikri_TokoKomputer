import java.net.*;
import java.io.*;
import java.util.ArrayList;


class ProdukNode {
    int id;
    String nama;
    String merek;
    double harga;
    int stok;
    ProdukNode next;

    public ProdukNode(int id, String nama, String merek, double harga, int stok) {
        this.id = id;
        this.nama = nama;
        this.merek = merek;
        this.harga = harga;
        this.stok = stok;
        this.next = null;
    }
}

// ===============================
// LINKED LIST UNTUK DATA PRODUK
// ===============================
class LinkedListProduk {
    ProdukNode head;

    public LinkedListProduk() {
        this.head = null;
    }

    public void tambahProduk(int id, String nama, String merek, double harga, int stok) {
        ProdukNode nodeBaru = new ProdukNode(id, nama, merek, harga, stok);
        if (head == null) {
            head = nodeBaru;
        } else {
            ProdukNode current = head;
            while (current.next != null) {
                current = current.next;
            }
            current.next = nodeBaru;
        }
    }

    public ProdukNode hapusProduk(int id) {
        ProdukNode prev = null;
        ProdukNode current = head;
        while (current != null) {
            if (current.id == id) {
                if (prev != null) {
                    prev.next = current.next;
                } else {
                    head = current.next;
                }
                current.next = null;
                return current;
            }
            prev = current;
            current = current.next;
        }
        return null;
    }

    public ProdukNode cariProduk(int id) {
        ProdukNode current = head;
        while (current != null) {
            if (current.id == id) return current;
            current = current.next;
        }
        return null;
    }

    public ArrayList<ProdukNode> tampilkanProduk() {
        ArrayList<ProdukNode> data = new ArrayList<>();
        ProdukNode current = head;
        while (current != null) {
            data.add(current);
            current = current.next;
        }
        return data;
    }
}

// ===============================
// STACK UNTUK UNDO HAPUS
// ===============================
class StackUndo {
    ArrayList<ProdukNode> stack = new ArrayList<>();

    public void push(ProdukNode produk) {
        stack.add(produk);
    }

    public ProdukNode pop() {
        if (!stack.isEmpty()) {
            return stack.remove(stack.size() - 1);
        }
        return null;
    }
}

// ===============================
// QUEUE UNTUK ANTRIAN SERVIS
// ===============================
class QueueServis {
    ArrayList<String> queue = new ArrayList<>();

    public void enqueue(String nama) {
        queue.add(nama);
    }

    public String dequeue() {
        if (!queue.isEmpty()) {
            return queue.remove(0);
        }
        return null;
    }

    public ArrayList<String> tampilkan() {
        return queue;
    }
}

// ===============================
// BINARY SEARCH TREE NODE
// ===============================
class TreeNode {
    String nama;
    TreeNode left, right;

    public TreeNode(String nama) {
        this.nama = nama;
        this.left = null;
        this.right = null;
    }
}

// ===============================
// BINARY SEARCH TREE + INORDER
// ===============================
class BinarySearchTree {
    public TreeNode insert(TreeNode root, String nama) {
        if (root == null) return new TreeNode(nama);
        if (nama.compareTo(root.nama) < 0) {
            root.left = insert(root.left, nama);
        } else {
            root.right = insert(root.right, nama);
        }
        return root;
    }

    public void inorder(TreeNode root, ArrayList<String> hasil) {
        if (root != null) {
            inorder(root.left, hasil);
            hasil.add(root.nama);
            inorder(root.right, hasil);
        }
    }
}

// ===============================
// TOKO DATA (state bersama, dipakai semua client/thread)
// ===============================
class TokoData {
    private LinkedListProduk produkList = new LinkedListProduk();
    private StackUndo undoStack = new StackUndo();
    private QueueServis antrian = new QueueServis();
    private BinarySearchTree bst = new BinarySearchTree();
    private TreeNode root = null;

    public TokoData() {
        // Data contoh awal (sama seperti versi konsol)
        produkList.tambahProduk(101, "Laptop", "Asus", 7500000, 10);
        produkList.tambahProduk(102, "Mouse", "Logitech", 250000, 20);
        produkList.tambahProduk(103, "SSD", "Samsung", 1200000, 10);
        produkList.tambahProduk(104, "RAM", "Kingston", 650000, 15);
        root = bst.insert(root, "Laptop");
        root = bst.insert(root, "Mouse");
        root = bst.insert(root, "SSD");
        root = bst.insert(root, "RAM");
    }

    // synchronized -> agar aman saat diakses banyak thread/client sekaligus
    public synchronized String tambahProduk(int id, String nama, String merek, double harga, int stok) {
        if (produkList.cariProduk(id) != null) {
            return "GAGAL: Produk dengan ID " + id + " sudah ada.";
        }
        produkList.tambahProduk(id, nama, merek, harga, stok);
        root = bst.insert(root, nama);
        return "Produk \"" + nama + "\" berhasil ditambahkan.";
    }

    public synchronized String hapusProduk(int id) {
        ProdukNode produk = produkList.hapusProduk(id);
        if (produk != null) {
            undoStack.push(produk);
            return "Produk \"" + produk.nama + "\" berhasil dihapus. (Bisa di-undo)";
        }
        return "Produk dengan ID " + id + " tidak ditemukan.";
    }

    public synchronized String undoHapus() {
        ProdukNode produk = undoStack.pop();
        if (produk != null) {
            produkList.tambahProduk(produk.id, produk.nama, produk.merek, produk.harga, produk.stok);
            root = bst.insert(root, produk.nama);
            return "Undo berhasil! Produk \"" + produk.nama + "\" dikembalikan.";
        }
        return "Tidak ada data untuk di-undo.";
    }

    public synchronized String cariProduk(int id) {
        ProdukNode p = produkList.cariProduk(id);
        if (p == null) return "Produk tidak ditemukan.";
        StringBuilder sb = new StringBuilder();
        sb.append("Produk ditemukan:\n");
        sb.append("  ID     : ").append(p.id).append("\n");
        sb.append("  Nama   : ").append(p.nama).append("\n");
        sb.append("  Merek  : ").append(p.merek).append("\n");
        sb.append(String.format("  Harga  : Rp %,.0f%n", p.harga));
        sb.append("  Stok   : ").append(p.stok).append(" unit");
        return sb.toString();
    }

    public synchronized String tampilkanProduk() {
        ArrayList<ProdukNode> data = produkList.tampilkanProduk();
        if (data.isEmpty()) return "(Belum ada produk.)";
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-5s %-20s %-15s %12s %6s%n",
                "ID", "Nama Produk", "Merek", "Harga (Rp)", "Stok"));
        sb.append("-".repeat(62));
        for (ProdukNode p : data) {
            sb.append("\n").append(String.format("%-5d %-20s %-15s %,12.0f %6d",
                    p.id, p.nama, p.merek, p.harga, p.stok));
        }
        return sb.toString();
    }

    public synchronized String tambahAntrian(String nama) {
        antrian.enqueue(nama);
        return "\"" + nama + "\" berhasil masuk antrian servis.";
    }

    public synchronized String panggilServis() {
        String nama = antrian.dequeue();
        if (nama != null) return "Memanggil pelanggan: " + nama;
        return "Antrian servis kosong.";
    }

    public synchronized String tampilkanAntrian() {
        ArrayList<String> daftar = antrian.tampilkan();
        if (daftar.isEmpty()) return "(Antrian kosong.)";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftar.size(); i++) {
            if (i > 0) sb.append("\n");
            sb.append("[").append(i + 1).append("] ").append(daftar.get(i));
        }
        return sb.toString();
    }

    public synchronized String tampilkanInorder() {
        ArrayList<String> hasil = new ArrayList<>();
        bst.inorder(root, hasil);
        if (hasil.isEmpty()) return "(Belum ada produk.)";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < hasil.size(); i++) {
            if (i > 0) sb.append("\n");
            sb.append(i + 1).append(". ").append(hasil.get(i));
        }
        return sb.toString();
    }
}

// ===============================
// PENANGAN SATU CLIENT (1 thread per client)
// ===============================
class ClientHandler implements Runnable {
    private final Socket socket;
    private final TokoData data;

    public ClientHandler(Socket socket, TokoData data) {
        this.socket = socket;
        this.data = data;
    }

    @Override
    public void run() {
        String namaThread = Thread.currentThread().getName();
        try (
                BufferedReader in = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String perintah;
            // Loop: 1 koneksi client dipakai untuk banyak perintah (menu),
            // sampai client mengirim "EXIT" (pilih menu 0) atau koneksi putus.
            while ((perintah = in.readLine()) != null) {
                if (perintah.equals("EXIT")) {
                    System.out.println("[" + namaThread + "] Client keluar.");
                    break;
                }
                System.out.println("[" + namaThread + "] Perintah diterima: " + perintah);
                String hasil = prosesPerintah(perintah);
                kirimRespon(out, hasil);
            }
        } catch (IOException e) {
            System.out.println("[" + namaThread + "] Koneksi terputus: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }

    // Kirim hasil (boleh banyak baris) lalu tutup dengan penanda <<END>>
    private void kirimRespon(PrintWriter out, String hasil) {
        for (String baris : hasil.split("\n", -1)) {
            out.println(baris);
        }
        out.println("<<END>>");
    }

    // Pecah perintah "CMD|arg1|arg2|..." lalu panggil method TokoData yang sesuai
    private String prosesPerintah(String perintah) {
        String[] bagian = perintah.split("\\|", -1);
        String cmd = bagian[0];
        try {
            switch (cmd) {
                case "TAMBAH" -> {
                    int id = Integer.parseInt(bagian[1]);
                    String nama = bagian[2];
                    String merek = bagian[3];
                    double harga = Double.parseDouble(bagian[4]);
                    int stok = Integer.parseInt(bagian[5]);
                    return data.tambahProduk(id, nama, merek, harga, stok);
                }
                case "HAPUS" -> {
                    return data.hapusProduk(Integer.parseInt(bagian[1]));
                }
                case "UNDO" -> {
                    return data.undoHapus();
                }
                case "CARI" -> {
                    return data.cariProduk(Integer.parseInt(bagian[1]));
                }
                case "TAMPIL" -> {
                    return data.tampilkanProduk();
                }
                case "ANTRI" -> {
                    return data.tambahAntrian(bagian[1]);
                }
                case "PANGGIL" -> {
                    return data.panggilServis();
                }
                case "ANTRIAN" -> {
                    return data.tampilkanAntrian();
                }
                case "INORDER" -> {
                    return data.tampilkanInorder();
                }
                default -> {
                    return "Perintah tidak dikenali: " + cmd;
                }
            }
        } catch (NumberFormatException e) {
            return "GAGAL: data dari client tidak valid (" + e.getMessage() + ")";
        }
    }
}

// ===============================
// MAIN SERVER
// ===============================
public class TokoKomputerServer {
    public static void main(String[] args) {
        int port = 5000;
        TokoData data = new TokoData(); // satu data toko, dipakai bersama semua client

        try (ServerSocket server = new ServerSocket(port)) {
            System.out.println("===================================");
            System.out.println("=   Server Toko Komputer Jaya     =");
            System.out.println("===================================");
            System.out.println("Menunggu client di port " + port + "...");

            while (true) {
                Socket client = server.accept(); // blok sampai ada koneksi baru
                System.out.println("Client baru terhubung: " + client.getInetAddress());
                Thread t = new Thread(new ClientHandler(client, data));
                t.start();
            }
        } catch (IOException e) {
            System.out.println("Terjadi kesalahan pada server: " + e.getMessage());
        }
    }
}