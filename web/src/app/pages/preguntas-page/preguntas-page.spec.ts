import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { vi } from 'vitest';
import { PreguntaService } from '../../core/services/pregunta.service';
import { PreguntasPage } from './preguntas-page';

const PAGINA_VACIA = {
  content: [],
  number: 0,
  size: 10,
  totalElements: 0,
  totalPages: 0,
};

describe('PreguntasPage', () => {
  let listar: ReturnType<typeof vi.fn>;

  function crear() {
    listar = vi.fn().mockReturnValue(of(PAGINA_VACIA));
    TestBed.configureTestingModule({
      providers: [provideRouter([]), { provide: PreguntaService, useValue: { listar } }],
    });
    const fixture = TestBed.createComponent(PreguntasPage);
    fixture.detectChanges();
    return fixture;
  }

  function rellenar(fixture: ReturnType<typeof crear>, id: string, valor: string) {
    const control = fixture.nativeElement.querySelector(id) as HTMLInputElement | HTMLSelectElement;
    control.value = valor;
    control.dispatchEvent(new Event('input'));
    control.dispatchEvent(new Event('change'));
    fixture.detectChanges();
  }

  it('carga la primera página sin filtros', () => {
    crear();
    expect(listar).toHaveBeenCalledWith(
      expect.objectContaining({ texto: '', desde: null, hasta: null, orden: 'antiguas', page: 0 }),
    );
  });

  it('filtra por rango de fechas y vuelve a la primera página', () => {
    const fixture = crear();
    rellenar(fixture, '#filtro-desde', '2026-12-01');
    rellenar(fixture, '#filtro-hasta', '2026-12-31');
    expect(listar).toHaveBeenLastCalledWith(
      expect.objectContaining({ desde: '2026-12-01', hasta: '2026-12-31', page: 0 }),
    );
  });

  it('ordena por número de tests asociados', () => {
    const fixture = crear();
    rellenar(fixture, '#filtro-orden', 'masTests');
    expect(listar).toHaveBeenLastCalledWith(expect.objectContaining({ orden: 'masTests' }));
  });

  it('no consulta si «desde» es posterior a «hasta» y avisa', () => {
    const fixture = crear();
    rellenar(fixture, '#filtro-desde', '2026-12-31');
    rellenar(fixture, '#filtro-hasta', '2026-12-01');
    expect(listar).toHaveBeenCalledTimes(2); // carga inicial + «desde» válido
    expect(fixture.nativeElement.textContent).toContain('no puede ser posterior');
  });

  it('«Limpiar» restablece los filtros', () => {
    const fixture = crear();
    rellenar(fixture, '#filtro-orden', 'menosTests');
    (fixture.nativeElement.querySelector('button[type="button"].btn-aula-claro') as HTMLButtonElement).click();
    expect(listar).toHaveBeenLastCalledWith(
      expect.objectContaining({ orden: 'antiguas', desde: null, hasta: null, page: 0 }),
    );
  });
});
