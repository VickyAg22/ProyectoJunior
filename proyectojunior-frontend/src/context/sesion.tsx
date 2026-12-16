"use client";

import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from "react";
import { api } from "@/lib/api";
import type { Usuario } from "@/lib/tipos";

interface ContextoSesion {
  usuario: Usuario | null;
  cargando: boolean;
  iniciarSesion: (nombreUsuario: string, contrasena: string, recordarme: boolean) => Promise<void>;
  cerrarSesion: () => Promise<void>;
}

const Contexto = createContext<ContextoSesion | null>(null);

export function ProveedorSesion({ children }: { children: ReactNode }) {
  const [usuario, setUsuario] = useState<Usuario | null>(null);
  const [cargando, setCargando] = useState(true);

  // Al abrir la aplicación se pregunta al backend si ya hay una sesión iniciada.
  // La bandera "activo" evita actualizar el estado si el componente ya se desmontó.
  useEffect(() => {
    let activo = true;
    api
      .yo()
      .then((u) => activo && setUsuario(u))
      .catch(() => activo && setUsuario(null))
      .finally(() => activo && setCargando(false));
    return () => {
      activo = false;
    };
  }, []);

  const iniciarSesion = useCallback(
    async (nombreUsuario: string, contrasena: string, recordarme: boolean) => {
      await api.iniciarSesion(nombreUsuario, contrasena, recordarme);
      setUsuario(await api.yo());
    },
    [],
  );

  const cerrarSesion = useCallback(async () => {
    try {
      await api.cerrarSesion();
    } finally {
      setUsuario(null);
    }
  }, []);

  const valor = useMemo(
    () => ({ usuario, cargando, iniciarSesion, cerrarSesion }),
    [usuario, cargando, iniciarSesion, cerrarSesion],
  );

  return <Contexto.Provider value={valor}>{children}</Contexto.Provider>;
}

export function useSesion() {
  const contexto = useContext(Contexto);
  if (!contexto) {
    throw new Error("useSesion debe usarse dentro de ProveedorSesion");
  }
  return contexto;
}