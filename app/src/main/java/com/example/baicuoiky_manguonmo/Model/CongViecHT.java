package com.example.baicuoiky_manguonmo.Model;

import java.io.Serializable;
import java.util.Date;

public class CongViecHT implements Serializable {
    int key;// khóa chính trong csdl
    int idND;// id người dùng
    String macv;
    String tencv;
    String noidungcv;
    Date thoihan;
    public CongViecHT(){}

    public CongViecHT(int key, int idND, String macv, String tencv, String noidungcv, Date thoihan) {
        this.key = key;
        this.idND = idND;
        this.macv = macv;
        this.tencv = tencv;
        this.noidungcv = noidungcv;
        this.thoihan = thoihan;
    }

    public int getKey() {
        return key;
    }

    public void setKey(int key) {
        this.key = key;
    }

    public int getIdND() {
        return idND;
    }

    public void setIdND(int idND) {
        this.idND = idND;
    }

    public String getMacv() {
        return macv;
    }

    public void setMacv(String macv) {
        this.macv = macv;
    }

    public String getTencv() {
        return tencv;
    }

    public void setTencv(String tencv) {
        this.tencv = tencv;
    }

    public String getNoidungcv() {
        return noidungcv;
    }

    public void setNoidungcv(String noidungcv) {
        this.noidungcv = noidungcv;
    }

    public Date getThoihan() {
        return thoihan;
    }

    public void setThoihan(Date thoihan) {
        this.thoihan = thoihan;
    }
}
