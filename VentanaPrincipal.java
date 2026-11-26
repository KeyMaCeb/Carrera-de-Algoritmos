import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class VentanaPrincipal extends JFrame {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss.SSSSSS");
    private static final String[] COLUMNAS = {
        "Algoritmo", "Tipo", "Estado", "Hora de inicio", "Hora de fin",
        "Tiempo (ms)", "Tiempo (ns)", "Memoria del hilo", "Resultado"
    };
    private static final int COL_ESTADO = 2;

    private final JComboBox<String> cmbTamano = new JComboBox<>(new String[] {"1000", "5000", "10000", "50000"});
    private final JTextField txtBuscado = new JTextField(10);
    private final JButton btnCorrer = new JButton("Correr carrera");

    private final JLabel lblTamano = new JLabel("-");
    private final JLabel lblBuscado = new JLabel("-");
    private final JLabel lblMemAntes = new JLabel("-");
    private final JLabel lblMemDurante = new JLabel("-");
    private final JLabel lblMemDespues = new JLabel("-");
    private final JLabel lblGanadorOrd = new JLabel("-");
    private final JLabel lblGanadorBus = new JLabel("-");
    private final JTextArea txtRanking = new JTextArea();

    private final DefaultTableModel modelo = new DefaultTableModel(COLUMNAS, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };

    public VentanaPrincipal() {
        super("Carrera de algoritmos - búsqueda y ordenamiento en paralelo");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(panelControles(), BorderLayout.NORTH);
        add(panelCentro(), BorderLayout.CENTER);

        reiniciarTabla();
        setSize(1180, 700);
        setLocationRelativeTo(null);
    }

    private JPanel panelControles() {
        JPanel p = new JPanel(new BorderLayout(0, 6));

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        cmbTamano.setEditable(true);
        cmbTamano.setPreferredSize(new Dimension(110, 28));
        txtBuscado.setToolTipText("Déjalo vacío para elegir un número al azar que esté en el arreglo");
        fila1.add(new JLabel("Tamaño del arreglo:"));
        fila1.add(cmbTamano);
        fila1.add(new JLabel("Número a buscar:"));
        fila1.add(txtBuscado);
        fila1.add(new JLabel("(vacío = al azar)"));
        btnCorrer.setFont(btnCorrer.getFont().deriveFont(Font.BOLD));
        btnCorrer.addActionListener(e -> correr());
        fila1.add(btnCorrer);

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 2));
        fila2.add(negrita("Tamaño del arreglo:", lblTamano));
        fila2.add(negrita("Número buscado:", lblBuscado));

        p.add(fila1, BorderLayout.NORTH);
        p.add(fila2, BorderLayout.SOUTH);
        return p;
    }

    private JPanel panelCentro() {
        JPanel p = new JPanel(new BorderLayout(8, 8));

        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(26);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        int[] anchos = {230, 105, 150, 125, 125, 95, 125, 120, 120};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        DefaultTableCellRenderer derecha = new DefaultTableCellRenderer();
        derecha.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int c : new int[] {5, 6, 7}) {
            tabla.getColumnModel().getColumn(c).setCellRenderer(derecha);
        }
        tabla.getColumnModel().getColumn(COL_ESTADO).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                                    boolean foco, int fila, int col) {
                java.awt.Component c = super.getTableCellRendererComponent(t, v, sel, foco, fila, col);
                boolean ganador = v != null && v.toString().contains("GANADOR");
                c.setForeground(ganador ? new Color(0x1E8449) : Color.BLACK);
                c.setFont(c.getFont().deriveFont(ganador ? Font.BOLD : Font.PLAIN));
                return c;
            }
        });

        JScrollPane scrollTabla = new JScrollPane(tabla);
        scrollTabla.setPreferredSize(new Dimension(900, 215));
        p.add(scrollTabla, BorderLayout.NORTH);

        JPanel abajo = new JPanel(new GridLayout(1, 2, 10, 0));
        abajo.add(panelMemoriaYGanadores());
        abajo.add(panelRanking());
        p.add(abajo, BorderLayout.CENTER);
        return p;
    }

    private JPanel panelMemoriaYGanadores() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder("Memoria y ganadores"));

        // las filas van juntas, pegadas arriba, sin estirarse por todo el panel
        JPanel filas = new JPanel(new GridLayout(0, 1, 0, 2));
        filas.add(negrita("Memoria ANTES de iniciar:", lblMemAntes));
        filas.add(negrita("Memoria DURANTE la ejecución (máx.):", lblMemDurante));
        filas.add(negrita("Memoria al FINALIZAR:", lblMemDespues));
        filas.add(new JLabel(" "));
        filas.add(negrita("Algoritmo ganador - ordenamiento:", lblGanadorOrd));
        filas.add(negrita("Algoritmo ganador - búsqueda:", lblGanadorBus));
        p.add(filas, BorderLayout.NORTH);
        return p;
    }

    private JScrollPane panelRanking() {
        txtRanking.setEditable(false);
        txtRanking.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtRanking.setMargin(new java.awt.Insets(8, 10, 8, 10));
        JScrollPane sp = new JScrollPane(txtRanking);
        sp.setBorder(BorderFactory.createTitledBorder("Ranking de velocidad"));
        return sp;
    }

    private JPanel negrita(String titulo, JLabel valor) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 3));
        JLabel t = new JLabel(titulo);
        t.setFont(t.getFont().deriveFont(Font.BOLD));
        p.add(t);
        p.add(valor);
        return p;
    }

    private void reiniciarTabla() {
        modelo.setRowCount(0);
        for (int i = 0; i < Carrera.NOMBRES.length; i++) {
            String tipo = Carrera.TIPOS[i] == Resultado.Tipo.ORDENAMIENTO ? "Ordenamiento" : "Búsqueda";
            modelo.addRow(new Object[] {Carrera.NOMBRES[i], tipo, "En espera", "-", "-", "-", "-", "-", "-"});
        }
    }

    private void correr() {
        int tamano;
        try {
            tamano = Integer.parseInt(String.valueOf(cmbTamano.getSelectedItem()).trim().replace(",", ""));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "El tamaño del arreglo debe ser un número entero.");
            return;
        }
        if (tamano < 1 || tamano > 500_000) {
            JOptionPane.showMessageDialog(this, "El tamaño debe estar entre 1 y 500,000.");
            return;
        }
        if (tamano >= 100_000) {
            int r = JOptionPane.showConfirmDialog(this,
                    "Con " + tamano + " elementos, Bubble Sort e Insertion Sort pueden tardar varios minutos.\n¿Continuar?",
                    "Tamaño grande", JOptionPane.YES_NO_OPTION);
            if (r != JOptionPane.YES_OPTION) {
                return;
            }
        }

        Integer buscadoIngresado = null;
        String texto = txtBuscado.getText().trim();
        if (!texto.isEmpty()) {
            try {
                buscadoIngresado = Integer.parseInt(texto);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "El número a buscar debe ser un entero (o déjalo vacío).");
                return;
            }
        }

        btnCorrer.setEnabled(false);
        reiniciarTabla();
        limpiarResumen();
        final int n = tamano;
        final Integer pedido = buscadoIngresado;

        Thread hiloCarrera = new Thread(() -> {
            try {
                int[] original = Carrera.generar(n);
                int buscado = pedido != null ? pedido : original[new Random().nextInt(n)];

                SwingUtilities.invokeLater(() -> {
                    lblTamano.setText(String.format(Locale.US, "%,d elementos", n));
                    lblBuscado.setText(String.valueOf(buscado) + (pedido == null ? " (al azar)" : ""));
                    for (int i = 0; i < Carrera.NOMBRES.length; i++) {
                        modelo.setValueAt("En ejecución...", i, COL_ESTADO);
                    }
                    modelo.setValueAt("Esperando a Quick Sort...", 4, COL_ESTADO);
                    modelo.setValueAt("Esperando a Quick Sort...", 5, COL_ESTADO);
                });

                Carrera.Salida salida = Carrera.ejecutar(original, buscado,
                        r -> SwingUtilities.invokeLater(() -> mostrarFila(r)));

                SwingUtilities.invokeLater(() -> mostrarFinal(salida));
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    JOptionPane.showMessageDialog(this, "Error en la carrera: " + ex,
                            "Error", JOptionPane.ERROR_MESSAGE);
                    btnCorrer.setEnabled(true);
                });
            }
        }, "carrera");
        hiloCarrera.start();
    }

    private void limpiarResumen() {
        for (JLabel l : new JLabel[] {lblTamano, lblBuscado, lblMemAntes, lblMemDurante, lblMemDespues,
                lblGanadorOrd, lblGanadorBus}) {
            l.setText("-");
        }
        txtRanking.setText("");
    }

    private void mostrarFila(Resultado r) {
        int f = r.id;
        modelo.setValueAt("Terminado", f, COL_ESTADO);
        modelo.setValueAt(HORA.format(r.inicio), f, 3);
        modelo.setValueAt(HORA.format(r.fin), f, 4);
        modelo.setValueAt(String.format(Locale.US, "%,.3f", r.milisegundos()), f, 5);
        modelo.setValueAt(String.format(Locale.US, "%,d", r.nanos), f, 6);
        modelo.setValueAt(r.bytesHilo >= 0 ? mb(r.bytesHilo) : "n/d", f, 7);
        if (r.tipo == Resultado.Tipo.ORDENAMIENTO) {
            modelo.setValueAt("Ordenado", f, 8);
        } else {
            modelo.setValueAt(r.indice >= 0 ? "Índice " + r.indice : "No encontrado", f, 8);
        }
    }

    private void mostrarFinal(Carrera.Salida s) {
        lblMemAntes.setText(mb(s.memAntes));
        lblMemDurante.setText(mb(s.memDurante));
        lblMemDespues.setText(mb(s.memDespues));

        List<Resultado> rankOrd = Carrera.ranking(s.resultados, Resultado.Tipo.ORDENAMIENTO);
        List<Resultado> rankBus = Carrera.ranking(s.resultados, Resultado.Tipo.BUSQUEDA);

        Resultado gOrd = rankOrd.get(0);
        Resultado gBus = rankBus.get(0);
        lblGanadorOrd.setText(gOrd.nombre + " - " + tiempo(gOrd));
        lblGanadorBus.setText(gBus.nombre + " - " + tiempo(gBus));
        modelo.setValueAt("Terminado - GANADOR", gOrd.id, COL_ESTADO);
        modelo.setValueAt("Terminado - GANADOR", gBus.id, COL_ESTADO);

        StringBuilder sb = new StringBuilder();
        sb.append("ORDENAMIENTO (de más rápido a más lento)\n");
        agregarRanking(sb, rankOrd);
        sb.append("\nBÚSQUEDA (de más rápido a más lento)\n");
        agregarRanking(sb, rankBus);
        txtRanking.setText(sb.toString());
        txtRanking.setCaretPosition(0);

        btnCorrer.setEnabled(true);
    }

    private void agregarRanking(StringBuilder sb, List<Resultado> lista) {
        int puesto = 1;
        for (Resultado r : lista) {
            sb.append(String.format(Locale.US, " %d. %-36s %s%n", puesto++, r.nombre, tiempo(r)));
        }
    }

    private static String tiempo(Resultado r) {
        return String.format(Locale.US, "%,.3f ms (%,d ns)", r.milisegundos(), r.nanos);
    }

    private static String mb(long bytes) {
        return String.format(Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0));
    }

    // ------------------------------------------------------------------ main

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignorada) {
        }
        SwingUtilities.invokeLater(() -> new VentanaPrincipal().setVisible(true));
    }
}
