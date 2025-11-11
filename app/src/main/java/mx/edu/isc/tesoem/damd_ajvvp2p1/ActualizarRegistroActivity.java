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

public class ActualizarRegistroActivity extends AppCompatActivity {

    EditText etNombreActualizar, etEdadActualizar, etCorreoActualizar, etTelefonoActualizar;
    Button btnActualizar, btnCancelarActualizar;
    private int idRegistro = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_actualizar_registro);

        etNombreActualizar = findViewById(R.id.etNombreActualizar);
        etEdadActualizar = findViewById(R.id.etEdadActualizar);
        etCorreoActualizar = findViewById(R.id.etCorreoActualizar);
        etTelefonoActualizar = findViewById(R.id.etTelefonoActualizar);
        btnActualizar = findViewById(R.id.btnActualizar);
        btnCancelarActualizar = findViewById(R.id.btnCancelarActualizar);

        idRegistro = getIntent().getIntExtra("id", -1);
        String nombreActual = getIntent().getStringExtra("nombre");
        String edadActual = getIntent().getStringExtra("edad");
        String correoActual = getIntent().getStringExtra("correo");
        String telefonoActual = getIntent().getStringExtra("telefono");

        if (idRegistro == -1) {
            Toast.makeText(this, "Error: No se pudo cargar el registro", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        etNombreActualizar.setText(nombreActual);
        etEdadActualizar.setText(edadActual);
        etCorreoActualizar.setText(correoActual);
        etTelefonoActualizar.setText(telefonoActual);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnActualizar.setOnClickListener(v -> {
            actualizarRegistro();
        });

        btnCancelarActualizar.setOnClickListener(v -> {
            setResult(Activity.RESULT_CANCELED);
            finish();
        });
    }

    private void actualizarRegistro(){
        String nombre = etNombreActualizar.getText().toString();
        String edad = etEdadActualizar.getText().toString();
        String correo = etCorreoActualizar.getText().toString();
        String telefono = etTelefonoActualizar.getText().toString();

        if(nombre.isEmpty() || edad.isEmpty() || correo.isEmpty() || telefono.isEmpty()){
            Toast.makeText(this, "Debe completar todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }
        ConexionDAO conexionDAO = new ConexionDAO(this);

        try {
            ContentValues contentValues = new ContentValues();
            contentValues.put(DatosHelper.TABLA.NOMBRE, nombre);
            contentValues.put(DatosHelper.TABLA.EDAD, edad);
            contentValues.put(DatosHelper.TABLA.CORREO, correo);
            contentValues.put(DatosHelper.TABLA.TELEFONO, telefono); // AÑADIDO

            conexionDAO.open();
            boolean exito = conexionDAO.Actualiza(contentValues, new String[]{String.valueOf(idRegistro)});
            conexionDAO.close();

            if (exito) {
                Toast.makeText(this, "Registro actualizado exitosamente", Toast.LENGTH_SHORT).show();
                setResult(Activity.RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Error al actualizar el registro", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "Error en la base de datos: " + e.getMessage(), Toast.LENGTH_LONG).show();
            if (conexionDAO != null) {
                conexionDAO.close();
            }
        }
    }
}