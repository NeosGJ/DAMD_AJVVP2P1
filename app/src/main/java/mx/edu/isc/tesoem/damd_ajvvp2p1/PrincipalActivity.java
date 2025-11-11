package mx.edu.isc.tesoem.damd_ajvvp2p1;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import Conversiones.Json_Clase;
import DAO.ConexionDAO;
import DTO.DatosDTO;

public class PrincipalActivity extends AppCompatActivity {


    List<String> infoDatos = new ArrayList<>();
    List<DatosDTO> listaDeDatos = new ArrayList<>();
    EditText txtnombre, txtcorreo, txtedad, txtid, txttelefono;

    RecyclerView rvDatos;
    DatosAdapter adaptador;

    Button btnNuevo, btnEditar, btnEliminar;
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
        txttelefono = findViewById(R.id.txttelefono);
        rvDatos = findViewById(R.id.rvDatos);
        btnNuevo = findViewById(R.id.btnNuevo);
        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);

        txtid.setFocusable(false);
        txtnombre.setFocusable(false);
        txtedad.setFocusable(false);
        txtcorreo.setFocusable(false);
        txttelefono.setFocusable(false);

        rvDatos.setLayoutManager(new LinearLayoutManager(this)); // AÑADIDO

        activityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        Toast.makeText(this, "Operación exitosa. Actualizando...", Toast.LENGTH_SHORT).show();
                        cargarDatos(); // MODIFICADO
                        limpiarCampos();
                    } else {
                        Toast.makeText(this, "Operación cancelada.", Toast.LENGTH_SHORT).show();
                    }
                });


        cargarDatos();

        btnNuevo.setOnClickListener(this::btnNuevo);
        btnEditar.setOnClickListener(this::btnEditar);
        btnEliminar.setOnClickListener(this::btnEliminar);
    }

    private void cargarDatos() {
        infoDatos.clear();
        listaDeDatos.clear();

        ConexionDAO conexionDAO = new ConexionDAO(this);
        conexionDAO.open();
        DatosDTO datos;
        Json_Clase conversion = new Json_Clase();

        if (conexionDAO.LeerTodos()) {
            infoDatos = conexionDAO.RegresaLista();
            if (!infoDatos.isEmpty()) {

                for (String sdatos : infoDatos) {
                    datos = conversion.toClase(sdatos);
                    listaDeDatos.add(datos); // Añadimos el objeto DTO
                }
            } else {
                Toast.makeText(this, "No hay registros", Toast.LENGTH_SHORT).show();
            }
            conexionDAO.close();
        }

        // Configuramos el nuevo adaptador
        adaptador = new DatosAdapter(listaDeDatos, new DatosAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                posicionSeleccionada = position;
                DatosDTO datoSeleccionado = listaDeDatos.get(position);

                txtid.setText(String.valueOf(datoSeleccionado.getId()));
                txtnombre.setText(datoSeleccionado.getNombre());
                txtedad.setText(datoSeleccionado.getEdad());
                txtcorreo.setText(datoSeleccionado.getCorreo());
                txttelefono.setText(datoSeleccionado.getTelefono());
            }
        });
        rvDatos.setAdapter(adaptador);
    }

    private void limpiarCampos() {
        txtid.setText("");
        txtnombre.setText("");
        txtedad.setText("");
        txtcorreo.setText("");
        txttelefono.setText(""); // AÑADIDO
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

        DatosDTO datoParaEditar = listaDeDatos.get(posicionSeleccionada);

        Intent intent = new Intent(this, ActualizarRegistroActivity.class);
        intent.putExtra("id", datoParaEditar.getId());
        intent.putExtra("nombre", datoParaEditar.getNombre());
        intent.putExtra("edad", datoParaEditar.getEdad());
        intent.putExtra("correo", datoParaEditar.getCorreo());
        intent.putExtra("telefono", datoParaEditar.getTelefono()); // AÑADIDO
        activityResultLauncher.launch(intent);
    }

    public void btnEliminar(View v) {
        if (posicionSeleccionada == -1) {
            Toast.makeText(this, "Seleccione un registro para eliminar", Toast.LENGTH_SHORT).show();
            return;
        }

        final int idParaEliminar = listaDeDatos.get(posicionSeleccionada).getId();

        new AlertDialog.Builder(this)
                .setTitle("Confirmar eliminación")
                .setMessage("¿Estás seguro de que deseas eliminar este registro?")
                .setPositiveButton("Sí, eliminar", (dialog, which) -> {

                    ConexionDAO conexionDAO = new ConexionDAO(PrincipalActivity.this);
                    try {
                        conexionDAO.open();
                        boolean exito = conexionDAO.Elimina(new String[]{String.valueOf(idParaEliminar)});
                        conexionDAO.close();

                        if (exito) {
                            Toast.makeText(PrincipalActivity.this, "Registro eliminado", Toast.LENGTH_SHORT).show();
                            cargarDatos(); // MODIFICADO
                            limpiarCampos();
                        } else {
                            Toast.makeText(PrincipalActivity.this, "Error al eliminar el registro", Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(PrincipalActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        if(conexionDAO != null) {
                            conexionDAO.close();
                        }
                    }
                    posicionSeleccionada = -1;
                })
                .setNegativeButton("No", (dialog, which) -> limpiarCampos())
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
    }
}