package Conversiones;

import com.google.gson.Gson;

import DTO.DatosDTO;

public class Json_Clase {

    public String toJson(DatosDTO datosDTO){
        Gson gson = new Gson();
        return gson.toJson(datosDTO);
    }

    public DatosDTO toClase(String json){
        Gson gson = new Gson();
        return gson.fromJson(json, DatosDTO.class);
    }
}
