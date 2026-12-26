package com.dailybloom.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ScrollView;

public class MainActivity extends Activity {
    private final int navy = Color.rgb(10, 31, 88);
    private final int blue = Color.rgb(111, 150, 209);
    private final int ivory = Color.rgb(247, 242, 236);

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        getWindow().getDecorView().setSystemUiVisibility(0);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(ivory);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(24, 28, 24, 28);
        scroll.addView(page);

        TextView brand = new TextView(this);
        brand.setText("DAILY BLOOM");
        brand.setTextSize(27);
        brand.setTextColor(navy);
        brand.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        page.addView(brand);

        TextView subtitle = new TextView(this);
        subtitle.setText("Flower Shop Management");
        subtitle.setTextSize(14);
        subtitle.setTextColor(blue);
        subtitle.setPadding(0, 4, 0, 22);
        page.addView(subtitle);

        addSection(page, "Dashboard", "Ringkasan penjualan, laba, dan stok akan ditampilkan di sini.");
        addSection(page, "Stok Bunga", "Pencatatan seluruh bunga menggunakan satuan tangkai.");
        addSection(page, "Pembelian", "Pembelian bunga dan supplies dari supplier.");
        addSection(page, "Penjualan", "Penjualan bunga per tangkai dan pilihan packing.");
        addSection(page, "Laporan", "Omzet, HPP, laba kotor, laba bersih, dan pengeluaran.");
        addSection(page, "Pengaturan", "Profil toko, data bunga, supplies, supplier, dan akun.");

        TextView note = new TextView(this);
        note.setText("VERSI FONDASI 0.1.0\nAplikasi awal untuk pengujian tampilan. Fitur transaksi dan sinkronisasi belum diaktifkan.");
        note.setTextSize(12);
        note.setTextColor(Color.DKGRAY);
        note.setPadding(4, 18, 4, 8);
        page.addView(note);

        setContentView(scroll);
    }

    private void addSection(LinearLayout parent, String title, String description) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(18, 16, 18, 16);
        card.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 12);
        card.setLayoutParams(lp);

        TextView heading = new TextView(this);
        heading.setText(title);
        heading.setTextSize(17);
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        heading.setTextColor(navy);
        card.addView(heading);

        TextView body = new TextView(this);
        body.setText(description);
        body.setTextSize(13);
        body.setTextColor(Color.DKGRAY);
        body.setPadding(0, 6, 0, 0);
        card.addView(body);
        parent.addView(card);
    }
}
