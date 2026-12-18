package com.example.myapplication;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class MedidorDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "medidores.db";
    private static final int DB_VERSION = 1;

    public static final String TABLA = "medidores";
    public static final String COL_ID = "id";
    public static final String COL_CODIGO = "codigo";
    public static final String COL_CONSUMO = "consumo";
    public static final String COL_BARRIO = "barrio";
    public static final String COL_LATITUD = "latitud";
    public static final String COL_LONGITUD = "longitud";
    public static final String COL_FECHA = "fecha";

    private static final String SQL_CREAR_TABLA =
            "CREATE TABLE " + TABLA + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_CODIGO + " TEXT NOT NULL, " +
                    COL_CONSUMO + " REAL NOT NULL, " +
                    COL_BARRIO + " TEXT NOT NULL, " +
                    COL_LATITUD + " REAL NOT NULL, " +
                    COL_LONGITUD + " REAL NOT NULL, " +
                    COL_FECHA + " TEXT NOT NULL)";

    public MedidorDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREAR_TABLA);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Para el proyecto académico basta con recrear la tabla
        db.execSQL("DROP TABLE IF EXISTS " + TABLA);
        onCreate(db);
    }

    /** Inserta un medidor. Devuelve el id generado o -1 si hubo error. */
    public long insertar(Medidor medidor) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues valores = new ContentValues();
        valores.put(COL_CODIGO, medidor.getCodigo());
        valores.put(COL_CONSUMO, medidor.getConsumo());
        valores.put(COL_BARRIO, medidor.getBarrio());
        valores.put(COL_LATITUD, medidor.getLatitud());
        valores.put(COL_LONGITUD, medidor.getLongitud());
        valores.put(COL_FECHA, medidor.getFecha());
        return db.insert(TABLA, null, valores);
    }

    /** Devuelve todos los medidores en el orden en que se registraron. */
    public List<Medidor> obtenerTodos() {
        List<Medidor> lista = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        try (Cursor c = db.query(TABLA, null, null, null, null, null, COL_ID + " ASC")) {
            while (c.moveToNext()) {
                lista.add(new Medidor(
                        c.getLong(c.getColumnIndexOrThrow(COL_ID)),
                        c.getString(c.getColumnIndexOrThrow(COL_CODIGO)),
                        c.getDouble(c.getColumnIndexOrThrow(COL_CONSUMO)),
                        c.getString(c.getColumnIndexOrThrow(COL_BARRIO)),
                        c.getDouble(c.getColumnIndexOrThrow(COL_LATITUD)),
                        c.getDouble(c.getColumnIndexOrThrow(COL_LONGITUD)),
                        c.getString(c.getColumnIndexOrThrow(COL_FECHA))
                ));
            }
        }
        return lista;
    }
}
