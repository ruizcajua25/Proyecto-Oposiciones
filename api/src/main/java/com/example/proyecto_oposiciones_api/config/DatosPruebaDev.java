package com.example.proyecto_oposiciones_api.config;

import com.example.proyecto_oposiciones_api.etiqueta.domain.Etiqueta;
import com.example.proyecto_oposiciones_api.etiqueta.repository.EtiquetaRepository;
import com.example.proyecto_oposiciones_api.pregunta.domain.Pregunta;
import com.example.proyecto_oposiciones_api.pregunta.domain.Respuesta;
import com.example.proyecto_oposiciones_api.pregunta.repository.PreguntaRepository;
import com.example.proyecto_oposiciones_api.realizacion.domain.EstadoRealizacion;
import com.example.proyecto_oposiciones_api.realizacion.domain.RealizacionTest;
import com.example.proyecto_oposiciones_api.realizacion.repository.RealizacionTestRepository;
import com.example.proyecto_oposiciones_api.test.domain.Test;
import com.example.proyecto_oposiciones_api.test.domain.TestPregunta;
import com.example.proyecto_oposiciones_api.test.repository.TestRepository;
import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Datos de prueba, solo en el perfil dev (T-30): usuarios, etiquetas, preguntas (simples y de
 * respuesta múltiple), varios tests y realizaciones de ejemplo.
 *
 * <p>Credenciales de desarrollo: {@code admin / Admin1234} (ADMIN), {@code user / User1234} y
 * {@code maria / Maria1234} (USER).
 *
 * <p>Con {@code app.datos-prueba.contenido=false} solo se crean los usuarios (lo usan los tests).
 *
 * <p>Es idempotente: si ya hay tests o etiquetas no vuelve a cargar el contenido.
 */
@Configuration
@Profile("dev")
public class DatosPruebaDev {

  private static final BigDecimal UNO = new BigDecimal("1.00");
  private static final BigDecimal DOS = new BigDecimal("2.00");

  @Bean
  CommandLineRunner cargarDatosPrueba(
      UsuarioRepository usuarios,
      EtiquetaRepository etiquetas,
      PreguntaRepository preguntas,
      TestRepository tests,
      RealizacionTestRepository realizaciones,
      PasswordEncoder encoder,
      PlatformTransactionManager tm,
      @Value("${app.datos-prueba.contenido:true}") boolean cargarContenido) {
    return args -> {
      Usuario admin = crearUsuario(usuarios, encoder, "admin", "admin@example.com", "Admin1234", Rol.ADMIN);
      Usuario user = crearUsuario(usuarios, encoder, "user", "user@example.com", "User1234", Rol.USER);
      Usuario maria = crearUsuario(usuarios, encoder, "maria", "maria@example.com", "Maria1234", Rol.USER);

      // Los tests de integración parten de una base vacía y desactivan el contenido de ejemplo
      if (!cargarContenido || tests.count() > 0 || etiquetas.count() > 0) {
        return; // ya cargado (p. ej. base de datos reutilizada)
      }
      new TransactionTemplate(tm)
          .executeWithoutResult(
              s -> new Carga(admin, user, maria, etiquetas, preguntas, tests, realizaciones).ejecutar());
    };
  }

  private static Usuario crearUsuario(
      UsuarioRepository usuarios,
      PasswordEncoder encoder,
      String username,
      String email,
      String password,
      Rol rol) {
    return usuarios
        .findByUsernameIgnoreCase(username)
        .orElseGet(() -> usuarios.save(new Usuario(username, email, encoder.encode(password), rol)));
  }

  /** Contenido de ejemplo; se ejecuta dentro de una transacción. */
  private static final class Carga {
    private final Usuario admin;
    private final Usuario user;
    private final Usuario maria;
    private final EtiquetaRepository etiquetas;
    private final PreguntaRepository preguntas;
    private final TestRepository tests;
    private final RealizacionTestRepository realizaciones;

    Carga(
        Usuario admin,
        Usuario user,
        Usuario maria,
        EtiquetaRepository etiquetas,
        PreguntaRepository preguntas,
        TestRepository tests,
        RealizacionTestRepository realizaciones) {
      this.admin = admin;
      this.user = user;
      this.maria = maria;
      this.etiquetas = etiquetas;
      this.preguntas = preguntas;
      this.tests = tests;
      this.realizaciones = realizaciones;
    }

    void ejecutar() {
      Etiqueta facil = etiqueta("Fácil");
      Etiqueta medio = etiqueta("Medio");
      Etiqueta dificil = etiqueta("Difícil");
      Etiqueta simulacro = etiqueta("Simulacro");
      Etiqueta constitucion = etiqueta("Constitución");
      Etiqueta estatuto = etiqueta("Estatuto de Andalucía");
      Etiqueta procedimiento = etiqueta("Procedimiento administrativo");
      Etiqueta funcion = etiqueta("Función pública");

      // Respuestas con «*» delante son las correctas. Varias «*» = respuesta múltiple.
      Pregunta c1 = pregunta("¿En qué año se aprobó la Constitución Española?",
          "*1978", "1975", "1982", "1986");
      Pregunta c2 = pregunta(
          "Según el artículo 1.1 de la Constitución, ¿cuáles son valores superiores del "
              + "ordenamiento jurídico? (Marca todas las correctas)",
          "*La libertad", "*La justicia", "*La igualdad", "*El pluralismo político",
          "La seguridad jurídica", "La solidaridad");
      Pregunta c3 = pregunta("¿Qué artículos componen el Título Preliminar de la Constitución?",
          "*Del artículo 1 al 9", "Del artículo 1 al 8", "Del artículo 1 al 10", "Del artículo 1 al 11");
      Pregunta c4 = pregunta("Según la Constitución, ¿cuál es la capital del Estado?",
          "*Madrid", "Barcelona", "Toledo", "Sevilla");
      Pregunta c5 = pregunta("¿Cuál es la forma política del Estado español?",
          "*La Monarquía parlamentaria", "La República federal", "La Monarquía absoluta",
          "La República parlamentaria");

      Pregunta e1 = pregunta("¿En qué año se aprobó el vigente Estatuto de Autonomía de Andalucía?",
          "*2007", "1981", "1996", "2013");
      Pregunta e2 = pregunta("¿En qué ciudad tiene su sede el Parlamento de Andalucía?",
          "*Sevilla", "Granada", "Málaga", "Córdoba");
      Pregunta e3 = pregunta(
          "¿Qué órganos componen la Junta de Andalucía como institución de autogobierno? "
              + "(Marca todas las correctas)",
          "*El Parlamento de Andalucía", "*El Presidente de la Junta de Andalucía",
          "*El Consejo de Gobierno", "El Tribunal Constitucional", "Las Cortes Generales");
      Pregunta e4 = pregunta("¿Qué día se celebra el Día de Andalucía?",
          "*28 de febrero", "6 de diciembre", "12 de octubre", "2 de mayo");

      Pregunta p1 = pregunta(
          "Si la norma reguladora no fija plazo, ¿cuál es el plazo máximo para resolver y "
              + "notificar un procedimiento administrativo?",
          "*Tres meses", "Un mes", "Seis meses", "Quince días");
      Pregunta p2 = pregunta(
          "¿Cuál es el plazo para interponer recurso de alzada contra un acto expreso?",
          "*Un mes", "Quince días", "Dos meses", "Tres meses");
      Pregunta p3 = pregunta(
          "¿Quiénes están obligados a relacionarse a través de medios electrónicos con las "
              + "Administraciones Públicas? (Marca todas las correctas)",
          "*Las personas jurídicas",
          "*Quienes ejerzan una actividad profesional para la que se requiera colegiación obligatoria",
          "*Los empleados públicos para los trámites que realicen por razón de su condición",
          "Las personas físicas en todo caso");
      Pregunta p4 = pregunta(
          "En los procedimientos iniciados a solicitud del interesado, ¿cuál es la regla general "
              + "del silencio administrativo?",
          "*Estimatorio (positivo)", "Desestimatorio (negativo) en todos los casos",
          "No existe silencio administrativo", "Siempre es necesaria resolución expresa");

      Pregunta f1 = pregunta(
          "Según el Estatuto Básico del Empleado Público, ¿cuáles son clases de empleados "
              + "públicos? (Marca todas las correctas)",
          "*Funcionarios de carrera", "*Funcionarios interinos", "*Personal laboral",
          "*Personal eventual", "Becarios", "Voluntarios");
      Pregunta f2 = pregunta("¿Qué norma aprueba el texto refundido del Estatuto Básico del Empleado Público?",
          "*Real Decreto Legislativo 5/2015", "Ley 39/2015", "Ley 40/2015", "Ley 7/1985");

      Test constBasico = test("Constitución Española · Básico",
          "Conceptos esenciales del texto constitucional.", true, facil, constitucion);
      componer(constBasico, UNO, c1, c3, c4, c5);

      Test constAvanzado = test("Constitución Española · Avanzado",
          "Incluye una pregunta de respuesta múltiple (todo o nada).", true, medio, constitucion);
      componer(constAvanzado, UNO, c1, c3, c5);
      constAvanzado.agregarPregunta(c2, DOS, 4);

      Test estatutoTest = test("Estatuto de Autonomía de Andalucía",
          "Instituciones y datos básicos de la Comunidad.", true, facil, estatuto);
      componer(estatutoTest, UNO, e1, e2, e4);
      estatutoTest.agregarPregunta(e3, DOS, 4);

      Test procTest = test("Procedimiento Administrativo Común",
          "Plazos, recursos y relaciones electrónicas.", true, medio, procedimiento);
      componer(procTest, new BigDecimal("1.50"), p1, p2, p4);
      procTest.agregarPregunta(p3, new BigDecimal("3.00"), 4);

      Test simulacroTest = test("Simulacro 1 · Bloque general",
          "Mezcla de los cuatro bloques, con varias preguntas de respuesta múltiple.", true,
          simulacro, dificil);
      int orden = 1;
      for (Pregunta p : List.of(c1, c2, c4, e1, e3, e4, p1, p3, p4, f1)) {
        boolean multiple = p.getRespuestas().stream().filter(Respuesta::isCorrecta).count() > 1;
        simulacroTest.agregarPregunta(p, multiple ? DOS : UNO, orden++);
      }

      Test borrador = test("Función pública · Borrador",
          "Test sin publicar: no aparece en el catálogo de los usuarios.", false, medio, funcion);
      componer(borrador, UNO, f1, f2);

      for (Test t : List.of(constBasico, constAvanzado, estatutoTest, procTest, simulacroTest, borrador)) {
        tests.save(t);
      }

      // Realizaciones: aciertos totales, fallos, un todo-o-nada fallido y una en curso
      finalizada(user, constBasico, new int[][] {{1}, {1}, {1}, {1}});
      finalizada(user, estatutoTest, new int[][] {{1}, {2}, {1}, {1, 2, 3}});
      finalizada(user, simulacroTest,
          new int[][] {{1}, {1, 2, 3}, {1}, {1}, {1, 2, 3}, {1}, {1}, {1, 2, 3}, {1}, {1, 2, 3, 4}});
      finalizada(maria, constAvanzado, new int[][] {{1}, {1}, {1}, {1, 2, 3}}); // múltiple incompleta: 0 puntos
      finalizada(maria, procTest, new int[][] {{1}, {1}, {1}, {1, 2, 3}});
      finalizada(admin, constBasico, new int[][] {{1}, {1}, {1}, {1}});
      realizaciones.save(new RealizacionTest(maria, estatutoTest)); // EN_CURSO, sin respuestas
    }

    private Etiqueta etiqueta(String nombre) {
      return etiquetas.save(new Etiqueta(nombre));
    }

    /** Las respuestas que empiezan por «*» son las correctas. */
    private Pregunta pregunta(String enunciado, String... respuestas) {
      Pregunta p = new Pregunta(enunciado, admin);
      int orden = 1;
      for (String r : respuestas) {
        boolean correcta = r.startsWith("*");
        p.agregarRespuesta(correcta ? r.substring(1) : r, correcta, orden++);
      }
      return preguntas.save(p);
    }

    private Test test(String nombre, String descripcion, boolean activo, Etiqueta... etiquetas) {
      Test t = new Test(nombre, descripcion, admin);
      t.setActivo(activo);
      for (Etiqueta e : etiquetas) {
        t.agregarEtiqueta(e);
      }
      return t;
    }

    private void componer(Test test, BigDecimal puntuacion, Pregunta... preguntas) {
      int orden = 1;
      for (Pregunta p : preguntas) {
        test.agregarPregunta(p, puntuacion, orden++);
      }
    }

    /**
     * Realización terminada. {@code marcadas[i]} son los números de orden (1..n) de las respuestas
     * marcadas en la pregunta i del test. Respuesta múltiple: todo o nada.
     */
    private void finalizada(Usuario usuario, Test test, int[][] marcadas) {
      RealizacionTest rt = new RealizacionTest(usuario, test);
      List<TestPregunta> items = new ArrayList<>(test.getPreguntas());
      BigDecimal obtenida = BigDecimal.ZERO;
      for (int i = 0; i < items.size(); i++) {
        TestPregunta tp = items.get(i);
        Set<Integer> elegidas = new HashSet<>();
        for (int n : marcadas[i]) {
          elegidas.add(n);
        }
        Set<Integer> correctas = new HashSet<>();
        for (Respuesta r : tp.getPregunta().getRespuestas()) {
          if (r.isCorrecta()) {
            correctas.add(r.getOrden());
          }
        }
        boolean acierta = elegidas.equals(correctas);
        BigDecimal puntos = acierta ? tp.getPuntuacion() : BigDecimal.ZERO;
        obtenida = obtenida.add(puntos);
        var rr = rt.agregarRespuesta(tp.getPregunta(), acierta, puntos);
        for (Respuesta r : tp.getPregunta().getRespuestas()) {
          if (elegidas.contains(r.getOrden())) {
            rr.agregarRespuestaSeleccionada(r);
          }
        }
      }
      rt.setEstado(EstadoRealizacion.FINALIZADA);
      rt.setFechaFin(Instant.now());
      rt.setPuntuacionObtenida(obtenida);
      rt.setPuntuacionMaxima(test.calcularPuntuacionMaxima());
      realizaciones.save(rt);
    }
  }
}
