"use client";

import { useEffect, type ReactNode } from "react";
import { useRouter } from "next/navigation";
import { useSesion } from "@/context/sesion";

// Layout público que se utiliza para las páginas de login y registro. Si el usuario ya está autenticado, lo redirige a la página de proyectos.
export default function LayoutPublico({ children }: { children: ReactNode }) {
  const { usuario, cargando } = useSesion();
  const router = useRouter();

  useEffect(() => {
    if (!cargando && usuario) router.replace("/proyectos");
  }, [cargando, usuario, router]);

  return <main className="flex flex-1 items-center justify-center p-6">{children}</main>;
}