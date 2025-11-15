=== CLIPPING 3D - ALGORITMO DE COHEN SUTHERLAND ===

AUTOR: Juan Pablo Jimenez Quiroz
FECHA: 14 de Noviembre, 2025

=== PROBLEMA SOLUCIONADO ===
Este proyecto implementa el punto 1 del examen: "Clipping en 3D"

Se implementa una extrapolación a 3D del algoritmo de clipping de Cohen-Sutherland.

=== ESPECIFICACIONES IMPLEMENTADAS ===

1. Cubo de clipping:
   - Extremo P0: (0, 0, -200)
   - Extremo P1: (100, 100, -300)
   - Dibujado con segmentos verdes

2. Plano de proyección: Z = -100

3. Segmento de prueba:
   - P2 (fijo): (0, 0, -100)
   - P3 (móvil): inicia en (50, 50, -199)

4. Controles de teclado:
   - A/D: Decrementar/Incrementar coordenada X de P3
   - W/S: Incrementar/Decrementar coordenada Y de P3
   - E/Q: Decrementar/Incrementar coordenada Z de P3
   - Incremento: 5 unidades por tecla
   
   Controles de cámara 3D:
   - Flechas direccionales: Rotar cámara en 3D
   - +/-: Acercar/alejar cámara (zoom)

5. Algoritmo de Cohen-Sutherland 3D:
   - AZUL: Rechazo trivial (ambos puntos fuera del mismo lado del cubo)
   - ROJO: No rechazo trivial (cualquier otro caso)

6. Visualización 3D:
   - Proyección perspectiva real
   - Cámara rotable para ver desde cualquier ángulo
   - Vista tridimensional del cubo y segmentos

=== CÓMO COMPILAR ===

1. Abrir terminal/command prompt
2. Navegar al directorio del proyecto:
   cd "ruta\al\proyecto\Tarea-6-Computacion-Grafica"
3. Compilar:
   javac -d . *.java

=== CÓMO EJECUTAR ===

1. Desde el directorio del proyecto:
   java geometry3d.MainApp

2. Usar las teclas especificadas para mover P3:
   - A/D: mover en X
   - W/S: mover en Y  
   - E/Q: mover en Z

3. Controlar la cámara 3D:
   - Flechas direccionales: rotar cámara
   - +/-: zoom in/out

=== ARCHIVOS INCLUIDOS ===

- MainApp.java (archivo principal con la implementación)
- Point3.java (clase para puntos 3D)
- Point2.java (clase para puntos 2D, modificada para usar double)
- Edge.java (clase para aristas)
- ObjectData.java (clase para datos de objetos)
- README.TXT (este archivo)

=== CARACTERÍSTICAS TÉCNICAS ===

- Algoritmo: Cohen-Sutherland 3D con códigos de región de 6 bits
- Códigos de región:
  * LEFT (1): x < 0
  * RIGHT (2): x > 100
  * BOTTOM (4): y < 0
  * TOP (8): y > 100
  * FAR (32): z < -300
  * NEAR (16): z > -200

- Proyección: Proyección perspectiva real en 3D con cámara rotable
- Interfaz: Java Swing con Graphics2D y transformaciones 3D
- Visualización: Vista 3D completa con controles de cámara
- Colores:
  * Verde: Cubo de clipping
  * Rojo: Segmento NO es rechazo trivial
  * Azul: Segmento ES rechazo trivial

=== MÉTODO UTILIZADO ===

Se siguió exactamente el método propuesto en el examen:
1. Implementación del algoritmo de Cohen-Sutherland extrapolado a 3D
2. Uso de códigos de región para las 6 caras del cubo
3. Verificación de rechazo trivial mediante operación AND bit a bit
4. Colores específicos según el resultado del algoritmo

=== NOTAS IMPORTANTES ===

- El programa implementa una visualización 3D REAL con cámara rotable
- Proyección perspectiva verdadera, no solo proyección ortográfica
- El cubo se puede ver desde cualquier ángulo usando las flechas
- El punto P2 está fijo en el plano de proyección (Z = -100)
- El punto P3 se mueve en espacio 3D y es claramente visible su movimiento en Z
- La detección de rechazo trivial funciona correctamente según Cohen-Sutherland
- El programa es completamente funcional, cumple todos los requisitos Y añade visualización 3D mejorada
