package com.example.baicuoiky_manguonmo.Activity;

import android.content.Intent;
import android.os.Bundle;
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

import com.bumptech.glide.Glide;
import com.example.baicuoiky_manguonmo.Database.MySQLiteNguoiDung;
import com.example.baicuoiky_manguonmo.Model.NguoiDung;
import com.example.baicuoiky_manguonmo.R;

public class EditProfileUserActivity extends AppCompatActivity {
    EditText edtTenDangNhap, edtTenNguoiDung, edtEmail, edtMatKhau,edtAnhDaiDien;
    Button btnLuu;
    ImageView imgBack,imgAnhDaiDien;
    MySQLiteNguoiDung mySQLiteNguoiDung;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_profile_user);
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
        edtAnhDaiDien.setText(nguoiDung.getHinhAnh());
        if (nguoiDung.getHinhAnh().trim().length()>0){
            Glide.with(getBaseContext()).load(nguoiDung.getHinhAnh()).into(imgAnhDaiDien);
        }

        btnLuu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Lay du lieu moi tu EditText
                String tenDangNhapMoi = edtTenDangNhap.getText().toString();
                String hoTenMoi = edtTenNguoiDung.getText().toString();
                String emailMoi = edtEmail.getText().toString();
                String matKhauMoi = edtMatKhau.getText().toString();
                String avt=edtAnhDaiDien.getText().toString();

                // Cap nhat du lieu vao CSDL
                String updateSQL = "UPDATE NGUOI_DUNG SET " +
                        "ten_dang_nhap = '" + tenDangNhapMoi + "', " +
                        "ho_ten = '" + hoTenMoi + "', " +
                        "email = '" + emailMoi + "', " +
                        "mat_khau = '" + matKhauMoi + "', " +
                        "hinh_anh = '" +avt+"'"+
                        "WHERE id = '" + nguoiDung.getId() + "'";
                NguoiDung nd=new NguoiDung(nguoiDung.getId(),tenDangNhapMoi,matKhauMoi,hoTenMoi,emailMoi,"",2);
                mySQLiteNguoiDung.querySQL(updateSQL);
                // Thong bao cap nhat thanh cong
                Toast.makeText(EditProfileUserActivity.this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                // Tra ve du lieu moi
                Intent resultIntent = new Intent();
                resultIntent.putExtra("tenDangNhap", tenDangNhapMoi);
                resultIntent.putExtra("hoTen", hoTenMoi);
                resultIntent.putExtra("email", emailMoi);
                resultIntent.putExtra("matKhau", matKhauMoi);
                resultIntent.putExtra("linkanh",avt);
                setResult(RESULT_OK,resultIntent);
                finish();
            }
        });
        imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}