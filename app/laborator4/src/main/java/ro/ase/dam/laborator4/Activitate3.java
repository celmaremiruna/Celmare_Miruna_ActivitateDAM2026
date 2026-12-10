package ro.ase.dam.laborator4;

import android.content.Intent;
import android.os.Bundle;
import android.os.Parcelable;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.Room;

import java.util.ArrayList;
import java.util.List;

public class Activitate3 extends AppCompatActivity {

    //private List<Masina> listaMasini=new ArrayList<>();
    private List<Masina> listaDAO=new ArrayList<>();
    private int idModificat=0;
    private MasinaAdapter adapter=null;
    private Spinner spinnerFiltru;
    private static MasinaDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_activitate3);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        }
        );
        database= Room.databaseBuilder(this, MasinaDatabase.class,"MasinaDatabase").allowMainThreadQueries().build();
        listaDAO=database.getMasinaDAO().getAllMasini();
        ListView listView=findViewById(R.id.list_view);
        //listaMasini=(List<Masina>) getIntent().getSerializableExtra("lista");
        //adapter=new ArrayAdapter<>(this, android.R.layout.simple_list_item_1,listaMasini);
        //listView.setAdapter(adapter);
        adapter=new MasinaAdapter(listaDAO,getApplicationContext(),R.layout.special_layout);
        listView.setAdapter(adapter);

        spinnerFiltru=findViewById(R.id.spinnerFiltru);
        spinnerFiltru.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                incarcaLista();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });



        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intentModifica=new Intent(getApplicationContext(),ActivitateNoua.class);
                intentModifica.putExtra("masina", (Parcelable) listaDAO.get(position));
                idModificat=position;
                startActivityForResult(intentModifica,209);
                Toast.makeText(getApplicationContext(),listaDAO.get(position).toString(),Toast.LENGTH_SHORT).show();
            }
        });
        listView.setOnItemLongClickListener((parent, view, position, id)->{
            database.getMasinaDAO().deleteMasina(listaDAO.get(position));
            listaDAO.remove(position);
            adapter.notifyDataSetChanged();
            return true;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        incarcaLista();
    }

    private void incarcaLista(){
        List<Masina> rezultat;

        if(spinnerFiltru.getSelectedItemPosition()==0){
            rezultat=database.getMasinaDAO().getAllMasini();
        }else{
            String combustibil=spinnerFiltru.getSelectedItem().toString();
            rezultat=database.getMasinaDAO().getByCombustibil(combustibil);
        }

        listaDAO.clear();
        listaDAO.addAll(rezultat);
        adapter.notifyDataSetChanged();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(resultCode==RESULT_OK){
            if(requestCode==209){
                Masina modificata=data.getParcelableExtra("masina");
                modificata.id=listaDAO.get(idModificat).id;
                database.getMasinaDAO().updateMasina(modificata);
                incarcaLista();
            }
        }
    }
}