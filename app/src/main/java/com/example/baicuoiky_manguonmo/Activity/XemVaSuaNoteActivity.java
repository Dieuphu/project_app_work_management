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
import com.example.baicuoiky_manguonmo.Model.GhiChu;
import com.example.baicuoiky_manguonmo.R;

public class XemVaSuaNoteActivity extends AppCompatActivity {
    ImageView imgQuayLai;
    TextView tvTieuDe,tvNoiDungGhiChu,tvSave;
    MySQLiteGhiChu mySQLiteGhiChu;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_xem_va_sua_note);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        imgQuayLai=findViewById(R.id.imgQuayLai);
        tvTieuDe=findViewById(R.id.tvTieuDe);
        tvNoiDungGhiChu=findViewById(R.id.tvNoiDungGhiChu);
        tvSave=findViewById(R.id.tvSave);
        mySQLiteGhiChu=new MySQLiteGhiChu(getBaseContext(),MySQLiteGhiChu.DATABASE_NAME,null,1);
        Intent intent=getIntent();
        Bundle data = intent.getExtras();
        GhiChu gc = (GhiChu) data.get("gc_value");
        int id=gc.getId();

        tvTieuDe.setText(gc.getTieuDe());
        tvNoiDungGhiChu.setText(gc.getNoiDung());

        tvSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    String tieude=tvTieuDe.getText().toString();
                    String noidung=tvNoiDungGhiChu.getText().toString();
                    String sql="UPDATE GHI_CHU " +  // Sửa ở đây
                            "SET tieu_de='" + tieude + "', " +
                            "noi_dung='" + noidung + "', " +
                            "thoi_han= date('now')"+
                            "WHERE id ='" + id + "';";
                    mySQLiteGhiChu.querySQL(sql);
                    setResult(RESULT_OK);
                    finish();
                }catch (Exception e){
                    Log.d("Lỗi update csdl",e.toString());
                    Toast.makeText(XemVaSuaNoteActivity.this, "Lỗi UpDate csdl", Toast.LENGTH_SHORT).show();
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