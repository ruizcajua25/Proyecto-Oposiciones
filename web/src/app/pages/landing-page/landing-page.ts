import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

/** Página de entrada pública: presenta la aplicación e invita a iniciar sesión o registrarse. */
@Component({
  imports: [RouterLink],
  selector: 'app-landing-page',
  styleUrl: './landing-page.css',
  templateUrl: './landing-page.html',
})
export class LandingPage {
  protected readonly cifras = [
    { valor: '+1.200', texto: 'Preguntas tipo test' },
    { valor: '45', texto: 'Temas del temario' },
    { valor: '8.500', texto: 'Tests realizados' },
    { valor: '92 %', texto: 'Opositores que repiten' },
  ];

  protected readonly problemas = [
    {
      num: '01',
      titulo: 'Material disperso',
      texto: 'Apuntes, PDF y exámenes antiguos repartidos por mil sitios. Aquí tienes un único cuaderno de práctica.',
    },
    {
      num: '02',
      titulo: 'Errores sin revisar',
      texto: 'Fallar sin saber por qué no sirve de nada. Cada test te muestra qué fallaste y cuál era la respuesta correcta.',
    },
    {
      num: '03',
      titulo: 'Progreso invisible',
      texto: 'Estudiar semanas sin saber si avanzas desanima. Tus estadísticas te enseñan tu evolución real.',
    },
  ];

  protected readonly pasos = [
    { num: '01', titulo: 'Elige un test', texto: 'Escoge el tema o un simulacro del catálogo, por etiquetas y dificultad.' },
    { num: '02', titulo: 'Responde', texto: 'Contesta a tu ritmo, con preguntas de una o varias respuestas correctas.' },
    { num: '03', titulo: 'Revisa', texto: 'Consulta tu nota, repasa los fallos y vuelve a intentarlo cuando quieras.' },
    { num: '04', titulo: 'Mide tu avance', texto: 'Gráficos con tu evolución por test y por tema para decidir qué repasar.' },
  ];

  protected readonly equipo = [
    { inicial: 'L', nombre: 'Lucía Ramos', rol: 'Preparadora de oposiciones', texto: '12 años formando opositores de la Junta de Andalucía.' },
    { inicial: 'M', nombre: 'Miguel Soto', rol: 'Revisor de contenidos', texto: 'Contrasta cada pregunta con la normativa vigente.' },
    { inicial: 'C', nombre: 'Carmen Vidal', rol: 'Acompañamiento al opositor', texto: 'Resuelve dudas y ayuda a organizar el plan de estudio.' },
  ];
}
