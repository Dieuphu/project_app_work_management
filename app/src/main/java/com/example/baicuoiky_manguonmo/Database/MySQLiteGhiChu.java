package com.example.baicuoiky_manguonmo.Database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.baicuoiky_manguonmo.Model.CongViec;
import com.example.baicuoiky_manguonmo.Model.GhiChu;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class MySQLiteGhiChu extends SQLiteOpenHelper {
    public static final String DATABASE_NAME="ghichu.sql";
    public MySQLiteGhiChu(Context context, String dbName, SQLiteDatabase.CursorFactory cursorFactory, int version){
        super(context, dbName, cursorFactory, version);
        String query="CREATE TABLE IF NOT EXISTS GHI_CHU("+
                "id integer primary key autoincrement unique,"+
                "idND integer,"+
                "tieu_de varchar(255),"+
                "noi_dung varchar not null,"+
                "thoi_han datetime not null);";
        querySQL(query);
        query="SELECT COUNT(id) FROM GHI_CHU WHERE id = '1';";
        int id=0;
        Cursor cursor=getDataFromSQL(query);
        while (cursor.moveToNext()){
            id=cursor.getInt(0);
        }
        if (id<=0){
            query="INSERT INTO GHI_CHU(idND,tieu_de, noi_dung, thoi_han)" +
                    "VALUES (10,'Làm bài tập môn C++','Hoàn thành bài 1,2',date('now'));";
            querySQL(query);
        }

    }
    public ArrayList<GhiChu> DocDuLieu(String sql) throws ParseException {
        ArrayList<GhiChu> listGC=new ArrayList<>();
        Cursor cursor=getDataFromSQL(sql);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        while (cursor.moveToNext()){
            int key=cursor.getInt(0);
            int idnd=cursor.getInt(1);
            String tieude=cursor.getString(2);
            String noidung=cursor.getString(3);
            String thoihan=cursor.getString(4);
            Date datethoihan=dateFormat.parse(thoihan);
            GhiChu ghiChu=new GhiChu(key,idnd,tieude, noidung, datethoihan);
            listGC.add(ghiChu);
        }
        return listGC;
    }
    // truy vấn không trả về kết quả: CREATE, UPDATE, INSERT, DELETE...
    public void querySQL(String sql){
        SQLiteDatabase sqLiteDatabase=getWritableDatabase();
        sqLiteDatabase.execSQL(sql);
    }
    // truy vấn trả về kết quả
    public Cursor getDataFromSQL(String sql){
        SQLiteDatabase sqLiteDatabase=getReadableDatabase();
        Cursor cursor=sqLiteDatabase.rawQuery(sql,null);
        return cursor;
    }
    @Override
    public void onCreate(SQLiteDatabase db) {

    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

    }
}
