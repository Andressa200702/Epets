import { AbstractControl, ValidationErrors } from '@angular/forms';

export function cpfValido(c: AbstractControl): ValidationErrors | null {
  const n = String(c.value ?? '').replace(/\D/g, '');

  if (n.length !== 11 || /^(\d)\1{10}$/.test(n)) return { cpf: true };

  const dv = (len: number) => {
    let soma = 0;
    for (let i = 0; i < len; i++) soma += Number(n[i]) * (len + 1 - i);
    const r = (soma * 10) % 11;
    return r === 10 ? 0 : r;
  };

  return dv(9) === Number(n[9]) && dv(10) === Number(n[10]) ? null : { cpf: true };
}

export function formatarCpf(valor: string): string {
  return valor
    .replace(/\D/g, '')
    .slice(0, 11)
    .replace(/^(\d{3})(\d)/, '$1.$2')
    .replace(/^(\d{3})\.(\d{3})(\d)/, '$1.$2.$3')
    .replace(/\.(\d{3})(\d)/, '.$1-$2');
}
