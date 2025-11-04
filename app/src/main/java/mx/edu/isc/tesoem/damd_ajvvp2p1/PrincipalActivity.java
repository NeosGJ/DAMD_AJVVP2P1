package mx.edu.isc.tesoem.damd_ajvvp2p1;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

import Conversiones.Json_Clase;
import DAO.ConexionDAO;
import DTO.DatosDTO;

public class PrincipalActivity extends AppCompatActivity {


    List<String> infoDatos = new ArrayList<>();
    List<String> datosgv = new ArrayList<>();
    EditText txtnombre, txtcorreo, txtedad, txtid;
    GridView gvdatos;
    Button btnNuevo, btnEditar, btnEliminar;
    ArrayAdapter<String> adaptador;
    private int posicionSeleccionada = -1;
    private ActivityResultLauncher<Intent> activityResultLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_principal);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        txtnombre = findViewById(R.id.txtnombre);
        txtcorreo = findViewById(R.id.txtcorreo);
        txtedad = findViewById(R.id.txtedad);
        txtid = findViewById(R.id.txtid);
        gvdatos = findViewById(R.id.gvdatos);
        btnNuevo = findViewById(R.id.btnNuevo);
        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);

        activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Toast.makeText(this, "Operación exitosa. Actualizando...", Toast.LENGTH_SHORT).show();
                        cargarDatosEnGridView();
                        limpiarCampos();
                    } else {
                        Toast.makeText(this, "Operación cancelada.", Toast.LENGTH_SHORT).show();
                    }
                });

        adaptador = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, datosgv);
        gvdatos.setAdapter(adaptador);
        gvdatos.setOnItemClickListener((parent, view, position, id) -> {
            posicionSeleccionada = position;
            int rowIndex = position / 4;
            int dataStartIndex = rowIndex * 4;

            if (dataStartIndex + 3 < datosgv.size()) {
                txtid.setText(datosgv.get(dataStartIndex));
                txtnombre.setText(datosgv.get(dataStartIndex + 1));
                txtedad.setText(datosgv.get(dataStartIndex + 2));
                txtcorreo.setText(datosgv.get(dataStartIndex + 3));
            }
        });

        cargarDatosEnGridView();

        btnNuevo.setOnClickListener(this::btnNuevo);
        btnEditar.setOnClickListener(this::btnEditar);
        btnEliminar.setOnClickListener(this::btnEliminar);
    }

    private void cargarDatosEnGridView() {
        infoDatos.clear();
        datosgv.clear();

        ConexionDAO conexionDAO = new ConexionDAO(this);
        conexionDAO.open();
        DatosDTO datos;
        Json_Clase conversion = new Json_Clase();

        if (conexionDAO.LeerTodos()) {
            infoDatos = conexionDAO.RegresaLista();
            if (!infoDatos.isEmpty()) {
                gvdatos.setNumColumns(4);

                for (String sdatos : infoDatos) {
                    datos = conversion.toClase(sdatos);
                    datosgv.add(String.valueOf(datos.getId()));
                    datosgv.add(datos.getNombre());
                    datosgv.add(datos.getEdad());
                    datosgv.add(datos.getCorreo());
                }
            } else {
                gvdatos.setNumColumns(1);
                datosgv.add("No hay registros.");
            }
            conexionDAO.close();
        }
        adaptador.notifyDataSetChanged();
    }

    private void limpiarCampos() {
        txtid.setText("");
        txtnombre.setText("");
        txtedad.setText("");
        txtcorreo.setText("");
        posicionSeleccionada = -1;
    }

    public void btnNuevo(View v) {
        Intent intent = new Intent(this, NuevoRegistroActivity.class);
        activityResultLauncher.launch(intent);
    }
    public void btnEditar(View v) {
        if (posicionSeleccionada == -1) {
            Toast.makeText(this, "Seleccione un registro para editar", Toast.LENGTH_SHORT).show();
            return;
        }
        int rowIndex = posicionSeleccionada / 4;
        int dataStartIndex = rowIndex * 4;

        if (dataStartIndex + 3 >= datosgv.size()) {
            Toast.makeText(this, "Error al seleccionar el registro", Toast.LENGTH_SHORT).show();
            limpiarCampos();
            return;
        }

        int id = Integer.parseInt(datosgv.get(dataStartIndex));
        String nombre = datosgv.get(dataStartIndex + 1);
        String edad = datosgv.get(dataStartIndex + 2);
        String correo = datosgv.get(dataStartIndex + 3);

        Intent intent = new Intent(this, ActualizarRegistroActivity.class);
        intent.putExtra("id", id);
        intent.putExtra("nombre", nombre);
        intent.putExtra("edad", edad);
        intent.putExtra("correo", correo);
        activityResultLauncher.launch(intent);
    }

    public void btnEliminar(View v) {
        if (posicionSeleccionada == -1) {
            Toast.makeText(this, "Seleccione un registro para eliminar", Toast.LENGTH_SHORT).show();
            return;
        }
        int dataStartIndex = (posicionSeleccionada / 4) * 4;
        final String idParaEliminar = datosgv.get(dataStartIndex);

        new AlertDialog.Builder(this)
                .setTitle("Confirmar eliminación")
                .setMessage("¿Estás seguro de que deseas eliminar este registro?")
                .setPositiveButton("Sí, eliminar", (dialog, which) -> {

                    ConexionDAO conexionDAO = new ConexionDAO(PrincipalActivity.this);
                    try {
                        conexionDAO.open();
                        boolean exito = conexionDAO.Elimina(new String[]{idParaEliminar});
                        conexionDAO.close();

                        if (exito) {
                            Toast.makeText(PrincipalActivity.this, "Registro eliminado", Toast.LENGTH_SHORT).show();
                            cargarDatosEnGridView();
                            limpiarCampos();
                        } else {
                            Toast.makeText(PrincipalActivity.this, "Error al eliminar el registro", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(PrincipalActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        conexionDAO.close();
                    }

                    Toast.makeText(PrincipalActivity.this, "Registro eliminado", Toast.LENGTH_SHORT).show();
                    posicionSeleccionada = -1;
                })
                .setNegativeButton("No", (dialog, which) -> limpiarCampos())
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }
}