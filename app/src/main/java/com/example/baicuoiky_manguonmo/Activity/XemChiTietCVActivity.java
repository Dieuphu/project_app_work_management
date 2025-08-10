package com.example.baicuoiky_manguonmo.Activity;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.baicuoiky_manguonmo.Database.MySQLite;
import com.example.baicuoiky_manguonmo.Model.CongViec;
import com.example.baicuoiky_manguonmo.R;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class XemChiTietCVActivity extends AppCompatActivity {
    TextView tvMaCV, tvTenCV, tvNoidungCV, tvThoihanCV;
    ImageView imgQuayLai;
    CongViec cv; // Lưu trữ đối tượng CongViec để sử dụng
    private static final int REQUEST_CODE_EDIT = 123; // Mã yêu cầu cho SuaCVActivity

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_xem_chi_tiet_cvactivity);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Ánh xạ giao diện
        tvMaCV = findViewById(R.id.tvMaCV);
        tvTenCV = findViewById(R.id.tvTenCV);
        tvNoidungCV = findViewById(R.id.tvNoiDungCV);
        tvThoihanCV = findViewById(R.id.tvThoihanCV);
        imgQuayLai = findViewById(R.id.imgQuayLai);

        // Lấy dữ liệu từ Intent
        Intent intent = getIntent();
        Bundle data = intent.getExtras();
        if (data != null) {
            cv = (CongViec) data.getSerializable("cv_value");
        }
        if (cv == null) {
            Log.e("XemChiTietCVActivity", "Không nhận được dữ liệu công việc từ Intent");
            Toast.makeText(this, "Không tìm thấy dữ liệu công việc", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Hiển thị dữ liệu ban đầu
        loadDataFromDatabase();

        // Sự kiện quay lại
        imgQuayLai.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    // Hàm tải dữ liệu từ cơ sở dữ liệu
    private void loadDataFromDatabase() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        dateFormat.setLenient(false);

        MySQLite sqLiteConnect = new MySQLite(this, MySQLite.DATABASE_NAME, null, 1);
        SQLiteDatabase db = sqLiteConnect.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT macv, tencv, noidungcv, thoihan FROM congviec WHERE id = " + cv.getKey(), null);
        // duyet ket qua tu truy van
        if (cursor != null && cursor.moveToFirst()) {
            String macv = cursor.getString(cursor.getColumnIndexOrThrow("macv"));
            String tencv = cursor.getString(cursor.getColumnIndexOrThrow("tencv"));
            String noidungcv = cursor.getString(cursor.getColumnIndexOrThrow("noidungcv"));
            String thoihanStr = cursor.getString(cursor.getColumnIndexOrThrow("thoihan"));

            // Hiển thị dữ liệu
            tvMaCV.setText(macv);
            tvTenCV.setText(tencv);
            tvNoidungCV.setText(noidungcv);

            try {
                Date thoihan = dateFormat.parse(thoihanStr);
                tvThoihanCV.setText(dateFormat.format(thoihan));
            } catch (Exception e) {
                Log.e("XemChiTietCVActivity", "Lỗi parse thời hạn '" + thoihanStr + "': " + e.getMessage());
                tvThoihanCV.setText(thoihanStr); // Hiển thị chuỗi gốc nếu lỗi
            }
            cursor.close();
        } else {
            Log.e("XemChiTietCVActivity", "Không tìm thấy công việc với ID: " + cv.getKey());
            Toast.makeText(this, "Không tìm thấy công việc trong cơ sở dữ liệu", Toast.LENGTH_SHORT).show();
            // Dùng dữ liệu từ Intent nếu không tìm thấy trong DB
            tvMaCV.setText(cv.getMacv());
            tvTenCV.setText(cv.getTencv());
            tvNoidungCV.setText(cv.getNoidungcv());
            if (cv.getThoihan() != null) {
                tvThoihanCV.setText(dateFormat.format(cv.getThoihan()));
            } else {
                tvThoihanCV.setText("Không có thời hạn");
            }
        }
        db.close();
    }

    // Xử lý kết quả trả về từ SuaCVActivity
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_CODE_EDIT && resultCode == RESULT_OK && data != null) {
            // Lấy dữ liệu cập nhật từ SuaCVActivity
            Bundle bundle = data.getExtras();//getExtras() được dùng để lấy Bundle chứa dữ liệu
            if (bundle != null) {
                cv = (CongViec) bundle.getSerializable("updated_cv");
                // Làm mới dữ liệu từ cơ sở dữ liệu thay vì dùng dữ liệu từ Intent
                loadDataFromDatabase();
            }
        }
    }

    //  Thêm nút sửa nếu  gọi SuaCVActivity từ đây
    public void startEditActivity(View view) {
        Intent intent = new Intent(this, SuaCVActivity.class);
        Bundle data = new Bundle();
        data.putSerializable("cv_value", cv);
        intent.putExtras(data);
        startActivityForResult(intent, REQUEST_CODE_EDIT);
    }
}