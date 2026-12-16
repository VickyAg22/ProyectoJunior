import type { Usuario } from "@/lib/tipos";

// Error con el mensaje que manda el backend (campo "mensaje") y el código HTTP
export class ErrorApi extends Error {
  constructor(
    public estado: number,
    mensaje: string,
    public detalles: Record<string, string> = {},
  ) {
    super(mensaje);
  }
}

async function pedir<T>(ruta: string, opciones: RequestInit = {}): Promise<T> {
  const respuesta = await fetch(ruta, opciones);

  if (!respuesta.ok) {
    let mensaje = "Ocurrió un error inesperado";
    let detalles: Record<string, string> = {};
    try {
      const cuerpo = await respuesta.json();
      mensaje = cuerpo.mensaje ?? mensaje;
      detalles = cuerpo.detalles ?? {};
    } catch {
      // La respuesta no tenía cuerpo JSON (por ejemplo, un 401 del login)
    }
    throw new ErrorApi(respuesta.status, mensaje, detalles);
  }

  const texto = await respuesta.text();
  return (texto ? JSON.parse(texto) : undefined) as T;
}

function enJson(cuerpo: unknown): RequestInit {
  return {
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(cuerpo),
  };
}

export const api = {
  yo: () => pedir<Usuario>("/api/auth/yo"),

  registrar: (datos: { nombreUsuario: string; email: string; contrasena: string }) =>
    pedir<Usuario>("/api/auth/registro", { method: "POST", ...enJson(datos) }),

  // El login del backend recibe un formulario, no JSON
  iniciarSesion: (nombreUsuario: string, contrasena: string, recordarme: boolean) => {
    const cuerpo = new URLSearchParams({ nombreUsuario, contrasena });
    if (recordarme) cuerpo.set("recordarme", "true");
    return pedir<void>("/api/auth/login", { method: "POST", body: cuerpo });
  },

  cerrarSesion: () => pedir<void>("/api/auth/logout", { method: "POST" }),
};