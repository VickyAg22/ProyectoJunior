"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { Button } from "@/components/ui/button";
import { useSesion } from "@/context/sesion";

// Componente para el encabezado de la aplicación, con el nombre de usuario y un botón para cerrar sesión
export function Encabezado() {
  const { usuario, cerrarSesion } = useSesion();
  const router = useRouter();

  async function salir() {
    await cerrarSesion();
    router.replace("/login");
  }

  return (
    <header className="border-b">
      <div className="mx-auto flex h-14 w-full max-w-5xl items-center justify-between px-6">
        <Link href="/proyectos" className="font-semibold">
          Gestor de proyectos
        </Link>
        <div className="flex items-center gap-3">
          <span className="text-sm text-muted-foreground">{usuario?.nombreUsuario}</span>
          <Button variant="outline" size="sm" onClick={salir}>
            Cerrar sesión
          </Button>
        </div>
      </div>
    </header>
  );
}