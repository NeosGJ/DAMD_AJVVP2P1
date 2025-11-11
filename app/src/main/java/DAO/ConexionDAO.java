package DAO;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

import Conversiones.Json_Clase;
import DTO.DatosDTO;

public class ConexionDAO {

    private SQLiteDatabase sqLiteDatabase;
    private DatosHelper datosHelper;

    private Context context;

    List<String> ListaDatos = new ArrayList<>();

    public ConexionDAO(Context context){
        this.context = context;
    }

    public ConexionDAO open(){
        datosHelper = new DatosHelper(context);
        sqLiteDatabase = datosHelper.getWritableDatabase();
        return this;

    }

    public ConexionDAO close(){
        datosHelper.close();
        return this;
    }

    public boolean LeerTodos(){
        boolean estado = true;
        DatosDTO datosDTO;
        Json_Clase conversion = new Json_Clase();
        String[] columnas = new String[]{DatosHelper.TABLA.ID, DatosHelper.TABLA.NOMBRE, DatosHelper.TABLA.EDAD, DatosHelper.TABLA.CORREO, DatosHelper.TABLA.TELEFONO};
        Cursor cursor = sqLiteDatabase.query(DatosHelper.TABLA.NOMBRETABLA, columnas, null, null, null, null, null);

        ListaDatos.clear(); // Limpiamos lista antes de leer

        if(cursor.getColumnCount() > 0){
            cursor.moveToFirst();
            while(!cursor.isAfterLast()){
                datosDTO = new DatosDTO();
                datosDTO.setId(cursor.getInt(0));
                datosDTO.setNombre(cursor.getString(1));
                datosDTO.setEdad(cursor.getString(2));
                datosDTO.setCorreo(cursor.getString(3));
                datosDTO.setTelefono(cursor.getString(4));
                ListaDatos.add(conversion.toJson(datosDTO));
                cursor.moveToNext();
            }
        }
        cursor.close();
        return estado;
    }

    public boolean Inserta(ContentValues contentValues){
        boolean estado = true;
        int estadoConsulta = (int) sqLiteDatabase.insert(DatosHelper.TABLA.NOMBRETABLA, null, contentValues);
        if(!(estadoConsulta > 0)) estado = false;
        return estado;
    }

    public boolean Actualiza(ContentValues contentValues, String[] condiciones){
        boolean estado = true;
        int estadoConsulta = (int) sqLiteDatabase.update(DatosHelper.TABLA.NOMBRETABLA, contentValues, DatosHelper.TABLA.ID + "=?", condiciones);
        if(!(estadoConsulta == 1)) estado = false;
        return estado;
    }

    public boolean Elimina(String[] condiciones){
        boolean estado = true;
        int estadoConsulta = sqLiteDatabase.delete(DatosHelper.TABLA.NOMBRETABLA, DatosHelper.TABLA.ID + "=?", condiciones);
        if(!(estadoConsulta == 1)) estado = false;
        return estado;
    }

    public List<String> RegresaLista(){
        return ListaDatos;
    }
}