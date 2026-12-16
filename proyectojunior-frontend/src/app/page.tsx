"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useSesion } from "@/context/sesion";

// Página de inicio que redirige al usuario a la página de proyectos si está autenticado, o a la página de login si no lo está
export default function Inicio() {
  const { usuario, cargando } = useSesion();
  const router = useRouter();

  useEffect(() => {
    if (!cargando) router.replace(usuario ? "/proyectos" : "/login");
  }, [cargando, usuario, router]);

  return <p className="p-8 text-muted-foreground">Cargando...</p>;
}