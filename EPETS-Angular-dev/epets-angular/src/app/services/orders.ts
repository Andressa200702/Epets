import { HttpClient } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { API_URL } from '../config/api';
import { Order } from '../models/product';
import { ProductService } from './products';

@Injectable({ providedIn: 'root' })
export class OrderService {
  private readonly http = inject(HttpClient);
  private readonly products = inject(ProductService);

  /** Pedidos já vistos nesta visita (para a tela de confirmação não buscar de novo) */
  private readonly _orders = signal<Order[]>([]);
  /** Pedidos da conta logada ("Meus pedidos") */
  private readonly _meus = signal<Order[]>([]);

  readonly orders = this._orders.asReadonly();
  readonly meus = this._meus.asReadonly();
  readonly carregandoMeus = signal(false);

  byId(id: string): Order | undefined {
    return this._orders().find((o) => o.id === id);
  }

  /** Cria o pedido na API. O backend gera o id, recalcula os valores e dá baixa no estoque. */
  async create(data: Omit<Order, 'id' | 'date'>): Promise<Order> {
    const order = await firstValueFrom(this.http.post<Order>(`${API_URL}/pedidos`, data));
    this.guardar(order);
    this.products.recarregar(); // o estoque mudou no banco
    return order;
  }

  /** Busca um pedido pelo id (usado na confirmação, por exemplo depois de um F5) */
  async carregarPedido(id: string): Promise<void> {
    try {
      const order = await firstValueFrom(this.http.get<Order>(`${API_URL}/pedidos/${encodeURIComponent(id)}`));
      this.guardar(order);
    } catch (e) {
      console.error('[OrderService] pedido não encontrado', e);
    }
  }

  /** Busca os pedidos da conta logada */
  async carregarMeus(): Promise<void> {
    this.carregandoMeus.set(true);
    try {
      this._meus.set(await firstValueFrom(this.http.get<Order[]>(`${API_URL}/pedidos/meus`)));
    } catch (e) {
      console.error('[OrderService] erro ao carregar meus pedidos', e);
      this._meus.set([]);
    } finally {
      this.carregandoMeus.set(false);
    }
  }

  private guardar(order: Order): void {
    this._orders.update((l) => [order, ...l.filter((o) => o.id !== order.id)]);
  }
}