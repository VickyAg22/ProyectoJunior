import type { ComponentProps } from "react";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";

// Componente para un campo de formulario con etiqueta, input y mensaje de error o ayuda
interface Props extends ComponentProps<typeof Input> {
  etiqueta: string;
  error?: string;
  ayuda?: string;
}

export function CampoFormulario({ id, etiqueta, error, ayuda, ...resto }: Props) {
  return (
    <div className="space-y-2">
      <Label htmlFor={id}>{etiqueta}</Label>
      <Input id={id} aria-invalid={!!error} {...resto} />
      {error ? (
        <p className="text-sm text-destructive">{error}</p>
      ) : (
        ayuda && <p className="text-sm text-muted-foreground">{ayuda}</p>
      )}
    </div>
  );
}