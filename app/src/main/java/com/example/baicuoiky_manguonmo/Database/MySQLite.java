package com.example.baicuoiky_manguonmo.Database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;
import android.widget.Toast;

import com.example.baicuoiky_manguonmo.Model.CongViec;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class MySQLite extends SQLiteOpenHelper {
    public static final String DATABASE_NAME="todolist.sql";
    public MySQLite(Context context, String dbName, SQLiteDatabase.CursorFactory cursorFactory, int version){
        super(context, dbName, cursorFactory, version);
        String query="CREATE TABLE IF NOT EXISTS congviec("+
                "id integer primary key autoincrement unique,"+
                "idND integer,"+ // khoa ngoai lay tu bang nguoi dung
                "macv char not null,"+
                "tencv char not null,"+
                "noidungcv char not null,"+
                "thoihan datetime not null);";
        querySQL(query);

        /*query="SELECT COUNT(id) FROM congviec WHERE macv = '01';";
       int id=0;
        Cursor cursor=getDataFromSQL(query);
        while (cursor.moveToNext()){
            id=cursor.getInt(0);
       }
        if (id<=0){
            query="INSERT INTO congviec(idND,macv, tencv, noidungcv, thoihan)" +
                    "VALUES (10,'01','Làm bài tập môn C++','Hoàn thành bài 1,2','2024-10-30 12:02:04');";
            querySQL(query);
        }*/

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
    public ArrayList<CongViec> docDuLieu(String sql) throws ParseException {
        ArrayList<CongViec> listCV = new ArrayList<>();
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
                CongViec cv = new CongViec(key, idnd, macv, tencv, noidungcv, datethoihan);
                listCV.add(cv);
            } catch (ParseException e) {
                Log.e("DEBUG", "Lỗi parse ngày: " + thoihan, e);
                throw e; // Ném lỗi để xử lý ở nơi gọi
            }
        }
        cursor.close(); // Đóng cursor để tránh rò rỉ bộ nhớ
        return listCV;
    }


    @Override
    public void onCreate(SQLiteDatabase db) {}

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {}
}
