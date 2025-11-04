package DTO;

public class DatosDTO {

    int id;
    String nombre, edad, correo;

    public DatosDTO() {
    }

    public DatosDTO(String correo, String edad, String nombre, int id) {
        this.correo = correo;
        this.edad = edad;
        this.nombre = nombre;
        this.id = id;
    }

    public DatosDTO(String correo, String edad, String nombre) {
        this.correo = correo;
        this.edad = edad;
        this.nombre = nombre;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEdad() {
        return edad;
    }

    public void setEdad(String edad) {
        this.edad = edad;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }
}
