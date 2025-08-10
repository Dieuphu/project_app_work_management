package com.example.baicuoiky_manguonmo.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.baicuoiky_manguonmo.Adapter.LichsucvAdapter;
import com.example.baicuoiky_manguonmo.Database.MySQLiteLichSu;
import com.example.baicuoiky_manguonmo.Database.MySQLiteNguoiDung;
import com.example.baicuoiky_manguonmo.Model.CongViecHT;
import com.example.baicuoiky_manguonmo.R;

import java.text.ParseException;
import java.util.ArrayList;

public class Lichsucv_Activity2 extends AppCompatActivity {
    ImageView imgQuayLai;
    ListView lvlichsucv;
    ArrayList<CongViecHT> listcvht;
    MySQLiteNguoiDung mySQLiteNguoiDung;
    MySQLiteLichSu mySQLiteLichSu;
    LichsucvAdapter lichsucvAdapter;
    int idND = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lichsucv2);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        imgQuayLai = findViewById(R.id.imgQuayLai);
        lvlichsucv = findViewById(R.id.lvlichsucv);
        listcvht = new ArrayList<>();
        mySQLiteLichSu = new MySQLiteLichSu(this, MySQLiteLichSu.DATABASE_NAME, null, 1);
        mySQLiteNguoiDung = new MySQLiteNguoiDung(this, MySQLiteNguoiDung.DATABASE_NAME, null, 1);

        // Lấy idND từ Intent
        Intent intent = getIntent();
        idND = intent.getIntExtra("idND", -1);
        Log.d("Lichsucv_Activity2", "Received idND from Intent: " + idND);

        // Kiểm tra idND hợp lệ
        if (idND == -1) {
            Toast.makeText(this, "Không nhận được ID người dùng hợp lệ!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Tải danh sách công việc
        try {
            loadCV();
        } catch (ParseException e) {
            e.printStackTrace();
            Log.e("Lichsucv_Activity2", "Lỗi ParseException khi tải CV: " + e.getMessage(), e);
            Toast.makeText(this, "Lỗi tải danh sách công việc: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }

        // Sự kiện nhấn nút quay lại
        imgQuayLai.setOnClickListener(v -> finish());
    }

    public void loadCV() throws ParseException {
        String sql = "SELECT * FROM lichsucongviec WHERE idND = " + idND; // Lọc theo idND
        Log.d("Lichsucv_Activity2", "Executing SQL: " + sql);
        listcvht = mySQLiteLichSu.docDuLieu(sql);
        if (listcvht == null) {
            listcvht = new ArrayList<>();
            Log.d("Lichsucv_Activity2", "listcvht is null, initialized new ArrayList");
        }
        lichsucvAdapter = new LichsucvAdapter(this, R.layout.lv_lichsucv, listcvht);
        lvlichsucv.setAdapter(lichsucvAdapter);
        Log.d("Lichsucv_Activity2", "Loaded " + listcvht.size() + " items for idND: " + idND);
    }

    // Phương thức để tải lại danh sách khi có thay đổi từ CongViecAdpater
    public void refreshCV() {
        try {
            loadCV();
        } catch (ParseException e) {
            e.printStackTrace();
            Log.e("Lichsucv_Activity2", "Lỗi ParseException khi refresh CV: " + e.getMessage(), e);
            Toast.makeText(this, "Lỗi làm mới danh sách công việc: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}