package com.example.proyecto_oposiciones_api.test.service;

import com.example.proyecto_oposiciones_api.common.error.BusinessRuleException;
import com.example.proyecto_oposiciones_api.common.error.NotFoundException;
import com.example.proyecto_oposiciones_api.etiqueta.domain.Etiqueta;
import com.example.proyecto_oposiciones_api.etiqueta.repository.EtiquetaRepository;
import com.example.proyecto_oposiciones_api.test.domain.Test;
import com.example.proyecto_oposiciones_api.test.dto.TestDetalleResponse;
import com.example.proyecto_oposiciones_api.test.dto.TestEstadoResponse;
import com.example.proyecto_oposiciones_api.test.dto.TestRequest;
import com.example.proyecto_oposiciones_api.test.dto.TestResumenResponse;
import com.example.proyecto_oposiciones_api.test.repository.TestRepository;
import com.example.proyecto_oposiciones_api.test.repository.TestSpecifications;
import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * RN-02: ADMIN gestiona los tests; USER solo consulta los activos (un test inactivo no existe
 * para él, ni en el listado ni en el detalle).
 */
@Service
public class TestService {

  private final TestRepository testRepository;
  private final EtiquetaRepository etiquetaRepository;
  private final UsuarioRepository usuarioRepository;

  public TestService(
      TestRepository testRepository,
      EtiquetaRepository etiquetaRepository,
      UsuarioRepository usuarioRepository) {
    this.testRepository = testRepository;
    this.etiquetaRepository = etiquetaRepository;
    this.usuarioRepository = usuarioRepository;
  }

  /**
   * Dos consultas, sin N+1: la página de tests (con filtros) y, después, las etiquetas de esos
   * tests con un grafo de entidad. {@code activo} solo lo respeta el ADMIN; el USER ve siempre los
   * activos.
   */
  @Transactional(readOnly = true)
  public Page<TestResumenResponse> listar(
      String nombre, Long etiquetaId, Boolean activo, boolean esAdmin, Pageable pageable) {
    Boolean filtroActivo = esAdmin ? activo : Boolean.TRUE;
    Page<Test> pagina =
        testRepository.findAll(
            TestSpecifications.filtro(nombre, etiquetaId, filtroActivo), pageable);
    if (pagina.isEmpty()) {
      return new PageImpl<>(List.of(), pageable, pagina.getTotalElements());
    }

    List<Long> ids = pagina.getContent().stream().map(Test::getId).toList();
    Map<Long, Test> conEtiquetas =
        testRepository.findByIdIn(ids).stream()
            .collect(Collectors.toMap(Test::getId, Function.identity()));
    List<TestResumenResponse> contenido =
        ids.stream().map(id -> TestResumenResponse.from(conEtiquetas.get(id))).toList();
    return new PageImpl<>(contenido, pageable, pagina.getTotalElements());
  }

  /** Recuento global por estado, sin filtros (para el resumen del listado de administración). */
  @Transactional(readOnly = true)
  public TestEstadoResponse contarPorEstado() {
    long publicados = testRepository.countByActivo(true);
    long borradores = testRepository.countByActivo(false);
    return new TestEstadoResponse(publicados + borradores, publicados, borradores);
  }

  @Transactional(readOnly = true)
  public TestDetalleResponse obtener(Long id, boolean esAdmin) {
    Test test = testRepository.findDetalleById(id).orElseThrow(() -> noEncontrado(id));
    if (!esAdmin && !test.isActivo()) {
      throw noEncontrado(id);
    }
    return TestDetalleResponse.from(test);
  }

  @Transactional
  public TestDetalleResponse crear(TestRequest request, String username) {
    Usuario creador =
        usuarioRepository
            .findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new NotFoundException("No existe el usuario '" + username + "'"));
    if (creador.getRol() != Rol.ADMIN) {
      throw new BusinessRuleException("Solo un administrador puede crear tests");
    }
    Test test = new Test(request.nombre(), request.descripcion(), creador);
    if (request.activo() != null) {
      test.setActivo(request.activo());
    }
    resolverEtiquetas(request.etiquetaIds()).forEach(test::agregarEtiqueta);
    testRepository.saveAndFlush(test);
    return TestDetalleResponse.from(test);
  }

  @Transactional
  public TestDetalleResponse actualizar(Long id, TestRequest request) {
    Test test = testRepository.findDetalleById(id).orElseThrow(() -> noEncontrado(id));
    test.setNombre(request.nombre());
    test.setDescripcion(request.descripcion());
    if (request.activo() != null) {
      test.setActivo(request.activo());
    }
    sincronizarEtiquetas(test, resolverEtiquetas(request.etiquetaIds()));
    test.marcarComoModificado();
    testRepository.saveAndFlush(test);
    return TestDetalleResponse.from(test);
  }

  /** Borrado lógico (RN-08): el test queda inactivo y desaparece del catálogo de los USER. */
  @Transactional
  public void eliminar(Long id) {
    Test test = testRepository.findById(id).orElseThrow(() -> noEncontrado(id));
    if (test.isActivo()) {
      test.setActivo(false);
      test.marcarComoModificado();
    }
  }

  private Set<Etiqueta> resolverEtiquetas(Set<Long> ids) {
    if (ids.isEmpty()) {
      return Set.of();
    }
    List<Etiqueta> encontradas = etiquetaRepository.findAllById(ids);
    if (encontradas.size() != ids.size()) {
      Set<Long> faltan = new HashSet<>(ids);
      encontradas.forEach(e -> faltan.remove(e.getId()));
      throw new NotFoundException("No existen las etiquetas con id " + faltan);
    }
    return new HashSet<>(encontradas);
  }

  private void sincronizarEtiquetas(Test test, Set<Etiqueta> nuevas) {
    new HashSet<>(test.getEtiquetas()).stream()
        .filter(e -> !nuevas.contains(e))
        .forEach(test::quitarEtiqueta);
    nuevas.forEach(test::agregarEtiqueta);
  }

  private NotFoundException noEncontrado(Long id) {
    return new NotFoundException("No existe el test con id " + id);
  }
}
