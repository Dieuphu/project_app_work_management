package com.example.baicuoiky_manguonmo.Activity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class SuaCVActivity extends AppCompatActivity {
    EditText edtSuamcv, edtSuatcv, edtSuandcv, date, time;
    Button btnsuahuy, btnsuamoi;
    Calendar calendar;
    CongViec cv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sua_cvactivity);

        calendar = Calendar.getInstance();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        edtSuamcv = findViewById(R.id.edtSuamcv);
        edtSuatcv = findViewById(R.id.edtSuatcv);
        edtSuandcv = findViewById(R.id.edtSuandcv);
        btnsuahuy = findViewById(R.id.btnsuahuy);
        btnsuamoi = findViewById(R.id.btnsuamoi);
        date = findViewById(R.id.date);
        time = findViewById(R.id.time);

        // Lấy dữ liệu từ Intent
        Intent intent = getIntent();
        Bundle data = intent.getExtras();
        if (data != null) {
            cv = (CongViec) data.getSerializable("cv_value");
        }
        if (cv == null) {
            Toast.makeText(this, "Không tìm thấy dữ liệu công việc", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Log ID để kiểm tra
        Log.d("SuaCVActivity", "ID công việc cần sửa: " + cv.getKey());

        // Hiển thị dữ liệu từ CongViec
        edtSuamcv.setText(cv.getMacv());
        edtSuatcv.setText(cv.getTencv());
        edtSuandcv.setText(cv.getNoidungcv());
        SimpleDateFormat dateTimeFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        if (cv.getThoihan() != null) {
            calendar.setTime(cv.getThoihan());
        }
        date.setText(dateFormat.format(calendar.getTime()));
        time.setText(timeFormat.format(calendar.getTime()));

        btnsuahuy.setOnClickListener(v -> finish());

        btnsuamoi.setOnClickListener(view -> {
            String macv = edtSuamcv.getText().toString().trim();
            String tencv = edtSuatcv.getText().toString().trim();
            String noidungcv = edtSuandcv.getText().toString().trim();
            String ngay = date.getText().toString().trim();
            String gio = time.getText().toString().trim();
            String thoiHanStr = ngay + " " + gio + ":00"; // Thêm giây mặc định

            if (macv.isEmpty() || tencv.isEmpty() || noidungcv.isEmpty() || ngay.isEmpty() || gio.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                SimpleDateFormat dateTimeFormatForParse = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
                dateTimeFormatForParse.setLenient(false);
                Date thoiHan = dateTimeFormatForParse.parse(thoiHanStr);

                MySQLite sqLiteConnect = new MySQLite(this, MySQLite.DATABASE_NAME, null, 1);
                SQLiteDatabase db = sqLiteConnect.getWritableDatabase();
                ContentValues values = new ContentValues();
                values.put("macv", macv);
                values.put("tencv", tencv);
                values.put("noidungcv", noidungcv);
                values.put("thoihan", dateTimeFormatForParse.format(thoiHan)); // Lưu "2025-03-15 06:30:00"

                int rowsAffected = db.update("congviec", values, "id = ?", new String[]{String.valueOf(cv.getKey())});
                db.close();

                if (rowsAffected > 0) {
                    Toast.makeText(this, "Sửa công việc " + macv + "-" + tencv + " thành công", Toast.LENGTH_SHORT).show();
                    CongViec updatedCV = new CongViec(cv.getKey(), cv.getIdND(), macv, tencv, noidungcv, thoiHan);
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("updated_cv", updatedCV);
                    setResult(123, resultIntent);
                    finish();
                } else {
                    Toast.makeText(this, "Không tìm thấy công việc với ID: " + cv.getKey() + " để sửa", Toast.LENGTH_LONG).show();
                }
            } catch (Exception e) {
                Log.e("SuaCVActivity", "Lỗi khi cập nhật: " + e.getMessage());
                Toast.makeText(this, "Lỗi cập nhật: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        date.setOnClickListener(view -> showDatePickerDialog());
        time.setOnClickListener(view -> showTimePickerDialog());
    }

    private void showDatePickerDialog() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            date.setText(dateFormat.format(calendar.getTime()));
        },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void showTimePickerDialog() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
            calendar.set(Calendar.MINUTE, minute);
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
            time.setText(timeFormat.format(calendar.getTime()));
        },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true);
        timePickerDialog.show();
    }
}