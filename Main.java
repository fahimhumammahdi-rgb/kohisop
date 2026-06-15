import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DatabaseMembership dbMember = new DatabaseMembership();
        
        PriorityQueue<PesananItem> dapurMakanan = new PriorityQueue<>(
            (a, b) -> Double.compare(b.item.harga, a.item.harga) 
        );
        Stack<PesananItem> dapurMinuman = new Stack<>();

        for (int i = 1; i <= 3; i++) {
            System.out.println("\n=== MELAYANI PELANGGAN " + i + " ===");
            
            Member member = null;
            System.out.print("Apakah pelanggan member lama? (Y/N): ");
            String isMemberLama = scanner.nextLine().trim().toUpperCase();
            
            if (isMemberLama.equals("Y")) {
                System.out.print("Masukkan Kode Member: ");
                String kode = scanner.nextLine().trim();
                member = dbMember.cariMember(kode);
                if (member != null) {
                    System.out.println("Selamat datang kembali, " + member.nama + "! Poin Anda: " + member.poin);
                } else {
                    System.out.println("Member tidak ditemukan. Mendaftar sebagai member baru.");
                }
            }
            
            if (member == null) {
                System.out.print("Masukkan Nama Pelanggan: ");
                String nama = scanner.nextLine().trim();
                member = new Member(nama, 0);
                dbMember.tambahMember(member);
                System.out.println("Berhasil mendaftar member baru! Kode Anda: " + member.kode);
            }

            SistemPemesanan sistemPesan = new SistemPemesanan();
            sistemPesan.inisialisasiMenu();
            sistemPesan.tampilkanMenu();
            sistemPesan.prosesPemesanan();

            if (sistemPesan.daftarPesanan.isEmpty()) {
                System.out.println("Tidak ada pesanan yang diproses.");
                continue;
            }

            int pilChannel = 1;
            while (true) {
                System.out.println("\nPilih Channel Pembayaran:");
                System.out.println("1. Tunai\n2. QRIS\n3. eMoney");
                System.out.print("Pilihan: ");
                try {
                    pilChannel = Integer.parseInt(scanner.nextLine().trim());
                    if (pilChannel >= 1 && pilChannel <= 3) {
                        break;
                    }
                    System.out.println("Error: Pilihan tidak valid (1-3).");
                } catch (NumberFormatException e) {
                    System.out.println("Error: Input harus berupa angka valid.");
                }
            }
            
            ChannelPembayaran channel;
            double saldoWallet = 0;
            if (pilChannel == 2) {
                channel = new QRIS();
                while (true) {
                    System.out.print("Masukkan saldo QRIS Anda (IDR): ");
                    try {
                        saldoWallet = Double.parseDouble(scanner.nextLine().trim());
                        if (saldoWallet >= 0) {
                            break;
                        }
                        System.out.println("Error: Saldo tidak boleh bernilai negatif.");
                    } catch (NumberFormatException e) {
                        System.out.println("Error: Input saldo harus berupa angka desimal/bulat valid.");
                    }
                }
            } else if (pilChannel == 3) {
                channel = new EMoney();
                while (true) {
                    System.out.print("Masukkan saldo eMoney Anda (IDR): ");
                    try {
                        saldoWallet = Double.parseDouble(scanner.nextLine().trim());
                        if (saldoWallet >= 0) {
                            break;
                        }
                        System.out.println("Error: Saldo tidak boleh bernilai negatif.");
                    } catch (NumberFormatException e) {
                        System.out.println("Error: Input saldo harus berupa angka desimal/bulat valid.");
                    }
                }
            } else {
                channel = new Tunai();
            }
            
            int pilUang = 1;
            while (true) {
                System.out.println("\nPilih Mata Uang Pembayaran:");
                System.out.println("1. IDR\n2. USD\n3. JPY\n4. MYR\n5. EUR");
                System.out.print("Pilihan: ");
                try {
                    pilUang = Integer.parseInt(scanner.nextLine().trim());
                    if (pilUang >= 1 && pilUang <= 5) {
                        break;
                    }
                    System.out.println("Error: Pilihan tidak valid (1-5).");
                } catch (NumberFormatException e) {
                    System.out.println("Error: Input harus berupa angka valid.");
                }
            }

            MataUang mataUang;
            switch (pilUang) {
                case 2: mataUang = new USD(); break;
                case 3: mataUang = new JPY(); break;
                case 4: mataUang = new MYR(); break;
                case 5: mataUang = new EUR(); break;
                default: mataUang = new IDR(); break;
            }

            CetakKuitansi kuitansi = new CetakKuitansi();
            boolean sukses = kuitansi.tampilkanKuitansi(sistemPesan.daftarPesanan, member, channel, mataUang, saldoWallet);

            if (sukses) {
                for (PesananItem p : sistemPesan.daftarPesanan) {
                    if (p.item instanceof Makanan) {
                        dapurMakanan.add(p);
                    } else if (p.item instanceof Minuman) {
                        dapurMinuman.push(p);
                    }
                }
            } else {
                System.out.println("Pesanan dibatalkan karena pembayaran gagal.");
            }
        }

        System.out.println("\n========================================");
        System.out.println("       PROSES PESANAN TIM DAPUR         ");
        System.out.println("========================================");
        
        System.out.println("\n--- Proses Makanan (Prioritas Harga Tertinggi) ---");
        if (dapurMakanan.isEmpty()) {
            System.out.println("Tidak ada pesanan makanan.");
        }
        while (!dapurMakanan.isEmpty()) {
            PesananItem p = dapurMakanan.poll();
            System.out.println("Memasak: " + p.item.nama + " | Harga: Rp" + p.item.harga + " | Qty: " + p.kuantitas);
        }

        System.out.println("\n--- Proses Minuman (Last-Ordered-First-Served) ---");
        if (dapurMinuman.isEmpty()) {
            System.out.println("Tidak ada pesanan minuman.");
        }
        while (!dapurMinuman.isEmpty()) {
            PesananItem p = dapurMinuman.pop();
            System.out.println("Membuat: " + p.item.nama + " | Harga: Rp" + p.item.harga + " | Qty: " + p.kuantitas);
        }
    }
}