class PengenaanPajak {
    public static double hitungPajak(MenuItem item, Member member) {
        // Bug #16: Member baru tidak berhak mendapat bebas pajak pada transaksi pertamanya (!member.isBaru)
        if (member != null && !member.isBaru && member.kode.contains("A")) {
            return 0;
        }
        
        if (item instanceof Minuman) {
            if (item.harga < 50) return 0;
            else if (item.harga <= 55) return item.harga * 0.08;
            else return item.harga * 0.11;
        } else if (item instanceof Makanan) {
            if (item.harga > 50) return item.harga * 0.08;
            else return item.harga * 0.11;
        }
        return 0;
    }
}