import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, effect, inject, untracked } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';
import { OrderService } from '../../services/orders';

@Component({
  selector: 'app-my-orders',
  imports: [RouterLink, CurrencyPipe, DatePipe],
  templateUrl: './my-orders.html',
  styleUrl: './my-orders.css',
})
export class MyOrders {
  private readonly auth = inject(AuthService);
  private readonly orders = inject(OrderService);

  protected readonly lista = this.orders.meus;
  protected readonly carregando = this.orders.carregandoMeus;

  constructor() {
    // Busca os pedidos quando a tela abre (e de novo se a pessoa entrar na conta)
    effect(() => {
      if (this.auth.logado()) untracked(() => this.orders.carregarMeus());
    });
  }

  protected pagamento(p: string, parcelas?: number, final?: string): string {
    if (p === 'pix') return 'Pix';
    if (p === 'cartao') return `Cartão de crédito${final ? ' final ' + final : ''}${parcelas && parcelas > 1 ? ' em ' + parcelas + 'x' : ''}`;
    return 'Dinheiro na entrega/retirada';
  }
}