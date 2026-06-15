interface MataUang {
    double konversi(double idr);
    String getSimbol();
}

class IDR implements MataUang {
    public double konversi(double idr) { return idr; }
    public String getSimbol() { return "IDR"; }
}

class USD implements MataUang {
    public double konversi(double idr) { return idr / 15.0; }
    public String getSimbol() { return "USD"; }
}

class JPY implements MataUang {
    public double konversi(double idr) { return idr * 10.0; }
    public String getSimbol() { return "JPY"; }
}

class MYR implements MataUang {
    public double konversi(double idr) { return idr / 4.0; }
    public String getSimbol() { return "MYR"; }
}

class EUR implements MataUang {
    public double konversi(double idr) { return idr / 14.0; }
    public String getSimbol() { return "EUR"; }
}