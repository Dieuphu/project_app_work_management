package com.example.baicuoiky_manguonmo.Activity;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.baicuoiky_manguonmo.Database.MySQLiteNguoiDung;
import com.example.baicuoiky_manguonmo.MainActivity;
import com.example.baicuoiky_manguonmo.Model.NguoiDung;
import com.example.baicuoiky_manguonmo.R;

public class ProfileUserActivity extends AppCompatActivity {
    ImageView imgQuayLai,imgAnhDaiDien;
    TextView tvTenNguoiDung,tvTenDangNhap,tvMatkhau,tvEmail;
    Button btnChinhSua,btnDangXuat,btnXoaTaiKhoan;
    MySQLiteNguoiDung mySQLiteNguoiDung;
    int id=0;
    private final ActivityResultLauncher<Intent> editProfileLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    // Cap nhat lai thong tin nguoi dung sau khi sua
                    Intent data = result.getData();
                    String tenDangNhapMoi = data.getStringExtra("tenDangNhap");
                    String hoTenMoi = data.getStringExtra("hoTen");
                    String emailMoi = data.getStringExtra("email");
                    String matKhauMoi = data.getStringExtra("matKhau");
                    String avt=data.getStringExtra("linkanh");

                    tvTenDangNhap.setText(tenDangNhapMoi);
                    tvTenNguoiDung.setText(hoTenMoi);
                    tvEmail.setText(emailMoi);
                    tvMatkhau.setText(matKhauMoi);
                    if (avt.trim().length()>0){
                        Glide.with(getBaseContext()).load(avt).into(imgAnhDaiDien);
                    }

                }
            }
    );
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile_user);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        imgQuayLai=findViewById(R.id.imgQuayLai);
        imgAnhDaiDien=findViewById(R.id.imgAnhDaiDien);
        tvTenNguoiDung=findViewById(R.id.tvTenNguoiDung);
        tvTenDangNhap=findViewById(R.id.tvTenDangNhap);
        tvMatkhau=findViewById(R.id.tvMatkhau);
        tvEmail=findViewById(R.id.tvEmail);
        btnChinhSua=findViewById(R.id.btnChinhSua);
        btnDangXuat=findViewById(R.id.btnDangXuat);
        btnXoaTaiKhoan=findViewById(R.id.btnXoaTaiKhoan);
        mySQLiteNguoiDung=new MySQLiteNguoiDung(getBaseContext(),MySQLiteNguoiDung.DATABASE_NAME,null,1);



        Intent intent=getIntent();
        Bundle data=intent.getExtras();
        NguoiDung nguoiDung= (NguoiDung) data.get("nguoi_dung");
        tvTenNguoiDung.setText(nguoiDung.getHoTen());
        tvEmail.setText(nguoiDung.getEmail());
        tvTenDangNhap.setText(nguoiDung.getTenDN());
        tvMatkhau.setText(nguoiDung.getMatKhau());
        if (nguoiDung.getHinhAnh().trim().length()>0){
            Glide.with(getBaseContext()).load(nguoiDung.getHinhAnh()).into(imgAnhDaiDien);
        }
        id=nguoiDung.getId();
        imgQuayLai.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent1=getIntent();
                intent1.putExtra("hoten",tvTenNguoiDung.getText());
                NguoiDung nguoiDung1=mySQLiteNguoiDung.loadNguoiDung(id);
                String linkAnh=nguoiDung1.getHinhAnh();
                intent1.putExtra("link_anh",linkAnh);
                setResult(RESULT_OK,intent1);
                finish();
            }
        });

        btnChinhSua.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intentEdit=new Intent(getBaseContext(), EditProfileUserActivity.class);
                Bundle data=new Bundle();
                data.putSerializable("nguoi_dung",nguoiDung);
                intentEdit.putExtras(data);
                editProfileLauncher.launch(intentEdit);
            }
        });
        btnDangXuat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent trangDNIntent=new Intent(getBaseContext(), MainActivity.class);
                startActivity(trangDNIntent);
                finish();
            }
        });
        // xóa tài khoản
        btnXoaTaiKhoan.setOnClickListener(view -> {
            new AlertDialog.Builder(ProfileUserActivity.this)
                    .setTitle("Xác nhận xóa tài khoản")
                    .setMessage("Bạn chắc chắn muốn xóa tài khoản?")
                    .setPositiveButton("Có", new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            // Xoa tai khoan
                            String tenDangNhap = tvTenDangNhap.getText().toString();
                            mySQLiteNguoiDung.querySQL("DELETE FROM NGUOI_DUNG WHERE id = '" + nguoiDung.getId() + "'");

                            // Chuyen ve trang dang nhap
                            Intent trangDNIntent = new Intent(ProfileUserActivity.this, MainActivity.class);
                            startActivity(trangDNIntent);
                            finish();
                        }
                    })
                    .setNegativeButton("Không", null)
                    .show();
        });

    }
}