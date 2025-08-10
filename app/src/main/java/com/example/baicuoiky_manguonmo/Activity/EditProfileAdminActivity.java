package com.example.baicuoiky_manguonmo.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.baicuoiky_manguonmo.Database.MySQLiteNguoiDung;
import com.example.baicuoiky_manguonmo.Model.NguoiDung;
import com.example.baicuoiky_manguonmo.R;

public class EditProfileAdminActivity extends AppCompatActivity {
    EditText edtTenDangNhap, edtTenNguoiDung, edtEmail, edtMatKhau,edtAnhDaiDien;
    Button btnLuu;
    ImageView imgBack,imgAnhDaiDien;
    TextView tvVaiTro;
    MySQLiteNguoiDung mySQLiteNguoiDung;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_profile_admin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        imgBack = findViewById(R.id.imgBack);
        edtTenDangNhap = findViewById(R.id.edtTenDangNhap);
        edtTenNguoiDung = findViewById(R.id.edtTenNguoiDung);
        edtEmail = findViewById(R.id.edtEmail);
        edtMatKhau = findViewById(R.id.edtMatKhau);
        btnLuu = findViewById(R.id.btnLuu);
        tvVaiTro=findViewById(R.id.tvVaiTro);
        imgAnhDaiDien=findViewById(R.id.imgAnhDaiDien);
        edtAnhDaiDien=findViewById(R.id.edtAnhDaiDien);
        mySQLiteNguoiDung=new MySQLiteNguoiDung(getBaseContext(),MySQLiteNguoiDung.DATABASE_NAME,null,1);

        Intent intent=getIntent();

        Bundle data=intent.getExtras();
        NguoiDung nguoiDung= (NguoiDung) data.get("nguoi_dung");
        edtTenNguoiDung.setText(nguoiDung.getHoTen());
        edtEmail.setText(nguoiDung.getEmail());
        edtMatKhau.setText(nguoiDung.getMatKhau());
        edtTenDangNhap.setText(nguoiDung.getTenDN());
        tvVaiTro.setText("Quản trị viên");
        if (nguoiDung.getHinhAnh().trim().length()>0){
            Glide.with(getBaseContext()).load(nguoiDung.getHinhAnh()).into(imgAnhDaiDien);
        }
        edtAnhDaiDien.setText(nguoiDung.getHinhAnh());

        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        btnLuu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Lay du lieu moi tu EditText
                String tenDN = edtTenDangNhap.getText().toString();
                String hoTen = edtTenNguoiDung.getText().toString();
                String email = edtEmail.getText().toString();
                String matKhau = edtMatKhau.getText().toString();
                String hinhanh=edtAnhDaiDien.getText().toString();
                // Cap nhat du lieu vao CSDL
                String updateSQL = "UPDATE NGUOI_DUNG SET " +
                        "ten_dang_nhap = '" + tenDN + "', " +
                        "ho_ten = '" + hoTen + "', " +
                        "email = '" + email + "', " +
                        "mat_khau = '" + matKhau + "', " +
                        "hinh_anh= '"+hinhanh+"' "+
                        "WHERE id = '" + nguoiDung.getId() + "'";
                NguoiDung nd=new NguoiDung(nguoiDung.getId(),tenDN,matKhau,hoTen,email,hinhanh,1);
                mySQLiteNguoiDung.querySQL(updateSQL);
                Toast.makeText(getBaseContext(),"Cập nhật thành công",Toast.LENGTH_SHORT).show();
                Intent kq=new Intent();
                Bundle data=new Bundle();
                data.putSerializable("kq",nd);
                kq.putExtras(data);
                setResult(RESULT_OK,kq);
                finish();
            }
        });
    }
}