import { AbstractControl, ValidationErrors } from '@angular/forms';

/**
 * Nome de pessoa ou de produto: só letras (com acento), espaços, ponto, apóstrofo e hífen,
 * sem números, e com pelo menos 3 letras. O campo vazio fica por conta do Validators.required.
 */
export function nomeValido(c: AbstractControl): ValidationErrors | null {
  const v = String(c.value ?? '').trim();
  if (!v) return null;
  if (/\d/.test(v)) return { numeros: true };
  if (!/^[\p{L} .'-]+$/u.test(v)) return { simbolos: true };
  if ((v.match(/\p{L}/gu) ?? []).length < 3) return { curto: true };
  return null;
}
