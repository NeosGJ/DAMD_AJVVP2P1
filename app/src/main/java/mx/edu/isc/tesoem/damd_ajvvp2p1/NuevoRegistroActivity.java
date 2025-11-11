package mx.edu.isc.tesoem.damd_ajvvp2p1;

import android.app.Activity;
import android.content.ContentValues;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import DAO.ConexionDAO;
import DAO.DatosHelper;

public class NuevoRegistroActivity extends AppCompatActivity {

    EditText etNombre;
    EditText etEdad;
    EditText etCorreo;
    EditText etTelefono;
    Button btnGrabar;
    Button btnCancelar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_nuevo_registro);

        etNombre = findViewById(R.id.etNombreNuevo);
        etEdad = findViewById(R.id.etEdadNuevo);
        etCorreo = findViewById(R.id.etCorreoNuevo);
        etTelefono = findViewById(R.id.etTelefonoNuevo);
        btnGrabar = findViewById(R.id.btnGrabar);
        btnCancelar = findViewById(R.id.btnCancelarNuevo);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnCancelar.setOnClickListener(v -> {
            setResult(Activity.RESULT_CANCELED);
            finish();
        });

        btnGrabar.setOnClickListener(v -> {
            grabarNuevoRegistro();
        });
    }

    private void grabarNuevoRegistro() {
        String nombre = etNombre.getText().toString();
        String edad = etEdad.getText().toString();
        String correo = etCorreo.getText().toString();
        String telefono = etTelefono.getText().toString();

        if (nombre.isEmpty() || edad.isEmpty() || correo.isEmpty() || telefono.isEmpty()) {
            Toast.makeText(this, "Debe completar todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }
        ConexionDAO conexionDAO = new ConexionDAO(this);

        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put(DatosHelper.TABLA.NOMBRE, nombre);
            contentValues.put(DatosHelper.TABLA.EDAD, edad);
            contentValues.put(DatosHelper.TABLA.CORREO, correo);
            contentValues.put(DatosHelper.TABLA.TELEFONO, telefono);

            conexionDAO.open();
            boolean exito = conexionDAO.Inserta(contentValues);
            conexionDAO.close();

            if (exito) {
                Toast.makeText(this, "Registro guardado exitosamente", Toast.LENGTH_SHORT).show();
                setResult(Activity.RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Error al guardar el registro", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "Error en la base de datos: " + e.getMessage(), Toast.LENGTH_LONG).show();
            if (conexionDAO != null) {
                conexionDAO.close();
            }
        }
    }

}