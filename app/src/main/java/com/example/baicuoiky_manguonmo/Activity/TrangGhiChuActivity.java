package com.example.baicuoiky_manguonmo.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListView;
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

import com.example.baicuoiky_manguonmo.Adapter.GhiChuAdapter;
import com.example.baicuoiky_manguonmo.Adapter.NguoiDungAdapter;
import com.example.baicuoiky_manguonmo.Database.MySQLiteGhiChu;
import com.example.baicuoiky_manguonmo.Model.GhiChu;
import com.example.baicuoiky_manguonmo.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class TrangGhiChuActivity extends AppCompatActivity {
    FloatingActionButton fabThemGhiChu;
    ImageView imgQuayLai;
    ListView lvGhiChu;
    GhiChuAdapter ghiChuAdapter;
    ArrayList<GhiChu> listGhiChu;
    MySQLiteGhiChu mySQLiteGhiChu;
    int id;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_trang_ghi_chu);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        fabThemGhiChu=findViewById(R.id.fabThemGhiChu);
        imgQuayLai=findViewById(R.id.imgQuayLai);
        lvGhiChu=findViewById(R.id.lvGhiChu);
        listGhiChu=new ArrayList<>();
        mySQLiteGhiChu=new MySQLiteGhiChu(getBaseContext(),MySQLiteGhiChu.DATABASE_NAME,null,1);
        Intent intent=getIntent();
        String idnd=intent.getStringExtra("id");
        id=Integer.parseInt(idnd);
        // dữ liệu mẫu


        /*Date thoigian = new Date();
        GhiChu ghiChu=new GhiChu(1,1,"032025","Tôi muốn nghỉ làm ",new Date());
        System.out.println("Thời gian ghi chú: " + ghiChu.getThoigian());
        GhiChu ghiChu2=new GhiChu(1,1,"Hihhih","Tôi muốn nghỉ làm ",new Date());
        GhiChu ghiChu1=new GhiChu(2,2, "1 ngày vui ", "Thích đi chơi",null);
        listGhiChu.add(ghiChu);
        listGhiChu.add(ghiChu2);
        listGhiChu.add(ghiChu1);
        ghiChuAdapter=new GhiChuAdapter(TrangGhiChuActivity.this,R.layout.lv_ghichu,listGhiChu);

        lvGhiChu.setAdapter(ghiChuAdapter);
        ghiChuAdapter.notifyDataSetChanged();*/
        try {
            loadGhiChu();
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }


        lvGhiChu.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                Intent xemchitietGC= new Intent(getBaseContext(), XemVaSuaNoteActivity.class);
                Bundle data= new Bundle();
                GhiChu gc= listGhiChu.get(i);
                data.putSerializable("gc_value",gc);
                xemchitietGC.putExtras(data);
                XemVaSuaGhiChu.launch(xemchitietGC);

            }
        });

        fabThemGhiChu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent ThemghiChuIntent=new Intent(getBaseContext(),ThemGhiChuActivity.class);
                String idnd=id+"";
                ThemghiChuIntent.putExtra("id",idnd);
                XemVaSuaGhiChu.launch(ThemghiChuIntent);
            }
        });

        imgQuayLai.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

    }
    public void loadGhiChu() throws ParseException {
        Intent intent=getIntent();
        String idnd=intent.getStringExtra("id");
        id=Integer.parseInt(idnd);
        String sql = "SELECT * FROM GHI_CHU where idND="+id+";";
        listGhiChu = mySQLiteGhiChu.DocDuLieu(sql);

        // Khởi tạo adapter và gắn vào ListView
        ghiChuAdapter = new GhiChuAdapter(TrangGhiChuActivity.this, R.layout.lv_ghichu, listGhiChu);
        lvGhiChu.setAdapter(ghiChuAdapter);
    }

    ActivityResultLauncher XemVaSuaGhiChu= registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult o) {
                    if(o.getResultCode()== RESULT_OK){
                        try {
                            loadGhiChu();
                        } catch (ParseException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
            });
}