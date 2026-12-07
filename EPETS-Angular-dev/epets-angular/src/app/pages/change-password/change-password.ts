import { Component, inject, signal } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  Validators,
} from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';

function novaDiferente(g: AbstractControl): ValidationErrors | null {
  const atual = g.get('atual')?.value;
  const nova = g.get('nova')?.value;
  return atual && nova && atual === nova ? { igual: true } : null;
}

function senhasIguais(g: AbstractControl): ValidationErrors | null {
  return g.get('nova')?.value === g.get('confirmar')?.value ? null : { diferentes: true };
}

@Component({
  selector: 'app-change-password',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './change-password.html',
  styleUrl: './change-password.css',
})
export class ChangePassword {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);

  protected readonly form = this.fb.nonNullable.group(
    {
      atual: ['', [Validators.required]],
      nova: ['', [Validators.required, Validators.minLength(6)]],
      confirmar: ['', [Validators.required]],
    },
    { validators: [novaDiferente, senhasIguais] },
  );

  protected readonly verSenha = signal(false);
  protected readonly enviando = signal(false);
  protected readonly erro = signal('');
  protected readonly sucesso = signal(false);
  protected readonly tentou = signal(false);

  protected invalido(nome: 'atual' | 'nova' | 'confirmar'): boolean {
    const c = this.form.controls[nome];
    return c.invalid && (c.touched || this.tentou());
  }

  protected async salvar(): Promise<void> {
    this.tentou.set(true);
    this.erro.set('');
    this.sucesso.set(false);

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.enviando.set(true);
    const v = this.form.getRawValue();
    const r = await this.auth.alterarSenha(v.atual, v.nova);
    this.enviando.set(false);

    if (!r.ok) {
      this.erro.set(r.erro);
      return;
    }

    this.sucesso.set(true);
    this.tentou.set(false);
    this.form.reset();
  }
}
