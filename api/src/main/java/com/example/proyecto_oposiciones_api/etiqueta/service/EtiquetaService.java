package com.example.proyecto_oposiciones_api.etiqueta.service;

import com.example.proyecto_oposiciones_api.common.error.ConflictException;
import com.example.proyecto_oposiciones_api.common.error.NotFoundException;
import com.example.proyecto_oposiciones_api.etiqueta.domain.Etiqueta;
import com.example.proyecto_oposiciones_api.etiqueta.dto.EtiquetaRequest;
import com.example.proyecto_oposiciones_api.etiqueta.dto.EtiquetaResponse;
import com.example.proyecto_oposiciones_api.etiqueta.repository.EtiquetaRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EtiquetaService {

  private static final Sort POR_NOMBRE = Sort.by(Sort.Order.asc("nombre").ignoreCase());

  private final EtiquetaRepository etiquetaRepository;

  public EtiquetaService(EtiquetaRepository etiquetaRepository) {
    this.etiquetaRepository = etiquetaRepository;
  }

  @Transactional(readOnly = true)
  public List<EtiquetaResponse> listar() {
    return etiquetaRepository.findAll(POR_NOMBRE).stream().map(EtiquetaResponse::from).toList();
  }

  @Transactional(readOnly = true)
  public EtiquetaResponse obtener(Long id) {
    return EtiquetaResponse.from(buscar(id));
  }

  @Transactional
  public EtiquetaResponse crear(EtiquetaRequest request) {
    String nombre = request.nombre();
    if (etiquetaRepository.existsByNombreIgnoreCase(nombre)) {
      throw nombreDuplicado(nombre);
    }
    try {
      return EtiquetaResponse.from(etiquetaRepository.saveAndFlush(new Etiqueta(nombre)));
    } catch (DataIntegrityViolationException e) {
      // Dos altas simultáneas con el mismo nombre: la restricción única de la BD lo detecta.
      throw nombreDuplicado(nombre);
    }
  }

  @Transactional
  public EtiquetaResponse actualizar(Long id, EtiquetaRequest request) {
    Etiqueta etiqueta = buscar(id);
    String nombre = request.nombre();
    // Se excluye la propia etiqueta: cambiar solo mayúsculas ("facil" → "Facil") es válido.
    if (etiquetaRepository.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
      throw nombreDuplicado(nombre);
    }
    etiqueta.setNombre(nombre);
    try {
      return EtiquetaResponse.from(etiquetaRepository.saveAndFlush(etiqueta));
    } catch (DataIntegrityViolationException e) {
      throw nombreDuplicado(nombre);
    }
  }

  /**
   * Borra la etiqueta y la desvincula de los tests que la usan (solo se eliminan las filas de la
   * tabla intermedia; ENTIDADES.md §4).
   */
  @Transactional
  public void eliminar(Long id) {
    if (!etiquetaRepository.existsById(id)) {
      throw noEncontrada(id);
    }
    etiquetaRepository.desvincularDeTests(id);
    etiquetaRepository.deleteById(id);
  }

  private Etiqueta buscar(Long id) {
    return etiquetaRepository.findById(id).orElseThrow(() -> noEncontrada(id));
  }

  private NotFoundException noEncontrada(Long id) {
    return new NotFoundException("No existe la etiqueta con id " + id);
  }

  private ConflictException nombreDuplicado(String nombre) {
    return new ConflictException("Ya existe una etiqueta con el nombre '" + nombre + "'");
  }
}
