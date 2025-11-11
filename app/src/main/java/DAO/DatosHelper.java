package DAO;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatosHelper extends SQLiteOpenHelper {

    private static String NOMBREBD = "8S11";

    private static int VERSIONBD = 2;

    public static class TABLA{
        public static String NOMBRETABLA = "Datos";
        public static String ID = "id";
        public static String NOMBRE = "nombre";
        public static String EDAD = "edad";
        public static String CORREO = "correo";
        public static String TELEFONO = "telefono";
    }

    public static String CONSULTA_CREAR_TABLA = "create table " + TABLA.NOMBRETABLA + "(" + TABLA.ID + " integer not null primary key autoincrement, " + TABLA.NOMBRE + " varchar, " + TABLA.EDAD + " varchar, " + TABLA.CORREO + " varchar, " + TABLA.TELEFONO + " varchar)";
    public static String CONSULTA_ELIMINA_TABLA = "drop table if exists " + TABLA.NOMBRETABLA;

    public DatosHelper(Context context) {
        super(context, NOMBREBD, null, VERSIONBD);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL(CONSULTA_CREAR_TABLA);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1) {
        sqLiteDatabase.execSQL(CONSULTA_ELIMINA_TABLA);
        this.onCreate(sqLiteDatabase);
    }
}