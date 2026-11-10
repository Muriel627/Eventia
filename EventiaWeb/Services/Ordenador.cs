namespace EventiaWeb.Services;

// =====================================================================
// ORDENAMIENTO MULTICRITERIO DE TABLAS
//
// Criterio para combinar varios órdenes sin conflictos:
// 1) Los FILTROS se aplican primero y el ORDEN después, sobre el resultado.
//    Así filtrar nunca "pelea" con ordenar: cambiar un filtro conserva el orden.
// 2) Clic normal: ordena SOLO por esa columna (reemplaza los criterios).
//    Clics seguidos en la misma columna: ascendente → descendente → sin orden.
// 3) Mayús + clic (o el interruptor "Varios criterios", útil en celular):
//    AGREGA la columna como criterio de desempate. El primer criterio manda;
//    el segundo solo decide entre filas que empatan en el primero, etc.
// 4) Máximo 3 criterios a la vez: con más, el orden deja de ser legible.
// =====================================================================

// Interfaz no genérica para que el encabezado no necesite conocer el tipo de fila.
public interface IOrdenable
{
    IReadOnlyList<(string Columna, bool Descendente)> Criterios { get; }
    bool Multiple { get; set; }
    int Prioridad(string columna);
    bool? EsDescendente(string columna);
    void Alternar(string columna, bool agregar);
    void Quitar(string columna);
    void Limpiar();
}

public class Ordenador<T> : IOrdenable
{
    public const int MaximoCriterios = 3;

    private readonly Dictionary<string, Func<T, IComparable?>> claves;
    private readonly HashSet<string> descendentePrimero;
    private readonly List<(string Columna, bool Descendente)> criterios = new();

    public IReadOnlyList<(string Columna, bool Descendente)> Criterios => criterios;
    public bool Multiple { get; set; }

    /// <param name="claves">Columna → valor por el que se ordena.</param>
    /// <param name="descendentePrimero">Columnas cuyo primer clic ordena de mayor a menor (puntaje, fechas).</param>
    public Ordenador(Dictionary<string, Func<T, IComparable?>> claves, params string[] descendentePrimero)
    {
        this.claves = claves;
        this.descendentePrimero = new HashSet<string>(descendentePrimero);
    }

    public int Prioridad(string columna)
    {
        var indice = criterios.FindIndex(c => c.Columna == columna);
        return indice < 0 ? 0 : indice + 1;
    }

    public bool? EsDescendente(string columna)
    {
        var indice = criterios.FindIndex(c => c.Columna == columna);
        return indice < 0 ? null : criterios[indice].Descendente;
    }

    public void Alternar(string columna, bool agregar)
    {
        if (!claves.ContainsKey(columna)) return;

        var primeraDireccion = descendentePrimero.Contains(columna);
        var indice = criterios.FindIndex(c => c.Columna == columna);
        var multiple = agregar || Multiple;

        if (!multiple)
        {
            // Modo simple: una sola columna manda.
            if (indice >= 0 && criterios.Count == 1)
            {
                var actual = criterios[0];
                if (actual.Descendente == primeraDireccion)
                    criterios[0] = (columna, !actual.Descendente);  // segundo clic: invierte
                else
                    criterios.Clear();                               // tercer clic: sin orden
            }
            else
            {
                criterios.Clear();
                criterios.Add((columna, primeraDireccion));
            }
            return;
        }

        // Modo varios criterios: la columna se agrega como desempate.
        if (indice < 0)
        {
            if (criterios.Count >= MaximoCriterios) criterios.RemoveAt(criterios.Count - 1);
            criterios.Add((columna, primeraDireccion));
        }
        else if (criterios[indice].Descendente == primeraDireccion)
        {
            criterios[indice] = (columna, !primeraDireccion);
        }
        else
        {
            criterios.RemoveAt(indice);
        }
    }

    public void Quitar(string columna) => criterios.RemoveAll(c => c.Columna == columna);

    public void Limpiar() => criterios.Clear();

    // Aplica los criterios en orden de prioridad. Sin criterios, respeta el orden original.
    public List<T> Aplicar(IEnumerable<T> datos)
    {
        if (criterios.Count == 0) return datos.ToList();

        IOrderedEnumerable<T>? ordenado = null;
        var comparador = Comparer<IComparable?>.Default;

        foreach (var (columna, descendente) in criterios)
        {
            var clave = claves[columna];
            ordenado = ordenado is null
                ? (descendente ? datos.OrderByDescending(clave, comparador) : datos.OrderBy(clave, comparador))
                : (descendente ? ordenado.ThenByDescending(clave, comparador) : ordenado.ThenBy(clave, comparador));
        }
        return ordenado!.ToList();
    }

    // Peso lógico de los estados para que "ordenar por estado" tenga sentido
    // (primero lo que requiere acción) y no sea un simple orden alfabético.
    public static int PesoEstado(string? estado) => estado switch
    {
        "PENDIENTE" => 0,
        "APROBADO" => 1,
        "REPROGRAMADO" => 2,
        "RECHAZADO" => 3,
        "CANCELADO" => 4,
        "TERMINADO" => 5,
        _ => 9
    };
}