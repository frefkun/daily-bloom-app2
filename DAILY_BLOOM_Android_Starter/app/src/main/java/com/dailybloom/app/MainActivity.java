package com.dailybloom.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.SharedPreferences;
import android.content.Intent;
import android.net.Uri;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import com.dailybloom.app.LocalDatabase;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.Editable;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private final int navy=Color.rgb(10,31,88), blue=Color.rgb(111,150,209), ivory=Color.rgb(247,242,236), ink=Color.rgb(198,211,232), surface=Color.rgb(20,43,98), surfaceAlt=Color.rgb(30,54,111), muted=Color.rgb(158,178,208);
    private LinearLayout page,content;
    private String currentMenu="Dashboard";
    private SharedPreferences prefs;
    private LocalDatabase localDatabase;
    private static final int REQUEST_BACKUP_EXPORT=7101,REQUEST_BACKUP_IMPORT=7102;
    private final ArrayList<Flower> flowers=new ArrayList<>();
    private final ArrayList<Supply> supplies=new ArrayList<>();
    private final ArrayList<Purchase> purchases=new ArrayList<>();
    private final ArrayList<Sale> sales=new ArrayList<>();
    private final ArrayList<StockLog> stockLogs=new ArrayList<>();
    private final ArrayList<String> suppliers=new ArrayList<>();
    private final ArrayList<Expense> expenses=new ArrayList<>();
    private final String[] packNames={"Tanpa Kemasan","Small Packaging","Medium Packaging","Large Packaging"};
    private final int[] packPrices={0,5000,10000,15000};
    private final String[][] recipeNames={{"Kertas wrap","Stiker","Pita","Plastik Packing"},{"Kertas wrap","Stiker","Pita","Plastik Packing"},{"Kertas wrap","Stiker","Pita","Plastik Packing"}};
    private final int[][] recipeQty={{1,1,1,1},{2,1,1,1},{3,1,1,1}};

    private static class Flower { String name; int price,stock,minimumStock; double cost; Flower(String n,int p,int s,double c){name=n;price=p;stock=s;cost=c;minimumStock=0;} }
    private static class Supply { String name; int stock,minimumStock; double cost; Supply(String n,int s,double c){name=n;stock=s;cost=c;minimumStock=0;} }
    private static class Line { String name; int qty,price; Line(String n,int q,int p){name=n;qty=q;price=p;} }
    private static class Purchase { String type,supplier,date,status; int packing,ongkir,parkir,kargo,other; ArrayList<Line> lines=new ArrayList<>(); }
    private static class SaleLine { String name; int qty,price; double hpp; SaleLine(String n,int q,int p,double h){name=n;qty=q;price=p;hpp=h;} }
    private static class Sale { String date,payment,packaging; int packagingPrice; double packagingHpp; ArrayList<SaleLine> lines=new ArrayList<>(); }
    private static class StockLog { String type,name,date,reason; int quantity,before,after; }
    private static class Expense { String date,category,description,payment; int amount; }

    @Override public void onCreate(Bundle b){super.onCreate(b);prefs=getSharedPreferences("daily_bloom_local",MODE_PRIVATE);localDatabase=new LocalDatabase(this);loadData();getWindow().setStatusBarColor(navy);getWindow().setNavigationBarColor(navy);showApp();}
    private void showApp(){
        getWindow().setStatusBarColor(Color.rgb(10,31,88));
        getWindow().setNavigationBarColor(Color.rgb(10,31,88));
        getWindow().getDecorView().setSystemUiVisibility(0);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(1);
        root.setBackgroundColor(Color.rgb(10,31,88));
        LinearLayout header=new LinearLayout(this);
        header.setOrientation(1);
        header.setPadding(dp(20),dp(18),dp(20),dp(18));
        header.setBackgroundColor(navy);
        TextView brand=text("DAILY BLOOM",20,ivory);
        brand.setTypeface(null,Typeface.BOLD);
        header.addView(brand);
        TextView tagline=text("FLOWER SHOP MANAGEMENT",10,Color.rgb(111,150,209));
        tagline.setLetterSpacing(0.12f);
        tagline.setPadding(0,dp(3),0,dp(14));
        header.addView(tagline);
        LinearLayout welcome=new LinearLayout(this);
        welcome.setOrientation(1);
        welcome.setPadding(dp(16),dp(14),dp(16),dp(14));
        welcome.setBackground(round(Color.rgb(20,43,98),16));
        TextView greeting=text("Selamat datang kembali",16,ivory);
        greeting.setTypeface(null,Typeface.BOLD);
        welcome.addView(greeting);
        TextView desc=text("Kelola stok, pembelian, dan penjualan DAILY BLOOM dengan mudah.",12,Color.rgb(198,211,232));
        desc.setPadding(0,dp(5),0,0);
        welcome.addView(desc);
        header.addView(welcome);
        root.addView(header,match());

        ScrollView scroll=new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout body=new LinearLayout(this);
        body.setOrientation(1);
        body.setPadding(dp(18),dp(16),dp(18),dp(24));
        scroll.addView(body);
        TextView menuTitle=text("MENU UTAMA",11,Color.rgb(158,178,208));
        menuTitle.setTypeface(null,Typeface.BOLD);
        menuTitle.setLetterSpacing(0.10f);
        menuTitle.setPadding(0,0,0,dp(10));
        body.addView(menuTitle);
        String[] menus={"Dashboard","Stok","Pembelian","Penjualan","Laporan","Pengaturan"};
        String[] labels={"Ringkasan usaha","Bunga & supplies","Catat stok masuk","Catat transaksi","Rekap usaha","Atur aplikasi"};
        String[] symbols={"⌂","✿","＋","↗","▤","⚙"};
        for(int i=0;i<menus.length;i+=2){
            LinearLayout row=new LinearLayout(this);
            row.setOrientation(0);
            LinearLayout.LayoutParams rp=match();
            rp.bottomMargin=dp(10);
            body.addView(row,rp);
            for(int j=i;j<Math.min(i+2,menus.length);j++){
                final String menu=menus[j];
                LinearLayout tile=new LinearLayout(this);
                tile.setOrientation(1);
                tile.setGravity(Gravity.CENTER_VERTICAL);
                tile.setPadding(dp(14),dp(13),dp(10),dp(13));
                GradientDrawable bg=round(surface,15);
                bg.setStroke(dp(1),Color.rgb(55,76,119));
                tile.setBackground(bg);
                TextView symbol=text(symbols[j],22,Color.rgb(111,150,209));
                symbol.setGravity(Gravity.CENTER);
                LinearLayout iconWrap=new LinearLayout(this);
                iconWrap.setGravity(Gravity.CENTER);
                iconWrap.setBackground(round(Color.rgb(30,54,111),12));
                iconWrap.addView(symbol,new LinearLayout.LayoutParams(dp(40),dp(40)));
                tile.addView(iconWrap,new LinearLayout.LayoutParams(dp(40),dp(40)));
                TextView title=text(menu,14,Color.rgb(247,242,236));
                title.setTypeface(null,Typeface.BOLD);
                title.setPadding(0,dp(10),0,dp(2));
                tile.addView(title);
                tile.addView(text(labels[j],10,Color.rgb(174,190,215)));
                LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(0,-2,1);
                if(j%2==0)tp.rightMargin=dp(6);else tp.leftMargin=dp(6);
                row.addView(tile,tp);
                tile.setOnClickListener(v->{currentMenu=menu;showApp();});
            }
        }
        content=new LinearLayout(this);
        content.setOrientation(1);
        LinearLayout.LayoutParams cp=match();
        cp.topMargin=dp(12);
        body.addView(content,cp);
        renderContent();
        TextView foot=text("DAILY BLOOM  •  Data tersimpan di perangkat ini",10,Color.rgb(150,170,200));
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0,dp(18),0,0);
        body.addView(foot);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
    }
    private void renderContent(){content.removeAllViews();switch(currentMenu){case "Dashboard":renderDashboard();break;case "Stok":renderStock();break;case "Pembelian":renderPurchases();break;case "Penjualan":renderSales();break;case "Laporan":renderReports();break;case "Pengaturan":renderSettings();break;default:heading(currentMenu);card(text("Fitur "+currentMenu+" akan diaktifkan pada tahap berikutnya.",14,ink));}}
    private void renderSettings(){
        heading("Pengaturan");
        card(text("DAILY BLOOM • Deep Navy Dark Theme • Mode offline",13,ivory));
        card(text("Data utama tersimpan di perangkat ini. Buat backup secara berkala agar data tetap aman jika aplikasi dihapus atau perangkat bermasalah.",12,ink));
        Button pack=button("Atur harga kemasan",false);content.addView(pack,match());pack.setOnClickListener(v->showPackagingPrices());
        Button export=button("Buat backup data (JSON)",true);content.addView(export,match());export.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");i.putExtra(Intent.EXTRA_TITLE,"DAILY_BLOOM_Backup.json");startActivityForResult(i,REQUEST_BACKUP_EXPORT);});
        Button restore=button("Pulihkan dari backup JSON",false);content.addView(restore,match());restore.setOnClickListener(v->{new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle("Pulihkan data?").setMessage("Data aplikasi saat ini akan diganti dengan isi file backup. Pastikan Anda sudah membuat backup terbaru sebelum melanjutkan.").setNegativeButton("Batal",null).setPositiveButton("Pilih file",(d,w)->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");startActivityForResult(i,REQUEST_BACKUP_IMPORT);}).show();});
        card(text("Penting: jangan hapus aplikasi sebelum membuat dan menyimpan file backup. File backup dapat disimpan di penyimpanan perangkat atau Google Drive.",12,ink));
    }
    private void showPackagingPrices(){
        LinearLayout f=form();EditText small=field("Small Packaging (Rp)",String.valueOf(packPrices[1]),true),medium=field("Medium Packaging (Rp)",String.valueOf(packPrices[2]),true),large=field("Large Packaging (Rp)",String.valueOf(packPrices[3]),true);
        f.addView(small);f.addView(medium);f.addView(large);
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle("Harga jual kemasan").setView(f).setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{
            try{int a=num(small),b=num(medium),c=num(large);if(a<0||b<0||c<0)throw new Exception();packPrices[1]=a;packPrices[2]=b;packPrices[3]=c;saveData();toast("Harga kemasan berhasil diperbarui.");}
            catch(Exception e){toast("Masukkan harga kemasan yang valid.");}
        }).show();
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(resultCode!=RESULT_OK||data==null||data.getData()==null)return;
        Uri uri=data.getData();
        try{
            if(requestCode==REQUEST_BACKUP_EXPORT){
                String payload=prefs.getString("db","");
                if(payload==null||payload.trim().isEmpty())throw new Exception("Data belum tersedia untuk dibackup.");
                OutputStream out=getContentResolver().openOutputStream(uri);
                if(out==null)throw new Exception("File tidak dapat dibuat.");
                out.write(payload.getBytes("UTF-8"));out.flush();out.close();toast("Backup DAILY BLOOM berhasil disimpan.");
            }else if(requestCode==REQUEST_BACKUP_IMPORT){
                InputStream in=getContentResolver().openInputStream(uri);if(in==null)throw new Exception("File tidak dapat dibaca.");
                ByteArrayOutputStream buffer=new ByteArrayOutputStream();byte[] bytes=new byte[4096];int count;while((count=in.read(bytes))!=-1)buffer.write(bytes,0,count);in.close();
                String payload=new String(buffer.toByteArray(),"UTF-8");JSONObject check=new JSONObject(payload);
                if(check.optJSONArray("flowers")==null||check.optJSONArray("supplies")==null)throw new Exception("Format backup tidak sesuai.");
                if(!localDatabase.writeState(payload))throw new Exception("Database tidak dapat menyimpan file backup.");
                prefs.edit().putString("db",payload).apply();
                flowers.clear();supplies.clear();purchases.clear();sales.clear();stockLogs.clear();suppliers.clear();expenses.clear();
                loadData();showApp();toast("Backup berhasil dipulihkan.");
            }
        }catch(Exception e){toast("Gagal memproses backup: "+(e.getMessage()==null?"periksa file dan coba lagi.":e.getMessage()));}
    }
    private void renderDashboard(){heading("Dashboard");metric("Jenis bunga",String.valueOf(flowers.size()));int total=0;for(Flower f:flowers)total+=f.stock;metric("Total stok bunga",total+" tangkai");metric("Jenis supplies",String.valueOf(supplies.size()));int low=0;for(Flower f:flowers)if(f.stock<=f.minimumStock)low++;for(Supply x:supplies)if(x.stock<=x.minimumStock)low++;metric("Stok mencapai batas minimum",String.valueOf(low));metric("Transaksi pembelian",String.valueOf(purchases.size()));card(text("Pembelian yang dikonfirmasi akan otomatis menambah stok dan memperbarui HPP rata-rata.",12,ivory));}
    private void renderStock(){
        heading("Stok Bunga");
        Button add=button("+ Tambah bunga",true);content.addView(add,match());add.setOnClickListener(v->showFlowerDialog(-1));
        if(flowers.isEmpty())card(text("Belum ada data bunga. Tambahkan nama bunga dan harga jual terlebih dahulu.",13,ink));
        for(int i=0;i<flowers.size();i++){final int ix=i;Flower f=flowers.get(i);LinearLayout box=panel();TextView t=text(f.name,16,ivory);t.setTypeface(null,Typeface.BOLD);box.addView(t);box.addView(text("Stok: "+f.stock+" tangkai  •  Minimum: "+f.minimumStock+"  •  HPP: "+rupiah((int)Math.round(f.cost))+"  •  Jual: "+rupiah(f.price),12,ink));LinearLayout actions=new LinearLayout(this);Button edit=button("Edit",false),del=button("Hapus",false);LinearLayout.LayoutParams a=new LinearLayout.LayoutParams(0,dp(40),1);a.topMargin=dp(6);a.rightMargin=dp(5);actions.addView(edit,a);LinearLayout.LayoutParams d=new LinearLayout.LayoutParams(0,dp(40),1);d.topMargin=dp(6);actions.addView(del,d);box.addView(actions);edit.setOnClickListener(v->showFlowerDialog(ix));del.setOnClickListener(v->new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle("Hapus bunga?").setMessage(f.name).setNegativeButton("Batal",null).setPositiveButton("Hapus",(x,w)->{flowers.remove(ix);saveData();renderContent();}).show());}
        heading("Aktivitas Stok");
        Button damaged=button("Catat bunga rusak",false);content.addView(damaged,match());damaged.setOnClickListener(v->showStockChangeDialog(false));
        Button opname=button("Stok opname / penyesuaian",false);content.addView(opname,match());opname.setOnClickListener(v->showStockChangeDialog(true));
        Button supplyOpname=button("Stok opname supplies",false);content.addView(supplyOpname,match());supplyOpname.setOnClickListener(v->showSupplyOpnameDialog());
        if(stockLogs.isEmpty())card(text("Belum ada riwayat perubahan stok.",12,ink));
        for(int i=stockLogs.size()-1;i>=0;i--){StockLog log=stockLogs.get(i);LinearLayout entry=panel();TextView h=text(log.type+" • "+log.name,14,ivory);h.setTypeface(null,Typeface.BOLD);entry.addView(h);entry.addView(text(log.date+" • "+log.reason,11,ink));entry.addView(text("Stok: "+log.before+" → "+log.after+" (perubahan "+(log.after-log.before)+")",12,ink));}
        heading("Stok Supplies");
        Button addS=button("+ Tambah supplies",false);content.addView(addS,match());addS.setOnClickListener(v->showSupplyDialog(-1));
        if(supplies.isEmpty())card(text("Belum ada supplies. Tambahkan wrap, stiker, pita, dan plastik packing.",13,ink));
        for(int i=0;i<supplies.size();i++){final int ix=i;Supply s=supplies.get(i);LinearLayout box=panel();TextView t=text(s.name,15,ivory);t.setTypeface(null,Typeface.BOLD);box.addView(t);box.addView(text("Stok: "+s.stock+"  •  Minimum: "+s.minimumStock+"  •  HPP: "+rupiah((int)Math.round(s.cost)),12,ink));LinearLayout actions=new LinearLayout(this);Button edit=button("Edit",false),del=button("Hapus",false);LinearLayout.LayoutParams a=new LinearLayout.LayoutParams(0,dp(40),1);a.topMargin=dp(6);a.rightMargin=dp(5);actions.addView(edit,a);LinearLayout.LayoutParams d=new LinearLayout.LayoutParams(0,dp(40),1);d.topMargin=dp(6);actions.addView(del,d);box.addView(actions);edit.setOnClickListener(v->showSupplyDialog(ix));del.setOnClickListener(v->new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle("Hapus supplies?").setMessage(s.name).setNegativeButton("Batal",null).setPositiveButton("Hapus",(x,w)->{supplies.remove(ix);saveData();renderContent();}).show());}
    }
    private void renderSales(){
        heading("Penjualan");
        card(text("Catat penjualan bunga per tangkai. Stok bunga dan supplies packing akan berkurang otomatis setelah transaksi disimpan.",13,ink));
        Button add=button("+ Penjualan baru",true);content.addView(add,match());add.setOnClickListener(v->showSaleDialog());
        if(sales.isEmpty())card(text("Belum ada riwayat penjualan.",13,ink));
        for(Sale sale:sales){LinearLayout box=panel();TextView h=text(sale.date+" • "+sale.payment,15,ivory);h.setTypeface(null,Typeface.BOLD);box.addView(h);int total=0;for(SaleLine l:sale.lines){total+=l.qty*l.price;box.addView(text(l.name+" • "+l.qty+" tangkai × "+rupiah(l.price),12,ink));}total+=sale.packagingPrice;box.addView(text(sale.packaging+" • "+rupiah(sale.packagingPrice),12,ink));box.addView(text("Total: "+rupiah(total),14,ivory));}
    }
    private void showSaleDialog(){
        if(flowers.isEmpty()){toast("Data bunga belum tersedia.");return;}
        LinearLayout f=form();Spinner payment=new Spinner(this);payment.setAdapter(darkAdapter(new String[]{"Cash","QRIS"}));f.addView(payment);
        Spinner packaging=new Spinner(this);packaging.setAdapter(darkAdapter(packNames));f.addView(packaging);
        TextView title=text("Daftar bunga terjual",14,ivory);title.setTypeface(null,Typeface.BOLD);f.addView(title);
        LinearLayout rowsBox=new LinearLayout(this);rowsBox.setOrientation(1);f.addView(rowsBox);ArrayList<PurchaseRow> rows=new ArrayList<>();
        Runnable addRow=()->{PurchaseRow row=new PurchaseRow();LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(8),dp(6),dp(8),dp(6));c.setBackground(round(Color.rgb(20,43,98),10));LinearLayout.LayoutParams cp=match();cp.bottomMargin=dp(6);rowsBox.addView(c,cp);row.name=autoField(flowerNames(),"Cari atau pilih bunga");row.qty=field("Jumlah tangkai","",true);row.price=field("Harga jual otomatis","",true);row.price.setFocusable(false);row.price.setClickable(false);c.addView(row.name);c.addView(row.qty);c.addView(row.price);TextView stockInfo=text("Pilih bunga untuk melihat stok tersedia.",11,blue);c.addView(stockInfo);row.name.setOnItemClickListener((parent,view,pos,id)->{Flower selected=findFlower(row.name.getText().toString());if(selected!=null){row.price.setText(String.valueOf(selected.price));stockInfo.setText("Stok tersedia: "+selected.stock+" tangkai");}else{row.price.setText("");stockInfo.setText("Pilih bunga untuk melihat stok tersedia.");}});row.name.setOnFocusChangeListener((v,has)->{if(has)row.name.showDropDown();});rows.add(row);};addRow.run();
        Button more=button("+ Tambah bunga",false);f.addView(more,match());more.setOnClickListener(v->addRow.run());
        ScrollView sc=new ScrollView(this);sc.addView(f);
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle("Penjualan baru").setView(sc).setNegativeButton("Batal",null).setPositiveButton("Simpan penjualan",(d,w)->{
            try{Sale sale=new Sale();sale.date=java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());sale.payment=payment.getSelectedItem().toString();int pi=packaging.getSelectedItemPosition();sale.packaging=packNames[pi];sale.packagingPrice=packPrices[pi];
                for(PurchaseRow row:rows){String name=row.name.getText().toString().trim();int q=num(row.qty),pr=num(row.price);if(name.isEmpty()||q<=0||pr<=0)throw new Exception();Flower fl=findFlower(name);if(fl==null)throw new Exception();name=fl.name;sale.lines.add(new SaleLine(fl.name,q,pr,fl.cost));}
                if(sale.lines.isEmpty())throw new Exception();
                // Validate combined quantities per flower, including duplicate lines.
                for(Flower fl:flowers){int requested=0;for(SaleLine line:sale.lines)if(line.name.equalsIgnoreCase(fl.name))requested+=line.qty;if(requested>fl.stock)throw new Exception();}
                if(pi>0){for(int i=0;i<4;i++){Supply sp=null;for(Supply x:supplies)if(x.name.equalsIgnoreCase(recipeNames[pi-1][i])){sp=x;break;}int need=recipeQty[pi-1][i];if(sp==null||sp.stock<need)throw new Exception();sale.packagingHpp+=need*sp.cost;}}
                for(SaleLine line:sale.lines)for(Flower fl:flowers)if(fl.name.equalsIgnoreCase(line.name)){int before=fl.stock;fl.stock-=line.qty;StockLog log=new StockLog();log.type="Penjualan";log.name=fl.name;log.date=sale.date;log.reason="Penjualan "+sale.payment;log.quantity=line.qty;log.before=before;log.after=fl.stock;stockLogs.add(log);break;}
                if(pi>0)for(int i=0;i<4;i++)for(Supply sp:supplies)if(sp.name.equalsIgnoreCase(recipeNames[pi-1][i])){int before=sp.stock;sp.stock-=recipeQty[pi-1][i];StockLog log=new StockLog();log.type="Pemakaian Kemasan";log.name=sp.name;log.date=sale.date;log.reason=sale.packaging;log.quantity=recipeQty[pi-1][i];log.before=before;log.after=sp.stock;stockLogs.add(log);break;}
                sales.add(sale);saveData();renderContent();toast("Penjualan tersimpan. Stok bunga dan supplies telah diperbarui.");
            }catch(Exception e){toast("Penjualan belum disimpan. Periksa item, jumlah, harga, dan kecukupan stok.");}
        }).show();
    }
    private void renderReports(){
        heading("Laporan");
        int revenue=0,totalExpense=0,cashSales=0,qrisSales=0,cashExpense=0,qrisExpense=0;double cogs=0;
        for(Sale sale:sales){int subtotal=sale.packagingPrice;for(SaleLine line:sale.lines){subtotal+=line.qty*line.price;cogs+=line.qty*line.hpp;}cogs+=sale.packagingHpp;revenue+=subtotal;if("Cash".equals(sale.payment))cashSales+=subtotal;else qrisSales+=subtotal;}
        for(Expense e:expenses){totalExpense+=e.amount;if("Cash".equals(e.payment))cashExpense+=e.amount;else qrisExpense+=e.amount;}
        int gross=(int)Math.round(revenue-cogs),net=gross-totalExpense;
        metric("Omzet penjualan",rupiah(revenue));metric("Laba kotor",rupiah(gross));metric("Pengeluaran operasional",rupiah(totalExpense));metric("Estimasi laba bersih",rupiah(net));
        card(text("Penjualan • Cash "+rupiah(cashSales)+" | QRIS "+rupiah(qrisSales),12,ivory));
        card(text("Pengeluaran • Cash "+rupiah(cashExpense)+" | QRIS "+rupiah(qrisExpense),12,ivory));
        heading("Pengeluaran Operasional");
        Button add=button("+ Catat pengeluaran",true);content.addView(add,match());add.setOnClickListener(v->showExpenseDialog());
        if(expenses.isEmpty())card(text("Belum ada pengeluaran yang dicatat.",13,ink));
        for(int i=expenses.size()-1;i>=0;i--){Expense e=expenses.get(i);LinearLayout box=panel();TextView h=text(e.category+" • "+rupiah(e.amount),14,ivory);h.setTypeface(null,Typeface.BOLD);box.addView(h);box.addView(text(e.date+" • "+e.payment,11,blue));box.addView(text(e.description,12,ink));}
    }
    private void showExpenseDialog(){
        LinearLayout f=form();Spinner category=new Spinner(this);String[] categories={"Listrik","Internet","Gaji","Transportasi","Kebersihan","Lain-lain"};category.setAdapter(darkAdapter(categories));
        EditText description=field("Keterangan pengeluaran","",false),amount=field("Nominal (Rp)","",true);Spinner payment=new Spinner(this);payment.setAdapter(darkAdapter(new String[]{"Cash","QRIS"}));
        f.addView(category);f.addView(description);f.addView(amount);f.addView(payment);
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle("Catat pengeluaran").setView(f).setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{
            try{String note=description.getText().toString().trim();int value=num(amount);if(note.isEmpty()||value<=0)throw new Exception();Expense e=new Expense();e.date=java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());e.category=category.getSelectedItem().toString();e.description=note;e.amount=value;e.payment=payment.getSelectedItem().toString();expenses.add(e);saveData();renderContent();toast("Pengeluaran berhasil dicatat.");}
            catch(Exception ex){toast("Isi keterangan dan nominal yang benar.");}
        }).show();
    }
    private void renderPurchases(){
        heading("Pembelian");
        card(text("Catat pembelian bunga atau supplies. Stok dan HPP hanya berubah setelah transaksi dikonfirmasi.",13,ink));
        Button manage=button("Kelola master supplier",false);content.addView(manage,match());manage.setOnClickListener(v->showSupplierManager());
        Button add=button("+ Pembelian baru",true);content.addView(add,match());add.setOnClickListener(v->showPurchaseDialog());
        if(purchases.isEmpty())card(text("Belum ada riwayat pembelian.",13,ink));
        for(Purchase p:purchases){LinearLayout box=panel();TextView h=text(p.type+" • "+p.status,15,ivory);h.setTypeface(null,Typeface.BOLD);box.addView(h);box.addView(text(p.date+"  |  Supplier: "+p.supplier,12,ink));int total=0;for(Line l:p.lines)total+=l.qty*l.price;total+=p.packing+p.ongkir+p.parkir+p.kargo+p.other;box.addView(text(p.lines.size()+" item  •  Total "+rupiah(total),13,ink));}
    }
    private void showSupplierManager(){
        String[] names=suppliers.toArray(new String[0]);
        AlertDialog dialog=new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle("Master supplier").setItems(names,(d,which)->{
            String selected=suppliers.get(which);
            new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle(selected).setItems(new String[]{"Ubah nama","Hapus"},(x,action)->{
                if(action==0){EditText input=field("Nama supplier",selected,false);new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle("Ubah supplier").setView(input).setNegativeButton("Batal",null).setPositiveButton("Simpan",(q,z)->{String n=input.getText().toString().trim();if(n.isEmpty()){toast("Nama supplier wajib diisi.");return;}for(String old:suppliers)if(!old.equals(selected)&&old.equalsIgnoreCase(n)){toast("Nama supplier sudah digunakan.");return;}int ix=suppliers.indexOf(selected);if(ix>=0)suppliers.set(ix,n);for(Purchase p:purchases)if(selected.equals(p.supplier))p.supplier=n;saveData();}).show();}
                else new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle("Hapus supplier?").setMessage("Riwayat pembelian tetap tersimpan.").setNegativeButton("Batal",null).setPositiveButton("Hapus",(q,z)->{suppliers.remove(selected);saveData();}).show();
            }).show();
        }).setPositiveButton("Tambah supplier",(d,w)->{EditText input=field("Nama supplier baru","",false);new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle("Tambah supplier").setView(input).setNegativeButton("Batal",null).setPositiveButton("Tambah",(q,z)->{String n=input.getText().toString().trim();if(n.isEmpty()){toast("Nama supplier wajib diisi.");return;}for(String old:suppliers)if(old.equalsIgnoreCase(n)){toast("Supplier sudah terdaftar.");return;}suppliers.add(n);saveData();}).show();}).setNegativeButton("Selesai",null).create();
        if(suppliers.isEmpty())dialog.setMessage("Belum ada supplier. Tekan Tambah supplier untuk membuat data baru.");
        dialog.show();
    }
    private void showSupplyOpnameDialog(){
        if(supplies.isEmpty()){toast("Belum ada data supplies.");return;}
        LinearLayout f=form();Spinner item=new Spinner(this);item.setAdapter(darkAdapter(supplyNames().toArray(new String[0])));f.addView(item);
        EditText qty=field("Jumlah fisik saat ini (pcs)","",true),reason=field("Alasan / keterangan","",false);f.addView(qty);f.addView(reason);
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle("Stok opname supplies").setView(f).setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{
            try{Supply sp=findSupply(item.getSelectedItem().toString());int value=num(qty);String note=reason.getText().toString().trim();if(sp==null||value<0||note.isEmpty())throw new Exception();
                StockLog log=new StockLog();log.type="Stok Opname Supplies";log.name=sp.name;log.date=java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());log.reason=note;log.quantity=value-sp.stock;log.before=sp.stock;log.after=value;sp.stock=value;stockLogs.add(log);saveData();renderContent();toast("Stok supplies berhasil diperbarui.");
            }catch(Exception e){toast("Periksa jumlah fisik dan alasan.");}
        }).show();
    }
    private void showStockChangeDialog(boolean opname){
        if(flowers.isEmpty()){toast("Belum ada data bunga.");return;}
        LinearLayout f=form();
        Spinner item=new Spinner(this);item.setAdapter(darkAdapter(flowerNames().toArray(new String[0])));f.addView(item);
        EditText qty=field(opname?"Jumlah fisik saat ini (tangkai)":"Jumlah bunga rusak (tangkai)","",true);
        EditText reason=field("Alasan / keterangan","",false);f.addView(qty);f.addView(reason);
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle(opname?"Stok opname bunga":"Catat bunga rusak").setView(f).setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{
            try{
                Flower fl=findFlower(item.getSelectedItem().toString());int value=num(qty);String note=reason.getText().toString().trim();
                if(fl==null||value<0||note.isEmpty())throw new Exception();
                int before=fl.stock,after;
                if(opname){after=value;}else{if(value<=0||value>before)throw new Exception();after=before-value;}
                StockLog log=new StockLog();log.type=opname?"Stok Opname":"Bunga Rusak";log.name=fl.name;log.date=java.text.DateFormat.getDateTimeInstance().format(new java.util.Date());log.reason=note;log.quantity=opname?value:before-after;log.before=before;log.after=after;
                fl.stock=after;stockLogs.add(log);saveData();renderContent();toast("Perubahan stok berhasil disimpan.");
            }catch(Exception e){toast("Data tidak valid. Pastikan jumlah dan alasan terisi serta stok tidak menjadi negatif.");}
        }).show();
    }
    private void showFlowerDialog(int index){boolean edit=index>=0;Flower old=edit?flowers.get(index):null;LinearLayout f=form();EditText n=field("Nama bunga",edit?old.name:"",false),p=field("Harga jual per tangkai (Rp)",edit?String.valueOf(old.price):"",true),m=field("Batas minimum stok (tangkai)",edit?String.valueOf(old.minimumStock):"0",true);f.addView(n);f.addView(p);f.addView(m);new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle(edit?"Edit bunga":"Tambah bunga").setView(f).setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{try{String name=n.getText().toString().trim();int price=num(p),min=num(m);if(name.isEmpty()||price<0||min<0)throw new Exception();for(int i=0;i<flowers.size();i++)if((!edit||i!=index)&&flowers.get(i).name.equalsIgnoreCase(name))throw new Exception();if(edit){old.name=name;old.price=price;old.minimumStock=min;}else{Flower created=new Flower(name,price,0,0);created.minimumStock=min;flowers.add(created);}saveData();renderContent();}catch(Exception e){toast("Periksa nama, harga, dan batas minimum. Nama bunga tidak boleh duplikat.");}}).show();}
    private void showSupplyDialog(int index){boolean edit=index>=0;Supply old=edit?supplies.get(index):null;LinearLayout f=form();EditText n=field("Nama supplies",edit?old.name:"",false),m=field("Batas minimum stok (pcs)",edit?String.valueOf(old.minimumStock):"0",true);f.addView(n);f.addView(m);new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle(edit?"Edit supplies":"Tambah supplies").setView(f).setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{String name=n.getText().toString().trim();int min=num(m);if(name.isEmpty()||min<0){toast("Periksa nama dan batas minimum.");return;}for(int i=0;i<supplies.size();i++)if((!edit||i!=index)&&supplies.get(i).name.equalsIgnoreCase(name)){toast("Nama supplies sudah ada.");return;}if(edit){old.name=name;old.minimumStock=min;}else{Supply created=new Supply(name,0,0);created.minimumStock=min;supplies.add(created);}saveData();renderContent();}).show();}
    private static class PurchaseRow { AutoCompleteTextView name; EditText qty,price; }
    private void showPurchaseDialog(){
        if(flowers.isEmpty()&&supplies.isEmpty()){toast("Tambahkan master bunga atau supplies terlebih dahulu di menu Stok.");return;}
        LinearLayout form=form();
        Spinner type=new Spinner(this);
        type.setAdapter(darkAdapter(new String[]{"Bunga","Supplies"}));
        form.addView(type);
        AutoCompleteTextView supplier=autoField(suppliers,"Pilih atau ketik nama supplier");form.addView(supplier);
        TextView itemsTitle=text("Daftar item pembelian",14,ivory);itemsTitle.setTypeface(null,Typeface.BOLD);itemsTitle.setPadding(0,dp(12),0,dp(4));form.addView(itemsTitle);
        LinearLayout rowsBox=new LinearLayout(this);rowsBox.setOrientation(1);form.addView(rowsBox);
        ArrayList<PurchaseRow> rows=new ArrayList<>();
        Runnable addRow=()->{
            PurchaseRow row=new PurchaseRow();
            LinearLayout card=new LinearLayout(this);card.setOrientation(1);card.setPadding(dp(10),dp(8),dp(10),dp(8));card.setBackground(round(Color.rgb(20,43,98),10));
            LinearLayout.LayoutParams cp=match();cp.bottomMargin=dp(8);rowsBox.addView(card,cp);
            row.name=autoField(type.getSelectedItemPosition()==0?flowerNames():supplyNames(),"Cari atau pilih item");
            row.qty=field("Jumlah unit / tangkai","",true);
            row.price=field("Harga beli per unit (Rp)","",true);
            card.addView(row.name);card.addView(row.qty);card.addView(row.price);
            rows.add(row);
        };
        addRow.run();
        Button addItem=button("+ Tambah item",false);form.addView(addItem,match());addItem.setOnClickListener(v->addRow.run());
        TextView costLabel=text("Biaya tambahan pembelian bunga (dialokasikan otomatis)",12,ivory);costLabel.setPadding(0,dp(12),0,dp(4));form.addView(costLabel);
        EditText packing=field("Packing (Rp)","0",true),ongkir=field("Ongkir (Rp)","0",true),parkir=field("Parkir (Rp)","0",true),kargo=field("Kargo (Rp)","0",true),other=field("Lainnya (Rp)","0",true);
        form.addView(packing);form.addView(ongkir);form.addView(parkir);form.addView(kargo);form.addView(other);
        type.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(android.widget.AdapterView<?> a){}
            public void onItemSelected(android.widget.AdapterView<?> a,View v,int pos,long id){
                boolean flower=pos==0;for(PurchaseRow row:rows){row.name.setAdapter(darkAdapter((flower?flowerNames():supplyNames()).toArray(new String[0])));row.name.setText("",false);}costLabel.setVisibility(flower?View.VISIBLE:View.GONE);
                packing.setVisibility(flower?View.VISIBLE:View.GONE);ongkir.setVisibility(flower?View.VISIBLE:View.GONE);
                parkir.setVisibility(flower?View.VISIBLE:View.GONE);kargo.setVisibility(flower?View.VISIBLE:View.GONE);other.setVisibility(flower?View.VISIBLE:View.GONE);
            }
        });
        ScrollView scroller=new ScrollView(this);scroller.setFillViewport(false);scroller.addView(form);
        new AlertDialog.Builder(this, android.R.style.Theme_Material_Dialog_Alert).setTitle("Pembelian baru").setView(scroller)
        .setNegativeButton("Batal",null).setPositiveButton("Konfirmasi pembelian",(d,w)->{
            try{
                String sup=supplier.getText().toString().trim();
                if(sup.isEmpty()||rows.isEmpty())throw new Exception();
                boolean isFlower=type.getSelectedItemPosition()==0;
                int c1=num(packing),c2=num(ongkir),c3=num(parkir),c4=num(kargo),c5=num(other);
                int extra=c1+c2+c3+c4+c5;
                if(c1<0||c2<0||c3<0||c4<0||c5<0||!isFlower&&extra>0)throw new Exception();
                Purchase pur=new Purchase();pur.type=isFlower?"Pembelian Bunga":"Pembelian Supplies";pur.supplier=sup;
                pur.date=java.text.DateFormat.getDateInstance().format(new java.util.Date());pur.status="Dikonfirmasi";
                pur.packing=c1;pur.ongkir=c2;pur.parkir=c3;pur.kargo=c4;pur.other=c5;
                int totalValue=0;
                for(PurchaseRow row:rows){
                    String name=row.name.getText().toString().trim();
                    int q=num(row.qty),pr=num(row.price);
                    if(name.isEmpty()||q<=0||pr<0)throw new Exception();
                    totalValue+=q*pr;pur.lines.add(new Line(name,q,pr));
                }
                if(isFlower&&extra>0&&totalValue<=0)throw new Exception();
                for(Line line:pur.lines){
                    boolean found=false;
                    if(isFlower){for(Flower x:flowers)if(x.name.equalsIgnoreCase(line.name)){found=true;break;}}
                    else{for(Supply x:supplies)if(x.name.equalsIgnoreCase(line.name)){found=true;break;}}
                    if(!found)throw new Exception();
                }
                for(Line line:pur.lines){
                    if(isFlower){
                        Flower fl=null;for(Flower x:flowers)if(x.name.equalsIgnoreCase(line.name)){fl=x;break;}
                        double allocated=totalValue==0?0.0:((double)extra*(line.qty*line.price)/totalValue);
                        double unitCost=line.price+(allocated/line.qty);
                        int before=fl.stock;fl.cost=((fl.stock*fl.cost)+(line.qty*unitCost))/(fl.stock+line.qty);
                        fl.stock+=line.qty;StockLog log=new StockLog();log.type="Pembelian Bunga";log.name=fl.name;log.date=pur.date;log.reason="Supplier: "+pur.supplier;log.quantity=line.qty;log.before=before;log.after=fl.stock;stockLogs.add(log);
                    }else{
                        Supply sp=null;for(Supply x:supplies)if(x.name.equalsIgnoreCase(line.name)){sp=x;break;}
                        int before=sp.stock;sp.cost=((sp.stock*sp.cost)+(line.qty*line.price))/(sp.stock+line.qty);
                        sp.stock+=line.qty;StockLog log=new StockLog();log.type="Pembelian Supplies";log.name=sp.name;log.date=pur.date;log.reason="Supplier: "+pur.supplier;log.quantity=line.qty;log.before=before;log.after=sp.stock;stockLogs.add(log);
                    }
                }
                if(!suppliers.contains(sup))suppliers.add(sup);
                purchases.add(pur);saveData();renderContent();toast("Pembelian dikonfirmasi. Semua item, stok, dan HPP diperbarui.");
            }catch(Exception e){toast("Data belum valid. Pastikan semua item terdaftar di Stok dan jumlah/harga benar.");}
        }).show();
    }
    private ArrayList<String> flowerNames(){ArrayList<String> names=new ArrayList<>();for(Flower f:flowers)names.add(f.name);return names;}
    private ArrayList<String> supplyNames(){ArrayList<String> names=new ArrayList<>();for(Supply s:supplies)names.add(s.name);return names;}
    private Flower findFlower(String name){for(Flower f:flowers)if(f.name.equalsIgnoreCase(name.trim()))return f;return null;}
    private Supply findSupply(String name){for(Supply s:supplies)if(s.name.equalsIgnoreCase(name.trim()))return s;return null;}
    private AutoCompleteTextView autoField(ArrayList<String> names,String hint){AutoCompleteTextView e=new AutoCompleteTextView(this);e.setSingleLine(true);e.setThreshold(0);e.setHint(hint);e.setTextSize(15);e.setTextColor(ivory);e.setHintTextColor(Color.rgb(150,170,200));e.setPadding(dp(14),dp(12),dp(14),dp(12));e.setBackground(inputBackground());e.setMinHeight(dp(50));e.setAdapter(darkAdapter(names.toArray(new String[0])));e.setDropDownBackgroundDrawable(round(surface,12));e.setOnFocusChangeListener((v,has)->{if(has)e.showDropDown();});return e;}
    private int num(EditText e){String s=e.getText().toString().trim().replace(".","").replaceAll("[^0-9]","");return s.isEmpty()?0:Integer.parseInt(s);}
    private String grouped(int value){return String.format(Locale.US,"%,d",value).replace(",",".");}
    private void loadData(){
        try{
            String saved=localDatabase.readState();
            if(saved==null||saved.trim().isEmpty()){
                saved=prefs.getString("db","");
                if(saved!=null&&!saved.trim().isEmpty()) localDatabase.writeState(saved);
            }
            if(saved==null||saved.isEmpty()){
                JSONArray legacy=new JSONArray(prefs.getString("flowers","[]"));
                for(int i=0;i<legacy.length();i++){
                    JSONObject o=legacy.getJSONObject(i);
                    flowers.add(new Flower(o.optString("name"),o.optInt("price"),0,0));
                }
            }else{
                JSONObject root=new JSONObject(saved);
                JSONArray a=root.optJSONArray("flowers");
                if(a!=null)for(int i=0;i<a.length();i++){
                    JSONObject o=a.getJSONObject(i);
                    Flower loaded=new Flower(o.optString("name"),o.optInt("price"),o.optInt("stock"),o.optDouble("cost"));loaded.minimumStock=o.optInt("minimumStock",0);flowers.add(loaded);
                }
                a=root.optJSONArray("supplies");
                if(a!=null)for(int i=0;i<a.length();i++){
                    JSONObject o=a.getJSONObject(i);
                    Supply loaded=new Supply(o.optString("name"),o.optInt("stock"),o.optDouble("cost"));loaded.minimumStock=o.optInt("minimumStock",0);supplies.add(loaded);
                }
                JSONArray pack=root.optJSONArray("packPrices");if(pack!=null&&pack.length()>=4)for(int i=0;i<4;i++)packPrices[i]=Math.max(0,pack.optInt(i,packPrices[i]));
                a=root.optJSONArray("expenses");if(a!=null)for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);Expense e=new Expense();e.date=o.optString("date");e.category=o.optString("category");e.description=o.optString("description");e.amount=o.optInt("amount");e.payment=o.optString("payment");expenses.add(e);}
                a=root.optJSONArray("suppliers");if(a!=null)for(int i=0;i<a.length();i++){String n=a.optString(i).trim();if(!n.isEmpty()&&!suppliers.contains(n))suppliers.add(n);}
                a=root.optJSONArray("stockLogs");if(a!=null)for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);StockLog z=new StockLog();z.type=o.optString("type");z.name=o.optString("name");z.date=o.optString("date");z.reason=o.optString("reason");z.quantity=o.optInt("quantity");z.before=o.optInt("before");z.after=o.optInt("after");stockLogs.add(z);}
                a=root.optJSONArray("sales");
                if(a!=null)for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);Sale z=new Sale();z.date=o.optString("date");z.payment=o.optString("payment");z.packaging=o.optString("packaging");z.packagingPrice=o.optInt("packagingPrice");z.packagingHpp=o.optDouble("packagingHpp");JSONArray ls=o.optJSONArray("lines");if(ls!=null)for(int j=0;j<ls.length();j++){JSONObject l=ls.getJSONObject(j);z.lines.add(new SaleLine(l.optString("name"),l.optInt("qty"),l.optInt("price"),l.optDouble("hpp")));}sales.add(z);}
                a=root.optJSONArray("purchases");
                if(a!=null)for(int i=0;i<a.length();i++){
                    JSONObject o=a.getJSONObject(i);Purchase p=new Purchase();
                    p.type=o.optString("type");p.supplier=o.optString("supplier");p.date=o.optString("date");p.status=o.optString("status");
                    p.packing=o.optInt("packing");p.ongkir=o.optInt("ongkir");p.parkir=o.optInt("parkir");p.kargo=o.optInt("kargo");p.other=o.optInt("other");
                    JSONArray ls=o.optJSONArray("lines");
                    if(ls!=null)for(int j=0;j<ls.length();j++){JSONObject l=ls.getJSONObject(j);p.lines.add(new Line(l.optString("name"),l.optInt("qty"),l.optInt("price")));}
                    purchases.add(p);if(p.supplier!=null&&!p.supplier.trim().isEmpty()&&!suppliers.contains(p.supplier))suppliers.add(p.supplier);
                }
            }
        }catch(Exception ignored){}
        boolean changed=false;
        String[][] data={
            {"Aster Kuning","10000"},{"Aster Orange","10000"},{"Aster Pink","10000"},{"Aster Putih","10000"},
            {"Bunga Matahari","35000"},{"Fiji Kuning","10000"},{"Fiji Merah","10000"},{"Fiji Pink","10000"},{"Fiji Putih","10000"},
            {"Pom Coklat","10000"},{"Pom Hijau","10000"},{"Pom Rafael","10000"},{"Pom Quinty","10000"},
            {"Rose Candy","15000"},{"Rose Merah","15000"},{"Rose Orange","15000"},{"Rose Pink","15000"},{"Rose Pink Soft","15000"},{"Rose Putih","15000"},
            {"Swan Kuning","10000"},{"Swan Putih","10000"},{"Chamomile","15000"},{"Mimosa","10000"},
            {"Pikok Putih","8000"},{"Pikok Biru","8000"},{"Pikok Ungu","8000"},{"Solidago","10000"},{"Cemara","10000"},{"Ruskus","5000"}
        };
        for(String[] item:data){
            boolean exists=false;for(Flower f:flowers)if(f.name.equalsIgnoreCase(item[0])){exists=true;break;}
            if(!exists){flowers.add(new Flower(item[0],Integer.parseInt(item[1]),0,0));changed=true;}
        }
        String[] supplyNames={"Kertas wrap","Stiker","Pita","Plastik Packing"};
        for(String name:supplyNames){
            boolean exists=false;for(Supply s:supplies)if(s.name.equalsIgnoreCase(name)){exists=true;break;}
            if(!exists){supplies.add(new Supply(name,0,0));changed=true;}
        }
        if(changed||prefs.getString("db","").isEmpty())saveData();
    }
    private void saveData(){try{JSONObject root=new JSONObject();JSONArray a=new JSONArray();for(Flower f:flowers){JSONObject o=new JSONObject();o.put("name",f.name);o.put("price",f.price);o.put("stock",f.stock);o.put("cost",f.cost);o.put("minimumStock",f.minimumStock);a.put(o);}root.put("flowers",a);a=new JSONArray();for(Supply s:supplies){JSONObject o=new JSONObject();o.put("name",s.name);o.put("stock",s.stock);o.put("cost",s.cost);o.put("minimumStock",s.minimumStock);a.put(o);}root.put("supplies",a);a=new JSONArray();for(Purchase p:purchases){JSONObject o=new JSONObject();o.put("type",p.type);o.put("supplier",p.supplier);o.put("date",p.date);o.put("status",p.status);o.put("packing",p.packing);o.put("ongkir",p.ongkir);o.put("parkir",p.parkir);o.put("kargo",p.kargo);o.put("other",p.other);JSONArray ls=new JSONArray();for(Line l:p.lines){JSONObject z=new JSONObject();z.put("name",l.name);z.put("qty",l.qty);z.put("price",l.price);ls.put(z);}o.put("lines",ls);a.put(o);}root.put("purchases",a);a=new JSONArray();for(Sale z:sales){JSONObject o=new JSONObject();o.put("date",z.date);o.put("payment",z.payment);o.put("packaging",z.packaging);o.put("packagingPrice",z.packagingPrice);o.put("packagingHpp",z.packagingHpp);JSONArray ls=new JSONArray();for(SaleLine l:z.lines){JSONObject q=new JSONObject();q.put("name",l.name);q.put("qty",l.qty);q.put("price",l.price);q.put("hpp",l.hpp);ls.put(q);}o.put("lines",ls);a.put(o);}root.put("sales",a);a=new JSONArray();for(StockLog z:stockLogs){JSONObject o=new JSONObject();o.put("type",z.type);o.put("name",z.name);o.put("date",z.date);o.put("reason",z.reason);o.put("quantity",z.quantity);o.put("before",z.before);o.put("after",z.after);a.put(o);}root.put("stockLogs",a);a=new JSONArray();for(String n:suppliers)a.put(n);root.put("suppliers",a);a=new JSONArray();for(Expense e:expenses){JSONObject o=new JSONObject();o.put("date",e.date);o.put("category",e.category);o.put("description",e.description);o.put("amount",e.amount);o.put("payment",e.payment);a.put(o);}root.put("expenses",a);a=new JSONArray();for(int price:packPrices)a.put(price);root.put("packPrices",a);String payload=root.toString();boolean stored=localDatabase.writeState(payload);prefs.edit().putString("db",payload).apply();if(!stored)toast("Peringatan: penyimpanan database lokal gagal.");}catch(Exception ignored){toast("Data belum berhasil disimpan. Silakan coba lagi.");}}

    private ArrayAdapter<String> darkAdapter(String[] values){
        return new ArrayAdapter<String>(this,android.R.layout.simple_spinner_item,values){
            private TextView itemView(String value){
                TextView t=new TextView(MainActivity.this);t.setText(value);t.setTextColor(ivory);t.setTextSize(15);t.setGravity(Gravity.CENTER_VERTICAL);t.setPadding(dp(14),dp(12),dp(14),dp(12));t.setBackgroundColor(surface);return t;
            }
            @Override public View getView(int position,View convertView,android.view.ViewGroup parent){
                return itemView(getItem(position));
            }
            @Override public View getDropDownView(int position,View convertView,android.view.ViewGroup parent){
                TextView t=itemView(getItem(position));t.setMinHeight(dp(48));return t;
            }
        };
    }
    private LinearLayout form(){LinearLayout x=new LinearLayout(this);x.setOrientation(1);x.setPadding(dp(20),dp(4),dp(20),0);return x;}
    private EditText field(String hint,String value,boolean number){EditText e=new EditText(this);e.setSingleLine(true);e.setText(value);e.setHint(hint);e.setTextSize(15);e.setTextColor(ivory);e.setHintTextColor(Color.rgb(150,170,200));e.setPadding(dp(14),dp(11),dp(14),dp(11));e.setMinHeight(dp(50));e.setBackground(inputBackground());if(number){e.setInputType(InputType.TYPE_CLASS_NUMBER);e.addTextChangedListener(new TextWatcher(){private boolean formatting;public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){}public void afterTextChanged(Editable editable){if(formatting)return;String raw=editable.toString().replace(".","").replaceAll("[^0-9]","");if(raw.isEmpty())return;try{String formatted=String.format(Locale.US,"%,d",Long.parseLong(raw)).replace(",",".");if(!formatted.equals(editable.toString())){formatting=true;editable.replace(0,editable.length(),formatted);e.setSelection(formatted.length());formatting=false;}}catch(Exception ignored){}}});}LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(5);p.bottomMargin=dp(5);e.setLayoutParams(p);return e;}
    private GradientDrawable inputBackground(){GradientDrawable d=round(surfaceAlt,12);d.setStroke(dp(1),Color.rgb(76,100,150));return d;}
    private void heading(String s){TextView t=text(s,21,ivory);t.setTypeface(null,Typeface.BOLD);t.setPadding(0,0,0,dp(10));content.addView(t);}
    private void metric(String l,String v){LinearLayout b=panel();b.addView(text(l,12,ink));TextView x=text(v,20,blue);x.setTypeface(null,Typeface.BOLD);b.addView(x);}
    private LinearLayout panel(){LinearLayout b=new LinearLayout(this);b.setOrientation(1);b.setPadding(dp(14),dp(12),dp(14),dp(12));b.setBackground(round(surface,14));LinearLayout.LayoutParams p=match();p.bottomMargin=dp(8);content.addView(b,p);return b;}
    private void card(TextView t){LinearLayout b=panel();b.addView(t);}
    private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
    private Button button(String s,boolean primary){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(13);b.setTextColor(primary?navy:ivory);b.setBackground(round(primary?blue:surfaceAlt,12));return b;}
    private GradientDrawable round(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    private LinearLayout.LayoutParams match(){return new LinearLayout.LayoutParams(-1,-2);}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
    private String rupiah(int v){return "Rp"+grouped(v);}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}