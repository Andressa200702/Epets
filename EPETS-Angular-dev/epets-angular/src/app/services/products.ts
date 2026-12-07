import { HttpClient } from '@angular/common/http';
import { Injectable, computed, effect, inject, signal, untracked } from '@angular/core';
import { API_URL } from '../config/api';
import { Product } from '../models/product';
import { AuthService } from './auth';
import { firstValueFrom } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class ProductService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);

  // Começa vazia: os produtos chegam da API
  private readonly _items = signal<Product[]>([]);

  readonly items = this._items.asReadonly();
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);

  readonly featured = computed(() => this._items().filter((p) => p.featured));

  readonly totalUnits = computed(() => this._items().reduce((s, p) => s + p.stock, 0));
  // O catálogo público não traz "cost", então usamos 0 para não virar NaN
  readonly stockValue = computed(() => this._items().reduce((s, p) => s + p.stock * (p.cost ?? 0), 0));
  readonly outOfStock = computed(() => this._items().filter((p) => p.stock === 0));
  readonly lowStock = computed(() => this._items().filter((p) => p.stock > 0 && p.stock <= p.minStock));
  readonly needAttention = computed(() =>
    this._items()
      .filter((p) => p.stock <= p.minStock)
      .sort((a, b) => a.stock - b.stock),
  );
  readonly stockByCategory = computed(() => {
    const map = new Map<string, number>();
    for (const p of this._items()) map.set(p.category, (map.get(p.category) ?? 0) + p.stock);
    return [...map.entries()].map(([label, value]) => ({ label, value })).sort((a, b) => b.value - a.value);
  });

 constructor() {
  //roda no início e toda vez que alguém entra ou sai como admin
  effect(() => {
    const admin = this.auth.isAdmin();
    untracked(() => this.carregar(admin));
  });
}

  /** Busca os produtos na API. admin = true usa a rota do painel (com custo). */
  carregar(admin = false): void {
    this.carregando.set(true);
    const rota = admin ? `${API_URL}/admin/produtos` : `${API_URL}/produtos`;

    this.http.get<Product[]>(rota).subscribe({
      next: (lista) => {
        this._items.set(lista);
        this.erro.set(null);
        this.carregando.set(false);
      },
      error: (e) => {
        console.error('[ProductService] erro ao carregar produtos', e);
        this.erro.set('Não foi possível carregar os produtos. O backend está rodando?');
        this.carregando.set(false);
      },
    });
  }

    /** Busca os produtos de novo, usando a rota certa para quem está logado */
  recarregar(): void {
    this.carregar(this.auth.isAdmin());
  }

  byId(id: string): Product | undefined {
    return this._items().find((p) => p.id === id);
  }

  related(p: Product, limit = 4): Product[] {
    return this._items()
      .filter((x) => x.id !== p.id && x.pet === p.pet)
      .sort((a, b) => Number(b.category === p.category) - Number(a.category === p.category))
      .slice(0, limit);
  }

  /** Cadastra um produto novo na API (o id é gerado pelo backend) */
  async add(data: Omit<Product, 'id'>): Promise<Product> {
    const novo = await firstValueFrom(this.http.post<Product>(`${API_URL}/admin/produtos`, data));
    this._items.update((l) => [novo, ...l]);
    return novo;
  }

  /** Atualiza um produto na API */
  async update(id: string, data: Partial<Product>): Promise<void> {
    const atual = this.byId(id);
    if (!atual) throw new Error('Produto não encontrado.');
    const enviado = { ...atual, ...data, id };
    const resposta = await firstValueFrom(this.http.put<Product | null>(`${API_URL}/admin/produtos/${id}`, enviado));
    const final = resposta ?? enviado;
    this._items.update((l) => l.map((p) => (p.id === id ? final : p)));
  }

  /** "Exclui" o produto: a API só esconde ele da loja (ativo = 0) */
  async remove(id: string): Promise<void> {
    await firstValueFrom(this.http.delete(`${API_URL}/admin/produtos/${id}`));
    this._items.update((l) => l.filter((p) => p.id !== id));
  }
}
