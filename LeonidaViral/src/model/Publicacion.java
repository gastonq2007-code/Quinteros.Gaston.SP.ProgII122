package model;

import java.io.Serializable;
import util.CSVSerializable;

public class Publicacion implements Comparable<Publicacion>,
        Serializable, CSVSerializable {

    private static final long serialVersionUID = 1L;

    private static final String CSV_HEADER =
        "id,titulo,autor,reproducciones,likes,tipo,estado";

    private final int id;
    private String titulo;
    private String autor;
    private int reproducciones;
    private int likes;
    private TipoPublicacion tipo;
    private EstadoPublicacion estado;

    public Publicacion(int id, String titulo, String autor,
            int reproducciones, int likes,
            TipoPublicacion tipo, EstadoPublicacion estado) {

        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        setReproducciones(reproducciones);
        setLikes(likes);
        this.tipo = tipo;
        this.estado = estado;
    }

    public int getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public int getReproducciones() {
        return reproducciones;
    }

    public void setReproducciones(int reproducciones) {
        if (reproducciones < 0) {
            throw new IllegalArgumentException(
                    "Reproducciones invalidas");
        }
        this.reproducciones = reproducciones;
    }

    public int getLikes() {
        return likes;
    }

    public void setLikes(int likes) {
        if (likes < 0) {
            throw new IllegalArgumentException(
                    "Likes invalidos");
        }
        this.likes = likes;
    }

    public TipoPublicacion getTipo() {
        return tipo;
    }

    public void setTipo(TipoPublicacion tipo) {
        this.tipo = tipo;
    }

    public EstadoPublicacion getEstado() {
        return estado;
    }

    public void setEstado(EstadoPublicacion estado) {
        this.estado = estado;
    }

    @Override
    public int hashCode() {
        int hash = 7;
        hash = 31 * hash + this.id;
        return hash;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (obj == null) {
            return false;
        }

        if (getClass() != obj.getClass()) {
            return false;
        }

        final Publicacion other = (Publicacion) obj;

        return this.id == other.id;
    }

    @Override
    public String toString() {
        return "Publicacion{" + "id=" + id
                + ", titulo=" + titulo
                + ", autor=" + autor
                + ", reproducciones=" + reproducciones
                + ", likes=" + likes
                + ", tipo=" + tipo
                + ", estado=" + estado + '}';
    }

    @Override
    public int compareTo(Publicacion otra) {
        return Integer.compare(this.id, otra.id);
    }

    public double getInteraccion() {
        if (reproducciones == 0) {
            return 0;
        }

        return (double) likes / reproducciones * 100;
    }

    public static String getCSVHeader() {
        return CSV_HEADER;
    }

    @Override
    public String toCSV() {
        return id + "," + titulo + "," + autor
                + "," + reproducciones + "," + likes
                + "," + tipo + "," + estado;
    }

    public static Publicacion fromCSV(String linea) {
        String[] datos = linea.split(",");

        return new Publicacion(
                Integer.parseInt(datos[0]),
                datos[1],
                datos[2],
                Integer.parseInt(datos[3]),
                Integer.parseInt(datos[4]),
                TipoPublicacion.valueOf(datos[5]),
                EstadoPublicacion.valueOf(datos[6])
        );
    }
}