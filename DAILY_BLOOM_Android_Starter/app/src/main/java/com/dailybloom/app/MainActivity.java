package com.dailybloom.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.SharedPreferences;
import android.text.InputType;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int navy = Color.rgb(10, 31, 88);
    private final int blue = Color.rgb(111, 150, 209);
    private final int ivory = Color.rgb(247, 242, 236);
    private final int ink = Color.rgb(35, 45, 65);
    private LinearLayout page;
    private LinearLayout content;
    private String currentMenu = "Dashboard";
    private SharedPreferences prefs;
    private final ArrayList<Flower> flowers = new ArrayList<>();

    private static class Flower {
        String name;
        int price;
        Flower(String name, int price) { this.name = name; this.price = price; }
    }

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("daily_bloom_local", MODE_PRIVATE);
        loadFlowers();
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        showApp();
    }

    private void showApp() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(ivory);

        page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(22), dp(18), dp(24));
        scroll.addView(page);

        TextView brand = new TextView(this);
        brand.setText("DAILY BLOOM");
        brand.setTextSize(26);
        brand.setTextColor(navy);
        brand.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        page.addView(brand);

        TextView subtitle = new TextView(this);
        subtitle.setText("FLOWER SHOP MANAGEMENT");
        subtitle.setTextSize(11);
        subtitle.setTextColor(blue);
        subtitle.setPadding(0, dp(3), 0, dp(16));
        page.addView(subtitle);

        TextView navLabel = new TextView(this);
        navLabel.setText("MENU UTAMA");
        navLabel.setTextColor(ink);
        navLabel.setTextSize(11);
        navLabel.setTypeface(null, Typeface.BOLD);
        navLabel.setPadding(0, 0, 0, dp(8));
        page.addView(navLabel);

        String[] menus = {"Dashboard", "Stok", "Pembelian", "Penjualan", "Laporan", "Pengaturan"};
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.VERTICAL);
        page.addView(nav);
        for (String menu : menus) {
            Button b = new Button(this);
            b.setAllCaps(false);
            b.setText(menu.equals("Stok") ? "Stok Bunga" : menu);
            b.setTextSize(14);
            b.setTextColor(menu.equals(currentMenu) ? Color.WHITE : navy);
            b.setBackground(round(menu.equals(currentMenu) ? navy : Color.WHITE, 14));
            LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, dp(44));
            bp.bottomMargin = dp(6);
            nav.addView(b, bp);
            b.setOnClickListener(v -> {
                currentMenu = menu;
                renderContent();
                showApp();
            });
        }

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.topMargin = dp(12);
        page.addView(content, cp);
        renderContent();

        TextView footer = new TextView(this);
        footer.setText("DAILY BLOOM • Data tersimpan di perangkat ini");
        footer.setTextColor(Color.GRAY);
        footer.setTextSize(10);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(22), 0, 0);
        page.addView(footer);

        setContentView(scroll);
    }

    private void renderContent() {
        if (content == null) return;
        content.removeAllViews();
        if ("Dashboard".equals(currentMenu)) renderDashboard();
        else if ("Stok".equals(currentMenu)) renderStock();
        else if ("Pengaturan".equals(currentMenu)) renderSettings();
        else renderComingSoon(currentMenu);
    }

    private void renderDashboard() {
        heading("Dashboard");
        TextView intro = text("Ringkasan awal DAILY BLOOM. Angka akan terisi setelah fitur transaksi diaktifkan.", 13, ink);
        card(intro);
        metric("Jenis bunga terdaftar", String.valueOf(flowers.size()));
        metric("Total stok bunga", "0 tangkai");
        metric("Penjualan hari ini", "Rp0");
        metric("Laba hari ini", "Rp0");
        TextView tip = text("Mulai dengan membuka menu Stok Bunga untuk mengelola daftar bunga.", 13, navy);
        card(tip);
    }

    private void renderStock() {
        heading("Stok Bunga");
        TextView info = text("Daftar master bunga. Satuan stok DAILY BLOOM adalah tangkai. Stok awal belum diisi dan akan tetap 0 sampai transaksi pembelian dibuat.", 12, ink);
        card(info);

        Button add = button("+ Tambah bunga", true);
        content.addView(add, matchWrap());
        add.setOnClickListener(v -> showFlowerDialog(-1));

        if (flowers.isEmpty()) {
            TextView empty = text("Belum ada data bunga. Tekan Tambah bunga untuk mulai.", 14, ink);
            empty.setGravity(Gravity.CENTER);
            card(empty);
            return;
        }

        for (int i = 0; i < flowers.size(); i++) {
            final int index = i;
            Flower f = flowers.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(dp(14), dp(12), dp(14), dp(12));
            row.setBackground(round(Color.WHITE, 14));
            LinearLayout.LayoutParams rp = matchWrap();
            rp.topMargin = dp(8);
            content.addView(row, rp);

            TextView name = text(f.name, 16, navy);
            name.setTypeface(null, Typeface.BOLD);
            row.addView(name);
            row.addView(text("Stok: 0 tangkai  •  Harga jual: " + rupiah(f.price), 12, ink));

            LinearLayout actions = new LinearLayout(this);
            actions.setOrientation(LinearLayout.HORIZONTAL);
            Button edit = button("Edit", false);
            Button delete = button("Hapus", false);
            LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(0, dp(40), 1);
            ap.topMargin = dp(8);
            ap.rightMargin = dp(5);
            actions.addView(edit, ap);
            LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(0, dp(40), 1);
            dp.topMargin = dp(8);
            actions.addView(delete, dp);
            row.addView(actions);

            edit.setOnClickListener(v -> showFlowerDialog(index));
            delete.setOnClickListener(v -> confirmDelete(index));
        }
    }

    private void renderSettings() {
        heading("Pengaturan");
        card(text("Versi awal menyimpan daftar bunga secara lokal di perangkat Android ini. Data tidak dikirim ke server.", 13, ink));
        card(text("Nama aplikasi: DAILY BLOOM\nTema: Fresh Blue\nSatuan bunga: Tangkai\nMode: Offline", 13, navy));
        card(text("Pengaturan toko, akun karyawan, sinkronisasi, dan backup akan ditambahkan pada tahap berikutnya.", 12, ink));
    }

    private void renderComingSoon(String menu) {
        heading(menu);
        card(text("Menu " + menu + " sudah dapat dibuka. Fitur ini sedang disiapkan dan belum digunakan untuk transaksi nyata.", 14, ink));
        card(text("Kami akan menghubungkan menu ini setelah fondasi data bunga dan penyimpanan lokal selesai diuji.", 12, navy));
    }

    private void showFlowerDialog(int index) {
        boolean editing = index >= 0;
        Flower old = editing ? flowers.get(index) : null;
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(20), dp(8), dp(20), 0);

        EditText name = new EditText(this);
        name.setSingleLine(true);
        name.setHint("Contoh: Aster Pink");
        name.setText(editing ? old.name : "");
        form.addView(name);

        EditText price = new EditText(this);
        price.setSingleLine(true);
        price.setInputType(InputType.TYPE_CLASS_NUMBER);
        price.setHint("Harga jual per tangkai (Rp)");
        price.setText(editing ? String.valueOf(old.price) : "");
        form.addView(price);

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle(editing ? "Edit bunga" : "Tambah bunga")
            .setView(form)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String n = name.getText().toString().trim();
            String p = price.getText().toString().trim();
            if (n.isEmpty() || p.isEmpty()) {
                Toast.makeText(this, "Nama dan harga jual harus diisi.", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                int value = Integer.parseInt(p);
                if (value < 0) throw new NumberFormatException();
                if (editing) {
                    old.name = n;
                    old.price = value;
                } else {
                    flowers.add(new Flower(n, value));
                }
                saveFlowers();
                dialog.dismiss();
                renderContent();
                Toast.makeText(this, "Data bunga berhasil disimpan.", Toast.LENGTH_SHORT).show();
            } catch (NumberFormatException ex) {
                Toast.makeText(this, "Harga harus berupa angka yang valid.", Toast.LENGTH_SHORT).show();
            }
        }));
        dialog.show();
    }

    private void confirmDelete(int index) {
        new AlertDialog.Builder(this)
            .setTitle("Hapus bunga?")
            .setMessage("Data " + flowers.get(index).name + " akan dihapus dari daftar.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus", (d, w) -> {
                flowers.remove(index);
                saveFlowers();
                renderContent();
                Toast.makeText(this, "Data bunga dihapus.", Toast.LENGTH_SHORT).show();
            }).show();
    }

    private void loadFlowers() {
        flowers.clear();
        try {
            JSONArray array = new JSONArray(prefs.getString("flowers", "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                flowers.add(new Flower(obj.optString("name"), obj.optInt("price", 0)));
            }
        } catch (Exception ignored) { }
    }

    private void saveFlowers() {
        JSONArray array = new JSONArray();
        for (Flower f : flowers) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("name", f.name);
                obj.put("price", f.price);
                array.put(obj);
            } catch (Exception ignored) { }
        }
        prefs.edit().putString("flowers", array.toString()).apply();
    }

    private void heading(String value) {
        TextView h = text(value, 21, navy);
        h.setTypeface(null, Typeface.BOLD);
        h.setPadding(0, 0, 0, dp(10));
        content.addView(h);
    }

    private void metric(String label, String value) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(14), dp(12), dp(14), dp(12));
        box.setBackground(round(Color.WHITE, 14));
        LinearLayout.LayoutParams lp = matchWrap();
        lp.bottomMargin = dp(8);
        content.addView(box, lp);
        box.addView(text(label, 12, ink));
        TextView v = text(value, 20, navy);
        v.setTypeface(null, Typeface.BOLD);
        box.addView(v);
    }

    private void card(TextView child) {
        LinearLayout box = new LinearLayout(this);
        box.setPadding(dp(14), dp(13), dp(14), dp(13));
        box.setBackground(round(Color.WHITE, 14));
        LinearLayout.LayoutParams lp = matchWrap();
        lp.bottomMargin = dp(8);
        content.addView(box, lp);
        box.addView(child);
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private Button button(String label, boolean primary) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(13);
        b.setTextColor(primary ? Color.WHITE : navy);
        b.setBackground(round(primary ? navy : blue, 12));
        return b;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private String rupiah(int value) {
        return String.format(Locale.US, "Rp%,d", value).replace(',', '.');
    }
}
