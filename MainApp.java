package geometry3d;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

public class MainApp extends JPanel {
    
    // Definición del cubo de clipping
    private final double CUBE_MIN_X = 0;
    private final double CUBE_MAX_X = 100;
    private final double CUBE_MIN_Y = 0;
    private final double CUBE_MAX_Y = 100;
    private final double CUBE_MIN_Z = -300;
    private final double CUBE_MAX_Z = -200;
    
    // Plano de proyección
    private final double PROJECTION_PLANE_Z = -100;
    
    // Punto fijo P2
    private final Point3 P2 = new Point3(0, 0, -100);
    
    // Punto móvil P3
    private Point3 P3 = new Point3(50, 50, -199);
    
    // Incrementos para el movimiento
    private final double INCREMENT = 5.0;
    
    // Parámetros de cámara 3D
    private double cameraAngleX = 0.3; // Rotación vertical
    private double cameraAngleY = 0.5; // Rotación horizontal
    private double cameraDistance = 400; // Distancia de la cámara
    
    // Cohen-Sutherland códigos de región para 3D
    private final int LEFT = 1;    // x < CUBE_MIN_X
    private final int RIGHT = 2;   // x > CUBE_MAX_X
    private final int BOTTOM = 4;  // y < CUBE_MIN_Y
    private final int TOP = 8;     // y > CUBE_MAX_Y
    private final int NEAR = 16;   // z > CUBE_MAX_Z (más cerca, z menos negativa)
    private final int FAR = 32;    // z < CUBE_MIN_Z (más lejos, z más negativa)

    public MainApp() {
        setPreferredSize(new Dimension(800, 600));
        setFocusable(true);
        requestFocusInWindow();

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_A -> {
                        // Decrementar X del punto P3
                        P3 = new Point3(P3.x - INCREMENT, P3.y, P3.z);
                    }
                    case KeyEvent.VK_D -> {
                        // Incrementar X del punto P3
                        P3 = new Point3(P3.x + INCREMENT, P3.y, P3.z);
                    }
                    case KeyEvent.VK_W -> {
                        // Incrementar Y del punto P3
                        P3 = new Point3(P3.x, P3.y + INCREMENT, P3.z);
                    }
                    case KeyEvent.VK_S -> {
                        // Decrementar Y del punto P3
                        P3 = new Point3(P3.x, P3.y - INCREMENT, P3.z);
                    }
                    case KeyEvent.VK_E -> {
                        // Decrementar Z del punto P3 (más cerca del plano)
                        P3 = new Point3(P3.x, P3.y, P3.z + INCREMENT);
                    }
                    case KeyEvent.VK_Q -> {
                        // Incrementar Z del punto P3 (más lejos del plano)
                        P3 = new Point3(P3.x, P3.y, P3.z - INCREMENT);
                    }
                    // Controles de cámara 3D
                    case KeyEvent.VK_LEFT -> {
                        cameraAngleY -= 0.1;
                    }
                    case KeyEvent.VK_RIGHT -> {
                        cameraAngleY += 0.1;
                    }
                    case KeyEvent.VK_UP -> {
                        cameraAngleX -= 0.1;
                    }
                    case KeyEvent.VK_DOWN -> {
                        cameraAngleX += 0.1;
                    }
                    case KeyEvent.VK_PLUS, KeyEvent.VK_ADD -> {
                        cameraDistance -= 20;
                        if (cameraDistance < 50) cameraDistance = 50;
                    }
                    case KeyEvent.VK_MINUS, KeyEvent.VK_SUBTRACT -> {
                        cameraDistance += 20;
                    }
                }
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, getWidth(), getHeight());
        
        // Dibujar el cubo de clipping en verde
        drawClippingCube(g2);
        
        // Dibujar el segmento P2-P3 con el color según Cohen-Sutherland
        drawTestSegment(g2);
        
        // Mostrar información en pantalla con mejor formato
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        
        // Información de coordenadas
        g2.drawString("P2 (fijo): (" + (int)P2.x + ", " + (int)P2.y + ", " + (int)P2.z + ")", 10, 20);
        g2.drawString("P3 (móvil): (" + (int)P3.x + ", " + (int)P3.y + ", " + (int)P3.z + ")", 10, 40);
        
        // Controles
        g2.setFont(new Font("Arial", Font.PLAIN, 10));
        g2.drawString("A/D: mover X, W/S: mover Y, E/Q: mover Z", 10, 60);
        g2.drawString("Flechas: rotar cámara, +/-: zoom", 10, 75);
        
        // Estado del algoritmo de clipping con colores
        int code2 = computeOutCode(P2);
        int code3 = computeOutCode(P3);
        boolean isTrivialReject = (code2 & code3) != 0;
        
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        g2.setColor(isTrivialReject ? Color.BLUE : Color.RED);
        String clippingStatus = isTrivialReject ? "RECHAZO TRIVIAL (AZUL)" : "NO RECHAZO TRIVIAL (ROJO)";
        g2.drawString("Estado: " + clippingStatus, 10, 100);
        
        // Mostrar códigos de región para debug
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("Arial", Font.PLAIN, 10));
        g2.drawString("P2 código: " + String.format("%6s", Integer.toBinaryString(code2)).replace(' ', '0') + 
                     " (" + code2 + ")", 10, 120);
        g2.drawString("P3 código: " + String.format("%6s", Integer.toBinaryString(code3)).replace(' ', '0') + 
                     " (" + code3 + ")", 10, 135);
        g2.drawString("AND resultado: " + (code2 & code3) + " -> " + 
                     (isTrivialReject ? "RECHAZO" : "NO RECHAZO"), 10, 150);
        
        // Mostrar límites del cubo
        g2.drawString("Cubo: X[" + (int)CUBE_MIN_X + "," + (int)CUBE_MAX_X + "] " +
                     "Y[" + (int)CUBE_MIN_Y + "," + (int)CUBE_MAX_Y + "] " +
                     "Z[" + (int)CUBE_MIN_Z + "," + (int)CUBE_MAX_Z + "]", 10, 170);
    }

    // Calcular código de región para Cohen-Sutherland 3D (CORREGIDO)
    private int computeOutCode(Point3 p) {
        int code = 0;
        
        // Verificar cada límite del cubo
        if (p.x < CUBE_MIN_X) code |= LEFT;    // x < 0
        if (p.x > CUBE_MAX_X) code |= RIGHT;   // x > 100
        if (p.y < CUBE_MIN_Y) code |= BOTTOM;  // y < 0
        if (p.y > CUBE_MAX_Y) code |= TOP;     // y > 100
        if (p.z < CUBE_MIN_Z) code |= FAR;     // z < -300 (más lejos)
        if (p.z > CUBE_MAX_Z) code |= NEAR;    // z > -200 (más cerca)
        
        return code;
    }
    
    // Verificar si es rechazo trivial (ambos puntos fuera del mismo lado)
    private boolean isTrivialReject(Point3 p1, Point3 p2) {
        int code1 = computeOutCode(p1);
        int code2 = computeOutCode(p2);
        // Si ambos puntos comparten al menos un bit (están fuera del mismo lado)
        return (code1 & code2) != 0;
    }
    
    // Método auxiliar para mostrar estado detallado de un punto
    private String getPointStatus(Point3 p) {
        int code = computeOutCode(p);
        StringBuilder status = new StringBuilder();
        
        if (code == 0) {
            status.append("DENTRO");
        } else {
            status.append("FUERA: ");
            if ((code & LEFT) != 0) status.append("IZQUIERDA ");
            if ((code & RIGHT) != 0) status.append("DERECHA ");
            if ((code & BOTTOM) != 0) status.append("ABAJO ");
            if ((code & TOP) != 0) status.append("ARRIBA ");
            if ((code & FAR) != 0) status.append("LEJOS ");
            if ((code & NEAR) != 0) status.append("CERCA ");
        }
        
        return status.toString();
    }
    
    // Proyectar punto 3D con cámara 3D real
    private Point2 projectTo2D(Point3 p) {
        // Transformar punto al sistema de coordenadas de la cámara
        Point3 transformed = transform3D(p);
        
        // Proyección perspectiva
        double fov = 60; // Campo de visión
        double aspectRatio = (double)getWidth() / getHeight();
        double near = 1.0;
        double far = 1000.0;
        
        if (transformed.z <= near) transformed = new Point3(transformed.x, transformed.y, near + 0.1);
        
        double x2d = (transformed.x / transformed.z) * fov * aspectRatio * 100 + getWidth() / 2;
        double y2d = -(transformed.y / transformed.z) * fov * 100 + getHeight() / 2;
        
        return new Point2(x2d, y2d);
    }
    
    // Transformación 3D con cámara
    private Point3 transform3D(Point3 p) {
        // Centrar el cubo en el origen para mejor visualización
        double centerX = (CUBE_MIN_X + CUBE_MAX_X) / 2;
        double centerY = (CUBE_MIN_Y + CUBE_MAX_Y) / 2;
        double centerZ = (CUBE_MIN_Z + CUBE_MAX_Z) / 2;
        
        double px = p.x - centerX;
        double py = p.y - centerY;
        double pz = p.z - centerZ;
        
        // Posición de la cámara
        double camX = cameraDistance * Math.cos(cameraAngleX) * Math.sin(cameraAngleY);
        double camY = cameraDistance * Math.sin(cameraAngleX);
        double camZ = cameraDistance * Math.cos(cameraAngleX) * Math.cos(cameraAngleY);
        
        // Vector desde cámara al punto
        double vx = px - camX;
        double vy = py - camY;
        double vz = pz - camZ;
        
        // Vector forward (cámara mira hacia el origen)
        double fx = -camX;
        double fy = -camY;
        double fz = -camZ;
        double fLen = Math.sqrt(fx*fx + fy*fy + fz*fz);
        fx /= fLen; fy /= fLen; fz /= fLen;
        
        // Vector right (perpendicular a forward y up)
        double ux = 0, uy = 1, uz = 0; // Vector up del mundo
        double rx = fy*uz - fz*uy;
        double ry = fz*ux - fx*uz;
        double rz = fx*uy - fy*ux;
        double rLen = Math.sqrt(rx*rx + ry*ry + rz*rz);
        if (rLen > 0) { rx /= rLen; ry /= rLen; rz /= rLen; }
        
        // Vector up real (perpendicular a right y forward)
        double tx = ry*fz - rz*fy;
        double ty = rz*fx - rx*fz;
        double tz = rx*fy - ry*fx;
        
        // Coordenadas en el sistema de la cámara
        double camSpaceX = vx*rx + vy*ry + vz*rz;
        double camSpaceY = vx*tx + vy*ty + vz*tz;
        double camSpaceZ = vx*fx + vy*fy + vz*fz;
        
        return new Point3(camSpaceX, camSpaceY, camSpaceZ);
    }
    
    // Dibujar el cubo de clipping con mejor visualización
    private void drawClippingCube(Graphics2D g2) {
        g2.setColor(Color.GREEN);
        g2.setStroke(new BasicStroke(2.0f)); // Líneas más gruesas para el cubo
        
        // Crear los 8 vértices del cubo
        Point3[] vertices = {
            new Point3(CUBE_MIN_X, CUBE_MIN_Y, CUBE_MIN_Z), // 0: (0, 0, -300)
            new Point3(CUBE_MAX_X, CUBE_MIN_Y, CUBE_MIN_Z), // 1: (100, 0, -300)
            new Point3(CUBE_MAX_X, CUBE_MAX_Y, CUBE_MIN_Z), // 2: (100, 100, -300)
            new Point3(CUBE_MIN_X, CUBE_MAX_Y, CUBE_MIN_Z), // 3: (0, 100, -300)
            new Point3(CUBE_MIN_X, CUBE_MIN_Y, CUBE_MAX_Z), // 4: (0, 0, -200)
            new Point3(CUBE_MAX_X, CUBE_MIN_Y, CUBE_MAX_Z), // 5: (100, 0, -200)
            new Point3(CUBE_MAX_X, CUBE_MAX_Y, CUBE_MAX_Z), // 6: (100, 100, -200)
            new Point3(CUBE_MIN_X, CUBE_MAX_Y, CUBE_MAX_Z)  // 7: (0, 100, -200)
        };
        
        // Proyectar todos los vértices
        Point2[] projected = new Point2[8];
        boolean[] visible = new boolean[8];
        for (int i = 0; i < 8; i++) {
            projected[i] = projectTo2D(vertices[i]);
            // Verificar si el punto está dentro de la pantalla
            visible[i] = projected[i].x >= -100 && projected[i].x <= getWidth() + 100 &&
                        projected[i].y >= -100 && projected[i].y <= getHeight() + 100;
        }
        
        // Dibujar las 12 aristas del cubo con verificación de visibilidad
        int[][] edges = {
            // Cara trasera (Z = -300)
            {0, 1}, {1, 2}, {2, 3}, {3, 0}, 
            // Cara delantera (Z = -200)
            {4, 5}, {5, 6}, {6, 7}, {7, 4}, 
            // Aristas conectoras (profundidad)
            {0, 4}, {1, 5}, {2, 6}, {3, 7}  
        };
        
        for (int[] edge : edges) {
            int i1 = edge[0], i2 = edge[1];
            if (visible[i1] && visible[i2]) {
                Point2 p1 = projected[i1];
                Point2 p2 = projected[i2];
                g2.drawLine((int)p1.x, (int)p1.y, (int)p2.x, (int)p2.y);
            }
        }
        
        // Dibujar etiquetas en los vértices para debug
        g2.setColor(new Color(0, 100, 0)); // Verde oscuro
        g2.setFont(new Font("Arial", Font.BOLD, 10));
        for (int i = 0; i < 8; i++) {
            if (visible[i]) {
                Point2 p = projected[i];
                g2.drawString("V" + i, (int)p.x + 3, (int)p.y - 3);
            }
        }
        
        g2.setStroke(new BasicStroke(1.0f)); // Resetear grosor
    }
    
    // Dibujar el segmento de prueba P2-P3 con información detallada
    private void drawTestSegment(Graphics2D g2) {
        Point2 p2_2d = projectTo2D(P2);
        Point2 p3_2d = projectTo2D(P3);
        
        // Calcular códigos de región
        int code2 = computeOutCode(P2);
        int code3 = computeOutCode(P3);
        boolean isTrivialReject = (code2 & code3) != 0;
        
        // Determinar color según Cohen-Sutherland
        if (isTrivialReject) {
            g2.setColor(Color.BLUE); // Rechazo trivial
        } else {
            g2.setColor(Color.RED);  // No rechazo trivial
        }
        
        // Dibujar línea más gruesa para que se vea mejor
        g2.setStroke(new BasicStroke(4.0f));
        g2.drawLine((int)p2_2d.x, (int)p2_2d.y, (int)p3_2d.x, (int)p3_2d.y);
        g2.setStroke(new BasicStroke(1.0f)); // Resetear grosor
        
        // Marcar los puntos con círculos más visibles
        g2.setColor(Color.BLACK);
        g2.fillOval((int)p2_2d.x - 5, (int)p2_2d.y - 5, 10, 10);
        g2.fillOval((int)p3_2d.x - 5, (int)p3_2d.y - 5, 10, 10);
        
        // Etiquetas de los puntos
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        g2.drawString("P2 (fijo)", (int)p2_2d.x + 8, (int)p2_2d.y - 8);
        g2.drawString("P3 (móvil)", (int)p3_2d.x + 8, (int)p3_2d.y - 8);
        
        // Información de estado
        g2.setColor(isTrivialReject ? Color.BLUE : Color.RED);
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        String status = isTrivialReject ? "RECHAZO TRIVIAL" : "NO RECHAZO TRIVIAL";
        g2.drawString(status, (int)Math.min(p2_2d.x, p3_2d.x), 
                     (int)Math.min(p2_2d.y, p3_2d.y) - 10);
    }

    public static void main(String[] args) {
        JFrame frame = new JFrame("Clipping 3D - Cohen Sutherland");
        MainApp app = new MainApp();
        frame.add(app);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
        
        System.out.println("=== CLIPPING 3D - COHEN SUTHERLAND ===");
        System.out.println("Controles del punto P3:");
        System.out.println("A/D - Decrementar/Incrementar X del punto P3");
        System.out.println("W/S - Incrementar/Decrementar Y del punto P3");
        System.out.println("E/Q - Decrementar/Incrementar Z del punto P3");
        System.out.println();
        System.out.println("Controles de cámara 3D:");
        System.out.println("Flechas - Rotar cámara");
        System.out.println("+/- - Acercar/alejar cámara");
        System.out.println();
        System.out.println("Cubo de clipping: (0,0,-300) a (100,100,-200)");
        System.out.println("Plano de proyección: Z = -100");
        System.out.println("P2 (fijo): (0, 0, -100)");
        System.out.println("P3 (móvil): inicia en (50, 50, -199)");
        System.out.println();
        System.out.println("Verde: Cubo de clipping");
        System.out.println("Rojo: Segmento NO es rechazo trivial");
        System.out.println("Azul: Segmento ES rechazo trivial");
    }
}
