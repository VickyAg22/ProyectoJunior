// Validaciones de campos de formulario
export function validarNombreUsuario(valor: string): string | null {
  if (!valor.trim()) return "El nombre de usuario es obligatorio";
  if (/\s/.test(valor)) return "El nombre de usuario no puede contener espacios";
  if (valor.length > 50) return "El nombre de usuario no puede superar los 50 caracteres";
  return null;
}

export function validarEmail(valor: string): string | null {
  if (!valor.trim()) return "El email es obligatorio";
  if (!/^\S+@\S+\.\S+$/.test(valor)) return "El email no tiene un formato válido";
  if (valor.length > 100) return "El email no puede superar los 100 caracteres";
  return null;
}

export function validarContrasena(valor: string): string | null {
  if (valor.length < 6 || valor.length > 72) return "La contraseña debe tener entre 6 y 72 caracteres";
  if (/\s/.test(valor)) return "La contraseña no puede contener espacios";
  if (!/\d/.test(valor)) return "La contraseña debe tener al menos un número";
  if (!/[A-Z]/.test(valor)) return "La contraseña debe tener al menos una letra mayúscula";
  if (!/[!-\/:-@[-`{-~]/.test(valor)) return "La contraseña debe tener al menos un carácter especial";
  return null;
}