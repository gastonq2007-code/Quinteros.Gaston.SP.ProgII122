package model;

import java.io.*;
import java.util.*;
import java.util.function.*;
import exceptions.ElementoDuplicadoException;
import persistence.Persistible;
import service.Administrable;
import util.*;

public class PlataformaViral<T extends CSVSerializable
        & Serializable & Comparable<T>>
        implements Administrable<T>, Persistible<T>, Iterable<T> {

    private List<T> elementos = new ArrayList<>();

    @Override
    public void agregar(T elemento) {
        if (elementos.contains(elemento)) {
            throw new ElementoDuplicadoException(
                    "Elemento duplicado: " + elemento);
        }

        elementos.add(elemento);
    }

    @Override
    public void agregarTodos(List<? extends T> elementos) {
        for (T e : elementos) {
            agregar(e);
        }
    }

    @Override
    public int cantidad() {
        return elementos.size();
    }

    @Override
    public List<T> obtenerTodos() {
        return new ArrayList<>(elementos);
    }

    @Override
    public List<T> filtrar(Predicate<? super T> criterio) {
        List<T> resultado = new ArrayList<>();

        for (T e : elementos) {
            if (criterio.test(e)) {
                resultado.add(e);
            }
        }

        return resultado;
    }

    @Override
    public int contar(Predicate<? super T> criterio) {
        int cantidad = 0;

        for (T e : elementos) {
            if (criterio.test(e)) {
                cantidad++;
            }
        }

        return cantidad;
    }

    @Override
    public int actualizar(Predicate<? super T> criterio,
                          Consumer<? super T> accion) {

        int cantidad = 0;

        for (T e : elementos) {
            if (criterio.test(e)) {
                accion.accept(e);
                cantidad++;
            }
        }

        return cantidad;
    }

    @Override
    public int eliminarSi(Predicate<? super T> criterio) {
        int cantidad = 0;
        Iterator<T> it = elementos.iterator();

        while (it.hasNext()) {
            if (criterio.test(it.next())) {
                it.remove();
                cantidad++;
            }
        }

        return cantidad;
    }

    @Override
    public void ordenar() {
        Collections.sort(elementos);
    }

    @Override
    public void ordenar(Comparator<? super T> comparador) {
        elementos.sort(comparador);
    }

    @Override
    public <R> List<R> seleccionarYTransformar(
            Predicate<? super T> criterio,
            Function<? super T, ? extends R> transformacion) {

        List<R> resultado = new ArrayList<>();

        for (T e : elementos) {
            if (criterio.test(e)) {
                resultado.add(transformacion.apply(e));
            }
        }

        return resultado;
    }

    public double promediar(Predicate<? super T> criterio,
                            Calculador<? super T> calculador) {

        double total = 0;
        int cantidad = 0;

        for (T e : elementos) {
            if (criterio.test(e)) {
                total += calculador.calcular(e);
                cantidad++;
            }
        }

        if (cantidad == 0) {
            return 0;
        }

        return total / cantidad;
    }

    @Override
    public Iterator<T> iterator() {
        return elementos.iterator();
    }

    @Override
    public void guardarBinario(String ruta)
            throws IOException {

        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(ruta))) {

            oos.writeObject(elementos);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void cargarBinario(String ruta)
            throws IOException, ClassNotFoundException {

        try (ObjectInputStream ois = new ObjectInputStream(
                new FileInputStream(ruta))) {

            List<T> datos = (List<T>) ois.readObject();

            elementos.clear();
            agregarTodos(datos);
        }
    }

    @Override
    public void guardarCSV(String ruta, String encabezado)
            throws IOException {

        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(ruta))) {

            bw.write(encabezado);
            bw.newLine();

            for (T e : elementos) {
                bw.write(e.toCSV());
                bw.newLine();
            }
        }
    }

    @Override
    public void cargarCSV(String ruta,
            Function<String, ? extends T> conversor)
            throws IOException {

        try (BufferedReader br = new BufferedReader(
                new FileReader(ruta))) {

            elementos.clear();
            br.readLine();

            String linea;

            while ((linea = br.readLine()) != null) {
                agregar(conversor.apply(linea));
            }
        }
    }

    @Override
    public void exportarReporte(String ruta, String titulo,
            Predicate<? super T> criterio,
            Function<? super T, String> formateador)
            throws IOException {

        try (BufferedWriter bw = new BufferedWriter(
                new FileWriter(ruta))) {

            bw.write(titulo);
            bw.newLine();
            bw.write("--------------------------------");
            bw.newLine();
            bw.newLine();

            for (T e : elementos) {
                if (criterio.test(e)) {
                    bw.write(formateador.apply(e));
                    bw.newLine();
                }
            }
        }
    }
}