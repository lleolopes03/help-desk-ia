import { registerLocaleData } from '@angular/common';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import localePt from '@angular/common/locales/pt';
import { ApplicationConfig, LOCALE_ID, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { authInterceptor } from './core/http/auth.interceptor';
import { erroInterceptor } from './core/http/erro.interceptor';
import { routes } from './app.routes';

registerLocaleData(localePt);

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    // withComponentInputBinding liga parâmetros de rota e query string aos input() dos componentes.
    provideRouter(routes, withComponentInputBinding()),
    // A ordem importa: o token é anexado antes e o erro é tratado depois da resposta.
    provideHttpClient(withInterceptors([authInterceptor, erroInterceptor])),
    { provide: LOCALE_ID, useValue: 'pt-BR' },
  ],
};
