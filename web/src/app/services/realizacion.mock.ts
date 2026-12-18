import { delay, Observable, of } from 'rxjs';
import {
  FinalizarRealizacionRequest,
  RealizacionIniciada,
  ResultadoRealizacion,
} from '../shared/models/realizacion.model';

/**
 * TODO (T-26): datos temporales para probar la pantalla sin T-24. Borrar este fichero (y los usos
 * en realizacion.service.ts) cuando POST /api/tests/{id}/realizaciones esté en develop.
 */
export const ID_REALIZACION_MOCK = -1;

interface PreguntaMock {
  enunciado: string;
  opciones: string[];
  correctas: number[];
}

const PREGUNTAS: PreguntaMock[] = [
  { enunciado: '¿En qué año se aprobó la Constitución española?', opciones: ['1975', '1978', '1981', '1986'], correctas: [1] },
  { enunciado: '¿Quién ostenta la soberanía nacional?', opciones: ['El Rey', 'El Gobierno', 'El pueblo español', 'Las Cortes Generales'], correctas: [2] },
  { enunciado: '¿Cuál es la capital del Estado?', opciones: ['Madrid', 'Sevilla', 'Toledo', 'Barcelona'], correctas: [0] },
  { enunciado: '¿Cuál es la forma política del Estado español?', opciones: ['República parlamentaria', 'Monarquía parlamentaria', 'Monarquía absoluta', 'Estado federal'], correctas: [1] },
  { enunciado: '¿Qué órganos componen las Cortes Generales?', opciones: ['Congreso y Senado', 'Gobierno y Congreso', 'Senado y Consejo de Estado', 'Congreso y Tribunal Supremo'], correctas: [0] },
  { enunciado: '¿A quién corresponde sancionar las leyes?', opciones: ['Al Presidente del Gobierno', 'Al Rey', 'Al Presidente del Congreso', 'Al Tribunal Constitucional'], correctas: [1] },
  { enunciado: '¿A qué edad se alcanza la mayoría de edad?', opciones: ['16 años', '18 años', '21 años', '23 años'], correctas: [1] },
  { enunciado: '¿Cuál es la lengua española oficial del Estado?', opciones: ['El castellano', 'El gallego', 'El catalán', 'El euskera'], correctas: [0] },
  { enunciado: 'Marca los valores superiores del ordenamiento jurídico (art. 1.1).', opciones: ['Libertad', 'Justicia', 'Pluralismo político', 'Orden público'], correctas: [0, 1, 2] },
  { enunciado: '¿Cuántas Cámaras tienen las Cortes Generales?', opciones: ['Una', 'Dos', 'Tres', 'Cuatro'], correctas: [1] },
];

const idPregunta = (i: number) => 100 + i;
const idOpcion = (i: number, j: number) => idPregunta(i) * 10 + j;

export function mockIniciar(testId: number): Observable<RealizacionIniciada> {
  return of({
    id: ID_REALIZACION_MOCK,
    testId,
    testNombre: 'Constitución española',
    estado: 'EN_CURSO' as const,
    fechaInicio: new Date().toISOString(),
    preguntas: PREGUNTAS.map((p, i) => ({
      id: idPregunta(i),
      enunciado: p.enunciado,
      orden: i + 1,
      puntuacion: 1,
      multiple: p.correctas.length > 1,
      respuestas: p.opciones.map((texto, j) => ({ id: idOpcion(i, j), texto, orden: j + 1 })),
    })),
  }).pipe(delay(300));
}

export function mockFinalizar(
  id: number,
  cuerpo: FinalizarRealizacionRequest,
): Observable<ResultadoRealizacion> {
  const preguntas = PREGUNTAS.map((p, i) => {
    const correctas = p.correctas.map((j) => idOpcion(i, j)).sort((a, b) => a - b);
    const marcadas = (
      cuerpo.respuestas.find((r) => r.preguntaId === idPregunta(i))?.respuestaIds ?? []
    ).sort((a, b) => a - b);
    const acierta = marcadas.length === correctas.length && marcadas.every((m, k) => m === correctas[k]);
    return {
      preguntaId: idPregunta(i),
      enunciado: p.enunciado,
      correcta: acierta,
      puntuacionObtenida: acierta ? 1 : 0,
      puntuacionMaxima: 1,
      respuestasSeleccionadas: marcadas,
      respuestasCorrectas: correctas,
      opciones: p.opciones.map((texto, j) => ({
        id: idOpcion(i, j),
        texto,
        seleccionada: marcadas.includes(idOpcion(i, j)),
        correcta: correctas.includes(idOpcion(i, j)),
      })),
    };
  });
  return of({
    id,
    testId: 0,
    estado: 'FINALIZADA' as const,
    fechaInicio: new Date().toISOString(),
    fechaFin: new Date().toISOString(),
    puntuacionObtenida: preguntas.filter((p) => p.correcta).length,
    puntuacionMaxima: preguntas.length,
    preguntas,
  }).pipe(delay(300));
}
