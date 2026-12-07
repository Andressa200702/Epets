import { AbstractControl, ValidationErrors } from '@angular/forms';

const soNumeros = (v: string) => v.replace(/\D/g, '');

export function formatarCep(valor: string): string {
  const d = soNumeros(valor).slice(0, 8);
  return d.length > 5 ? `${d.slice(0, 5)}-${d.slice(5)}` : d;
}

export function formatarTelefone(valor: string): string {
  const d = soNumeros(valor).slice(0, 11);
  if (d.length === 0) return '';
  if (d.length <= 2) return `(${d}`;
  if (d.length <= 6) return `(${d.slice(0, 2)}) ${d.slice(2)}`;
  if (d.length <= 10) return `(${d.slice(0, 2)}) ${d.slice(2, 6)}-${d.slice(6)}`;
  return `(${d.slice(0, 2)}) ${d.slice(2, 7)}-${d.slice(7)}`;
}

export function cepValido(c: AbstractControl): ValidationErrors | null {
  return soNumeros(String(c.value ?? '')).length === 8 ? null : { cep: true };
}

export function telefoneValido(c: AbstractControl): ValidationErrors | null {
  const d = soNumeros(String(c.value ?? ''));
  if (d.length !== 10 && d.length !== 11) return { telefone: true };
  if (Number(d.slice(0, 2)) < 11) return { telefone: true };
  if (d.length === 11 && d[2] !== '9') return { telefone: true };
  return null;
}
