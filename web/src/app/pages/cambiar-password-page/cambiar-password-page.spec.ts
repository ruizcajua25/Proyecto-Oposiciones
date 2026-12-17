import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { environment } from '../../../environments/environment';
import { CambiarPasswordPage } from './cambiar-password-page';

describe('CambiarPasswordPage', () => {
  const URL = `${environment.apiUrl}/auth/password`;

  function crear() {
    TestBed.configureTestingModule({
      imports: [CambiarPasswordPage],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    const fixture = TestBed.createComponent(CambiarPasswordPage);
    fixture.detectChanges();
    return fixture;
  }

  function rellenar(el: HTMLElement, actual: string, nueva: string, confirmacion: string) {
    const set = (id: string, v: string) => {
      const i = el.querySelector<HTMLInputElement>('#' + id)!;
      i.value = v;
      i.dispatchEvent(new Event('input'));
    };
    set('passwordActual', actual);
    set('passwordNueva', nueva);
    set('confirmacion', confirmacion);
  }

  function enviar(fixture: ReturnType<typeof crear>) {
    fixture.nativeElement.querySelector('form').dispatchEvent(new Event('submit'));
    fixture.detectChanges();
  }

  it('no envía si el formulario está vacío', () => {
    const fixture = crear();
    const http = TestBed.inject(HttpTestingController);
    enviar(fixture);
    http.expectNone(() => true);
    expect(fixture.nativeElement.querySelector('.invalid-feedback').textContent).toContain(
      'contraseña actual',
    );
  });

  it('no envía si la confirmación no coincide', () => {
    const fixture = crear();
    const http = TestBed.inject(HttpTestingController);
    rellenar(fixture.nativeElement, 'Secreta123', 'NuevaClave456', 'OtraClave789');
    enviar(fixture);
    http.expectNone(() => true);
    expect(fixture.nativeElement.textContent).toContain('no coinciden');
  });

  it('no envía si la nueva contraseña no cumple las reglas', () => {
    const fixture = crear();
    const http = TestBed.inject(HttpTestingController);
    rellenar(fixture.nativeElement, 'Secreta123', 'corta', 'corta');
    enviar(fixture);
    http.expectNone(() => true);
  });

  it('envía solo actual y nueva, y muestra confirmación', () => {
    const fixture = crear();
    const http = TestBed.inject(HttpTestingController);
    rellenar(fixture.nativeElement, 'Secreta123', 'NuevaClave456', 'NuevaClave456');
    enviar(fixture);
    const req = http.expectOne(URL);
    expect(req.request.method).toBe('PUT');
    expect(req.request.body).toEqual({
      passwordActual: 'Secreta123',
      passwordNueva: 'NuevaClave456',
    });
    req.flush(null, { status: 204, statusText: 'No Content' });
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.alert-success')).not.toBeNull();
  });

  it('muestra el detalle del servidor si la contraseña actual es incorrecta', () => {
    const fixture = crear();
    const http = TestBed.inject(HttpTestingController);
    rellenar(fixture.nativeElement, 'Equivocada1', 'NuevaClave456', 'NuevaClave456');
    enviar(fixture);
    http
      .expectOne(URL)
      .flush(
        { status: 400, detail: 'La contraseña actual no es correcta' },
        { status: 400, statusText: 'Bad Request' },
      );
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('.alert-danger').textContent).toContain(
      'La contraseña actual no es correcta',
    );
  });
});
