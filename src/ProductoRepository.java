import java.util.ArrayList;
import java.util.List;

public class ProductoRepository {
    private static final String ARCHIVO = "productos.txt";
    private List<Producto> productos = new ArrayList<>();
    private int siguienteId = 1;

    public ProductoRepository() {
        cargarDesdeArchivo();
    }

    private void cargarDesdeArchivo() {
        java.io.File archivo = new java.io.File(ARCHIVO);
        if (!archivo.exists()) return;
        try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(archivo))) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                String[] partes = linea.split("\\|");
                int id = Integer.parseInt(partes[0]);
                Producto p = new Producto(id, partes[1], Double.parseDouble(partes[2]), Integer.parseInt(partes[3]));
                productos.add(p);
                if (id >= siguienteId) siguienteId = id + 1;
            }
        } catch (java.io.IOException e) {
            System.out.println("No se pudo leer el archivo de productos: " + e.getMessage());
        }
    }

    public List<Producto> listar() {
        return productos;
    }

    public Producto obtenerPorId(int id) {
        for (Producto p : productos) {
            if (p.getId() == id) return p;
        }
        throw new ProductoNoEncontradoException("No existe un producto con id " + id);
    }

    public Producto crear(String nombre, double precio, int cantidad) {
        if (nombre == null || nombre.isBlank() || precio < 0 || cantidad < 0) {
            throw new DatosInvalidosException("Nombre, precio y cantidad deben ser validos");
        }
        boolean duplicado = productos.stream().anyMatch(p -> p.getNombre().equalsIgnoreCase(nombre));
        if (duplicado) {
            throw new DatosInvalidosException("Ya existe un producto con ese nombre");
        }
        Producto nuevo = new Producto(siguienteId++, nombre, precio, cantidad);
        productos.add(nuevo);
        guardarEnArchivo();
        return nuevo;
    }

    public Producto actualizar(int id, String nombre, double precio, int cantidad) {
        Producto p = obtenerPorId(id);
        p.setNombre(nombre);
        p.setPrecio(precio);
        p.setCantidad(cantidad);
        guardarEnArchivo();
        return p;
    }

    public void eliminar(int id) {
        Producto p = obtenerPorId(id);
        productos.remove(p);
        guardarEnArchivo();
    }

    private void guardarEnArchivo() {
        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(ARCHIVO))) {
            for (Producto p : productos) {
                writer.println(p.toString());
            }
        } catch (java.io.IOException e) {
            System.out.println("No se pudo guardar el archivo de productos: " + e.getMessage());
        }
    }
}
