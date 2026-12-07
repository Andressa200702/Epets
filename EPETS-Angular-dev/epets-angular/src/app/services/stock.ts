import { HttpClient } from '@angular/common/http';
import { Injectable, effect, inject, signal, untracked } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_URL } from '../config/api';
import { Movement, MovementType } from '../models/product';
import { mensagemErro } from '../utils/erro.api';
import { AuthService } from './auth';
import { ProductService } from './products';

@Injectable({ providedIn: 'root' })
export class StockService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);
  private readonly products = inject(ProductService);

  private readonly _list = signal<Movement[]>([]);
  readonly list = this._list.asReadonly();

  constructor() {
    // Só admin pode ver as movimentações: carrega quando o admin entra e limpa quando sai
    effect(() => {
      const admin = this.auth.isAdmin();
      untracked(() => (admin ? this.carregar() : this._list.set([])));
    });
  }

  async carregar(): Promise<void> {
    try {
      this._list.set(await firstValueFrom(this.http.get<Movement[]>(`${API_URL}/admin/movimentacoes`)));
    } catch (e) {
      console.error('[StockService] erro ao carregar movimentações', e);
    }
  }

  /** Registra a movimentação na API. Devolve null se deu certo, ou a mensagem de erro. */
  async register(productId: string, type: MovementType, quantity: number, reason: string): Promise<string | null> {
    // Conferências rápidas antes de chamar a API (o backend confere de novo)
    const p = this.products.byId(productId);
    if (!p) return 'Produto não encontrado.';
    if (!Number.isFinite(quantity) || quantity < 0 || (type !== 'Ajuste' && quantity === 0)) return 'Informe uma quantidade válida.';
    if (type === 'Saída' && quantity > p.stock) return `Estoque insuficiente: só há ${p.stock} un. de "${p.name}".`;

    try {
      const mov = await firstValueFrom(
        this.http.post<Movement>(`${API_URL}/admin/movimentacoes`, {
          productId,
          type,
          quantity,
          reason: reason.trim() || '—',
        }),
      );
      this._list.update((l) => [mov, ...l]);
      this.products.recarregar(); // busca o estoque novo no banco
      return null;
    } catch (e) {
      return mensagemErro(e, 'Não foi possível registrar a movimentação.');
    }
  }
}