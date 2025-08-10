package com.example.baicuoiky_manguonmo.Adapter;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.baicuoiky_manguonmo.Activity.Lichsucv_Activity2;
import com.example.baicuoiky_manguonmo.Database.MySQLiteLichSu;
import com.example.baicuoiky_manguonmo.Model.CongViecHT;
import com.example.baicuoiky_manguonmo.R;

import java.util.ArrayList;

public class LichsucvAdapter extends ArrayAdapter<CongViecHT> {

    private final Activity context;
    private final int resource;
    private final ArrayList<CongViecHT> listcvht;

    // Constructor của adapter
    public LichsucvAdapter(Activity context, int resource, ArrayList<CongViecHT> listcvht) {
        super(context, resource, listcvht);
        this.context = context;
        this.resource = resource;
        this.listcvht = listcvht;
    }

    // Trả về số lượng phần tử trong danh sách
    @Override
    public int getCount() {
        return listcvht.size();
    }

    // Trả về danh sách công việc hoàn thành
    public ArrayList<CongViecHT> getListcvht() {
        return listcvht;
    }

    // Tạo giao diện cho từng phần tử trong ListView
    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        // Sử dụng LayoutInflater để tạo giao diện từ file XML
        LayoutInflater inflater = context.getLayoutInflater();
        View customView = inflater.inflate(resource, null);

        // Ánh xạ các thành phần giao diện trong file XML
        TextView tvtieudecv = customView.findViewById(R.id.tvtencv);
        ImageView btnxoa = customView.findViewById(R.id.btnxoa);

        // Lấy công việc tại vị trí position
        CongViecHT cv = listcvht.get(position);
        // Hiển thị mã công việc và tên công việc trên TextView
        tvtieudecv.setText(cv.getMacv() + " - " + cv.getTencv());

        // Xử lý sự kiện khi nhấn nút xóa
        btnxoa.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Tạo một AlertDialog để xác nhận xóa
                AlertDialog.Builder builder = new AlertDialog.Builder(context);
                builder.setTitle("Xóa công việc");
                builder.setMessage("Bạn có chắc chắn muốn xóa công việc '" + cv.getTencv() + "'?");
                builder.setPositiveButton("Có", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        // Gọi phương thức xóa công việc
                        deleteCongViec(cv, position);
                        dialog.dismiss();
                    }
                });
                builder.setNegativeButton("Không", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.cancel();
                    }
                });
                builder.create().show();
            }
        });

        return customView;
    }

    // Phương thức xóa công việc
    private void deleteCongViec(CongViecHT cv, int position) {
        SQLiteDatabase db = null;
        try {
            // Khởi tạo đối tượng MySQLiteLichSu để truy cập database
            MySQLiteLichSu mySQLiteLichSu = new MySQLiteLichSu(context, MySQLiteLichSu.DATABASE_NAME, null, 1);
            // Mở database để ghi dữ liệu
            db = mySQLiteLichSu.getWritableDatabase();

            // Log ID của công việc cần xóa để kiểm tra
            Log.d("LichsucvAdapter", "ID cần xóa: " + cv.getKey());

            // Xóa công việc từ bảng lichsucongviec bằng cách sử dụng parameterized query
            String whereClause = "id = ?";//?= placeholder (giá trị sẽ được gán sau)
            String[] whereArgs = new String[]{String.valueOf(cv.getKey())};
            int rowsDeleted = db.delete("lichsucongviec", whereClause, whereArgs);

            // Kiểm tra kết quả xóa
            if (rowsDeleted > 0) {
                // Nếu xóa thành công (có ít nhất 1 bản ghi bị xóa)
                // Xóa công việc khỏi danh sách hiển thị
                listcvht.remove(position);
                // Cập nhật giao diện ListView
                notifyDataSetChanged();
                // Nếu context là Lichsucv_Activity2, làm mới danh sách
                if (context instanceof Lichsucv_Activity2) {
                    ((Lichsucv_Activity2) context).refreshCV();
                }
                // Hiển thị thông báo xóa thành công
                Toast.makeText(context, "Đã xóa công việc '" + cv.getTencv() + "' thành công!", Toast.LENGTH_SHORT).show();
                Log.d("LichsucvAdapter", "Xóa thành công với id: " + cv.getKey());
            } else {
                // Nếu không có bản ghi nào bị xóa
                Toast.makeText(context, "Không thể xóa công việc với ID: " + cv.getKey() + ". Kiểm tra lại ID hoặc dữ liệu!", Toast.LENGTH_SHORT).show();
                Log.w("LichsucvAdapter", "Không có bản ghi nào bị xóa với id: " + cv.getKey());

                // Kiểm tra xem bản ghi có tồn tại trong database không
                Cursor cursor = db.rawQuery("SELECT id FROM lichsucongviec WHERE id = ?", new String[]{String.valueOf(cv.getKey())});
                if (cursor.moveToFirst()) {
                    Log.w("LichsucvAdapter", "Bản ghi với id " + cv.getKey() + " vẫn tồn tại!");
                } else {
                    Log.w("LichsucvAdapter", "Không tìm thấy bản ghi với id " + cv.getKey() + " trong bảng!");
                }
                cursor.close();
            }

        } catch (Exception e) {
            // Nếu có lỗi xảy ra trong quá trình xóa
            Log.e("LichsucvAdapter", "Lỗi khi xóa công việc: " + e.getMessage(), e);
            Toast.makeText(context, "Lỗi xóa công việc: " + e.getMessage(), Toast.LENGTH_LONG).show();
        } finally {
            // Đảm bảo đóng database để tránh rò rỉ tài nguyên
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }
}