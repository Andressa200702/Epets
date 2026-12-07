//esse "porteiro" intercepta a requisição e coloca o token de login nela -> sem isso, o backend responde 401 nas rotas que exigem login
import { isPlatformBrowser } from '@angular/common';
import { HttpInterceptorFn } from '@angular/common/http';
import { PLATFORM_ID, inject } from '@angular/core';

export const TOKEN_KEY = 'epets.token.v1';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  //no servidor (SSR) não existe localStorage, então segue sem token
  if (!isPlatformBrowser(inject(PLATFORM_ID))) return next(req);

  let token: string | null = null;
  try {
    token = localStorage.getItem(TOKEN_KEY) ?? sessionStorage.getItem(TOKEN_KEY);
  } catch {}

  if (!token) return next(req);

  //angular não permite alterar a requisição original, então é necessário criar uma cópia dela
  return next(req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }));
};