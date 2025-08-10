package com.example.baicuoiky_manguonmo.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide; // Import đúng package Glide
import com.example.baicuoiky_manguonmo.Adapter.CongViecAdpater;
import com.example.baicuoiky_manguonmo.Database.MySQLite;
import com.example.baicuoiky_manguonmo.Database.MySQLiteNguoiDung;
import com.example.baicuoiky_manguonmo.Model.CongViec;
import com.example.baicuoiky_manguonmo.Model.NguoiDung;
import com.example.baicuoiky_manguonmo.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.util.ArrayList;

public class QlcvUserActivity extends AppCompatActivity {
    TextView tvTenNguoiDung;
    ListView lvcongviec;
    ArrayList<CongViec> listcv1;
    CongViecAdpater congviecadapter;
    FloatingActionButton fabThemCV;
    ImageView imgProfile;
    Button btnGhiChu,btnlichsu;
    MySQLiteNguoiDung mySQLiteNguoiDung;
    MySQLite mySQLite;
    private int idND; // ID người dùng hiện tại

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_qlcv_user);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Ánh xạ giao diện
        btnGhiChu = findViewById(R.id.btnGhiChu);
        tvTenNguoiDung = findViewById(R.id.tvTenNguoiDung);
        lvcongviec = findViewById(R.id.lvcongviec);
        fabThemCV = findViewById(R.id.fabThemCV);
        listcv1 = new ArrayList<>();
        imgProfile = findViewById(R.id.imgProfile);
        btnlichsu=findViewById(R.id.btnlichsu);
        mySQLite = new MySQLite(this, MySQLite.DATABASE_NAME, null, 1);
        mySQLiteNguoiDung = new MySQLiteNguoiDung(this, MySQLiteNguoiDung.DATABASE_NAME, null, 1);

        // Lấy thông tin người dùng từ Intent
        Intent intent = getIntent();
        int userId = intent.getIntExtra("user", -1);
        if (userId == -1) {
            Toast.makeText(this, "Không nhận được ID người dùng!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        NguoiDung nguoiDung = mySQLiteNguoiDung.loadNguoiDung(userId);
        if (nguoiDung == null) {
            Toast.makeText(this, "Không tìm thấy người dùng!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        idND = nguoiDung.getId();
        tvTenNguoiDung.setText(nguoiDung.getHoTen());
        if (nguoiDung.getHinhAnh() != null && nguoiDung.getHinhAnh().trim().length() > 0) {
            Glide.with(this).load(nguoiDung.getHinhAnh()).into(imgProfile);
        }

        // Tải danh sách công việc
        try {
            loadCV();
        } catch (ParseException e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi tải danh sách công việc!", Toast.LENGTH_SHORT).show();
        }

        // Sự kiện nút Profile
        imgProfile.setOnClickListener(v -> {
            Intent profileUser = new Intent(this, ProfileUserActivity.class);
            Bundle data = new Bundle();
            data.putSerializable("nguoi_dung", nguoiDung);
            profileUser.putExtras(data);
            ProfileLauncher.launch(profileUser);
        });

        // Sự kiện nút Thêm công việc
        fabThemCV.setOnClickListener(v -> {
            Intent intentThemCv = new Intent(this, ThemMoiCVActivity.class);
            intentThemCv.putExtra("idND", idND); // Truyền idND
            themmoicvlauncher.launch(intentThemCv);
        });

        // Xem chi tiết công việc
        lvcongviec.setOnItemClickListener((adapterView, view, i, l) -> {
            Intent xemchitietcv = new Intent(this, XemChiTietCVActivity.class);
            Bundle data = new Bundle();
            CongViec cv = congviecadapter.getListcv().get(i);
            data.putSerializable("cv_value", cv);
            xemchitietcv.putExtras(data);
            startActivity(xemchitietcv);
            Toast.makeText(this, listcv1.get(i).getTencv(), Toast.LENGTH_SHORT).show();
        });

        // Sự kiện nút Ghi chú
        btnGhiChu.setOnClickListener(v -> {
            Intent ghiChuIntent = new Intent(this, TrangGhiChuActivity.class);
            ghiChuIntent.putExtra("id", String.valueOf(idND));
            startActivity(ghiChuIntent);
        });
        // nút lich su cong viec
        btnlichsu.setOnClickListener(v -> {
            Intent intentCvht = new Intent(this, Lichsucv_Activity2.class);
            intentCvht.putExtra("idND", idND); // Truyền idND
            startActivity(intentCvht);
        });
    }

    // Tải danh sách công việc theo idND
    public void loadCV() throws ParseException {
        String sql = "SELECT * FROM congviec WHERE idND = " + idND; // Lọc theo idND
        listcv1 = mySQLite.docDuLieu(sql);
        if (listcv1 == null) {
            listcv1 = new ArrayList<>();
        }
        congviecadapter = new CongViecAdpater(this, R.layout.lv_congviec, listcv1);
        lvcongviec.setAdapter(congviecadapter);
    }

    // ActivityResultLauncher cho Profile
    private final ActivityResultLauncher<Intent> ProfileLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    String hoten = data.getStringExtra("hoten");
                    String linkAnh = data.getStringExtra("link_anh");
                    if (linkAnh != null && linkAnh.trim().length() > 0) {
                        Glide.with(this).load(linkAnh).into(imgProfile);
                    }
                    if (hoten != null) {
                        tvTenNguoiDung.setText(hoten);
                    }
                }
            });

    // ActivityResultLauncher để thêm công việc mới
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
        if (requestCode == 123 && resultCode == RESULT_OK) { // Sửa resultCode thành RESULT_OK
            try {
                loadCV(); // Làm mới danh sách
            } catch (ParseException e) {
                e.printStackTrace();
                Toast.makeText(this, "Lỗi làm mới danh sách!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onBackPressed() {
        // Chặn nút Back (bỏ comment nếu muốn cho phép)
        // super.onBackPressed();
    }
}