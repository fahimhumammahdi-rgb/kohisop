import java.util.*;

abstract class MenuItem implements Comparable<MenuItem> {
    String kode;
    String nama;
    double harga;

    public MenuItem(String kode, String nama, double harga) {
        this.kode = kode;
        this.nama = nama;
        this.harga = harga;
    }

    abstract String getTipe();

    @Override
    public int compareTo(MenuItem other) {
        int tipeCompare = this.getTipe().compareTo(other.getTipe());
        if (tipeCompare != 0) {
            return tipeCompare;
        }
        return this.kode.compareTo(other.kode);
    }
}

class Makanan extends MenuItem {
    public Makanan(String kode, String nama, double harga) { super(kode, nama, harga); }
    @Override String getTipe() { return "Makanan"; }
}

class Minuman extends MenuItem {
    public Minuman(String kode, String nama, double harga) { super(kode, nama, harga); }
    @Override String getTipe() { return "Minuman"; }
}

class PesananItem {
    MenuItem item;
    int kuantitas;

    public PesananItem(MenuItem item, int kuantitas) {
        this.item = item;
        this.kuantitas = kuantitas;
    }
}

class SistemPemesanan {
    List<MenuItem> daftarMenu = new ArrayList<>();
    List<PesananItem> daftarPesanan = new ArrayList<>();
    Scanner scanner = new Scanner(System.in);

    public void inisialisasiMenu() {
        daftarMenu.add(new Minuman("A1", "Caffe Latte", 46));
        daftarMenu.add(new Minuman("A2", "Cappuccino", 46));
        daftarMenu.add(new Minuman("E1", "Caffe Americano", 37));
        daftarMenu.add(new Minuman("E2", "Caffe Mocha", 55));
        daftarMenu.add(new Minuman("E3", "Caramel Macchiato", 59));
        daftarMenu.add(new Minuman("E4", "Asian Dolce Latte", 55));
        daftarMenu.add(new Minuman("E5", "Double Shots Iced Shaken Espresso", 50));
        daftarMenu.add(new Minuman("B1", "Freshly Brewed Coffee", 23));
        daftarMenu.add(new Minuman("B2", "Vanilla Sweet Cream Cold Brew", 50));
        daftarMenu.add(new Minuman("B3", "Cold Brew", 44));
        
        daftarMenu.add(new Makanan("M1", "Petemania Pizza", 112));
        daftarMenu.add(new Makanan("M2", "Mie Rebus Super Mario", 35));
        daftarMenu.add(new Makanan("M3", "Ayam Bakar Goreng Rebus Spesial", 72));
        daftarMenu.add(new Makanan("M4", "Soto Kambing Iga Guling", 124));
        daftarMenu.add(new Makanan("S1", "Singkong Bakar A La Carte", 37));
        daftarMenu.add(new Makanan("S2", "Ubi Cilembu Bakar Arang", 58));
        daftarMenu.add(new Makanan("S3", "Tempe Mendoan", 18));
        daftarMenu.add(new Makanan("S4", "Tahu Bakso Extra Telur", 28));
        
        Collections.sort(daftarMenu);
    }

    public void tampilkanMenu() {
        System.out.println("=== DAFTAR MENU LENGKAP ===");
        String tipeSekarang = "";
        for (MenuItem item : daftarMenu) {
            if (!item.getTipe().equals(tipeSekarang)) {
                tipeSekarang = item.getTipe();
                System.out.println("\n--- " + tipeSekarang + " ---");
            }
            System.out.printf("%s - %-35s - Rp%.0f\n", item.kode, item.nama, item.harga);
        }
    }

    public void tampilkanTabelPesanan() {
        if (daftarPesanan.isEmpty()) return;
        
        System.out.println("\n=== DAFTAR PESANAN SEMENTARA ===");
        
        List<PesananItem> listMakanan = new ArrayList<>();
        List<PesananItem> listMinuman = new ArrayList<>();
        
        for (PesananItem p : daftarPesanan) {
            if (p.item instanceof Makanan) {
                listMakanan.add(p);
            } else if (p.item instanceof Minuman) {
                listMinuman.add(p);
            }
        }
        
        listMakanan.sort((a, b) -> Double.compare(a.item.harga, b.item.harga));
        listMinuman.sort((a, b) -> Double.compare(a.item.harga, b.item.harga));

        if (!listMakanan.isEmpty()) {
            System.out.println("[ MAKANAN ]");
            System.out.printf("%-10s %-35s %-10s %-10s\n", "Kode", "Nama Makanan", "Harga", "Kuantitas");
            System.out.println("---------------------------------------------------------------------");
            for (PesananItem p : listMakanan) {
                System.out.printf("%-10s %-35s Rp%-9.0f %-10d\n", p.item.kode, p.item.nama, p.item.harga, p.kuantitas);
            }
            System.out.println("---------------------------------------------------------------------\n");
        }

        if (!listMinuman.isEmpty()) {
            System.out.println("[ MINUMAN ]");
            System.out.printf("%-10s %-35s %-10s %-10s\n", "Kode", "Nama Minuman", "Harga", "Kuantitas");
            System.out.println("---------------------------------------------------------------------");
            for (PesananItem p : listMinuman) {
                System.out.printf("%-10s %-35s Rp%-9.0f %-10d\n", p.item.kode, p.item.nama, p.item.harga, p.kuantitas);
            }
            System.out.println("---------------------------------------------------------------------\n");
        }
    }

    public void prosesPemesanan() {
        while (true) {
            System.out.print("\nMasukkan kode menu (atau 'CC' untuk batal, 'DONE' untuk selesai pesan): ");
            String inputKode = scanner.nextLine().trim().toUpperCase();

            if (inputKode.equals("CC")) {
                System.out.println("Pesanan dibatalkan. Program berhenti.");
                System.exit(0);
            }
            if (inputKode.equals("DONE")) break;

            MenuItem itemDipilih = null;
            for (MenuItem item : daftarMenu) {
                if (item.kode.equals(inputKode)) {
                    itemDipilih = item;
                    break;
                }
            }

            if (itemDipilih == null) {
                System.out.println("Error: Kode menu tidak valid. Silakan coba lagi.");
                continue;
            }

            MenuItem finalItem = itemDipilih;
            
            long jumlahJenis = daftarPesanan.stream().filter(p -> p.item.getTipe().equals(finalItem.getTipe())).count();
            boolean sudahDipesan = daftarPesanan.stream().anyMatch(p -> p.item.kode.equals(finalItem.kode));
            
            if (!sudahDipesan && jumlahJenis >= 5) {
                System.out.println("Error: Anda sudah memesan maksimal 5 jenis " + finalItem.getTipe() + " yang berbeda.");
                continue;
            }

            int kuantitas = 1;
            while (true) {
                System.out.print("Masukkan kuantitas untuk " + finalItem.nama + " (S/0 untuk skip, Enter untuk default 1): ");
                String inputQty = scanner.nextLine().trim().toUpperCase();

                if (inputQty.equals("CC")) {
                    System.out.println("Pesanan dibatalkan. Program berhenti.");
                    System.exit(0);
                }

                if (inputQty.equals("S") || inputQty.equals("0")) {
                    kuantitas = 0;
                    break;
                } else if (inputQty.isEmpty()) {
                    kuantitas = 1;
                    break;
                }

                try {
                    kuantitas = Integer.parseInt(inputQty);
                    if (kuantitas < 0) {
                        System.out.println("Error: Kuantitas tidak boleh negatif.");
                        continue;
                    }

                    int batasMaks = finalItem instanceof Minuman ? 3 : 2;
                    if (kuantitas > batasMaks) {
                        System.out.println("Error: Kuantitas maksimal " + finalItem.getTipe() + " adalah " + batasMaks + " porsi.");
                        continue;
                    }
                    break; 
                } catch (NumberFormatException e) {
                    System.out.println("Error: Input tidak valid. Masukkan angka, S, CC, atau 0.");
                }
            }

            if (kuantitas > 0) {
                if (sudahDipesan) {
                    for (PesananItem p : daftarPesanan) {
                        if (p.item.kode.equals(finalItem.kode)) {
                            p.kuantitas = kuantitas; 
                        }
                    }
                } else {
                    daftarPesanan.add(new PesananItem(finalItem, kuantitas));
                }
                System.out.println("Item berhasil ditambahkan ke pesanan.");
                tampilkanTabelPesanan();
            } else {
                System.out.println("Pesanan dilewati.");
            }
        }
    }
}