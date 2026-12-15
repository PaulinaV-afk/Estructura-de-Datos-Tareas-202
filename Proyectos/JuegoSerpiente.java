import java.util.Random;
import java.util.Scanner;

class NodoSegmento {
    int x;
    int y;
    NodoSegmento siguiente; // hacia la cola
    NodoSegmento anterior;  // hacia la cabeza

    NodoSegmento(int x, int y) {
        this.x = x;
        this.y = y;
        this.siguiente = null;
        this.anterior = null;
    }
}

class Serpiente {
    private NodoSegmento cabeza;
    private NodoSegmento cola;
    private int longitud;

    Serpiente() {
        cabeza = null;
        cola = null;
        longitud = 0;
    }

    void insertarCabeza(int x, int y) {
        NodoSegmento nuevo = new NodoSegmento(x, y);
        if (cabeza == null) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            nuevo.siguiente = cabeza;
            cabeza.anterior = nuevo;
            cabeza = nuevo;
        }
        longitud++;
    }

    void eliminarCola() {
        if (cola == null) {
            return;
        }
        if (cabeza == cola) {
            cabeza = null;
            cola = null;
        } else {
            NodoSegmento vieja = cola;
            cola = cola.anterior;
            cola.siguiente = null;   // el nodo viejo queda sin referencias entrantes
            vieja.anterior = null;   // y sin referencias salientes: el GC lo recoge
        }
        longitud--;
    }

    void crecer(int x, int y) {
        insertarCabeza(x, y);
    }


    boolean contiene(int x, int y) {
        NodoSegmento actual = cabeza;
        while (actual != null) {
            if (actual.x == x && actual.y == y) {
                return true;
            }
            actual = actual.siguiente;
        }
        return false;
    }

    NodoSegmento getCabeza() { return cabeza; }
    int getLongitud() { return longitud; }
}

public class JuegoSerpiente {
    static final int ANCHO = 20;
    static final int ALTO = 15;
    static final int PUNTOS_POR_FRUTA = 10;
    static final int LONGITUD_INICIAL = 3;

    private final Serpiente serpiente = new Serpiente();
    private final Random azar = new Random();
    private int comidaX;
    private int comidaY;
    private int dx = 1; // dirección actual: inicia hacia la derecha
    private int dy = 0;
    private int puntaje = 0;


    void iniciar() {
        int cx = ANCHO / 2;
        int cy = ALTO / 2;
        // Se insertan de cola a cabeza para que la cabeza quede al frente.
        for (int i = LONGITUD_INICIAL - 1; i >= 0; i--) {
            serpiente.insertarCabeza(cx - i, cy);
        }
        generarComida();
    }

    void generarComida() {
        do {
            comidaX = azar.nextInt(ANCHO);
            comidaY = azar.nextInt(ALTO);
        } while (serpiente.contiene(comidaX, comidaY));
    }

    void dibujar() {
        char[][] tablero = new char[ALTO][ANCHO];
        for (int f = 0; f < ALTO; f++) {
            for (int c = 0; c < ANCHO; c++) {
                tablero[f][c] = ' ';
            }
        }
        tablero[comidaY][comidaX] = '*';

        NodoSegmento actual = serpiente.getCabeza();
        while (actual != null) {
            tablero[actual.y][actual.x] = (actual == serpiente.getCabeza()) ? '@' : 'o';
            actual = actual.siguiente;
        }

        StringBuilder sb = new StringBuilder();
        sb.append("\nPuntaje: ").append(puntaje)
          .append("   Longitud: ").append(serpiente.getLongitud()).append("\n");
        for (int c = 0; c < ANCHO + 2; c++) sb.append('#');
        sb.append('\n');
        for (int f = 0; f < ALTO; f++) {
            sb.append('#');
            for (int c = 0; c < ANCHO; c++) sb.append(tablero[f][c]);
            sb.append("#\n");
        }
        for (int c = 0; c < ANCHO + 2; c++) sb.append('#');
        sb.append('\n');
        System.out.print(sb);
    }


    boolean cambiarDireccion(char tecla) {
        int ndx = dx;
        int ndy = dy;
        switch (tecla) {
            case 'W': ndx = 0;  ndy = -1; break;
            case 'S': ndx = 0;  ndy = 1;  break;
            case 'A': ndx = -1; ndy = 0;  break;
            case 'D': ndx = 1;  ndy = 0;  break;
            default: return false;
        }
        // Anti-reversa: la nueva dirección no puede ser la opuesta a la actual.
        if (ndx == -dx && ndy == -dy) {
            return true; // tecla válida, pero se ignora el giro
        }
        dx = ndx;
        dy = ndy;
        return true;
    }


    boolean avanzar() {
        NodoSegmento cabeza = serpiente.getCabeza();
        int nx = cabeza.x + dx;
        int ny = cabeza.y + dy;

        // Colisión con los bordes
        if (nx < 0 || nx >= ANCHO || ny < 0 || ny >= ALTO) {
            return false;
        }

        boolean come = (nx == comidaX && ny == comidaY);

        if (come) {
            // Se verifica antes de crecer: la cola NO se mueve, así que sigue ocupando su celda.
            if (serpiente.contiene(nx, ny)) {
                return false;
            }
            serpiente.crecer(nx, ny);
            puntaje += PUNTOS_POR_FRUTA;
            if (serpiente.getLongitud() < ANCHO * ALTO) {
                generarComida();
            }
        } else {
            // Se libera la cola primero: la celda que deja la cola queda libre y es válida.
            serpiente.eliminarCola();
            if (serpiente.contiene(nx, ny)) {
                return false;
            }
            serpiente.insertarCabeza(nx, ny);
        }
        return true;
    }

    void jugar() {
        Scanner entrada = new Scanner(System.in);
        iniciar();
        System.out.println("=== SERPIENTE ===");
        System.out.println("W/A/S/D + Enter para mover, Enter solo para seguir recto, Q para salir.");

        while (true) {
            dibujar();

            if (serpiente.getLongitud() == ANCHO * ALTO) {
                System.out.println("¡Ganaste! Llenaste todo el tablero.");
                break;
            }

            System.out.print("Movimiento: ");
            if (!entrada.hasNextLine()) {
                break;
            }
            
            String linea = entrada.nextLine().trim().toUpperCase();

            if (!linea.isEmpty()) {
                char tecla = linea.charAt(0);
                if (tecla == 'Q') {
                    System.out.println("Saliste del juego.");
                    break;
                }

                if (!cambiarDireccion(tecla)) {
                    System.out.println("Tecla inválida. Usa W, A, S, D o Q.");
                    continue; // no se mueve la serpiente
                }
            }

            if (!avanzar()) {
                dibujar();
                System.out.println("¡GAME OVER! Puntaje final: " + puntaje + " | Longitud: " + serpiente.getLongitud());
                break;
            }
        }
        entrada.close();
    }

   public static void main(String[] args) {
      new JuegoSerpiente().jugar();
    }  
}