using System.Text.RegularExpressions;

namespace EventiaWeb.Services.Autenticacion;


public static partial class ValidacionesUsuario
{
    [GeneratedRegex(@"^(\d{8}|ORG\d{5})$", RegexOptions.IgnoreCase)]
    private static partial Regex PatronCodigo();

    [GeneratedRegex(@"^[A-Za-z0-9._%+\-]+@pucp\.edu\.pe$", RegexOptions.IgnoreCase)]
    private static partial Regex PatronCorreo();

    public static bool EsCodigoPucp(string? valor) => PatronCodigo().IsMatch((valor ?? "").Trim());

    public static bool EsCorreoPucp(string? valor) => PatronCorreo().IsMatch((valor ?? "").Trim());

    public static bool EsIdentificadorPucp(string? valor) => EsCodigoPucp(valor) || EsCorreoPucp(valor);
}
