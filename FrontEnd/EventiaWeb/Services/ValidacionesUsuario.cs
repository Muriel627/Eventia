using System.Text.RegularExpressions;

namespace EventiaWeb.Services;

// Validaciones de formato que se hacen ANTES de llamar al servidor (ahorran una ida y vuelta y dan
// feedback inmediato). El backend vuelve a validar todo: estas no sustituyen a las de Java.
public static partial class ValidacionesUsuario
{
    // 8 dígitos para personas; ORG + 5 dígitos para organizaciones estudiantiles (igual que CuentaBLImpl).
    [GeneratedRegex(@"^(\d{8}|ORG\d{5})$", RegexOptions.IgnoreCase)]
    private static partial Regex PatronCodigo();

    // Correo institucional: algo antes de la arroba y exactamente el dominio @pucp.edu.pe.
    [GeneratedRegex(@"^[A-Za-z0-9._%+\-]+@pucp\.edu\.pe$", RegexOptions.IgnoreCase)]
    private static partial Regex PatronCorreo();

    public static bool EsCodigoPucp(string? valor) => PatronCodigo().IsMatch((valor ?? "").Trim());

    public static bool EsCorreoPucp(string? valor) => PatronCorreo().IsMatch((valor ?? "").Trim());

    // Para el login: sirve el código o el correo institucional.
    public static bool EsIdentificadorPucp(string? valor) => EsCodigoPucp(valor) || EsCorreoPucp(valor);
}
