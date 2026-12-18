import { registerLocaleData } from '@angular/common';
import localeEs from '@angular/common/locales/es';
import {
  ApplicationConfig,
  LOCALE_ID,
  provideBrowserGlobalErrorListeners,
  importProvidersFrom,
} from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { routes } from './app.routes';
import { authInterceptor } from './core/interceptors/auth.interceptor/auth.interceptor';
import { NgbModule } from '@ng-bootstrap/ng-bootstrap';

registerLocaleData(localeEs);

export const appConfig: ApplicationConfig = {
  providers: [
    { provide: LOCALE_ID, useValue: 'es' }, // fechas en español («12 jun»)
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes, withComponentInputBinding()), // el id de la ruta llega como input()
    provideHttpClient(withInterceptors([authInterceptor])), // añade el JWT y cierra sesión en 401
    importProvidersFrom(NgbModule),
    importProvidersFrom(NgbModule),
    importProvidersFrom(NgbModule),
  ],
};
