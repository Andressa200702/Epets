import { Component, inject, signal } from '@angular/core';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../services/auth';

function senhasIguais(g: AbstractControl): ValidationErrors | null {
  return g.get('nova')?.value === g.get('confirmar')?.value ? null : { diferentes: true };
}

@Component({
  selector: 'app-forgot-password',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './forgot-password.html',
  styleUrl: './forgot-password.css',
})
export class ForgotPassword {
  private readonly fb = inject(FormBuilder);
  private readonly auth = inject(AuthService);

  protected readonly form = this.fb.nonNullable.group(
    {
      email: ['', [Validators.required, Validators.email]],
      nova: ['', [Validators.required, Validators.minLength(6)]],
      confirmar: ['', [Validators.required]],
    },
    { validators: senhasIguais },
  );

  protected readonly verSenha = signal(false);
  protected readonly enviando = signal(false);
  protected readonly erro = signal('');
  protected readonly sucesso = signal(false);
  protected readonly tentou = signal(false);

  protected invalido(nome: 'email' | 'nova' | 'confirmar'): boolean {
    const c = this.form.controls[nome];
    return c.invalid && (c.touched || this.tentou());
  }

  protected async salvar(): Promise<void> {
    this.tentou.set(true);
    this.erro.set('');
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.enviando.set(true);
    const v = this.form.getRawValue();
    const r = await this.auth.redefinirSenha(v.email, v.nova, v.confirmar);
    this.enviando.set(false);

    if (!r.ok) {
      this.erro.set(r.erro);
      return;
    }
    this.sucesso.set(true);
    this.form.reset();
  }
}