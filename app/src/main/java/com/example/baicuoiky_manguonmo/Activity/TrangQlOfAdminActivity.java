package com.example.baicuoiky_manguonmo.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.baicuoiky_manguonmo.Database.MySQLiteNguoiDung;
import com.example.baicuoiky_manguonmo.Model.NguoiDung;
import com.example.baicuoiky_manguonmo.R;

public class TrangQlOfAdminActivity extends AppCompatActivity {
    private TextView tvTenAdmin;
    private ImageView imgQuanLyCV, imgQuanLyUser,imglichsu;
    private Button btnTrangProfileAdmin;
    private MySQLiteNguoiDung mySQLiteNguoiDung;
    private int idND = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_trang_ql_of_admin);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Ánh xạ giao diện
        tvTenAdmin = findViewById(R.id.tvTenAdmin);
        imgQuanLyCV = findViewById(R.id.imgQuanLyCV);
        imgQuanLyUser = findViewById(R.id.imgQuanLyUser);
        imglichsu=findViewById(R.id.imglichsu);
        btnTrangProfileAdmin = findViewById(R.id.btnTrangProfileAdmin);

        // Khởi tạo database
        mySQLiteNguoiDung = new MySQLiteNguoiDung(this, MySQLiteNguoiDung.DATABASE_NAME, null, 1);

        // Lấy idND từ Intent và tải thông tin người dùng
        Intent intent = getIntent();
        idND = intent.getIntExtra("admin", -1); // Sửa để lấy idND trực tiếp từ Intent với key "admin"
        Log.d("TrangQlOfAdmin", "onCreate - Received idND from Intent: " + idND);
        loadAdminInfo(idND);

        // Sự kiện nhấn nút quản lý công việc
        imgQuanLyCV.setOnClickListener(v -> {
            Log.d("TrangQlOfAdmin", "imgQuanLyCV clicked - idND: " + idND);
            if (idND != -1) {
                Intent cvOfAdmin = new Intent(TrangQlOfAdminActivity.this, QlcvAdminActivity.class);
                cvOfAdmin.putExtra("idND", idND); // Truyền idND chính xác sang QlcvAdminActivity
                startActivity(cvOfAdmin);
                Log.d("TrangQlOfAdmin", "Started QlcvAdminActivity with idND: " + idND);
            } else {
                Toast.makeText(TrangQlOfAdminActivity.this,
                        "Không thể mở trang quản lý công việc: ID admin không hợp lệ!",
                        Toast.LENGTH_SHORT).show();
                Log.w("TrangQlOfAdmin", "Invalid idND: " + idND);
            }
        });
        // sự kiến nấn lich su
        imglichsu.setOnClickListener(v -> {
            Log.d("TrangQlOfAdmin", "imglichsu clicked - idND: " + idND);
            if (idND != -1) {
                Intent cvOfAdmin = new Intent(TrangQlOfAdminActivity.this, Lichsucv_Activity2.class);
                cvOfAdmin.putExtra("idND", idND); // Truyền idND chính xác sang QlcvAdminActivity
                startActivity(cvOfAdmin);
                Log.d("TrangQlOfAdmin", "Started QlcvAdminActivity with idND: " + idND);
            } else {
                Toast.makeText(TrangQlOfAdminActivity.this,
                        "Không thể mở trang quản lý công việc: ID admin không hợp lệ!",
                        Toast.LENGTH_SHORT).show();
                Log.w("TrangQlOfAdmin", "Invalid idND: " + idND);
            }
        });

        imgQuanLyUser.setOnClickListener(v -> {
            Intent quanLyUser = new Intent(TrangQlOfAdminActivity.this, QL_NguoiDungActivity.class);
            startActivity(quanLyUser);
        });

        btnTrangProfileAdmin.setOnClickListener(v -> {
            if (idND != -1) {
                NguoiDung nguoiDung = mySQLiteNguoiDung.loadNguoiDung(idND);
                if (nguoiDung != null) {
                    Intent profileAdmin = new Intent(TrangQlOfAdminActivity.this, ProfileAdminActivity.class);
                    Bundle data = new Bundle();
                    data.putSerializable("admin", nguoiDung);
                    profileAdmin.putExtras(data);
                    ProfileLauncher.launch(profileAdmin);
                } else {
                    Toast.makeText(TrangQlOfAdminActivity.this,
                            "Không tải được thông tin profile!",
                            Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(TrangQlOfAdminActivity.this,
                        "ID admin không hợp lệ!",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadAdminInfo(int userId) {
        try {
            if (userId != -1) {
                NguoiDung nguoiDung = mySQLiteNguoiDung.loadNguoiDung(userId);
                if (nguoiDung != null) {
                    idND = nguoiDung.getId();
                    tvTenAdmin.setText(nguoiDung.getHoTen());
                    Log.d("TrangQlOfAdmin", "Admin info loaded - idND: " + idND + ", HoTen: " + nguoiDung.getHoTen());
                } else {
                    Toast.makeText(this, "Không tìm thấy thông tin admin với ID: " + userId, Toast.LENGTH_SHORT).show();
                    tvTenAdmin.setText("Admin");
                    idND = -1;
                    Log.w("TrangQlOfAdmin", "User not found for userId: " + userId);
                }
            } else {
                Toast.makeText(this, "Không nhận được ID admin hợp lệ từ Intent!", Toast.LENGTH_SHORT).show();
                tvTenAdmin.setText("Admin");
                idND = -1;
                Log.w("TrangQlOfAdmin", "Invalid userId received: " + userId);
            }
        } catch (Exception e) {
            Log.e("TrangQlOfAdmin", "Error in loadAdminInfo: " + e.getMessage(), e);
            Toast.makeText(this, "Lỗi tải thông tin admin: " + e.getMessage(), Toast.LENGTH_LONG).show();
            tvTenAdmin.setText("Admin");
            idND = -1;
        }
    }

    private final ActivityResultLauncher<Intent> ProfileLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    String hoTen = data.getStringExtra("hoten");
                    if (hoTen != null && !hoTen.isEmpty()) {
                        tvTenAdmin.setText(hoTen);
                        Log.d("TrangQlOfAdmin", "Profile updated - New HoTen: " + hoTen);
                    }
                }
            }
    );

    @Override
    public void onBackPressed() {
        Log.d("TrangQlOfAdmin", "Back button pressed - Blocked");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d("TrangQlOfAdmin", "Activity destroyed");
    }
}