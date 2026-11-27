package app;

import java.io.IOException;
import java.util.*;
import config.AppConfig;
import exceptions.ElementoDuplicadoException;
import model.*;
import service.ServicioPublicaciones;

public class Main {

    public static void main(String[] args) {

        try {

            PlataformaViral<Publicacion> plataforma =
                    new PlataformaViral<>();

            List<Publicacion> publicacionesDemo =
                    new ArrayList<>();

            ServicioPublicaciones.cargarPublicacionesDePrueba(
                    publicacionesDemo);

            plataforma.agregarTodos(publicacionesDemo);

            System.out.println("PUBLICACIONES CARGADAS:");

            for (Publicacion p : plataforma) {
                System.out.println(p);
            }

            // 1. Publicaciones activas

            System.out.println("\nPUBLICACIONES ACTIVAS:");

            plataforma.filtrar(
                p -> p.getEstado() == EstadoPublicacion.ACTIVA
            ).forEach(p -> System.out.println(p));

            // 2. Publicaciones con al menos 20000 reproducciones
            // y una interaccion mayor o igual al 15%

            System.out.println("\nPUBLICACIONES VIRALES:");

            plataforma.filtrar(
                p -> p.getReproducciones() >= 20000
                && p.getInteraccion() >= 15
            ).forEach(p -> System.out.println(p));

            // 3. Publicaciones de HUMOR o ANIMALES
            // que no se encuentren denunciadas

            System.out.println("\nCONTENIDOS DE ENTRETENIMIENTO:");

            plataforma.filtrar(
                p -> (p.getTipo() == TipoPublicacion.HUMOR
                || p.getTipo() == TipoPublicacion.ANIMALES)
                && p.getEstado() != EstadoPublicacion.DENUNCIADA
            ).forEach(p -> System.out.println(p));

            // 4. Publicaciones con poca repercusion
            // Menos de 10000 reproducciones o
            // una interaccion inferior al 10%

            int bajaPopularidad = plataforma.contar(
                p -> p.getReproducciones() < 10000
                || p.getInteraccion() < 10
            );

            System.out.println("Publicaciones con baja popularidad: "
                    + bajaPopularidad);

            // 5. Monetizar publicaciones activas que cumplan
            // los requisitos de popularidad

            int monetizadas = plataforma.actualizar(
                p -> p.getEstado() == EstadoPublicacion.ACTIVA
                && p.getReproducciones() >= 20000
                && p.getInteraccion() >= 15,

                p -> p.setEstado(EstadoPublicacion.MONETIZADA)
            );

            System.out.println("Publicaciones monetizadas: "
                    + monetizadas);

            // 6. Promocionar las publicaciones monetizadas
            // Incrementar en 5000 sus reproducciones
            // y en 1000 sus likes

            int promocionadas = plataforma.actualizar(
                p -> p.getEstado() == EstadoPublicacion.MONETIZADA,

                p -> {
                    p.setReproducciones(
                            p.getReproducciones() + 5000);

                    p.setLikes(p.getLikes() + 1000);
                }
            );

            System.out.println("Publicaciones promocionadas: "
                    + promocionadas);

            // 7. Obtener los titulos de las publicaciones
            // monetizadas

            List<String> titulos =
                plataforma.seleccionarYTransformar(
                    p -> p.getEstado() == EstadoPublicacion.MONETIZADA,
                    p -> p.getTitulo()
                );

            titulos.forEach(t -> System.out.println(t));

            // 8. Obtener los porcentajes de interaccion
            // de las publicaciones no denunciadas

            List<Double> interacciones =
                plataforma.seleccionarYTransformar(
                    p -> p.getEstado() != EstadoPublicacion.DENUNCIADA,
                    p -> p.getInteraccion()
                );

            interacciones.forEach(i -> System.out.println(i));

            // 9. Promedio de reproducciones
            // de las publicaciones monetizadas

            double promedioReproducciones =
                plataforma.promediar(
                    p -> p.getEstado() == EstadoPublicacion.MONETIZADA,
                    p -> p.getReproducciones()
                );

            System.out.println("Promedio de reproducciones: "
                    + promedioReproducciones);

            // 10. Ingreso publicitario promedio
            // de las publicaciones monetizadas

            double ingresoPromedio = plataforma.promediar(
                p -> p.getEstado() == EstadoPublicacion.MONETIZADA,
                p -> p.getReproducciones() * 0.02
                   + p.getLikes() * 0.05
            );

            System.out.println("Ingreso publicitario promedio: $"
                    + ingresoPromedio);

            // 11. Orden natural

            System.out.println("\nPUBLICACIONES ORDENADAS POR ID:");

            plataforma.ordenar();

            plataforma.forEach(p -> System.out.println(p));

            // 12. Orden por porcentaje de interaccion
            // de mayor a menor

            System.out.println("\nRANKING DE POPULARIDAD:");

            plataforma.ordenar((p1, p2) ->
                Double.compare(p2.getInteraccion(),
                               p1.getInteraccion())
            );

            plataforma.forEach(p -> System.out.println(p));

            // 13. Orden por autor y, en caso de empate,
            // por reproducciones de mayor a menor

            System.out.println("\nPUBLICACIONES POR AUTOR:");

            plataforma.ordenar((p1, p2) -> {

                int resultado = p1.getAutor()
                        .compareToIgnoreCase(p2.getAutor());

                if (resultado == 0) {
                    resultado = Integer.compare(
                            p2.getReproducciones(),
                            p1.getReproducciones());
                }

                return resultado;
            });

            plataforma.forEach(p -> System.out.println(p));

            // 14. Exportar reporte personalizado
            // Publicaciones monetizadas con una
            // interaccion mayor o igual al 15%

            plataforma.exportarReporte(
                AppConfig.ARCHIVO_TXT,
                AppConfig.TITULO_REPORTE,

                p -> p.getEstado() == EstadoPublicacion.MONETIZADA
                && p.getInteraccion() >= 15,

                p -> "[" + p.getId() + "] "
                + p.getTitulo() + " - @"
                + p.getAutor() + " - "
                + p.getInteraccion() + "%"
            );

            // 15. Persistencia binaria

            plataforma.guardarBinario(
                    AppConfig.ARCHIVO_BINARIO);

            PlataformaViral<Publicacion> recuperadaBinario =
                    new PlataformaViral<>();

            recuperadaBinario.cargarBinario(
                    AppConfig.ARCHIVO_BINARIO);

            System.out.println("\nPUBLICACIONES DESDE BINARIO:");

            recuperadaBinario.forEach(
                    p -> System.out.println(p));

            // 16. Persistencia CSV

            plataforma.guardarCSV(
                    AppConfig.ARCHIVO_CSV,
                    Publicacion.getCSVHeader());

            PlataformaViral<Publicacion> recuperadaCSV =
                    new PlataformaViral<>();

            recuperadaCSV.cargarCSV(
                    AppConfig.ARCHIVO_CSV,
                    linea -> Publicacion.fromCSV(linea));

            System.out.println("\nPUBLICACIONES DESDE CSV:");

            recuperadaCSV.forEach(
                    p -> System.out.println(p));

            // 17. Eliminar publicaciones denunciadas

            int eliminadas = plataforma.eliminarSi(
                p -> p.getEstado() == EstadoPublicacion.DENUNCIADA
            );

            System.out.println("Publicaciones eliminadas: "
                    + eliminadas);

            System.out.println("Publicaciones restantes: "
                    + plataforma.cantidad());

            ServicioPublicaciones.mostrarPublicaciones(
                    plataforma.obtenerTodos());

            // 18. Prueba de wildcards

            List<Object> destinoGenerico = new ArrayList<>();

            ServicioPublicaciones.cargarPublicacionesDePrueba(
                    destinoGenerico);

        } catch (IOException | ClassNotFoundException e) {

            System.err.println("Error de archivo: "
                    + e.getMessage());

        } catch (ElementoDuplicadoException e) {

            System.err.println(e.getMessage());
        }
    }
}