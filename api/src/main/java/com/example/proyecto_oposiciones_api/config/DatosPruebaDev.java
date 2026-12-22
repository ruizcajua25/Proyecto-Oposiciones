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
 * Datos de prueba, solo en el perfil dev (T-30 y T-59): usuarios, etiquetas, unas 50 preguntas
 * (simples y de respuesta múltiple), 31 tests (25 publicados y 6 borradores) y realizaciones de
 * ejemplo de {@code user} y {@code maria}.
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

      cargarVolumen(facil, medio, dificil, simulacro, constitucion, estatuto, procedimiento, funcion,
          List.of(c1, c2, c3, c4, c5), List.of(e1, e2, e3, e4), List.of(p1, p2, p3, p4), List.of(f1, f2));
    }

    /**
     * Volumen para probar paginación, filtros y estadísticas (T-59): más preguntas, más de 25 tests
     * (publicados y borradores, con etiquetas de tema y de dificultad) y bastantes realizaciones de
     * {@code user} y {@code maria}.
     */
    private void cargarVolumen(
        Etiqueta facil,
        Etiqueta medio,
        Etiqueta dificil,
        Etiqueta simulacro,
        Etiqueta constitucion,
        Etiqueta estatuto,
        Etiqueta procedimiento,
        Etiqueta funcion,
        List<Pregunta> c,
        List<Pregunta> e,
        List<Pregunta> p,
        List<Pregunta> f) {
      Etiqueta europea = etiqueta("Unión Europea");
      Etiqueta local = etiqueta("Administración local");

      // Constitución (k1..k8)
      Pregunta k1 = pregunta("¿Qué artículo de la Constitución reconoce el derecho a la educación?",
          "*Artículo 27", "Artículo 14", "Artículo 18", "Artículo 35");
      Pregunta k2 = pregunta("¿Cuántos Títulos tiene la Constitución, sin contar el Título Preliminar?",
          "*Diez", "Nueve", "Once", "Ocho");
      Pregunta k3 = pregunta("¿Quién sanciona y promulga las leyes?",
          "*El Rey", "El Presidente del Gobierno", "El Presidente del Congreso", "El Tribunal Constitucional");
      Pregunta k4 = pregunta(
          "¿Qué mayoría se exige para aprobar una ley orgánica en una votación final sobre el conjunto del proyecto?",
          "*Mayoría absoluta del Congreso", "Mayoría simple", "Tres quintos", "Dos tercios");
      Pregunta k5 = pregunta("¿Cuál es la duración del mandato de los Diputados y Senadores?",
          "*Cuatro años", "Tres años", "Cinco años", "Seis años");
      Pregunta k6 = pregunta(
          "¿Qué instituciones forman las Cortes Generales? (Marca todas las correctas)",
          "*El Congreso de los Diputados", "*El Senado", "El Consejo General del Poder Judicial",
          "El Tribunal de Cuentas");
      Pregunta k7 = pregunta("¿Quién designa al Defensor del Pueblo?",
          "*Las Cortes Generales", "El Rey", "El Gobierno", "El Consejo General del Poder Judicial");
      Pregunta k8 = pregunta("¿Cuántos miembros componen el Tribunal Constitucional?",
          "*Doce", "Diez", "Quince", "Nueve");

      // Estatuto de Autonomía de Andalucía (s1..s6)
      Pregunta s1 = pregunta("¿Cuántas provincias componen Andalucía?",
          "*Ocho", "Siete", "Nueve", "Seis");
      Pregunta s2 = pregunta("¿Cuántos diputados componen el Parlamento de Andalucía?",
          "*109", "100", "120", "90");
      Pregunta s3 = pregunta("¿Qué ley orgánica aprueba el vigente Estatuto de Autonomía de Andalucía?",
          "*Ley Orgánica 2/2007", "Ley Orgánica 6/1981", "Ley Orgánica 1/2011", "Ley Orgánica 3/2013");
      Pregunta s4 = pregunta("¿Mediante qué ley orgánica se aprobó el primer Estatuto, en 1981?",
          "*Ley Orgánica 6/1981", "Ley Orgánica 2/2007", "Ley Orgánica 4/1979", "Ley Orgánica 8/1980");
      Pregunta s5 = pregunta("¿Qué provincias forman parte de Andalucía? (Marca todas las correctas)",
          "*Almería", "*Jaén", "*Huelva", "Badajoz", "Murcia");
      Pregunta s6 = pregunta("¿Qué día de 1980 se celebró el referéndum de iniciativa autonómica?",
          "*28 de febrero", "6 de diciembre", "23 de febrero", "1 de mayo");

      // Procedimiento administrativo (a1..a6)
      Pregunta a1 = pregunta("¿Qué ley regula el Procedimiento Administrativo Común de las Administraciones Públicas?",
          "*Ley 39/2015", "Ley 40/2015", "Ley 30/1992", "Ley 19/2013");
      Pregunta a2 = pregunta("¿Qué ley regula el régimen jurídico del sector público?",
          "*Ley 40/2015", "Ley 39/2015", "Ley 7/1985", "Ley 50/1997");
      Pregunta a3 = pregunta("¿Cuál es el plazo para interponer el recurso potestativo de reposición contra un acto expreso?",
          "*Un mes", "Quince días", "Dos meses", "Tres meses");
      Pregunta a4 = pregunta("¿Cuál es el plazo para interponer recurso contencioso-administrativo contra un acto expreso?",
          "*Dos meses", "Un mes", "Tres meses", "Seis meses");
      Pregunta a5 = pregunta("¿Cómo puede iniciarse un procedimiento administrativo? (Marca todas las correctas)",
          "*De oficio", "*A solicitud del interesado", "Por acuerdo del Tribunal Constitucional", "Por sorteo");
      Pregunta a6 = pregunta("Si la solicitud de iniciación no reúne los requisitos, ¿de qué plazo dispone el interesado para subsanarla?",
          "*Diez días hábiles", "Cinco días hábiles", "Quince días hábiles", "Un mes");

      // Función pública (g1..g5)
      Pregunta g1 = pregunta("Según el artículo 103.3 de la Constitución, ¿qué principios rigen el acceso a la función pública?",
          "*Mérito y capacidad", "Antigüedad y oposición", "Confianza y libre designación", "Sorteo y residencia");
      Pregunta g2 = pregunta(
          "¿Qué sistemas selectivos prevé el Estatuto Básico del Empleado Público para los funcionarios de carrera? (Marca todas las correctas)",
          "*Oposición", "*Concurso-oposición", "*Concurso, con carácter excepcional",
          "Libre designación", "Sorteo");
      Pregunta g3 = pregunta("¿Qué personal ocupa puestos de confianza o asesoramiento especial de carácter temporal?",
          "*El personal eventual", "Los funcionarios interinos", "El personal laboral fijo", "Los funcionarios de carrera");
      Pregunta g4 = pregunta("¿Qué personal se nombra para cubrir plazas vacantes cuando no es posible hacerlo con funcionarios de carrera?",
          "*Los funcionarios interinos", "El personal eventual", "El personal laboral fijo", "Los funcionarios de carrera");
      Pregunta g5 = pregunta("¿A qué edad se declara la jubilación forzosa del funcionario?",
          "*65 años", "67 años", "60 años", "70 años");

      // Unión Europea (u1..u5)
      Pregunta u1 = pregunta("¿En qué año ingresó España en las Comunidades Europeas?",
          "*1986", "1978", "1992", "1999");
      Pregunta u2 = pregunta("¿Qué tratado creó la Unión Europea?",
          "*El Tratado de Maastricht", "El Tratado de Roma", "El Tratado de Lisboa", "El Tratado de Niza");
      Pregunta u3 = pregunta("¿Cuántos Estados miembros tiene la Unión Europea?",
          "*27", "28", "25", "30");
      Pregunta u4 = pregunta("¿Qué institución europea tiene la iniciativa legislativa?",
          "*La Comisión Europea", "El Parlamento Europeo", "El Consejo Europeo", "El Tribunal de Justicia");
      Pregunta u5 = pregunta("¿Cuáles son instituciones de la Unión Europea? (Marca todas las correctas)",
          "*El Parlamento Europeo", "*El Consejo Europeo", "*La Comisión Europea",
          "El Comité de las Regiones", "El Banco Mundial");

      // Administración local (l1..l5)
      Pregunta l1 = pregunta("¿Qué ley regula las bases del régimen local?",
          "*Ley 7/1985", "Ley 39/2015", "Ley 40/2015", "Ley 50/1997");
      Pregunta l2 = pregunta("¿Quién preside la Corporación municipal?",
          "*El Alcalde", "El Secretario", "El Concejal más votado", "El Subdelegado del Gobierno");
      Pregunta l3 = pregunta("¿Cada cuántos años se celebran las elecciones municipales?",
          "*Cuatro", "Cinco", "Tres", "Seis");
      Pregunta l4 = pregunta("¿Qué órgano integran todos los concejales y preside el Alcalde?",
          "*El Pleno", "La Junta de Gobierno Local", "La Comisión informativa", "La Diputación");
      Pregunta l5 = pregunta("¿Cuáles son entidades locales territoriales? (Marca todas las correctas)",
          "*El municipio", "*La provincia", "*La isla en los archipiélagos balear y canario",
          "La Comunidad Autónoma", "El Estado");

      List<Pregunta> constitucionPool = List.of(c.get(0), c.get(1), c.get(2), c.get(3), c.get(4),
          k1, k2, k3, k4, k5, k6, k7, k8);
      List<Pregunta> estatutoPool = List.of(e.get(0), e.get(1), e.get(2), e.get(3), s1, s2, s3, s4, s5, s6);
      List<Pregunta> procedimientoPool = List.of(p.get(0), p.get(1), p.get(2), p.get(3),
          a1, a2, a3, a4, a5, a6);

      List<Test> publicados = new ArrayList<>();
      // Constitución
      publicados.add(volumen("Constitución · Repaso 1", "Derechos, títulos y sanción de las leyes.", true,
          List.of(k1, k2, k3, k4), facil, constitucion));
      publicados.add(volumen("Constitución · Repaso 2", "Cortes, Defensor del Pueblo y Tribunal Constitucional.", true,
          List.of(k5, k6, k7, k8), facil, constitucion));
      publicados.add(volumen("Constitución · Instituciones del Estado", "La Corona, las Cortes y los órganos de control.", true,
          List.of(c.get(4), k3, k4, k6, k7, k8), medio, constitucion));
      publicados.add(volumen("Constitución · Reto completo", "Todas las preguntas de Constitución del banco.", true,
          constitucionPool, dificil, constitucion));
      volumen("Constitución · Borrador de derechos", "Sin publicar: faltan preguntas.", false,
          List.of(c.get(0), c.get(1), c.get(2), k1), medio, constitucion);
      // Estatuto
      publicados.add(volumen("Estatuto · Conceptos básicos", "Provincias, Parlamento y fechas clave.", true,
          List.of(s1, s2, s6, e.get(3)), facil, estatuto));
      publicados.add(volumen("Estatuto · Normativa", "Leyes orgánicas del Estatuto de Autonomía.", true,
          List.of(s3, s4, e.get(0)), medio, estatuto));
      publicados.add(volumen("Estatuto · Territorio y gobierno", "Provincias, sede e instituciones.", true,
          List.of(s1, s5, e.get(1), e.get(2), s2), medio, estatuto));
      volumen("Estatuto · Pendiente de revisar", "Sin publicar: pendiente de revisión.", false,
          List.of(s3, s4), facil, estatuto);
      // Procedimiento administrativo
      publicados.add(volumen("Procedimiento · Plazos", "Plazos de recursos, subsanación y resolución.", true,
          List.of(p.get(0), p.get(1), a3, a4, a6), medio, procedimiento));
      publicados.add(volumen("Procedimiento · Normativa básica", "Leyes 39/2015 y 40/2015 y silencio administrativo.", true,
          List.of(a1, a2, p.get(3)), facil, procedimiento));
      publicados.add(volumen("Procedimiento · Iniciación", "Cómo empieza un procedimiento y relaciones electrónicas.", true,
          List.of(a5, a6, p.get(2)), medio, procedimiento));
      publicados.add(volumen("Procedimiento · Reto completo", "Todas las preguntas de procedimiento del banco.", true,
          procedimientoPool, dificil, procedimiento));
      volumen("Procedimiento · Notificaciones (borrador)", "Sin publicar.", false,
          List.of(a1, a3), medio, procedimiento);
      // Función pública
      publicados.add(volumen("Función pública · Básico", "Acceso y clases de personal.", true,
          List.of(f.get(1), g1, g3, g4), facil, funcion));
      publicados.add(volumen("Función pública · Clases de personal", "Funcionarios, interinos, laborales y eventuales.", true,
          List.of(f.get(0), g3, g4, f.get(1)), medio, funcion));
      publicados.add(volumen("Función pública · Avanzado", "Todas las preguntas de función pública.", true,
          List.of(f.get(0), f.get(1), g1, g2, g3, g4, g5), dificil, funcion));
      // Unión Europea
      publicados.add(volumen("Unión Europea · Introducción", "Ingreso de España, tratados y Estados miembros.", true,
          List.of(u1, u2, u3), facil, europea));
      publicados.add(volumen("Unión Europea · Instituciones", "Comisión, Parlamento y Consejo Europeo.", true,
          List.of(u4, u5, u3), medio, europea));
      volumen("Unión Europea · Borrador", "Sin publicar.", false, List.of(u1, u4), facil, europea);
      // Administración local
      publicados.add(volumen("Administración local · Básico", "Ley de Bases del Régimen Local y elecciones.", true,
          List.of(l1, l2, l3), facil, local));
      publicados.add(volumen("Administración local · Órganos y entidades", "Pleno, Alcalde y entidades locales.", true,
          List.of(l4, l5, l2), medio, local));
      // Simulacros
      publicados.add(volumen("Simulacro 2 · Bloque jurídico", "Constitución, procedimiento y función pública.", true,
          List.of(c.get(0), k4, k6, k7, a1, a3, a5, a6, g1, g2, g4, g5), simulacro, dificil));
      publicados.add(volumen("Simulacro 3 · Bloque territorial", "Estatuto, administración local y Unión Europea.", true,
          List.of(s1, s3, s5, s6, l1, l4, l5, u1, u2, u5), simulacro, medio));
      volumen("Simulacro 4 · En preparación", "Sin publicar.", false,
          List.of(c.get(1), e.get(2), p.get(1), f.get(0)), simulacro, dificil);

      // Realizaciones de user y maria (historial paginado y estadísticas con aciertos variados)
      for (int i = 0; i < 14; i++) {
        Test t = publicados.get(i);
        finalizadaAuto(user, t, (i * 5 + 1) % (t.getPreguntas().size() + 1));
      }
      for (int i = 0; i < 12; i++) {
        Test t = publicados.get(publicados.size() - 1 - i);
        finalizadaAuto(maria, t, (i * 3 + 2) % (t.getPreguntas().size() + 1));
      }
    }

    /** Test del volumen: 1 punto por pregunta y 2 si es de respuesta múltiple. */
    private Test volumen(
        String nombre, String descripcion, boolean activo, List<Pregunta> preguntas, Etiqueta... etiquetas) {
      Test t = test(nombre, descripcion, activo, etiquetas);
      int orden = 1;
      for (Pregunta pregunta : preguntas) {
        boolean multiple = pregunta.getRespuestas().stream().filter(Respuesta::isCorrecta).count() > 1;
        t.agregarPregunta(pregunta, multiple ? DOS : UNO, orden++);
      }
      return tests.save(t);
    }

    /** Realización terminada en la que se aciertan las {@code aciertos} primeras preguntas. */
    private void finalizadaAuto(Usuario usuario, Test test, int aciertos) {
      List<TestPregunta> items = new ArrayList<>(test.getPreguntas());
      int[][] marcadas = new int[items.size()][];
      for (int i = 0; i < items.size(); i++) {
        List<Respuesta> respuestas = items.get(i).getPregunta().getRespuestas();
        boolean acertar = i < aciertos;
        marcadas[i] =
            respuestas.stream()
                .filter(r -> r.isCorrecta() == acertar)
                .limit(acertar ? Long.MAX_VALUE : 1)
                .mapToInt(Respuesta::getOrden)
                .toArray();
      }
      finalizada(usuario, test, marcadas);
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
