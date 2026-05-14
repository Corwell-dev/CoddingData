import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;

// ============================================================
//  RedditBSTSwing.java  –  Árbol BST Reddit con GUI Swing
// ============================================================
public class RedditBSTSwing extends JFrame {

    // ── Colores estilo Reddit (modo oscuro) ──────────────────
    static final Color BG_DARK     = new Color(26,  26,  27);
    static final Color BG_PANEL    = new Color(30,  30,  30) ;
    static final Color BG_CARD     = new Color(40,  40,  40);
    static final Color ORANGE      = new Color(255, 69,   0);
    static final Color ORANGE_SOFT = new Color(255, 120,  50);
    static final Color TEXT_WHITE  = new Color(215, 218, 220);
    static final Color TEXT_GREY   = new Color(130, 130, 130);
    static final Color GREEN       = new Color(70,  230, 100);
    static final Color RED_VOTE    = new Color(230,  70,  70);
    static final Color LINE_COLOR  = new Color(80,  80,  80);

    // ── BST ──────────────────────────────────────────────────
    static class Nodo {
        String usuario, texto;
        int votos;
        Nodo izq, der;
        // posición calculada para dibujar
        int x, y;

        Nodo(String u, String t, int v) {
            usuario = u; texto = t; votos = v;
        }
    }

    Nodo raiz = null;

    // ── UI Components ────────────────────────────────────────
    ArbolPanel arbolPanel;
    JTextArea  logArea;
    JTextField txtUsuario, txtTexto, txtVotos, txtBuscar, txtEliminar;

    public RedditBSTSwing() {
        setTitle("r/programacion  •  BST Comentarios");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 780);
        setMinimumSize(new Dimension(900, 600));
        setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));

        // ── Header ───────────────────────────────────────────
        add(crearHeader(), BorderLayout.NORTH);

        // ── Centro: árbol ────────────────────────────────────
        arbolPanel = new ArbolPanel();
        JScrollPane scrollArbol = new JScrollPane(arbolPanel);
        scrollArbol.setBorder(BorderFactory.createEmptyBorder());
        scrollArbol.getViewport().setBackground(BG_DARK);
        scrollArbol.setBackground(BG_DARK);

        // ── Panel derecho ────────────────────────────────────
        JPanel derecho = crearPanelDerecho();
        derecho.setPreferredSize(new Dimension(310, 0));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollArbol, derecho);
        split.setDividerSize(4);
        split.setDividerLocation(860);
        split.setBorder(null);
        split.setBackground(BG_DARK);
        add(split, BorderLayout.CENTER);

        // ── Datos de ejemplo ─────────────────────────────────
        insertar("carlos_dev",   "Python para todo, simple y poderoso",      1200);
        insertar("juanita_js",   "JavaScript porque está en todas partes",    870);
        insertar("rustacean42",  "Rust es el futuro, memoria sin GC",          950);
        insertar("java_master",  "Java nunca morirá, confíen en el proceso",   430);
        insertar("gopherFan",    "Go es perfecto para microservicios",          310);
        insertar("php_survivor", "Todavía uso PHP y no me arrepiento",          -45);
        insertar("kotlinLover",  "Kotlin > Java en Android",                    620);
        insertar("cPlusPlus99",  "C++ sigue siendo rey en sistemas",            780);
        insertar("newbie2024",   "Estoy aprendiendo Python, me encanta!",        88);
        insertar("haskellNerd",  "Haskell cambia tu forma de pensar",           255);

        log("✅ 10 comentarios cargados como ejemplo.");
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ── Header ───────────────────────────────────────────────
    JPanel crearHeader() {
        JPanel h = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        h.setBackground(new Color(20, 20, 20));
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(60, 60, 60)));

        JLabel logo = new JLabel("●");
        logo.setFont(new Font("Dialog", Font.BOLD, 28));
        logo.setForeground(ORANGE);

        JLabel titulo = new JLabel("reddit  BST — Árbol Binario de Comentarios");
        titulo.setFont(new Font("Dialog", Font.BOLD, 16));
        titulo.setForeground(TEXT_WHITE);

        JLabel sub = new JLabel("  Nodos ordenados por votos  •  Izquierda = menos votos  •  Derecha = más votos");
        sub.setFont(new Font("Dialog", Font.PLAIN, 12));
        sub.setForeground(TEXT_GREY);

        h.add(logo);
        h.add(titulo);
        h.add(sub);
        return h;
    }

    // ── Panel derecho (controles + log) ──────────────────────
    JPanel crearPanelDerecho() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(BG_PANEL);
        p.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(60, 60, 60)));

        p.add(seccionInsertar());
        p.add(seccionBuscarEliminar());
        p.add(seccionLog());
        return p;
    }

    JPanel seccionInsertar() {
        JPanel s = card("➕  Nuevo comentario");

        txtUsuario = campo("u/usuario");
        txtTexto   = campo("Texto del comentario");
        txtVotos   = campo("Votos (ej: 500)");

        JButton btn = boton("Insertar comentario", ORANGE);
        btn.addActionListener(e -> accionInsertar());

        s.add(Box.createVerticalStrut(6));
        s.add(label("Usuario:")); s.add(txtUsuario);
        s.add(Box.createVerticalStrut(4));
        s.add(label("Comentario:")); s.add(txtTexto);
        s.add(Box.createVerticalStrut(4));
        s.add(label("Votos:")); s.add(txtVotos);
        s.add(Box.createVerticalStrut(8));
        s.add(btn);
        return s;
    }

    JPanel seccionBuscarEliminar() {
        JPanel s = card("🔍  Buscar / Eliminar");

        txtBuscar   = campo("Votos a buscar");
        txtEliminar = campo("Votos a eliminar");

        JButton btnB = boton("Buscar", new Color(50, 120, 200));
        JButton btnE = boton("Eliminar", new Color(180, 50, 50));

        btnB.addActionListener(e -> accionBuscar());
        btnE.addActionListener(e -> accionEliminar());

        JPanel fila1 = new JPanel(new BorderLayout(6, 0));
        fila1.setBackground(BG_CARD);
        fila1.add(txtBuscar, BorderLayout.CENTER);
        fila1.add(btnB, BorderLayout.EAST);

        JPanel fila2 = new JPanel(new BorderLayout(6, 0));
        fila2.setBackground(BG_CARD);
        fila2.add(txtEliminar, BorderLayout.CENTER);
        fila2.add(btnE, BorderLayout.EAST);

        s.add(Box.createVerticalStrut(6));
        s.add(label("Buscar por votos:")); s.add(fila1);
        s.add(Box.createVerticalStrut(6));
        s.add(label("Eliminar por votos:")); s.add(fila2);

        // Botones de recorrido
        s.add(Box.createVerticalStrut(10));
        s.add(label("Recorridos:"));
        JPanel filaRec = new JPanel(new GridLayout(1, 3, 4, 0));
        filaRec.setBackground(BG_CARD);
        JButton bIn = botonPeq("Inorden");
        JButton bPre = botonPeq("Preorden");
        JButton bTop = botonPeq("Top");
        bIn.addActionListener(e -> recorrido("inorden"));
        bPre.addActionListener(e -> recorrido("preorden"));
        bTop.addActionListener(e -> recorrido("top"));
        filaRec.add(bIn); filaRec.add(bPre); filaRec.add(bTop);
        s.add(filaRec);

        return s;
    }

    JPanel seccionLog() {
        JPanel s = new JPanel(new BorderLayout());
        s.setBackground(BG_PANEL);
        s.setBorder(new EmptyBorder(8, 10, 8, 10));

        JLabel lbl = new JLabel("📋 Log de operaciones");
        lbl.setForeground(ORANGE_SOFT);
        lbl.setFont(new Font("Dialog", Font.BOLD, 12));

        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setBackground(new Color(15, 15, 15));
        logArea.setForeground(GREEN);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        logArea.setBorder(new EmptyBorder(6, 6, 6, 6));

        JScrollPane sc = new JScrollPane(logArea);
        sc.setBorder(BorderFactory.createLineBorder(new Color(60, 60, 60)));

        s.add(lbl, BorderLayout.NORTH);
        s.add(Box.createVerticalStrut(4), BorderLayout.CENTER);
        s.add(sc, BorderLayout.SOUTH);
        ((BorderLayout)s.getLayout()).addLayoutComponent(sc, BorderLayout.CENTER);
        s.add(sc);

        // reemplazar layout simple
        s.removeAll();
        s.setLayout(new BorderLayout(0, 4));
        s.add(lbl, BorderLayout.NORTH);
        s.add(sc, BorderLayout.CENTER);
        return s;
    }

    // ── Helpers UI ───────────────────────────────────────────
    JPanel card(String titulo) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            new EmptyBorder(8, 8, 8, 8),
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 60, 60)),
                new EmptyBorder(10, 10, 10, 10)
            )
        ));
        JLabel t = new JLabel(titulo);
        t.setForeground(ORANGE_SOFT);
        t.setFont(new Font("Dialog", Font.BOLD, 13));
        t.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.add(t);
        return p;
    }

    JLabel label(String txt) {
        JLabel l = new JLabel(txt);
        l.setForeground(TEXT_GREY);
        l.setFont(new Font("Dialog", Font.PLAIN, 11));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    JTextField campo(String hint) {
        JTextField f = new JTextField();
        f.setBackground(new Color(20, 20, 20));
        f.setForeground(TEXT_WHITE);
        f.setCaretColor(ORANGE);
        f.setFont(new Font("Dialog", Font.PLAIN, 12));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(70, 70, 70)),
            new EmptyBorder(5, 8, 5, 8)
        ));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        // placeholder
        f.setText(hint);
        f.setForeground(TEXT_GREY);
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (f.getText().equals(hint)) { f.setText(""); f.setForeground(TEXT_WHITE); }
            }
            public void focusLost(FocusEvent e) {
                if (f.getText().isEmpty()) { f.setText(hint); f.setForeground(TEXT_GREY); }
            }
        });
        return f;
    }

    JButton boton(String txt, Color color) {
        JButton b = new JButton(txt);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Dialog", Font.BOLD, 12));
        b.setBorder(new EmptyBorder(8, 14, 8, 14));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(color.brighter()); }
            public void mouseExited(MouseEvent e)  { b.setBackground(color); }
        });
        return b;
    }

    JButton botonPeq(String txt) {
        JButton b = new JButton(txt);
        b.setBackground(new Color(55, 55, 55));
        b.setForeground(TEXT_WHITE);
        b.setFont(new Font("Dialog", Font.PLAIN, 11));
        b.setBorder(new EmptyBorder(5, 6, 5, 6));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ── Acciones ─────────────────────────────────────────────
    void accionInsertar() {
        String u = txtUsuario.getText().trim();
        String t = txtTexto.getText().trim();
        String v = txtVotos.getText().trim();
        if (u.isEmpty() || u.equals("u/usuario") ||
            t.isEmpty() || t.equals("Texto del comentario") ||
            v.isEmpty() || v.equals("Votos (ej: 500)")) {
            log("⚠ Completa todos los campos.");
            return;
        }
        try {
            int votos = Integer.parseInt(v);
            insertar(u, t, votos);
            txtUsuario.setText("u/usuario"); txtUsuario.setForeground(TEXT_GREY);
            txtTexto.setText("Texto del comentario"); txtTexto.setForeground(TEXT_GREY);
            txtVotos.setText("Votos (ej: 500)"); txtVotos.setForeground(TEXT_GREY);
            log("✅ Insertado: u/" + u + " (" + votos + " votos)");
        } catch (NumberFormatException ex) {
            log("❌ Los votos deben ser un número entero.");
        }
    }

    void accionBuscar() {
        String v = txtBuscar.getText().trim();
        if (v.isEmpty() || v.equals("Votos a buscar")) { log("⚠ Ingresa votos a buscar."); return; }
        try {
            int votos = Integer.parseInt(v);
            Nodo n = buscar(raiz, votos);
            if (n != null) {
                arbolPanel.destacar = votos;
                arbolPanel.repaint();
                log("🔍 Encontrado: u/" + n.usuario + " — \"" + n.texto + "\"");
            } else {
                arbolPanel.destacar = Integer.MIN_VALUE;
                arbolPanel.repaint();
                log("❌ No existe comentario con " + votos + " votos.");
            }
        } catch (NumberFormatException ex) { log("❌ Número inválido."); }
    }

    void accionEliminar() {
        String v = txtEliminar.getText().trim();
        if (v.isEmpty() || v.equals("Votos a eliminar")) { log("⚠ Ingresa votos a eliminar."); return; }
        try {
            int votos = Integer.parseInt(v);
            if (buscar(raiz, votos) == null) { log("❌ No existe comentario con " + votos + " votos."); return; }
            raiz = eliminar(raiz, votos);
            arbolPanel.destacar = Integer.MIN_VALUE;
            arbolPanel.repaint();
            log("🗑 Eliminado nodo con " + votos + " votos. Total: " + contar(raiz));
        } catch (NumberFormatException ex) { log("❌ Número inválido."); }
    }

    void recorrido(String tipo) {
        StringBuilder sb = new StringBuilder();
        switch (tipo) {
            case "inorden":  sb.append("📋 Inorden (menor→mayor): "); inorden(raiz, sb); break;
            case "preorden": sb.append("🌳 Preorden (raíz primero): "); preorden(raiz, sb); break;
            case "top":      sb.append("🏆 Top (mayor→menor): "); topRec(raiz, sb); break;
        }
        log(sb.toString());
    }

    void inorden(Nodo n, StringBuilder sb)  { if(n==null)return; inorden(n.izq,sb); sb.append(n.votos).append(" "); inorden(n.der,sb); }
    void preorden(Nodo n, StringBuilder sb) { if(n==null)return; sb.append(n.votos).append(" "); preorden(n.izq,sb); preorden(n.der,sb); }
    void topRec(Nodo n, StringBuilder sb)   { if(n==null)return; topRec(n.der,sb); sb.append(n.votos).append(" "); topRec(n.izq,sb); }

    void log(String msg) {
        logArea.append(msg + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    // ── BST ──────────────────────────────────────────────────
    void insertar(String u, String t, int v) {
        raiz = insertarRec(raiz, u, t, v);
        arbolPanel.repaint();
    }

    Nodo insertarRec(Nodo n, String u, String t, int v) {
        if (n == null) return new Nodo(u, t, v);
        if (v < n.votos) n.izq = insertarRec(n.izq, u, t, v);
        else if (v > n.votos) n.der = insertarRec(n.der, u, t, v);
        else log("⚠ Ya existe un nodo con " + v + " votos.");
        return n;
    }

    Nodo buscar(Nodo n, int v) {
        if (n == null) return null;
        if (v == n.votos) return n;
        return v < n.votos ? buscar(n.izq, v) : buscar(n.der, v);
    }

    Nodo eliminar(Nodo n, int v) {
        if (n == null) return null;
        if (v < n.votos) n.izq = eliminar(n.izq, v);
        else if (v > n.votos) n.der = eliminar(n.der, v);
        else {
            if (n.izq == null) return n.der;
            if (n.der == null) return n.izq;
            Nodo suc = n.der; while (suc.izq != null) suc = suc.izq;
            n.usuario = suc.usuario; n.texto = suc.texto; n.votos = suc.votos;
            n.der = eliminar(n.der, suc.votos);
        }
        return n;
    }

    int contar(Nodo n) { return n == null ? 0 : 1 + contar(n.izq) + contar(n.der); }
    int altura(Nodo n) { return n == null ? 0 : 1 + Math.max(altura(n.izq), altura(n.der)); }

    // ── Panel de dibujo del árbol ─────────────────────────────
    class ArbolPanel extends JPanel {
        static final int R = 34;   // radio nodo
        static final int GAP_Y = 80;
        int destacar = Integer.MIN_VALUE;

        ArbolPanel() {
            setBackground(BG_DARK);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (raiz == null) {
                g.setColor(TEXT_GREY);
                g.setFont(new Font("Dialog", Font.PLAIN, 14));
                g.drawString("El árbol está vacío.", getWidth()/2 - 80, getHeight()/2);
                return;
            }
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // calcular posiciones
            int totalNodos = contar(raiz);
            int alturaArbol = altura(raiz);
            int anchoMinimo = Math.max(getWidth(), totalNodos * (R * 2 + 20));
            setPreferredSize(new Dimension(anchoMinimo, alturaArbol * GAP_Y + R * 3));

            calcularPosiciones(raiz, 0, 0, anchoMinimo, 50 + R);
            dibujarAristas(g2, raiz);
            dibujarNodos(g2, raiz);
        }

        void calcularPosiciones(Nodo n, int nivel, int xMin, int xMax, int yBase) {
            if (n == null) return;
            n.x = (xMin + xMax) / 2;
            n.y = yBase + nivel * GAP_Y;
            calcularPosiciones(n.izq, nivel + 1, xMin, n.x, yBase);
            calcularPosiciones(n.der, nivel + 1, n.x, xMax, yBase);
        }

        void dibujarAristas(Graphics2D g2, Nodo n) {
            if (n == null) return;
            g2.setStroke(new BasicStroke(1.8f));
            if (n.izq != null) {
                g2.setColor(new Color(100, 60, 40));
                g2.drawLine(n.x, n.y, n.izq.x, n.izq.y);
                dibujarAristas(g2, n.izq);
            }
            if (n.der != null) {
                g2.setColor(new Color(40, 100, 60));
                g2.drawLine(n.x, n.y, n.der.x, n.der.y);
                dibujarAristas(g2, n.der);
            }
        }

        void dibujarNodos(Graphics2D g2, Nodo n) {
            if (n == null) return;
            dibujarNodos(g2, n.izq);
            dibujarNodos(g2, n.der);

            boolean esDestacado = (n.votos == destacar);
            boolean esRaiz      = (n == raiz);

            // sombra
            g2.setColor(new Color(0, 0, 0, 80));
            g2.fillOval(n.x - R + 3, n.y - R + 3, R * 2, R * 2);

            // fondo nodo
            Color fondo = esDestacado ? new Color(255, 200, 0)
                        : esRaiz      ? new Color(60, 30, 10)
                        : BG_CARD;
            g2.setColor(fondo);
            g2.fillOval(n.x - R, n.y - R, R * 2, R * 2);

            // borde
            Color borde = esDestacado ? Color.YELLOW
                        : esRaiz      ? ORANGE
                        : n.votos < 0 ? RED_VOTE
                        : n.votos >= 1000 ? GREEN
                        : new Color(90, 90, 90);
            g2.setColor(borde);
            g2.setStroke(new BasicStroke(esRaiz || esDestacado ? 2.5f : 1.5f));
            g2.drawOval(n.x - R, n.y - R, R * 2, R * 2);

            // votos (centrado)
            String votosTxt = (n.votos > 0 ? "+" : "") + n.votos;
            g2.setColor(esDestacado ? Color.BLACK : borde);
            g2.setFont(new Font("Dialog", Font.BOLD, 13));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(votosTxt, n.x - fm.stringWidth(votosTxt)/2, n.y + 5);

            // usuario debajo del nodo
            g2.setColor(esDestacado ? Color.YELLOW : TEXT_WHITE);
            g2.setFont(new Font("Dialog", Font.PLAIN, 10));
            fm = g2.getFontMetrics();
            String uTxt = "u/" + (n.usuario.length() > 12 ? n.usuario.substring(0, 11)+"…" : n.usuario);
            g2.drawString(uTxt, n.x - fm.stringWidth(uTxt)/2, n.y + R + 13);

            // tooltip al hacer hover (usamos MouseMotionListener para mostrar texto)
        }
    }

    // ── Tooltip al pasar el mouse ─────────────────────────────
    void agregarTooltip() {
        arbolPanel.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                Nodo n = nodoCercano(raiz, e.getX(), e.getY(), 38);
                if (n != null)
                    arbolPanel.setToolTipText("<html><b>u/" + n.usuario + "</b><br>"
                        + n.texto + "<br><b>Votos: " + n.votos + "</b></html>");
                else
                    arbolPanel.setToolTipText(null);
            }
        });
    }

    Nodo nodoCercano(Nodo n, int mx, int my, int umbral) {
        if (n == null) return null;
        int dx = n.x - mx, dy = n.y - my;
        if (Math.sqrt(dx*dx + dy*dy) <= umbral) return n;
        Nodo l = nodoCercano(n.izq, mx, my, umbral);
        return l != null ? l : nodoCercano(n.der, mx, my, umbral);
    }

    // ── Main ─────────────────────────────────────────────────
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        ToolTipManager.sharedInstance().setInitialDelay(100);
        SwingUtilities.invokeLater(() -> {
            RedditBSTSwing app = new RedditBSTSwing();
            app.agregarTooltip();
        });
    }
}
