package group.avila.zona_fit.gui;

import group.avila.zona_fit.modelo.Cliente;
import group.avila.zona_fit.servicio.ClienteServicio;
import group.avila.zona_fit.servicio.IClienteServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.http.WebSocket;
import java.util.List;


//@Component
public class ZonaFitForma extends JFrame {
    private JPanel panelPrincipal;
    private JTable clientesTabla;
    private JTextField nombreTexto;
    private JTextField apellidoTexto;
    private JTextField membresiaTexto;
    private JButton guardarButton;
    private JButton eliminarButton;
    private JButton limpiarButton;
    IClienteServicio clienteServicio;
    private DefaultTableModel tablaModeloClientes;
    private Integer idCliente;

    @Autowired
    public ZonaFitForma(ClienteServicio clienteServicio) {
        this.clienteServicio = clienteServicio;
        iniciarForma();
        guardarButton.addActionListener(e -> guardarCliente());
        clientesTabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                cargarClienteSeleccionado();
            }
        });
        eliminarButton.addActionListener(e -> eliminarCliente());
        limpiarButton.addActionListener(e -> limpiarFormulario());
    }

    private void iniciarForma() {
        setContentPane(panelPrincipal);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setLocationRelativeTo(null); // Centrar la ventana en la pantalla
    }

    private void createUIComponents() {
        // TODO: place custom component creation code here
        // Crear la tabla y configurar el modelo de datos
        // Opcion 1: Definir columnas ANTES de Crear el modelo de la tabla
        String[] cabeceras = {"Id", "Nombre", "Apellido", "Membresia"};
        // Crear modelo con 0 filas y columnas segun array de cabeceras
        // Evitamso la edicion de los valores de las celdas de la tabla
        this.tablaModeloClientes = new DefaultTableModel(0, 4) {  // 0 = cabeceras,
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Esto hace que las celdas no sean editables directamente en la tabla
            }
        };
        this.tablaModeloClientes.setColumnIdentifiers(cabeceras); // Asignar las cabeceras al modelo de la tabla
        this.clientesTabla = new JTable(this.tablaModeloClientes); // Crear la tabla con el modelo configurado
        // Restringir la seleccion de la tabla a un solo registro a la vez
        this.clientesTabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // Cargar listado de clientes al iniciar la forma
        listarClientes();
    }


    private void listarClientes() {
        // 1. Limpiamos la tabla para evitar duplicados al cargar los datos
        this.tablaModeloClientes.setRowCount(0);
        // 2. Cargar datos nuevos desde la base de datos
        List<Cliente> clientes = this.clienteServicio.listarClientes();
        // 3. Agregar cada cliente como una fila en el modelo de la tabla
        clientes.forEach(cliente -> {
            Object[] reglonCliente = {
                    cliente.getId(),
                    cliente.getNombre(),
                    cliente.getApellido(),
                    cliente.getMembresia()
            };
            this.tablaModeloClientes.addRow(reglonCliente);
        });


    }

    private void guardarCliente() {
        if (nombreTexto.getText().trim().isEmpty()) {
            mostrarMensaje("Proporciona un nombre");
            nombreTexto.requestFocusInWindow();
            return;
        }
        // Validar membresia (es obligatoria y que es un numero entero)
        String membresiaText = membresiaTexto.getText().trim();

        if (membresiaText.isEmpty()) {
            mostrarMensaje("Proporciona una membresia");
            membresiaTexto.requestFocusInWindow();
            return;
        }
        int membresia;
        try {
            membresia = Integer.parseInt(membresiaText);
        } catch (NumberFormatException e) {
            mostrarMensaje("La membresia debe ser un numero entero");
            membresiaTexto.requestFocusInWindow();
            return;
        }

        // Si ya se tiene la validacion, se empieza a recuperar los valores del formulario
        String nombre = nombreTexto.getText();
        String apellido = apellidoTexto.getText();

        Cliente cliente = new Cliente(this.idCliente, nombre, apellido, membresia);
        // no se usaran porque fueron agregados al constructor de Cliente, pero se dejan comentados para mostrar la diferencia entre usar el constructor o los setters
            /*
            cliente.setId(this.idCliente); // Si idCliente es null, se inserta un nuevo cliente, si tiene un valor, se actualiza el cliente existente
            cliente.setNombre(nombre);
            cliente.setApellido(apellido); // el apellido no es obligatorio, por eso no se valida, pero si se proporciona se guarda
            cliente.setMembresia(membresia);
             */
        this.clienteServicio.guardarCliente(cliente);  // se inserta el nuevo cliente en la BD
        if (this.idCliente == null) {
            mostrarMensaje("Cliente agregado correctamente");
        } else {
            mostrarMensaje("Cliente actualizado correctamente");
        }
        limpiarFormulario();
        listarClientes();
    }

    public void cargarClienteSeleccionado() {
        int reglon = clientesTabla.getSelectedRow();   // Obtiene el número de fila (0, 1, 2...)
        if (reglon != -1) {  // -1 significa que no selecciono ningun registro

            // PASO 1: getValueAt() devuelve un Object (puede ser String, Integer, etc.)
            // PASO 2: .toString() lo convierte a String
            // PASO 3: se guarda en una variable String llamada "id"
            String id = clientesTabla.getModel().getValueAt(reglon, 0).toString();
            // PASO 4: Se convierte ese String a Integer para guardarlo en el atributo
            this.idCliente = Integer.parseInt(id);

            String nombre = clientesTabla.getModel().getValueAt(reglon, 1).toString();
            this.nombreTexto.setText(nombre);
            String apellido = clientesTabla.getModel().getValueAt(reglon, 2).toString();
            this.apellidoTexto.setText(apellido);
            String membresia = clientesTabla.getModel().getValueAt(reglon, 3).toString();
            this.membresiaTexto.setText(membresia);
        }
    }

    private void eliminarCliente() {
        var reglon = clientesTabla.getSelectedRow();
        if (reglon != -1) {
            String idClienteStr = clientesTabla.getModel().getValueAt(reglon, 0).toString();
            this.idCliente = Integer.parseInt(idClienteStr);

            Cliente cliente = new Cliente();
            cliente.setId(this.idCliente);
            clienteServicio.eliminarCliente(cliente);
            mostrarMensaje("Cliente con id " + this.idCliente + " eliminado correctamente");
            limpiarFormulario();
            listarClientes();
        } else {
            mostrarMensaje("Debe seleccionar un cliente a eliminar");
        }
    }


    private void limpiarFormulario() {
        nombreTexto.setText("");
        apellidoTexto.setText("");
        membresiaTexto.setText("");

        // Limpiar el id Cliente seleccionado para que al guardar se inserte un nuevo cliente en lugar de actualizar el cliente existente
        this.idCliente = null;

        // Deselecionamos el registro seleccionado de la tabla
        this.clientesTabla.getSelectionModel().clearSelection();
    }

    private void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);

    }
}