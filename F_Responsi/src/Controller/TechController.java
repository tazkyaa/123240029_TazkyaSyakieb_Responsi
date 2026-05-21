package Controller;

import Model.Teknis;
import Model.Pemasaran;
import Model.Kandidat;
import View.Karyawan.ViewData;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class TechController {
    private ViewData view;
    public TechController(ViewData view){
        this.view = view;
        this.view.btnAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e){
                tambahData();
            }
    }); 
        tampilkanData();
        this.view.btnUpdate.addActionListener(e -> ubahData());
        this.view.btnDelete.addActionListener(e -> hapusData());
        this.view.btnClear.addActionListener(e -> clearData());
        this.view.table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt){
                int baris = view.table.getSelectedRow();
                if (baris != -1){
                    view.tfId.setText(view.table.getValueAt(baris, 0).toString());
                    view.tfNama.setText(view.table.getValueAt(baris, 1).toString());
                    view.cbDivisi.setSelectedItem(view.table.getValueAt(baris, 2).toString());
                    view.tfTarget.setText(view.table.getValueAt(baris, 3).toString());
                    view.tfDisiplin.setText(view.table.getValueAt(baris, 4).toString());
                    view.tfInovasi.setText(view.table.getValueAt(baris, 5).toString());
 
                }
            }
        });
}
    
private void tambahData(){
    try {
        String nama = view.tfNama.getText();
        String divisi = view.cbDivisi.getSelectedItem().toString();
        
        double target = Double.parseDouble(view.tfTarget.getText());
        double disiplin = Double.parseDouble(view.tfDisiplin.getText());
        double inovasi = Double.parseDouble(view.tfInovasi.getText());
        
        if(target < 0 || target > 100 || disiplin < 0 || disiplin > 100 || inovasi < 0 || inovasi > 100){
            JOptionPane.showMessageDialog(view, "Rentang nilai harus berada di antara 0-100!");
            return;
        }
        
        Kandidat kandidat;
        if(divisi.equals("Divisi Teknis")){
            kandidat = new Teknis(nama, divisi, target, disiplin, inovasi);
        } else {
            kandidat = new Pemasaran(nama, divisi, target, disiplin, inovasi);
        }
        double score = kandidat.hitungNilaiAkhir();
        String status = kandidat.tentukanStatus();
        Connection conn = DatabaseConnection.getConnection();
        String sql = "INSERT INTO evaluasi (nama, divisi, nilai_target, nilai_disiplin, nilai_inovasi, nilai_akhir, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, nama);
        stmt.setString(2, divisi);
        stmt.setDouble(3, target);
        stmt.setDouble(4, disiplin);
        stmt.setDouble(5, inovasi);
        stmt.setDouble(6, score);
        stmt.setString(7, status);
        stmt.executeUpdate();
        JOptionPane.showMessageDialog(view, "Data berhasil ditambahkan.");
        tampilkanData();
        clearData();
    } catch (NumberFormatException ex){
        JOptionPane.showMessageDialog(view, "Error. Nilai test harus berupa angka.");
    } catch (Exception ex){
        JOptionPane.showMessageDialog(view, "Terjadi kesalahan: " + ex.getMessage());
    }
}

public void tampilkanData(){
    try {
        view.table.getRowCount(0);
        Connection conn = DatabaseConnection.getConnection();
        String sql = "SELECT * FROM evaluasi";
        PreparedStatement stmt = conn.prepareStatement(sql);
        ResultSet rs = stmt.executeQuery();
        while (rs.next()){
            Object[] baris = {
                rs.getString("nama");
                rs.getString("divisi");
                rs.getString("target");
                rs.getString("disiplin");
                rs.getString("inovasi");
                rs.getString("nilai akhir");
                rs.getString("status");
            };
            view.table.addRow(baris);
        }
    } catch (Exception ex){
        JOptionPane.showMessageDialog(view, "Gagal Memuat data: " + e.getMessage());
    }   
}

private void clearData(){
    
}
    
