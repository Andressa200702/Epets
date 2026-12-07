import { registerLocaleData } from '@angular/common';
import localePt from '@angular/common/locales/pt';
import { provideHttpClient, withFetch, withInterceptors } from '@angular/common/http'; //importa o módulo de requisições HTTP do Angular
import { ApplicationConfig, LOCALE_ID, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideClientHydration } from '@angular/platform-browser';
import { provideRouter, withInMemoryScrolling } from '@angular/router';
import { routes } from './app.routes';
import { authInterceptor } from './services/auth.interceptor'; //importar o interceptor de autenticação para que ele seja usado em todas as requisições HTTP

registerLocaleData(localePt, 'pt-BR');

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes, withInMemoryScrolling({ scrollPositionRestoration: 'top', anchorScrolling: 'enabled' })),
    provideClientHydration(),
    provideHttpClient(withFetch(), withInterceptors([authInterceptor])), //liga o HTTP Client do Angular e adiciona o interceptor de autenticação
    { provide: LOCALE_ID, useValue: 'pt-BR' },
  ],
};
