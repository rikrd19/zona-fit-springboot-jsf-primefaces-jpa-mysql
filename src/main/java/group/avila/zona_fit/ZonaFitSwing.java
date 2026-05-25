package group.avila.zona_fit;

import com.formdev.flatlaf.FlatDarculaLaf;
import group.avila.zona_fit.gui.ZonaFitForma;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.*;

//@SpringBootApplication
public class ZonaFitSwing {

    public static void main(String[] args) {
        // Configuramos el modo oscuro para la interfaz gráfica de Swing
        FlatDarculaLaf.setup();

        // instacia la fabrica de Spring para cargar los beans y la configuración
        ConfigurableApplicationContext contextoSpring = new SpringApplicationBuilder(ZonaFitSwing.class)
                .headless(false)
                .web(WebApplicationType.NONE)
                .run(args);
        // Crear un objero de Swing en el contexto de Spring para que se inyecten las dependencias
        SwingUtilities.invokeLater(() -> {
            ZonaFitForma zonaFitForma = contextoSpring.getBean(ZonaFitForma.class);
            zonaFitForma.setVisible(true);
        });

    }
}
