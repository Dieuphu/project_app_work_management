package com.example.baicuoiky_manguonmo.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.baicuoiky_manguonmo.Database.MySQLiteGhiChu;
import com.example.baicuoiky_manguonmo.R;

public class ThemGhiChuActivity extends AppCompatActivity {
    ImageView imgQuayLai;
    TextView tvSave,tvTieuDe,tvNoiDungGhiChu;
    MySQLiteGhiChu mySQLiteGhiChu;
    int id;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_them_ghi_chu);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        tvNoiDungGhiChu=findViewById(R.id.tvNoiDungGhiChu);
        imgQuayLai=findViewById(R.id.imgQuayLai);
        tvSave=findViewById(R.id.tvSave);
        tvTieuDe=findViewById(R.id.tvTieuDe);
        mySQLiteGhiChu=new MySQLiteGhiChu(getBaseContext(),MySQLiteGhiChu.DATABASE_NAME,null,1);

        Intent intent=getIntent();
        String idnd=intent.getStringExtra("id");
        id=Integer.parseInt(idnd);

        tvSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    String tieude=tvTieuDe.getText().toString();
                    String noidung=tvNoiDungGhiChu.getText().toString();
                    String sql = "INSERT INTO GHI_CHU (idND, tieu_de, noi_dung, thoi_han) " +
                            "VALUES ('" + id + "', '" + tieude + "', '" + noidung + "', date('now'));" ;
                    mySQLiteGhiChu.querySQL(sql);
                    setResult(RESULT_OK);
                    finish();
                }catch (Exception e){
                    Log.d("Lỗi delete csdl",e.toString());
                    Toast.makeText(getBaseContext(), "Lỗi DELETE CSDL", Toast.LENGTH_SHORT).show();
                }
            }
        });


        imgQuayLai.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

    }
}