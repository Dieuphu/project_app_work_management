package com.example.baicuoiky_manguonmo.Database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.baicuoiky_manguonmo.Model.CongViec;
import com.example.baicuoiky_manguonmo.Model.CongViecHT;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MySQLiteLichSu extends SQLiteOpenHelper {
    public static final String DATABASE_NAME="lichsucvlist.sql";
    public MySQLiteLichSu(Context context, String dbName, SQLiteDatabase.CursorFactory cursorFactory, int version){
        super(context, dbName, cursorFactory, version);
        String query="CREATE TABLE IF NOT EXISTS lichsucongviec("+
                "id integer primary key autoincrement unique,"+
                "idND integer,"+ // khoa ngoai lay tu bang nguoi dung
                "macv char not null,"+
                "tencv char not null,"+
                "noidungcv char not null,"+
                "thoihan datetime not null);";
        querySQL(query);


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
    public ArrayList<CongViecHT> docDuLieu(String sql) throws ParseException {
        ArrayList<CongViecHT> listcvht = new ArrayList<>();
        Cursor cursor = getDataFromSQL(sql);
        while (cursor.moveToNext()) {
            int key = cursor.getInt(0);
            int idnd = cursor.getInt(1);
            String macv = cursor.getString(2);
            String tencv = cursor.getString(3);
            String noidungcv = cursor.getString(4);
            String thoihan = cursor.getString(5);

            // Sử dụng định dạng khớp với dữ liệu thực tế
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            dateFormat.setLenient(false);

            try {
                Date datethoihan = dateFormat.parse(thoihan);
                CongViecHT cv = new CongViecHT(key, idnd, macv, tencv, noidungcv, datethoihan);
                listcvht.add(cv);
            } catch (ParseException e) {
                Log.e("DEBUG", "Lỗi parse ngày: " + thoihan, e);
                throw e; // Ném lỗi để xử lý ở nơi gọi
            }
        }
        cursor.close(); // Đóng cursor để tránh rò rỉ bộ nhớ
        return listcvht;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {}

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {}
}
