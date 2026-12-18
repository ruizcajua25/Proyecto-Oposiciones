import { DecimalPipe, formatDate } from '@angular/common';
import { Component, computed, inject, LOCALE_ID, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import {
  BarController,
  BarElement,
  CategoryScale,
  ChartConfiguration,
  ChartData,
  Filler,
  LineController,
  LineElement,
  LinearScale,
  PointElement,
  Plugin,
  Tooltip,
  TooltipItem,
} from 'chart.js';
import { BaseChartDirective, provideCharts } from 'ng2-charts';
import { EstadisticaService } from '../../services/estadistica.service';
import { Estadisticas } from '../../shared/models/estadisticas.model';
import { mensajeErrorHttp } from '../../shared/utils/mensaje-error-http';

// Paleta del diseño de Figma (06 · Estadísticas). Los gráficos son canvas: no heredan variables CSS.
const MARCA = '#501c0d';
const OXIDO = '#a63e1f';
const NARANJA = '#ff9b45';
const CREMA = 'rgba(255, 155, 69, 0.16)';
const PISTA = '#efe2dc';
const GRIS = '#d9c5bc';
const BORDE = '#e3d2ca';
const TEXTO_SUAVE = '#71483c';
const FUENTE = 'system-ui, -apple-system, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif';

/** Por encima de este número de puntos se ocultan los porcentajes sobre la línea (se leen en el tooltip). */
const MAX_PUNTOS_CON_ETIQUETA = 12;
/** Alto de cada fila del gráfico de barras horizontales: nombre + barra. */
const ALTO_FILA_BARRA = 58;

type DatosLinea = ChartData<'line', (number | null)[], string>;
type DatosBarra = ChartData<'bar', number[], string>;

const formatoPorcentaje = (valor: number): string =>
  `${valor.toLocaleString('es-ES', { maximumFractionDigits: 1 })} %`;

const reducirMovimiento = (): boolean =>
  typeof window !== 'undefined' &&
  !!window.matchMedia?.('(prefers-reduced-motion: reduce)').matches;

const estiloTooltip = {
  backgroundColor: MARCA,
  titleFont: { family: FUENTE, weight: 700, size: 13 },
  bodyFont: { family: FUENTE, size: 13 },
  padding: 10,
  cornerRadius: 8,
  displayColors: false,
} as const;

/** Porcentaje sobre cada punto de la línea, como en el diseño. */
const etiquetasPuntos: Plugin<'line'> = {
  id: 'etiquetasPuntos',
  afterDatasetsDraw(chart) {
    const valores = chart.data.datasets[0]?.data ?? [];
    if (valores.length > MAX_PUNTOS_CON_ETIQUETA) {
      return;
    }
    const { ctx } = chart;
    ctx.save();
    ctx.fillStyle = MARCA;
    ctx.font = `600 12px ${FUENTE}`;
    ctx.textAlign = 'center';
    ctx.textBaseline = 'bottom';
    chart.getDatasetMeta(0).data.forEach((punto, i) => {
      const valor = valores[i];
      if (typeof valor === 'number') {
        ctx.fillText(formatoPorcentaje(valor), punto.x, punto.y - 10);
      }
    });
    ctx.restore();
  },
};

/** Nombre a la izquierda y porcentaje a la derecha, encima de cada barra horizontal. */
const etiquetasBarras: Plugin<'bar'> = {
  id: 'etiquetasBarras',
  afterDatasetsDraw(chart) {
    const { ctx, chartArea } = chart;
    const nombres = chart.data.labels ?? [];
    const valores = chart.data.datasets[0]?.data ?? [];
    ctx.save();
    ctx.fillStyle = MARCA;
    ctx.textBaseline = 'bottom';
    chart.getDatasetMeta(0).data.forEach((barra, i) => {
      const y = barra.y - 12;
      ctx.font = `600 15px ${FUENTE}`;
      ctx.textAlign = 'left';
      ctx.fillText(String(nombres[i] ?? ''), chartArea.left, y);
      ctx.font = `700 14px ${FUENTE}`;
      ctx.textAlign = 'right';
      ctx.fillText(formatoPorcentaje(Number(valores[i])), chartArea.right, y);
    });
    ctx.restore();
  },
};

/**
 * Estadísticas del usuario (T-29, Figma «06 · Estadísticas»): tarjetas resumen y tres gráficos con
 * los datos reales de GET /api/estadisticas. Sin realizaciones finalizadas muestra un estado vacío.
 */
@Component({
  imports: [RouterLink, DecimalPipe, BaseChartDirective],
  selector: 'app-estadisticas-page',
  templateUrl: './estadisticas-page.html',
  styleUrl: './estadisticas-page.css',
  // Solo se registran los elementos de Chart.js que se usan (el bundle de la página queda más ligero).
  providers: [
    provideCharts({
      registerables: [
        LineController,
        LineElement,
        PointElement,
        BarController,
        BarElement,
        CategoryScale,
        LinearScale,
        Filler,
        Tooltip,
      ],
    }),
  ],
})
export class EstadisticasPage implements OnInit {
  private readonly servicio = inject(EstadisticaService);
  private readonly locale = inject(LOCALE_ID);

  protected readonly datos = signal<Estadisticas | null>(null);
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);

  protected readonly vacio = computed(() => {
    const d = this.datos();
    return d !== null && d.resumen.intentosCompletados === 0;
  });

  protected readonly etiquetasPuntos = [etiquetasPuntos];
  protected readonly etiquetasBarras = [etiquetasBarras];

  /** «4–12 de junio»: periodo cubierto por los intentos de la evolución. */
  protected readonly rango = computed(() => {
    const evolucion = this.datos()?.evolucion ?? [];
    if (evolucion.length === 0) {
      return '';
    }
    const primera = evolucion[0].fecha;
    const ultima = evolucion[evolucion.length - 1].fecha;
    const f = (fecha: string, formato: string) => formatDate(fecha, formato, this.locale);
    if (f(primera, 'yyyyMM') === f(ultima, 'yyyyMM')) {
      const dias =
        f(primera, 'd') === f(ultima, 'd')
          ? f(ultima, 'd')
          : `${f(primera, 'd')}–${f(ultima, 'd')}`;
      return `${dias} de ${f(ultima, 'MMMM')}`;
    }
    return `${f(primera, 'd MMM')} – ${f(ultima, 'd MMM')}`;
  });

  /** La evolución solo trae los últimos intentos; se avisa si hay más. */
  protected readonly evolucionParcial = computed(() => {
    const d = this.datos();
    return d !== null && d.resumen.intentosCompletados > d.evolucion.length;
  });

  // ── Evolución de aciertos (línea) ───────────────────────────────────────────
  protected readonly evolucionDatos = computed<DatosLinea>(() => {
    const evolucion = this.datos()?.evolucion ?? [];
    const ultimo = evolucion.length - 1;
    return {
      labels: evolucion.map((i) => formatDate(i.fecha, 'dd MMM', this.locale)),
      datasets: [
        {
          data: evolucion.map((i) => i.porcentaje),
          borderColor: OXIDO,
          borderWidth: 3,
          backgroundColor: CREMA,
          fill: 'start',
          tension: 0.15,
          spanGaps: true,
          pointBackgroundColor: evolucion.map((_, i) => (i === ultimo ? NARANJA : '#fff')),
          pointBorderColor: OXIDO,
          pointBorderWidth: 2.5,
          pointRadius: evolucion.map((_, i) => (i === ultimo ? 7 : 5)),
          pointHoverRadius: 8,
        },
      ],
    };
  });

  protected readonly evolucionOpciones: ChartConfiguration<'line'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    animation: reducirMovimiento() ? false : undefined,
    layout: { padding: { top: 26, right: 12 } },
    interaction: { mode: 'nearest', intersect: false },
    scales: {
      y: {
        min: 0,
        max: 100,
        ticks: {
          stepSize: 50,
          color: TEXTO_SUAVE,
          font: { family: FUENTE, size: 12 },
          callback: (v) => `${v} %`,
        },
        grid: { color: BORDE },
        border: { display: false },
      },
      x: {
        ticks: {
          color: TEXTO_SUAVE,
          font: { family: FUENTE, size: 12 },
          maxRotation: 0,
          autoSkipPadding: 12,
        },
        grid: { display: false },
        border: { color: BORDE },
      },
    },
    plugins: {
      legend: { display: false },
      tooltip: {
        ...estiloTooltip,
        callbacks: {
          title: (items: TooltipItem<'line'>[]) => {
            const intento = this.datos()?.evolucion[items[0].dataIndex];
            return intento ? intento.testNombre : '';
          },
          label: (item: TooltipItem<'line'>) => {
            const intento = this.datos()?.evolucion[item.dataIndex];
            if (!intento) {
              return '';
            }
            const fecha = formatDate(intento.fecha, 'd MMM y', this.locale);
            return `${fecha} · ${intento.aciertos} de ${intento.preguntas} correctas (${formatoPorcentaje(item.parsed.y ?? 0)})`;
          },
        },
      },
    },
  };

  // ── Aciertos por categoría (barras horizontales) ────────────────────────────
  private readonly categorias = computed(() =>
    (this.datos()?.porEtiqueta ?? []).filter((g) => g.porcentajeAciertos !== null),
  );

  protected readonly categoriasDatos = computed<DatosBarra>(() => {
    const grupos = this.categorias();
    return {
      labels: grupos.map((g) => g.nombre),
      datasets: [
        {
          data: grupos.map((g) => g.porcentajeAciertos ?? 0),
          backgroundColor: OXIDO,
          barThickness: 12,
          borderRadius: 6,
          borderSkipped: false,
          grouped: false,
          order: 0,
        },
        {
          // Pista gris al 100 % detrás de cada barra
          data: grupos.map(() => 100),
          backgroundColor: PISTA,
          barThickness: 12,
          borderRadius: 6,
          borderSkipped: false,
          grouped: false,
          order: 1,
        },
      ],
    };
  });

  protected readonly categoriasAlto = computed(
    () => this.categorias().length * ALTO_FILA_BARRA + 30,
  );

  protected readonly categoriasOpciones: ChartConfiguration<'bar'>['options'] = {
    indexAxis: 'y',
    responsive: true,
    maintainAspectRatio: false,
    animation: reducirMovimiento() ? false : undefined,
    layout: { padding: { top: 4 } },
    scales: {
      y: { display: false, grid: { display: false } },
      x: {
        min: 0,
        max: 100,
        ticks: {
          stepSize: 100,
          align: 'inner',
          color: TEXTO_SUAVE,
          font: { family: FUENTE, size: 12 },
          callback: (v) => `${v} %`,
        },
        grid: { display: false },
        border: { display: false },
      },
    },
    plugins: {
      legend: { display: false },
      tooltip: {
        ...estiloTooltip,
        filter: (item) => item.datasetIndex === 0,
        callbacks: {
          title: (items: TooltipItem<'bar'>[]) => items[0].label,
          label: (item: TooltipItem<'bar'>) => {
            const grupo = this.categorias()[item.dataIndex];
            return grupo
              ? `${grupo.aciertos} de ${grupo.preguntas} correctas · ${grupo.realizaciones} intentos`
              : '';
          },
        },
      },
    },
  };

  // ── Distribución de respuestas (barra apilada al 100 %) ─────────────────────
  protected readonly distribucion = computed(() => {
    const r = this.datos()?.resumen;
    const total = r?.preguntasTotales ?? 0;
    const parte = (nombre: string, valor: number, color: string) => ({
      nombre,
      valor,
      color,
      porcentaje: total > 0 ? (valor * 100) / total : 0,
    });
    return [
      parte('Correctas', r?.aciertos ?? 0, OXIDO),
      parte('Incorrectas', r?.incorrectas ?? 0, NARANJA),
      parte('Sin responder', r?.sinResponder ?? 0, GRIS),
    ];
  });

  protected readonly distribucionDatos = computed<DatosBarra>(() => ({
    labels: ['Respuestas'],
    datasets: this.distribucion().map((p) => ({
      label: p.nombre,
      data: [p.valor],
      backgroundColor: p.color,
      barThickness: 22,
      borderWidth: 0,
    })),
  }));

  protected readonly distribucionOpciones: ChartConfiguration<'bar'>['options'] = {
    indexAxis: 'y',
    responsive: true,
    maintainAspectRatio: false,
    animation: reducirMovimiento() ? false : undefined,
    layout: { padding: 0 },
    scales: {
      x: { stacked: true, display: false, min: 0 },
      y: { stacked: true, display: false },
    },
    plugins: {
      legend: { display: false },
      tooltip: {
        ...estiloTooltip,
        callbacks: {
          title: () => '',
          label: (item: TooltipItem<'bar'>) =>
            `${item.dataset.label}: ${item.parsed.x} de ${this.datos()?.resumen.preguntasTotales ?? 0} preguntas`,
        },
      },
    },
  };

  // ── Descripciones accesibles (el canvas no es legible por lectores de pantalla) ──
  protected readonly ariaEvolucion = computed(
    () =>
      `Gráfico de líneas con el porcentaje de aciertos en cada uno de los últimos ${this.datos()?.evolucion.length ?? 0} intentos.`,
  );
  protected readonly ariaCategorias = computed(
    () =>
      `Gráfico de barras horizontales con la media de aciertos en cada una de las ${this.categorias().length} categorías.`,
  );
  protected readonly ariaDistribucion = computed(
    () =>
      `Barra apilada con el reparto de respuestas: ${this.distribucion()
        .map((p) => `${p.nombre} ${p.valor}`)
        .join(', ')}.`,
  );

  ngOnInit(): void {
    this.cargar();
  }

  protected cargar(): void {
    this.cargando.set(true);
    this.error.set(null);
    this.servicio.obtener().subscribe({
      next: (datos) => {
        this.datos.set(datos);
        this.cargando.set(false);
      },
      error: (e: unknown) => {
        this.error.set(mensajeErrorHttp(e));
        this.cargando.set(false);
      },
    });
  }
}
