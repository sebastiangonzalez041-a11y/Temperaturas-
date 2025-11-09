package vistas;

import entidades.Temperatura;
import utilidades.LectorCSV;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;

public class FrmTemperaturas extends JFrame {

    private List<Temperatura> datos;
    private JTextField txtFechaInicial;
    private JTextField txtFechaFinal;

    public FrmTemperaturas() {
        setTitle("Temperaturas por Ciudad");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        datos = LectorCSV.cargarDatos("src/datos/Temperaturas.csv");

        JPanel panelSuperior = new JPanel();
        panelSuperior.add(new JLabel("Fecha inicial (dd/mm/yyyy):"));
        txtFechaInicial = new JTextField(10);
        panelSuperior.add(txtFechaInicial);

        panelSuperior.add(new JLabel("Fecha final (dd/mm/yyyy):"));
        txtFechaFinal = new JTextField(10);
        panelSuperior.add(txtFechaFinal);

        JButton btnGenerar = new JButton("Generar Gráfica");
        panelSuperior.add(btnGenerar);

        add(panelSuperior, BorderLayout.NORTH);

        btnGenerar.addActionListener(e -> generarGrafica());
    }

    private void generarGrafica() {
        String f1 = txtFechaInicial.getText().trim();
        String f2 = txtFechaFinal.getText().trim();

        var filtrados = datos.stream()
                .filter(t -> t.getFecha().compareTo(f1) >= 0 && t.getFecha().compareTo(f2) <= 0)
                .collect(Collectors.groupingBy(Temperatura::getCiudad, Collectors.averagingDouble(Temperatura::getValor)));

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        filtrados.forEach((ciudad, promedio) -> dataset.addValue(promedio, "Promedio", ciudad));

        JFreeChart chart = ChartFactory.createBarChart(
                "Promedio de Temperaturas (°C)",
                "Ciudad",
                "Temperatura",
                dataset
        );

        ChartPanel chartPanel = new ChartPanel(chart);
        setContentPane(chartPanel);
        validate();

        // 👉 Consulta ciudad más caliente y más fría en una fecha específica
        String fechaConsulta = JOptionPane.showInputDialog(this, "Ingrese la fecha a consultar (dd/mm/yyyy):");

        if (fechaConsulta == null || fechaConsulta.trim().isEmpty()) {
            return;
        }

       var temperaturasFecha = datos.stream()
        .filter(t -> t.getFecha().trim().equals(fechaConsulta.trim()))
        .sorted((a, b) -> Double.compare(a.getValor(), b.getValor()))
        .toList();


        if (temperaturasFecha.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay datos para esa fecha.");
        } else {
            Temperatura menor = temperaturasFecha.get(0);
            Temperatura mayor = temperaturasFecha.get(temperaturasFecha.size() - 1);

            JOptionPane.showMessageDialog(this,
                    "CIUDAD MÁS FRÍA: " + menor.getCiudad() + " (" + menor.getValor() + "°C)\n" +
                    "CIUDAD MÁS CALIENTE: " + mayor.getCiudad() + " (" + mayor.getValor() + "°C)"
            );
        }
    }
}

