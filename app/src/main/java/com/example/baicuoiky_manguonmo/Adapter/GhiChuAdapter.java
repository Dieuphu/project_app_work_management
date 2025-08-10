package com.example.baicuoiky_manguonmo.Adapter;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.example.baicuoiky_manguonmo.Activity.TrangGhiChuActivity;
import com.example.baicuoiky_manguonmo.Database.MySQLiteGhiChu;
import com.example.baicuoiky_manguonmo.MainActivity;
import com.example.baicuoiky_manguonmo.Model.GhiChu;
import com.example.baicuoiky_manguonmo.Model.NguoiDung;
import com.example.baicuoiky_manguonmo.R;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class GhiChuAdapter extends ArrayAdapter {
    Activity context;
    int resource;
    ArrayList<GhiChu> listGhiChu;
    public GhiChuAdapter(Activity context,int resource,ArrayList<GhiChu> listGhiChu){
        super(context,resource);
        this.context=context;
        this.resource=resource;
        this.listGhiChu=listGhiChu;
    }

    @Override
    public int getCount() {
        return listGhiChu.size();
    }
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        LayoutInflater layoutInflater = LayoutInflater.from(context);
        View customView = layoutInflater.inflate(resource, null);

        TextView tvTieuDe = customView.findViewById(R.id.tvTieuDe);
        ImageView imgXoaGhiChu=customView.findViewById(R.id.imgXoaGhiChu);
        TextView tvThoiGian=customView.findViewById(R.id.tvThoiGian);

        GhiChu ghiChu=listGhiChu.get(position);
        tvTieuDe.setText(ghiChu.getTieuDe());

        // Kiểm tra nếu thời gian không bị null thì mới format
        if (ghiChu.getThoigian() != null) {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            String tg = dateFormat.format(ghiChu.getThoigian());
            tvThoiGian.setText(tg);
        } else {
            tvThoiGian.setText("Không có thời gian");
        }

        imgXoaGhiChu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder buider = new AlertDialog.Builder(context);
                buider.setTitle("Xoá ghi chú ");
                buider.setMessage("Bạn thực sự muốn xóa ghi chú");
                buider.setPositiveButton("có", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        try{
                            String query ="DELETE FROM GHI_CHU WHERE id ='"+ghiChu.getId()+"'";
                            MySQLiteGhiChu mySQLiteGhiChu= new MySQLiteGhiChu(context,MySQLiteGhiChu.DATABASE_NAME,null,1);
                            mySQLiteGhiChu.querySQL(query);
                            ((TrangGhiChuActivity)context).loadGhiChu();
                            dialogInterface.dismiss();
                        }catch (Exception e){
                            Log.d("Lỗi delete csdl",e.toString());
                            Toast.makeText(context, "Lỗi DELETE CSDL", Toast.LENGTH_SHORT).show();
                        }

                    }
                });
                buider.setNegativeButton("Không", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        dialogInterface.cancel();
                    }
                });
                buider.create().show();
            }
        });

        return customView;
    }
}
