"use client";

import { useState, type FormEvent } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { toast } from "sonner";
import { CampoFormulario } from "@/components/campo-formulario";
import { Button } from "@/components/ui/button";
import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Label } from "@/components/ui/label";
import { ErrorApi } from "@/lib/api";
import { useSesion } from "@/context/sesion";

type Errores = Partial<Record<"nombreUsuario" | "contrasena", string>>;

export default function PaginaLogin() {
  const router = useRouter();
  const { iniciarSesion } = useSesion();
  const [nombreUsuario, setNombreUsuario] = useState("");
  const [contrasena, setContrasena] = useState("");
  const [recordarme, setRecordarme] = useState(false);
  const [errores, setErrores] = useState<Errores>({});
  const [enviando, setEnviando] = useState(false);

  async function enviar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();

    const erroresLocales: Errores = {
      nombreUsuario: nombreUsuario.trim() ? undefined : "Ingresá tu nombre de usuario",
      contrasena: contrasena ? undefined : "Ingresá tu contraseña",
    };
    if (Object.values(erroresLocales).some(Boolean)) {
      setErrores(erroresLocales);
      return;
    }

    setErrores({});
    setEnviando(true);
    try {
  await iniciarSesion(nombreUsuario.trim(), contrasena, recordarme);    } catch (error) {
      if (error instanceof ErrorApi && error.estado === 401) {
        toast.error("Usuario o contraseña incorrectos");
      } else if (error instanceof ErrorApi) {
        toast.error(error.message);
      } else {
        toast.error("No se pudo iniciar sesión. Intentá de nuevo");
      }
    } finally {
      setEnviando(false);
    }
  }

  return (
    <Card className="w-full max-w-sm">
      <CardHeader>
        <CardTitle>Iniciar sesión</CardTitle>
        <CardDescription>Ingresá para ver tus proyectos y tareas</CardDescription>
      </CardHeader>
      <form onSubmit={enviar} noValidate className="flex flex-col gap-6">
        <CardContent className="space-y-4">
          <CampoFormulario
            id="nombreUsuario"
            etiqueta="Nombre de usuario"
            value={nombreUsuario}
            onChange={(e) => setNombreUsuario(e.target.value)}
            error={errores.nombreUsuario}
            autoComplete="username"
          />
          <CampoFormulario
            id="contrasena"
            etiqueta="Contraseña"
            type="password"
            value={contrasena}
            onChange={(e) => setContrasena(e.target.value)}
            error={errores.contrasena}
            autoComplete="current-password"
          />
          <div className="flex items-center gap-2">
            <input
              id="recordarme"
              type="checkbox"
              checked={recordarme}
              onChange={(e) => setRecordarme(e.target.checked)}
              className="size-4"
            />
            <Label htmlFor="recordarme">Recordarme en este dispositivo</Label>
          </div>
        </CardContent>
        <CardFooter className="flex flex-col gap-3">
          <Button type="submit" className="w-full" disabled={enviando}>
            {enviando ? "Ingresando..." : "Iniciar sesión"}
          </Button>
          <p className="text-sm text-muted-foreground">
            ¿No tenés cuenta?{" "}
            <Link href="/registro" className="underline">
              Crear cuenta
            </Link>
          </p>
        </CardFooter>
      </form>
    </Card>
  );
}