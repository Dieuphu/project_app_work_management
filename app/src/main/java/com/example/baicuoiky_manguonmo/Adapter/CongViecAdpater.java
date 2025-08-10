package com.example.baicuoiky_manguonmo.Adapter;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.baicuoiky_manguonmo.Activity.Lichsucv_Activity2;
import com.example.baicuoiky_manguonmo.Activity.QlcvAdminActivity;
import com.example.baicuoiky_manguonmo.Activity.QlcvUserActivity;
import com.example.baicuoiky_manguonmo.Activity.SuaCVActivity;
import com.example.baicuoiky_manguonmo.Database.MySQLite;
import com.example.baicuoiky_manguonmo.Database.MySQLiteLichSu;
import com.example.baicuoiky_manguonmo.Model.CongViec;
import com.example.baicuoiky_manguonmo.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class CongViecAdpater extends ArrayAdapter<CongViec> {
    Activity context;
    int resource;
    ArrayList<CongViec> listcv;

    public CongViecAdpater(Activity context, int resource, ArrayList<CongViec> listcv) {
        super(context, resource, listcv);
        this.context = context;
        this.resource = resource;
        this.listcv = listcv;
    }

    @Override
    public int getCount() {
        return listcv.size();
    }

    public ArrayList<CongViec> getListcv() {
        return listcv;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        LayoutInflater inflater = context.getLayoutInflater();
        View customView = inflater.inflate(resource, null);
        TextView tvtieudecv = customView.findViewById(R.id.tvtencv);

        CongViec cv = listcv.get(position);
        tvtieudecv.setText(cv.getMacv() + "-" + cv.getTencv());
        ImageView menuButton = customView.findViewById(R.id.menuButton);

        menuButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PopupMenu popup = new PopupMenu(context, menuButton);
                popup.inflate(R.menu.menu_con);

                popup.setOnMenuItemClickListener(menuItem -> {
                    int itemId = menuItem.getItemId();
                    if (itemId == R.id.hoanthanh) {
                        Toast.makeText(context, "Công việc " + cv.getMacv() + "-" + cv.getTencv() + " đã hoàn thành!", Toast.LENGTH_SHORT).show();
                        moveToLichSu(cv, position); // Di chuyển công việc sang lịch sử
                        return true;
                    }

                    if (itemId == R.id.edit) {
                        Toast.makeText(context, "Edit " + cv.getMacv() + "-" + cv.getTencv(), Toast.LENGTH_SHORT).show();
                        Bundle data = new Bundle();// bundle: là ớp ể truyen va lu tru lp dư lieu, giu du lieu tu actvt nay sang actvt khac
                        data.putSerializable("cv_value", cv);// luu doi tuong
                        Intent suacongviecIntent = new Intent(context, SuaCVActivity.class);
                        suacongviecIntent.putExtras(data);//luu giu lieu
                        context.startActivityForResult(suacongviecIntent, 123);
                        return true;
                    }

                    if (itemId == R.id.delete) {
                        Toast.makeText(context, "Delete " + cv.getMacv() + "-" + cv.getTencv(), Toast.LENGTH_SHORT).show();
                        AlertDialog.Builder builder = new AlertDialog.Builder(context);
                        builder.setTitle("Xóa công việc");
                        builder.setMessage("Bạn thực sự muốn xóa công việc " +
                                cv.getMacv() + "-" + cv.getTencv() + "?");

                        builder.setPositiveButton("Có", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                try {
                                    MySQLite sqLiteConnect = new MySQLite(context, MySQLite.DATABASE_NAME, null, 1);
                                    SQLiteDatabase db = sqLiteConnect.getWritableDatabase();

                                    // In ra ID để kiểm tra
                                    Log.d("CongViecAdapter", "ID cần xóa: " + cv.getKey());

                                    // Thực hiện xóa bằng phương thức delete
                                    int rowsDeleted = db.delete("congviec", "id = " + cv.getKey(), null);

                                    if (rowsDeleted > 0) {
                                        // Xóa thành công
                                        listcv.remove(position);
                                        notifyDataSetChanged();
                                        if (context instanceof QlcvUserActivity) {
                                            ((QlcvUserActivity) context).loadCV();
                                        }
                                        Toast.makeText(context, "Đã xóa " + cv.getMacv() + "-" + cv.getTencv(), Toast.LENGTH_SHORT).show();
                                    } else {
                                        // Không tìm thấy bản ghi để xóa
                                        Toast.makeText(context, "Không thể xóa công việc với ID: " + cv.getKey(), Toast.LENGTH_SHORT).show();
                                        Log.e("CongViecAdapter", "Không có bản ghi nào bị xóa với id: " + cv.getKey());

                                        // Kiểm tra dữ liệu trong database
                                        android.database.Cursor cursor = db.rawQuery("SELECT id, macv, tencv FROM congviec", null);
                                        while (cursor.moveToNext()) {
                                            Log.d("CongViecAdapter", "ID: " + cursor.getInt(0) + ", MaCV: " + cursor.getString(1) + ", TenCV: " + cursor.getString(2));
                                        }
                                        cursor.close();
                                    }
                                    db.close();
                                } catch (Exception e) {
                                    Log.e("CongViecAdapter", "Lỗi khi xóa công việc: " + e.getMessage());
                                    Toast.makeText(context, "Lỗi xóa công việc: " + e.getMessage(), Toast.LENGTH_LONG).show();
                                }
                                dialogInterface.dismiss();
                            }
                        });

                        builder.setNegativeButton("Không", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                dialogInterface.cancel();
                            }
                        });
                        builder.create().show();
                        return true;
                    }
                    return false;
                });
                popup.show();
            }
        });

        return customView;
    }
    private void moveToLichSu(CongViec cv, int position) {
        try {
            // Xóa khỏi cơ sở dữ liệu congviec
            MySQLite mySQLite = new MySQLite(context, MySQLite.DATABASE_NAME, null, 1);
            SQLiteDatabase db = mySQLite.getWritableDatabase();
            int rowsDeleted = db.delete("congviec", "id = " + cv.getKey(), null);
            db.close();

            if (rowsDeleted > 0) {
                // Thêm vào cơ sở dữ liệu lichsucongviec
                MySQLiteLichSu mySQLiteLichSu = new MySQLiteLichSu(context, MySQLiteLichSu.DATABASE_NAME, null, 1);
                SQLiteDatabase lichSuDb = mySQLiteLichSu.getWritableDatabase();

                // Định dạng ngày giờ (thoihan) để lưu vào cơ sở dữ liệu
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
                String thoihan = dateFormat.format(cv.getThoihan()); // Chuyển Date thành String

                // Sử dụng ContentValues để thêm dữ liệu
                ContentValues values = new ContentValues();
                values.put("idND", cv.getIdND());
                values.put("macv", cv.getMacv());
                values.put("tencv", cv.getTencv());
                values.put("noidungcv", cv.getNoidungcv());
                values.put("thoihan", thoihan);

                // Thực hiện chèn dữ liệu
                long rowId = lichSuDb.insert("lichsucongviec", null, values);
                lichSuDb.close();

                // Debug: Kiểm tra kết quả chèn
                if (rowId != -1) {
                    Log.d("CongViecAdapter", "Thêm thành công vào lichsucongviec với rowId: " + rowId);
                    Log.d("CongViecAdapter", "Dữ liệu thêm: idND=" + cv.getIdND() + ", macv=" + cv.getMacv() + ", tencv=" + cv.getTencv() + ", thoihan=" + thoihan);

                    // Cập nhật danh sách và giao diện
                    listcv.remove(position);
                    notifyDataSetChanged();
                    if (context instanceof QlcvUserActivity) {
                        ((QlcvUserActivity) context).loadCV();
                    }
                    if (context instanceof QlcvAdminActivity) {
                        ((QlcvAdminActivity) context).loadCV();
                    }

                    // Cập nhật giao diện Lichsucv_Activity2 nếu đang mở
                    if (context instanceof Lichsucv_Activity2) {
                        ((Lichsucv_Activity2) context).refreshCV();
                    }

                    Toast.makeText(context, "Công việc " + cv.getMacv() + "-" + cv.getTencv() + "đã hoàn thành!", Toast.LENGTH_SHORT).show();
                } else {
                    Log.e("CongViecAdapter", "Lỗi khi thêm vào lichsucongviec với dữ liệu: idND=" + cv.getIdND() + ", macv=" + cv.getMacv() + ", thoihan=" + thoihan);
                    Toast.makeText(context, "Lỗi khi thêm công việc vào lịch sử!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(context, "Không thể xóa công việc với ID: " + cv.getKey(), Toast.LENGTH_SHORT).show();
                Log.e("CongViecAdapter", "Không có bản ghi nào bị xóa với id: " + cv.getKey());
            }
        } catch (Exception e) {
            Log.e("CongViecAdapter", "Lỗi khi di chuyển công việc: " + e.getMessage(), e);
            Toast.makeText(context, "Lỗi di chuyển công việc: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
}