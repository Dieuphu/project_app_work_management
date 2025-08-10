package com.example.baicuoiky_manguonmo;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.baicuoiky_manguonmo.Activity.DangKyActivity;
import com.example.baicuoiky_manguonmo.Activity.QlcvUserActivity;
import com.example.baicuoiky_manguonmo.Activity.TrangQlOfAdminActivity;
import com.example.baicuoiky_manguonmo.Database.MySQLiteNguoiDung;
import com.example.baicuoiky_manguonmo.Model.NguoiDung;

public class MainActivity extends AppCompatActivity {
    EditText username_input, password_input;
    Button btnSignup;
    TextView tvDangKy;
    MySQLiteNguoiDung mySQLiteNguoiDung;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        username_input = findViewById(R.id.username_input);
        password_input = findViewById(R.id.password_input);
        btnSignup = findViewById(R.id.btnSignup);
        tvDangKy=findViewById(R.id.tvDangKy);
        mySQLiteNguoiDung = new MySQLiteNguoiDung(this, MySQLiteNguoiDung.DATABASE_NAME, null, 1);

        btnSignup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                /*String username = username_input.getText().toString().trim();
                String password = password_input.getText().toString().trim();
                if (username.equals("admin")){
                    Intent QuanLyOfAdminIntent=new Intent(getBaseContext(), TrangQlOfAdminActivity.class);
                    startActivity(QuanLyOfAdminIntent);
                }
                else {
                    Intent trangChuIntent=new Intent(getBaseContext(), QlcvUserActivity.class);
                    startActivity(trangChuIntent);
                }*/
                String username = username_input.getText().toString();
                String password = password_input.getText().toString();

                if (username.isEmpty() || password.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                } else {
                    // Kiểm tra thông tin đăng nhập trong cơ sở dữ liệu
                    NguoiDung nguoiDung = mySQLiteNguoiDung.kiemTraDangNhap(username, password);

                    if (nguoiDung != null) {
                        int role = nguoiDung.getVaiTro();
                        int userId = nguoiDung.getId();

                        if (role == 1) {
                            // Nếu là admin, chuyển hướng đến trang quản lý admin
                            Intent intentQuanLy = new Intent(MainActivity.this, TrangQlOfAdminActivity.class);
                            intentQuanLy.putExtra("admin", userId);
                            startActivity(intentQuanLy);
                        }if (role == 2) {
                            // Nếu là user, chuyển hướng đến trang quản lý công việc của user
                            Intent intentTrangChu = new Intent(MainActivity.this, QlcvUserActivity.class);
                            intentTrangChu.putExtra("user", userId);
                            startActivity(intentTrangChu);
                        }

                    } else {
                        Toast.makeText(MainActivity.this, "Tên đăng nhập hoặc mật khẩu không đúng!", Toast.LENGTH_SHORT).show();
                    }
                }

            }
        });
        tvDangKy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent DangKyIntent=new Intent(getBaseContext(), DangKyActivity.class);
                startActivity(DangKyIntent);
            }
        });
    }
}