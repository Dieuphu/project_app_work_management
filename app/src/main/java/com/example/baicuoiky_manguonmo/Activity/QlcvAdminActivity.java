package com.example.baicuoiky_manguonmo.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.baicuoiky_manguonmo.Adapter.CongViecAdpater;
import com.example.baicuoiky_manguonmo.Database.MySQLite;
import com.example.baicuoiky_manguonmo.Database.MySQLiteNguoiDung;
import com.example.baicuoiky_manguonmo.Model.CongViec;
import com.example.baicuoiky_manguonmo.Model.NguoiDung;
import com.example.baicuoiky_manguonmo.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.util.ArrayList;

public class QlcvAdminActivity extends AppCompatActivity {
    private TextView tvTenNguoiDung;
    private ImageView imgQuayLai;
    private ListView lvCongViec;
    ArrayList<CongViec> listcv2;
    private FloatingActionButton fabThemCV;
    private ArrayList<CongViec> listCongViec;
    private CongViecAdpater congViecAdapter;
    private MySQLite mySQLite;
    private MySQLiteNguoiDung mySQLiteNguoiDung;
    private int idND = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_qlcv_admin);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Ánh xạ giao diện
        tvTenNguoiDung = findViewById(R.id.tvTenNguoiDung);
        imgQuayLai = findViewById(R.id.imgQuayLai);
        lvCongViec = findViewById(R.id.lvQlCongViec);
        fabThemCV = findViewById(R.id.fabThemcv);

        // Khởi tạo danh sách và database
        listcv2 = new ArrayList<>();
        mySQLite = new MySQLite(this, MySQLite.DATABASE_NAME, null, 1);
        mySQLiteNguoiDung = new MySQLiteNguoiDung(this, MySQLiteNguoiDung.DATABASE_NAME, null, 1);

        // Lấy idND từ Intent
        Intent intent = getIntent();
        idND = intent.getIntExtra("idND", -1); // Sửa để lấy idND trực tiếp với key "idND"
        Log.d("QlcvAdminActivity", "Received idND from Intent: " + idND);


        // Tải danh sách công việc
        try {
            loadCV();
        } catch (ParseException e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi tải danh sách công việc!", Toast.LENGTH_SHORT).show();
        }

        // Sự kiện nhấn nút quay lại
        imgQuayLai.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d("QlcvAdminActivity", "Back button clicked");
                finish();
            }
        });

        // Sự kiện nhấn nút thêm công việc
        fabThemCV.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Log.d("QlcvAdminActivity", "fabThemCV clicked, idND: " + idND);
                if (idND != -1) {
                    Intent intentThemCV = new Intent(QlcvAdminActivity.this, ThemMoiCVActivity.class);
                    intentThemCV.putExtra("idND", idND);
                    themmoicvlauncher.launch(intentThemCV);
                } else {
                    Toast.makeText(QlcvAdminActivity.this,
                            "ID không hợp lệ, không thể thêm công việc!",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Sự kiện nhấn vào một công việc trong danh sách
        lvCongViec.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (congViecAdapter != null && position >= 0 && position < congViecAdapter.getCount()) {
                    CongViec cv = congViecAdapter.getItem(position);
                    Intent xemChiTietCV = new Intent(QlcvAdminActivity.this, XemChiTietCVActivity.class);
                    Bundle data = new Bundle();
                    data.putSerializable("cv_value", cv);
                    xemChiTietCV.putExtras(data);
                    startActivity(xemChiTietCV);
                    Toast.makeText(QlcvAdminActivity.this,
                            "Đã chọn: " + cv.getTencv(),
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(QlcvAdminActivity.this,
                            "Không có công việc để xem!",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    public void loadCV() throws ParseException {
        String sql = "SELECT * FROM congviec WHERE idND = " + idND; // Lọc theo idND
        listcv2 = mySQLite.docDuLieu(sql);
        if (listcv2 == null) {
            listcv2 = new ArrayList<>();
        }
        congViecAdapter = new CongViecAdpater(this, R.layout.lv_congviec, listcv2);
        lvCongViec.setAdapter(congViecAdapter);
    }

    private final ActivityResultLauncher<Intent> themmoicvlauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    try {
                        loadCV(); // Làm mới danh sách sau khi thêm
                    } catch (ParseException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Lỗi làm mới danh sách!", Toast.LENGTH_SHORT).show();
                    }
                }
            });
    // Tải lại dữ liệu sau khi chỉnh sửa/xóa/hoàn thành
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 123 && resultCode == RESULT_OK) {
            try {
                loadCV(); // Làm mới danh sách
            } catch (ParseException e) {
                e.printStackTrace();
                Toast.makeText(this, "Lỗi làm mới danh sách!", Toast.LENGTH_SHORT).show();
            }
        }
    }
}