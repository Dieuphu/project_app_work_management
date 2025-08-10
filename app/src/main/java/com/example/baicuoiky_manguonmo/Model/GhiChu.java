package com.example.baicuoiky_manguonmo.Model;

import java.io.Serializable;
import java.util.Date;

public class GhiChu implements Serializable {
    private int id;
    private int idND;
    private String TieuDe;
    private String NoiDung;
    private Date thoigian;
    public GhiChu(){}

    public GhiChu(int id, int idND, String tieuDe, String noiDung,Date thoigian) {
        this.id = id;
        this.idND = idND;
        TieuDe = tieuDe;
        NoiDung = noiDung;
        this.thoigian = thoigian != null ? thoigian : new Date(); // Nếu null thì lấy ngày hiện tại
    }

    public Date getThoigian() {
        return thoigian;
    }

    public void setThoigian(Date thoigian) {
        this.thoigian = thoigian;
    }

    public String getTieuDe() {
        return TieuDe;
    }

    public void setTieuDe(String tieuDe) {
        TieuDe = tieuDe;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdND() {
        return idND;
    }

    public void setIdND(int idND) {
        this.idND = idND;
    }

    public String getNoiDung() {
        return NoiDung;
    }

    public void setNoiDung(String noiDung) {
        NoiDung = noiDung;
    }
}
