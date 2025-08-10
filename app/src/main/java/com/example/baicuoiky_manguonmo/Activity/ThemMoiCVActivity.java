package com.example.baicuoiky_manguonmo.Activity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.baicuoiky_manguonmo.Database.MySQLite;
import com.example.baicuoiky_manguonmo.R;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ThemMoiCVActivity extends AppCompatActivity {
    private EditText editTextMaCongViec, editTextTenCongViec, editTextNoiDungCongViec;
    private EditText editTextNgay, editTextGio;
    private Button buttonHuyBo, buttonThemMoi;
    private Calendar calendar;
    private int idND;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_them_moi_cvactivity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        editTextMaCongViec = findViewById(R.id.edtthemmcv);
        editTextTenCongViec = findViewById(R.id.edtthemtcv);
        editTextNoiDungCongViec = findViewById(R.id.edtthemndcv);
        editTextNgay = findViewById(R.id.etDate);
        editTextGio = findViewById(R.id.etTime);
        buttonHuyBo = findViewById(R.id.btnthemhuy);
        buttonThemMoi = findViewById(R.id.btnthemmoi);

        calendar = Calendar.getInstance();

        // Lấy idND từ Intent
        idND = getIntent().getIntExtra("idND", -1);
        if (idND == -1) {
            Toast.makeText(this, "Không nhận được ID người dùng!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Nhấn vào ô ngày
        editTextNgay.setOnClickListener(view -> showDatePickerDialog());
        // Nhấn vào ô giờ
        editTextGio.setOnClickListener(view -> showTimePickerDialog());
        // Hủy bỏ thêm mới
        buttonHuyBo.setOnClickListener(view -> finish());
        // Thêm mới
        buttonThemMoi.setOnClickListener(view -> themCongViec());
    }

    private void showDatePickerDialog() {
        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            editTextNgay.setText(dateFormat.format(calendar.getTime()));
        },
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerDialog.show();
    }

    private void showTimePickerDialog() {
        TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
            calendar.set(Calendar.MINUTE, minute);
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
            editTextGio.setText(timeFormat.format(calendar.getTime()));
        },
                calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true);
        timePickerDialog.show();
    }

    private void themCongViec() {
        String maCongViec = editTextMaCongViec.getText().toString().trim();
        String tenCongViec = editTextTenCongViec.getText().toString().trim();
        String noiDungCongViec = editTextNoiDungCongViec.getText().toString().trim();
        String ngay = editTextNgay.getText().toString().trim();
        String gio = editTextGio.getText().toString().trim();

        if (maCongViec.isEmpty() || tenCongViec.isEmpty() || noiDungCongViec.isEmpty() || ngay.isEmpty() || gio.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
            return;
        }

        String thoiHan = ngay + " " + gio;

        MySQLite database = new MySQLite(this, MySQLite.DATABASE_NAME, null, 1);
        String query = "INSERT INTO congviec(idND, macv, tencv, noidungcv, thoihan) VALUES (" + idND + ", '" + maCongViec + "', '" + tenCongViec + "', '" + noiDungCongViec + "', '" + thoiHan + "')";
        database.querySQL(query);

        Toast.makeText(this, "Thêm công việc thành công!", Toast.LENGTH_SHORT).show();
        setResult(RESULT_OK);
        finish();
    }
}