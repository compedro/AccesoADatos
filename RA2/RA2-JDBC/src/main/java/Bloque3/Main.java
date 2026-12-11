package Bloque3;

import java.nio.file.Path;
import java.sql.*;
import java.util.Locale;


public class Main {


    public static void main(String[] args) {


//        //Parametros de conexion a BBDD SQlite
        Path archivo = Path.of("data", "jardin-botanico.db");
        String url = "jdbc:sqlite:" + archivo.toAbsolutePath();
        try (Connection conexion = DriverManager.getConnection(url);

             //Parametros de conexion a MySQL
//        String url = System.getenv("JARDIN_MYSQL_URL");
//        String usuario = System.getenv("JARDIN_MYSQL_USER");
//        String clave = System.getenv("JARDIN_MYSQL_PASSWORD");
//        try (Connection conexion = DriverManager.getConnection(url, usuario, clave);


             Statement sentencia = conexion.createStatement()) {
            sentencia.execute("PRAGMA foreign_keys = ON");  // Comentar si no se usa SQLite pq es Instruccion especifica de SQLite

            consultaArbolesAdultos(conexion);
            consultaArbolesParcelas(conexion);
            consultaEspeciesAbundantes(conexion);
            consultaArbolesSobreMedia(conexion);
            consultaArbolPorId(conexion);

        } catch (SQLException e) {
            System.err.println("Error SQL: " + e.getMessage());
        }
    }


    private static void consultaArbolesAdultos(Connection conexion) throws SQLException {
        System.out.println("\n=== 1. Árboles con 20 años o más ===");

        String sql = """
                SELECT id, nombre, especie, edad
                FROM arbol
                WHERE edad >= 20
                ORDER BY edad DESC, id ASC
                LIMIT 10
                """;

        try (Statement sentencia = conexion.createStatement();
             ResultSet filas = sentencia.executeQuery(sql)) {
            ResultSetMetaData metaData = filas.getMetaData();

            if (!filas.next()) {
                System.out.println("No hay árboles con 20 años o más.");
                return;
            }

            System.out.printf("%s\t|\t%s\t\t\t|\t%s\t|\t%s\n",
                    metaData.getColumnLabel(1),
                    metaData.getColumnLabel(2),
                    metaData.getColumnLabel(3),
                    metaData.getColumnLabel(4));

            do {
                System.out.printf("%s\t|\t %s \t|\t %s \t|\t %s años%n",
                        filas.getInt("id"),
                        filas.getString("nombre"),
                        filas.getString("especie"),
                        filas.getInt("edad"));
            } while (filas.next());
        }
    }

    private static void consultaArbolesParcelas(Connection conexion) throws SQLException {
        System.out.println("\n=== 2. Árboles y sus parcelas ===");

        String sql = """
                SELECT a.id AS arbol_id, a.nombre AS arbol_nombre, p.nombre AS parcela_nombre
                FROM arbol a
                JOIN parcela p ON a.parcela_id = p.id
                ORDER BY a.id ASC
                LIMIT 10
                """;

        try (Statement sentencia = conexion.createStatement();
             ResultSet filas = sentencia.executeQuery(sql)) {

            if (!filas.next()) {
                System.out.println("No hay árboles con parcela asignada.");
                return;
            }

            do {
                System.out.printf("%d | %s | %s%n",
                        filas.getInt("arbol_id"),
                        filas.getString("arbol_nombre"),
                        filas.getString("parcela_nombre"));
            } while (filas.next());
        }
    }

    private static void consultaEspeciesAbundantes(Connection conexion) throws SQLException {
        System.out.println("\n=== 3. Especies con 100 árboles o más ===");

        String sql = """
                SELECT especie, COUNT(*) AS total
                FROM arbol
                GROUP BY especie
                HAVING COUNT(*) >= 100
                ORDER BY total DESC, especie ASC
                """;

        try (Statement sentencia = conexion.createStatement();
             ResultSet filas = sentencia.executeQuery(sql)) {

            if (!filas.next()) {
                System.out.println("No hay especies con 100 árboles o más.");
                return;
            }

            do {
                System.out.printf(Locale.ROOT, "%s | %d%n",
                        filas.getString("especie"),
                        filas.getInt("total"));
            } while (filas.next());
        }
    }

    private static void consultaArbolesSobreMedia(Connection conexion) throws SQLException {
        System.out.println("\n=== 4. Árboles por encima de la altura media ===");

        String sql = """
                SELECT id, nombre, altura
                FROM arbol
                WHERE altura > (SELECT AVG(altura) FROM arbol)
                ORDER BY altura DESC, id ASC
                LIMIT 10
                """;

        try (Statement sentencia = conexion.createStatement();
             ResultSet filas = sentencia.executeQuery(sql)) {

            if (!filas.next()) {
                System.out.println("No hay árboles por encima de la altura media.");
                return;
            }

            do {
                System.out.printf(Locale.ROOT, "%d | %s | %.2f m%n",
                        filas.getInt("id"),
                        filas.getString("nombre"),
                        filas.getDouble("altura"));
            } while (filas.next());
        }
    }

    private static void consultaArbolPorId(Connection conexion) throws SQLException {
        System.out.println("\n=== 5. Árbol con id 4 ===");

        Arbol arbol = buscarArbol(conexion);
        if (arbol == null) {
            System.out.println("No se ha encontrado el árbol con id 4.");
        } else {
            System.out.println(arbol);
        }
    }

    static Arbol buscarArbol(Connection conexion) throws SQLException {
        String sql = """
                SELECT id, nombre, especie, edad, altura
                FROM arbol
                WHERE id = 4
                """;

        try (Statement sentencia = conexion.createStatement();
             ResultSet filas = sentencia.executeQuery(sql)) {

            if (!filas.next()) {
                return null;
            }

            return new Arbol(
                    filas.getInt("id"),
                    filas.getString("nombre"),
                    filas.getString("especie"),
                    filas.getInt("edad"),
                    filas.getDouble("altura"));
        }
    }

}