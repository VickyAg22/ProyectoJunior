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
import { api, ErrorApi } from "@/lib/api";
import { validarContrasena, validarEmail, validarNombreUsuario } from "@/lib/validaciones";

type Errores = Partial<Record<"nombreUsuario" | "email" | "contrasena", string>>;

export default function PaginaRegistro() {
  const router = useRouter();
  const [nombreUsuario, setNombreUsuario] = useState("");
  const [email, setEmail] = useState("");
  const [contrasena, setContrasena] = useState("");
  const [errores, setErrores] = useState<Errores>({});
  const [enviando, setEnviando] = useState(false);

  async function enviar(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault();

    const erroresLocales: Errores = {
      nombreUsuario: validarNombreUsuario(nombreUsuario) ?? undefined,
      email: validarEmail(email) ?? undefined,
      contrasena: validarContrasena(contrasena) ?? undefined,
    };
    if (Object.values(erroresLocales).some(Boolean)) {
      setErrores(erroresLocales);
      return;
    }

    setErrores({});
    setEnviando(true);
    try {
      await api.registrar({ nombreUsuario, email, contrasena });
      toast.success("Cuenta creada. Ya podés iniciar sesión");
      router.push("/login");
    } catch (error) {
      if (!(error instanceof ErrorApi)) {
        toast.error("No se pudo crear la cuenta. Intentá de nuevo");
      } else if (error.estado === 409) {
        // El backend responde "Nombre de usuario existente" o "El email ya está registrado"
        if (error.message.toLowerCase().includes("email")) {
          setErrores({ email: error.message });
        } else {
          setErrores({ nombreUsuario: error.message });
        }
      } else if (error.estado === 400) {
        setErrores(error.detalles as Errores);
      } else {
        toast.error(error.message);
      }
    } finally {
      setEnviando(false);
    }
  }

  return (
    <Card className="w-full max-w-sm">
      <CardHeader>
        <CardTitle>Crear cuenta</CardTitle>
        <CardDescription>Registrate para gestionar tus proyectos y tareas</CardDescription>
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
            id="email"
            etiqueta="Email"
            type="email"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            error={errores.email}
            autoComplete="email"
          />
          <CampoFormulario
            id="contrasena"
            etiqueta="Contraseña"
            type="password"
            value={contrasena}
            onChange={(e) => setContrasena(e.target.value)}
            error={errores.contrasena}
            ayuda="Mínimo 6 caracteres, con un número, una mayúscula y un carácter especial"
            autoComplete="new-password"
          />
        </CardContent>
        <CardFooter className="flex flex-col gap-3">
          <Button type="submit" className="w-full" disabled={enviando}>
            {enviando ? "Creando cuenta..." : "Crear cuenta"}
          </Button>
          <p className="text-sm text-muted-foreground">
            ¿Ya tenés cuenta?{" "}
            <Link href="/login" className="underline">
              Iniciar sesión
            </Link>
          </p>
        </CardFooter>
      </form>
    </Card>
  );
}