import { FormControl } from '@angular/forms';
import { debounceTime, distinctUntilChanged, map, Observable } from 'rxjs';

/** Espera, en ms, desde la última tecla antes de lanzar la búsqueda. */
export const RETARDO_BUSQUEDA_MS = 300;

/**
 * Texto de un buscador ya «calmado»: espera a que el usuario deje de escribir, recorta espacios y
 * solo emite cuando el texto cambia de verdad.
 */
export function textoDeBusqueda(control: FormControl<string>): Observable<string> {
  return control.valueChanges.pipe(
    debounceTime(RETARDO_BUSQUEDA_MS),
    map((texto) => texto.trim()),
    distinctUntilChanged(),
  );
}
