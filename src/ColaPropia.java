import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class ColaPropia<T> {

    private static class ColaSimple<T> {
        private static class Nodo<T> {
            T dato;
            Nodo<T> siguiente;

            Nodo(T dato) {
                this.dato = dato;
            }
        }

        private Nodo<T> frente;
        private Nodo<T> fin;

        boolean estaVacia() {
            return frente == null;
        }

        void encolar(T dato) {
            Nodo<T> nuevo = new Nodo<>(dato);
            if (estaVacia()) {
                frente = fin = nuevo;
            } else {
                fin.siguiente = nuevo;
                fin = nuevo;
            }
        }

        T desencolar() {
            if (estaVacia()) return null;
            T dato = frente.dato;
            frente = frente.siguiente;
            if (frente == null) fin = null;
            return dato;
        }

        void recorrer(Consumer<T> accion) {
            for (Nodo<T> actual = frente; actual != null; actual = actual.siguiente) {
                accion.accept(actual.dato);
            }
        }
    }

    private final ColaSimple<T> colaOro = new ColaSimple<>();
    private final ColaSimple<T> colaPlata = new ColaSimple<>();
    private final ColaSimple<T> colaBronce = new ColaSimple<>();

    private int oroConsecutivos = 0;
    private int vecesReglaPlata = 0;

    public boolean estaVacia() {
        return colaOro.estaVacia() && colaPlata.estaVacia() && colaBronce.estaVacia();
    }

    public void encolar(T dato, int prioridad) {
        switch (prioridad) {
            case 1 -> colaOro.encolar(dato);
            case 2 -> colaPlata.encolar(dato);
            default -> colaBronce.encolar(dato);
        }
    }

    public T desencolar() {
        if (estaVacia()) return null;

        if (vecesReglaPlata >= 2 && !colaBronce.estaVacia()) {
            vecesReglaPlata = 0;
            oroConsecutivos = 0;
            return colaBronce.desencolar();
        }


        if (oroConsecutivos >= 5 && !colaOro.estaVacia() && !colaPlata.estaVacia()) {
            oroConsecutivos = 0;
            vecesReglaPlata++;
            return colaPlata.desencolar();
        }

        if (!colaOro.estaVacia()) {
            oroConsecutivos++;
            return colaOro.desencolar();
        }
        if (!colaPlata.estaVacia()) {
            oroConsecutivos = 0;
            return colaPlata.desencolar();
        }

        oroConsecutivos = 0;
        vecesReglaPlata = 0;
        return colaBronce.desencolar();
    }
    public void recorrer(BiConsumer<T, Integer> accion) {
        colaOro.recorrer(dato -> accion.accept(dato, 1));
        colaPlata.recorrer(dato -> accion.accept(dato, 2));
        colaBronce.recorrer(dato -> accion.accept(dato, 3));
    }

    public int getOroConsecutivos() {
        return oroConsecutivos;
    }

    public int getVecesReglaPlata() {
        return vecesReglaPlata;
    }

    @Override
    public String toString() {
        if (estaVacia()) return "Vacía";
        StringBuilder sb = new StringBuilder();
        recorrer((dato, prioridad) -> {
            String cat = switch (prioridad) {
                case 1 -> "Oro";
                case 2 -> "Plata";
                default -> "Bronce";
            };
            if (!sb.isEmpty()) sb.append(" -> ");
            sb.append(dato).append(" (").append(cat).append(")");
        });
        return sb.toString();
    }
}