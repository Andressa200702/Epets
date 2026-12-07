import { HttpErrorResponse } from '@angular/common/http';

/** Transforma o erro da API ({ status, erro, detalhes }) em texto para a tela */
export function mensagemErro(e: unknown, padrao = 'Algo deu errado. Tente de novo.'): string {
  if (e instanceof HttpErrorResponse) {
    if (e.status === 0) return 'Não foi possível falar com o servidor.';
    if (e.status === 401) return 'Sua sessão expirou. Entre na sua conta novamente.';
    if (e.status === 403) return 'Você não tem permissão para fazer isso.';
    const detalhes: string[] = e.error?.detalhes ?? [];
    return [e.error?.erro, ...detalhes].filter(Boolean).join(' — ') || padrao;
  }
  return padrao;
}