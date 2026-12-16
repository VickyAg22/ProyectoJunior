export type EstadoPrivacidad = "PUBLICO" | "PRIVADO";
export type RolEnProyecto = "ADMINISTRADOR" | "COLABORADOR" | "EXTERNO";

// Interfaces para los datos que se reciben del backend

export interface Usuario {
  id: number;
  nombreUsuario: string;
  email: string;
}

export interface Proyecto {
  id: number;
  nombreProyecto: string;
  descripcion: string | null;
  estadoPrivacidad: EstadoPrivacidad;
  fechaCreacion: string;
  creador: string;
  administrador: string;
}

export interface ProyectoDetalle extends Proyecto {
  colaboradores: string[];
  rolUsuario: RolEnProyecto;
}

export interface Tarea {
  id: number;
  nombreTarea: string;
  descripcion: string;
  responsable: string | null;
}

export interface Comentario {
  id: number;
  descripcion: string;
  fechaCreacion: string;
  creador: string;
}

export interface Archivo {
  id: number;
  nombreOriginal: string;
  tipo: string;
  fechaSubida: string;
  subidoPor: string;
}