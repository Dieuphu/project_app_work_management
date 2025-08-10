package com.example.baicuoiky_manguonmo.Activity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.baicuoiky_manguonmo.Database.MySQLiteNguoiDung;
import com.example.baicuoiky_manguonmo.R;

public class DangKyActivity extends AppCompatActivity {
    EditText edtTenDangNhap,edtMatKhau,edtMatKhauhai,edtHoten,edtEmail,edtAnhDaiDien;
    Button btnDangKy;
    ImageView imgBack,imgAnhDaiDien;
    MySQLiteNguoiDung mySQLiteNguoiDung;
    String sql="";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dang_ky);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        edtTenDangNhap=findViewById(R.id.edtTenDangNhap);
        edtMatKhau=findViewById(R.id.edtMatKhau);
        edtMatKhauhai=findViewById(R.id.edtMatKhauhai);
        edtHoten=findViewById(R.id.edtHoten);
        edtEmail=findViewById(R.id.edtEmail);
        btnDangKy=findViewById(R.id.btnDangKy);
        edtAnhDaiDien=findViewById(R.id.edtAnhDaiDien);
        imgBack=findViewById(R.id.imgBack);
        imgAnhDaiDien=findViewById(R.id.imgAnhDaiDien);
        mySQLiteNguoiDung=new MySQLiteNguoiDung(getBaseContext(),MySQLiteNguoiDung.DATABASE_NAME,null,1);

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        btnDangKy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    String tenDN=edtTenDangNhap.getText().toString();
                    String matkhau1=edtMatKhau.getText().toString();
                    String matkhau2=edtMatKhauhai.getText().toString();
                    String hoten=edtHoten.getText().toString();
                    String email=edtEmail.getText().toString();
                    String anhDaiDien=edtAnhDaiDien.getText().toString();

                    if (tenDN.equals("")||matkhau1.equals("")||matkhau2.equals("")||hoten.equals("")||email.equals("")){
                        Toast.makeText(DangKyActivity.this,"Vui lòng nhập đủ thông tin",Toast.LENGTH_SHORT).show();
                    }
                    else {
                        /*if (matkhau1.equals(matkhau2)){
                            sql="INSERT INTO NGUOI_DUNG (ten_dang_nhap,mat_khau,ho_ten,email,vai_tro)"+
                                    "VALUES ('"+tenDN+"', '"+matkhau1+"', '"+hoten+"', '"+email+"','', 2);";
                            mySQLiteNguoiDung.querySQL(sql);
                            Toast.makeText(DangKyActivity.this,"Đăng ký thành công",Toast.LENGTH_SHORT).show();
                            finish();
                        }*/
                        if (kiemTraMatKhauManh(matkhau1)){
                            if (matkhau1.equals(matkhau2)){
                                sql="INSERT INTO NGUOI_DUNG (ten_dang_nhap,mat_khau,ho_ten,email,hinh_anh,vai_tro)"+
                                        "VALUES ('"+tenDN+"', '"+matkhau1+"', '"+hoten+"', '"+email+"', '"+anhDaiDien+"', 2);";
                                mySQLiteNguoiDung.querySQL(sql);
                                Toast.makeText(DangKyActivity.this,"Đăng ký thành công",Toast.LENGTH_SHORT).show();
                                finish();
                            }
                            else {
                                Toast.makeText(DangKyActivity.this,"Mật khẩu bạn nhập không trùng nhau",Toast.LENGTH_SHORT).show();
                            }
                        }
                        else {
                            Toast.makeText(DangKyActivity.this,"Mật khẩu bạn nhập không đủ mạnh",Toast.LENGTH_SHORT).show();
                        }
                    }

                }catch (Exception e){
                    Log.d("Lỗi insert CSDL", e.toString());
                    Toast.makeText(DangKyActivity.this,"Lỗi insert csdl",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
    public static boolean kiemTraMatKhauManh(String password) {
        if (password.length() < 8) {
            return false; // Mật khẩu phải có ít nhất 8 ký tự
        }

        boolean coChuHoa = false;
        boolean coChuThuong = false;
        boolean coSo = false;
        boolean coKyTuDacBiet = false;

        // Danh sách các ký tự đặc biệt cho phép
        String kyTuDacBiet = "@#$%^&+=!";

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                coChuHoa = true;
            } else if (Character.isLowerCase(c)) {
                coChuThuong = true;
            } else if (Character.isDigit(c)) {
                coSo = true;
            } else if (kyTuDacBiet.contains(String.valueOf(c))) {
                coKyTuDacBiet = true;
            }
        }

        // Kiểm tra xem mật khẩu có đủ điều kiện hay không
        if (coChuHoa && coChuThuong && coSo && coKyTuDacBiet) {
            return true; // Mật khẩu mạnh
        } else {
            return false; // Mật khẩu yếu Bigbangvip@2006
        }
    }
}