import { isPlatformBrowser } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, PLATFORM_ID, computed, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_URL } from '../config/api';
import { Usuario } from '../models/user';
import { TOKEN_KEY } from './auth.interceptor';

export interface DadosCadastro {
  name: string;
  email: string;
  password: string;
}

export type Resultado = { ok: true; user: Usuario } | { ok: false; erro: string };

/** Formato que a API devolve no login e no cadastro */
interface RespostaLogin {
  token: string;
  tipo: string;
  expiraEm: string;
  user: Usuario;
}

const SESSAO = 'epets.sessao.v1';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly browser = isPlatformBrowser(inject(PLATFORM_ID));

  private readonly _user = signal<Usuario | null>(this.lerSessao());

  readonly user = this._user.asReadonly();
  readonly logado = computed(() => this._user() !== null);
  readonly isAdmin = computed(() => this._user()?.role === 'admin');
  readonly iniciais = computed(() => {
    const nome = this._user()?.name.trim() ?? '';
    const partes = nome.split(/\s+/).filter(Boolean);
    if (!partes.length) return '';
    return (partes[0][0] + (partes.length > 1 ? partes[partes.length - 1][0] : '')).toUpperCase();
  });

  async login(email: string, senha: string, lembrar: boolean): Promise<Resultado> {
    try {
      const r = await firstValueFrom(
        this.http.post<RespostaLogin>(`${API_URL}/auth/login`, { email: email.trim().toLowerCase(), senha }),
      );
      this.abrirSessao(r, lembrar);
      return { ok: true, user: r.user };
    } catch (e) {
      return { ok: false, erro: this.mensagem(e, 'E-mail ou senha incorretos.') };
    }
  }

  async cadastrar(dados: DadosCadastro): Promise<Resultado> {
    try {
      const r = await firstValueFrom(
        this.http.post<RespostaLogin>(`${API_URL}/auth/cadastro`, {
          name: dados.name.trim(),
          email: dados.email.trim().toLowerCase(),
          password: dados.password,
        }),
      );
      this.abrirSessao(r, true);
      return { ok: true, user: r.user };
    } catch (e) {
      return { ok: false, erro: this.mensagem(e, 'Não foi possível criar a conta.') };
    }
  }

  async alterarSenha(atual: string, nova: string): Promise<{ ok: true } | { ok: false; erro: string }> {
    if (!this._user()) return { ok: false, erro: 'Entre na sua conta para alterar a senha.' };
    try {
      await firstValueFrom(this.http.put(`${API_URL}/auth/senha`, { atual, nova }));
      return { ok: true };
    } catch (e) {
      return { ok: false, erro: this.mensagem(e, 'Não foi possível alterar a senha.') };
    }
  }

    async redefinirSenha(email: string, nova: string, confirmacao: string): Promise<{ ok: true } | { ok: false; erro: string }> {
    try {
      await firstValueFrom(
        this.http.post(`${API_URL}/auth/esqueci-senha`, { email: email.trim().toLowerCase(), nova, confirmacao }),
      );
      return { ok: true };
    } catch (e) {
      return { ok: false, erro: this.mensagem(e, 'Não foi possível redefinir a senha.') };
    }
  }

  sair(): void {
    this._user.set(null);
    if (!this.browser) return;
    try {
      for (const s of [localStorage, sessionStorage]) {
        s.removeItem(SESSAO);
        s.removeItem(TOKEN_KEY);
      }
    } catch {}
  }

  /** Guarda o usuário e o token no mesmo lugar ("lembrar" = localStorage) */
  private abrirSessao(r: RespostaLogin, lembrar: boolean): void {
    this._user.set(r.user);
    if (!this.browser) return;
    try {
      const guarda = lembrar ? localStorage : sessionStorage;
      const outro = lembrar ? sessionStorage : localStorage;
      outro.removeItem(SESSAO);
      outro.removeItem(TOKEN_KEY);
      guarda.setItem(SESSAO, JSON.stringify(r.user));
      guarda.setItem(TOKEN_KEY, r.token);
    } catch {}
  }

  /** Só considera a pessoa logada se existir um token salvo */
  private lerSessao(): Usuario | null {
    if (!this.browser) return null;
    try {
      const guarda = localStorage.getItem(TOKEN_KEY)
        ? localStorage
        : sessionStorage.getItem(TOKEN_KEY)
          ? sessionStorage
          : null;
      const raw = guarda?.getItem(SESSAO);
      return raw ? (JSON.parse(raw) as Usuario) : null;
    } catch {
      return null;
    }
  }

  /** Transforma o erro da API ({ status, erro, detalhes }) em texto para a tela */
  private mensagem(e: unknown, padrao: string): string {
    if (e instanceof HttpErrorResponse) {
      if (e.status === 0) return 'Não foi possível falar com o servidor.';
      return e.error?.erro ?? padrao;
    }
    return padrao;
  }
}