"use client";

import { useEffect, type ReactNode } from "react";
import { useRouter } from "next/navigation";
import { Encabezado } from "@/components/encabezado";
import { useSesion } from "@/context/sesion";

export default function LayoutPrivado({ children }: { children: ReactNode }) {
  const { usuario, cargando } = useSesion();
  const router = useRouter();

  useEffect(() => {
    if (!cargando && !usuario) router.replace("/login");
  }, [cargando, usuario, router]);

  if (cargando || !usuario) {
    return <p className="p-8 text-muted-foreground">Cargando...</p>;
  }

  return (
    <>
      <Encabezado />
      <main className="mx-auto w-full max-w-5xl flex-1 p-6">{children}</main>
    </>
  );
}