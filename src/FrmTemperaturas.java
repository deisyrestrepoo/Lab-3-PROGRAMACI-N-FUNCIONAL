import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JToolBar;
import javax.swing.WindowConstants;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

import datechooser.beans.DateChooserCombo;
import entidades.TemperaturasCiudades;
import servicios.TemperaturaServicio;

public class FrmTemperaturas extends JFrame {
    private DateChooserCombo dccDesde, dccHasta;
    private JPanel pnlGrafica;
    private JTabbedPane tpTemperaturasCiudades;

    private List<String> ciudades;
    private List<TemperaturasCiudades> temperaturas;

    public FrmTemperaturas() {
        setTitle("Temperaturas de ciudades");
        setSize(700, 400);
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JToolBar tb = new JToolBar();

        JButton btnGraficar = new JButton();
        ImageIcon graficar = new ImageIcon(
            new ImageIcon(getClass().getResource("/iconos/graficar.jpg"))
            .getImage().getScaledInstance(50, 50, java.awt.Image.SCALE_SMOOTH));
        btnGraficar.setIcon(graficar);    
        btnGraficar.setToolTipText("Grafica promedio temperaturas por ciudad");
        btnGraficar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnGraficarClick();
            }
        });
        tb.add(btnGraficar);

        JButton btnTemperaturasC = new JButton();
        ImageIcon temperaturas = new ImageIcon(
            new ImageIcon(getClass().getResource("/iconos/temperaturas.png"))
            .getImage().getScaledInstance(50, 50, java.awt.Image.SCALE_SMOOTH));
        btnTemperaturasC.setIcon(temperaturas);
        btnTemperaturasC.setToolTipText("Temperatura: Ciudad vs Ciudad");
        btnTemperaturasC.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent evt) {
                btnCalcularTemperaturasClick();
            }
        });
        tb.add(btnTemperaturasC);

        JPanel pnlTemperaturas = new JPanel();
        pnlTemperaturas.setLayout(new BoxLayout(pnlTemperaturas, BoxLayout.Y_AXIS));

        JPanel pnlDatos = new JPanel();
        pnlDatos.setPreferredSize(new Dimension(pnlDatos.getWidth(), 50));
        pnlDatos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        pnlDatos.setLayout(null);

        JLabel lblCiudad = new JLabel("Rango de fechas:");
        lblCiudad.setBounds(10, 10, 100, 25);
        pnlDatos.add(lblCiudad);

        dccDesde = new DateChooserCombo();
        dccDesde.setBounds(220, 10, 100, 25);
        pnlDatos.add(dccDesde);

        dccHasta = new DateChooserCombo();
        dccHasta.setBounds(330, 10, 100, 25);
        pnlDatos.add(dccHasta);

        pnlGrafica = new JPanel();
        JScrollPane spGrafica = new JScrollPane(pnlGrafica);

        tpTemperaturasCiudades = new JTabbedPane();
        tpTemperaturasCiudades.addTab("Gráfica", spGrafica);

        pnlTemperaturas.add(pnlDatos);
        pnlTemperaturas.add(tpTemperaturasCiudades);

        getContentPane().add(tb, BorderLayout.NORTH);
        getContentPane().add(pnlTemperaturas, BorderLayout.CENTER);

        cargarDatos();
    }

    private void cargarDatos() {
        String nombreArchivo = System.getProperty("user.dir") + "/src/datos/temperaturas.csv";
        temperaturas = TemperaturaServicio.getDatos(nombreArchivo);
        ciudades = TemperaturaServicio.getCiudad(temperaturas);

        DefaultComboBoxModel<String> modelo = new DefaultComboBoxModel<>(ciudades.toArray(new String[0]));
    }

    private void btnGraficarClick() {
            LocalDate desde = dccDesde.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate hasta = dccHasta.getSelectedDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

             if (hasta.isBefore(desde)) {
                JOptionPane.showMessageDialog(null, "Rango de fechas invalido");
                return;
            }
            Map<String, Double> promedios = TemperaturaServicio.promedioPorCiudad(temperaturas, desde, hasta);

            if (promedios.isEmpty()) {
                JOptionPane.showMessageDialog(null, "No hay datos disponibles en ese rango de fechas");
                return;
            }

            org.jfree.data.category.DefaultCategoryDataset datosGrafica = new org.jfree.data.category.DefaultCategoryDataset();
            for (Map.Entry<String, Double> entry : promedios.entrySet()) {
                datosGrafica.addValue(entry.getValue(), "Temperatura promedio", entry.getKey());
            }

            JFreeChart graficador = org.jfree.chart.ChartFactory.createBarChart(
                    "Gráfica de temperatura por ciudad : "+ desde + " a " + hasta,
                    "Ciudad",
                    "Temperatura promedio",
                    datosGrafica,
                    org.jfree.chart.plot.PlotOrientation.VERTICAL,
                    false, true, false);

            
            ChartPanel pnlGraficador = new ChartPanel(graficador);
            pnlGraficador.setPreferredSize(new Dimension(600, 400));
            
            pnlGrafica.removeAll();
            pnlGrafica.setLayout(new BorderLayout());
            pnlGrafica.add(pnlGraficador, BorderLayout.CENTER);
            pnlGrafica.revalidate();
            pnlGrafica.repaint();

            tpTemperaturasCiudades.setSelectedIndex(0);
        
    }

   private void btnCalcularTemperaturasClick() {
    try {
        LocalDate fechaSeleccionada = dccDesde.getSelectedDate()
                .toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        Map<String, TemperaturasCiudades> resultado = TemperaturaServicio.ciudadMasYMenosCalurosa(temperaturas, fechaSeleccionada);

        if (resultado.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay datos para la fecha seleccionada");
            return;
        }

        TemperaturasCiudades mas = resultado.get("masCalurosa");
        TemperaturasCiudades menos = resultado.get("menosCalurosa");

         String mensaje = "Temperaturas del día: " + fechaSeleccionada + "\n\n" +
                         "Ciudad más calurosa: " + mas.getCiudad() + 
                         " con " + String.format("%.2f", mas.getTemperatura()) + " °C\n" +
                         "Ciudad menos calurosa: " + menos.getCiudad() + 
                         " con " + String.format("%.2f", menos.getTemperatura()) + " °C";

        JOptionPane.showMessageDialog(this, mensaje, "Temperaturas", JOptionPane.INFORMATION_MESSAGE);

        tpTemperaturasCiudades.setSelectedIndex(1);

    } catch (Exception e) {
        return;
    }
}

}
