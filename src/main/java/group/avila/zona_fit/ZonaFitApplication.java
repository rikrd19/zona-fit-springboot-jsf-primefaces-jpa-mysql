package group.avila.zona_fit;

import group.avila.zona_fit.modelo.Cliente;
import group.avila.zona_fit.servicio.IClienteServicio;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.List;
import java.util.Scanner;

//@SpringBootApplication   // Descomentar esta anotación para ejecutar la aplicación en modo consola, se comenta para ejecutar la aplicación con interfaz gráfica(gui - Swing)
public class ZonaFitApplication implements CommandLineRunner {

    @Autowired
    private IClienteServicio clienteServicio;

    private static final Logger logger = LoggerFactory.getLogger(ZonaFitApplication.class);

    // variable para salto de linea en cualquier sistema operativo
    String nl = System.lineSeparator();

    public static void main(String[] args) {
        logger.info("Iniciando la aplicación ZonaFit...");
        SpringApplication.run(ZonaFitApplication.class, args);
        logger.info("Aplicacion ZonaFit Finalizada.!");
    }

    @Override
    public void run(String... args) throws Exception {
        zonaFitApp();
    }

    private void zonaFitApp() {
        boolean salir = false;
        Scanner scanner = new Scanner(System.in);

        while (!salir) {
            int opcion = mostrarMenu(scanner);
            salir = ejecutarOpciones(scanner, opcion);
            logger.info(nl);

        }
    }

    private int mostrarMenu(Scanner scanner) {
        logger.info("""
                \n****** Zona Fit (GYM) ******
                1. Listar Clientes
                2. Buscar Cliente por ID
                3. Agregar Cliente
                4. Modificar Cliente
                5. Eliminar Cliente
                6. Salir
                Elige una opcion:\s""");
        return Integer.parseInt(scanner.nextLine());

    }

    private boolean ejecutarOpciones(Scanner scanner, int opcion) {
        boolean salir = false;
        switch (opcion) {
            case 1 -> {
                logger.info(nl + "--- Listado de Clientes ---" + nl);
                List<Cliente> clientes = clienteServicio.listarClientes();
                clientes.forEach(cliente -> logger.info(cliente.toString() + nl));
            }
            case 2 -> {
                logger.info(nl + "--- Buscar Cliente por ID ---" + nl);
                logger.info("Id Cliente a buscar: ");
                int idCliente = Integer.parseInt(scanner.nextLine());
                Cliente cliente = clienteServicio.buscarClientePorId(idCliente);
                if (cliente != null) {
                    logger.info("Cliente encontrado: " + cliente + nl);
                } else {
                    logger.info("Cliente NO encontrado: " + idCliente + nl);
                }
            }
            case 3 -> {
                logger.info(nl + "--- Agregar Estudiante ---" + nl);
                logger.info("Nombre: ");
                String nombre = scanner.nextLine();
                logger.info("Apellido: ");
                String apellido = scanner.nextLine();
                logger.info("Membresia: ");
                int membresia = Integer.parseInt(scanner.nextLine());
                Cliente cliente = new Cliente();
                cliente.setNombre(nombre);
                cliente.setApellido(apellido);
                cliente.setMembresia(membresia);
                clienteServicio.guardarCliente(cliente);
                logger.info("Cliente agregado: " + cliente + nl);
            }

            case 4 -> {
                logger.info(nl + "--- Modificar Cliente ---"+ nl);
                logger.info("Id cliente a modificar: ");
                int idCliente = Integer.parseInt(scanner.nextLine());
                Cliente clienteModificar = clienteServicio.buscarClientePorId(idCliente);
                if (clienteModificar != null) {
                    logger.info("Nombre: ");
                    String nombre = scanner.nextLine();
                    logger.info("Apellido: ");
                    String apellido = scanner.nextLine();
                    logger.info("Membresia: ");
                    int membresia = Integer.parseInt(scanner.nextLine());
                    clienteModificar.setNombre(nombre);
                    clienteModificar.setApellido(apellido);
                    clienteModificar.setMembresia(membresia);
                    clienteServicio.guardarCliente(clienteModificar);
                } else {
                    logger.info("Cliente NO encontrado: " + idCliente + nl);
                }
            }
            case 5 -> {
                logger.info(nl + "--- Eliminar Cliente ---"+ nl);
                logger.info("Id cliente a eliminar: ");
                int idClienteEliminar = Integer.parseInt(scanner.nextLine());
                Cliente clienteEliminar = clienteServicio.buscarClientePorId(idClienteEliminar);
                if (clienteEliminar != null) {
                    clienteServicio.eliminarCliente(clienteEliminar);
                    logger.info("Cliente eliminado: " + clienteEliminar + nl);
                } else {
                    logger.info("Cliente NO encontrado: " + idClienteEliminar + nl);
                }
            }
            case 6 -> {
                logger.info(nl + "Saliendo de la aplicación..." + nl+ nl);
                salir = true;
            }
            default -> logger.info("Opción no válida. Por favor, elige una opción del 1 al 6." +opcion+nl);
        }
        return salir;
    }

}
