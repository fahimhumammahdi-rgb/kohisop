interface ChannelPembayaran {
    double hitungDiskon(double total);
    double getBiayaAdmin();
    String getNama();
}

class Tunai implements ChannelPembayaran {
    public double hitungDiskon(double total) { return 0; }
    public double getBiayaAdmin() { return 0; }
    public String getNama() { return "Tunai"; }
}

class QRIS implements ChannelPembayaran {
    public double hitungDiskon(double total) { return total * 0.05; }
    public double getBiayaAdmin() { return 0; }
    public String getNama() { return "QRIS"; }
}

class EMoney implements ChannelPembayaran {
    public double hitungDiskon(double total) { return total * 0.07; }
    public double getBiayaAdmin() { return 20; }
    public String getNama() { return "eMoney"; }
}