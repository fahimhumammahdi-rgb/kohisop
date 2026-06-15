import java.util.*;

class Member {
    String kode;
    String nama;
    int poin;
    boolean isBaru; 

    public Member(String nama, int poinAwal) {
        this.nama = nama;
        this.poin = poinAwal;
        this.kode = generateKode();
        this.isBaru = true; 
    }

    private String generateKode() {
        String chars = "ABCDEF0123456789";
        StringBuilder sb = new StringBuilder();
        Random rnd = new Random();
        for (int i = 0; i < 6; i++) {
            sb.append(chars.charAt(rnd.nextInt(chars.length())));
        }
        return sb.toString();
    }
}

class DatabaseMembership {
    LinkedList<Member> daftarMember = new LinkedList<>();

    public void tambahMember(Member m) {
        daftarMember.add(m);
    }

    public Member cariMember(String kode) {
        for (Member m : daftarMember) {
            if (m.kode.equals(kode)) return m;
        }
        return null;
    }
}

class CetakKuitansi {
    public boolean tampilkanKuitansi(List<PesananItem> pesanan, Member member, ChannelPembayaran channel, MataUang mataUang, double saldoWallet) {
        int poinAwal = member.poin;

        pesanan.sort((a, b) -> {
            int tipeCompare = a.item.getTipe().compareTo(b.item.getTipe());
            if (tipeCompare != 0) return tipeCompare;
            return Double.compare(a.item.harga, b.item.harga);
        });

        double totalSebelumPajakIDR = 0;
        double totalPajakIDR = 0;

        for (PesananItem p : pesanan) {
            totalSebelumPajakIDR += p.item.harga * p.kuantitas;
            double pajakPerPorsi = PengenaanPajak.hitungPajak(p.item, member);
            totalPajakIDR += pajakPerPorsi * p.kuantitas;
        }

        double totalDenganPajakIDR = totalSebelumPajakIDR + totalPajakIDR;
        double diskon = channel.hitungDiskon(totalDenganPajakIDR);
        double biayaAdmin = channel.getBiayaAdmin();

        double totalAkhirIDR = totalDenganPajakIDR - diskon + biayaAdmin;
        double potongPoinIDR = 0;

        if (mataUang.getSimbol().equals("IDR") && member.poin > 0) {
            double nilaiPoinIDR = member.poin * 2.0;
            if (nilaiPoinIDR >= totalAkhirIDR) {
                potongPoinIDR = totalAkhirIDR;
                member.poin -= (int) Math.ceil(totalAkhirIDR / 2.0);
                totalAkhirIDR = 0;
            } else {
                potongPoinIDR = nilaiPoinIDR;
                totalAkhirIDR -= nilaiPoinIDR;
                member.poin = 0;
            }
        }

        if (!(channel instanceof Tunai)) {
            if (saldoWallet < totalAkhirIDR) {
                System.out.println("\n[TRANSAKSI GAGAL] Saldo " + channel.getNama() + " tidak mencukupi.");
                System.out.printf("Total Tagihan: %.2f %s | Saldo Anda: %.2f %s\n", 
                                  mataUang.konversi(totalAkhirIDR), mataUang.getSimbol(), 
                                  mataUang.konversi(saldoWallet), mataUang.getSimbol());
                
                member.poin = poinAwal;
                return false; 
            }
        }

        System.out.println("\n========================================");
        System.out.println("          KUITANSI KOHISOP II           ");
        System.out.println("========================================");
        
        System.out.printf("%-6s %-25s %-8s %-5s %-8s %-7s\n", "Kode", "Nama Item", "Harga", "Qty", "Total", "Pajak");
        System.out.println("-------------------------------------------------------------------------");
        for (PesananItem p : pesanan) {
            double itemTotal = p.item.harga * p.kuantitas;
            double itemPajak = PengenaanPajak.hitungPajak(p.item, member) * p.kuantitas;
            System.out.printf("%-6s %-25s Rp%-7.0f %-5d Rp%-7.0f Rp%-6.0f\n", 
                              p.item.kode, p.item.nama, p.item.harga, p.kuantitas, itemTotal, itemPajak);
        }
        System.out.println("-------------------------------------------------------------------------");
        System.out.printf("Total Harga (Sebelum Pajak): Rp%.0f\n", totalSebelumPajakIDR);
        System.out.printf("Total Harga (Dengan Pajak) : Rp%.0f\n", totalDenganPajakIDR);
        System.out.printf("Diskon Channel             : Rp%.0f\n", diskon);
        
        if (biayaAdmin > 0) {
            System.out.printf("Biaya Admin Channel        : Rp%.0f\n", biayaAdmin);
        }
        if (potongPoinIDR > 0) {
            System.out.printf("Potongan Poin Member       : Rp%.0f\n", potongPoinIDR);
        }
        
        System.out.println("\n--- TAGIHAN MATA UANG PILIHAN (" + mataUang.getSimbol() + ") ---");
        System.out.printf("Total Sebelum Pajak dll    : %.2f %s\n", mataUang.konversi(totalSebelumPajakIDR), mataUang.getSimbol());
        System.out.printf("TOTAL TAGIHAN AKHIR        : %.2f %s\n", mataUang.konversi(totalAkhirIDR), mataUang.getSimbol());

        System.out.println("\n--- INFORMASI MEMBERSHIP ---");
        int poinDidapat = (int) (totalAkhirIDR / 10); 
        
        if (member.kode.contains("A")) {
            poinDidapat *= 2;
            System.out.println("(Bonus Double Poin Member A)");
        }
        member.poin += poinDidapat;
        
        System.out.println("Nama Member            : " + member.nama);
        System.out.println("Kode Member            : " + member.kode);
        System.out.println("Poin Sebelum Transaksi : " + poinAwal);
        System.out.println("Poin Setelah Transaksi : " + member.poin);

        System.out.println("========================================");
        System.out.println("  Terima kasih dan silakan datang kembali ");
        System.out.println("========================================");
        
        member.isBaru = false;
        return true;
    }
}