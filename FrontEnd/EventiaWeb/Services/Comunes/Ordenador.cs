namespace EventiaWeb.Services.Comunes;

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
            if (indice >= 0 && criterios.Count == 1)
            {
                var actual = criterios[0];
                if (actual.Descendente == primeraDireccion)
                    criterios[0] = (columna, !actual.Descendente);
                else
                    criterios.Clear();
            }
            else
            {
                criterios.Clear();
                criterios.Add((columna, primeraDireccion));
            }
            return;
        }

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