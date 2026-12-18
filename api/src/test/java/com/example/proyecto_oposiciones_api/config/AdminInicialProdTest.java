package com.example.proyecto_oposiciones_api.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.proyecto_oposiciones_api.usuario.domain.Rol;
import com.example.proyecto_oposiciones_api.usuario.domain.Usuario;
import com.example.proyecto_oposiciones_api.usuario.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

class AdminInicialProdTest {

  private final PasswordEncoder encoder = new BCryptPasswordEncoder();
  private UsuarioRepository usuarios;

  @BeforeEach
  void preparar() {
    usuarios = mock(UsuarioRepository.class);
  }

  private AdminInicialProd con(String username, String email, String password) {
    return new AdminInicialProd(usuarios, encoder, username, email, password);
  }

  @org.junit.jupiter.api.Test
  void sinVariablesNoCreaNada() {
    con("", "", "").run();
    verify(usuarios, never()).save(any());
  }

  @org.junit.jupiter.api.Test
  void conVariablesCreaAdminConPasswordCodificada() {
    con("root", "root@mail.com", "Clave1234").run();

    ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
    verify(usuarios).save(captor.capture());
    Usuario creado = captor.getValue();
    assertThat(creado.getRol()).isEqualTo(Rol.ADMIN);
    assertThat(creado.getUsername()).isEqualTo("root");
    assertThat(creado.getPassword()).isNotEqualTo("Clave1234");
    assertThat(encoder.matches("Clave1234", creado.getPassword())).isTrue();
  }

  @org.junit.jupiter.api.Test
  void siYaHayAdminNoCreaOtro() {
    when(usuarios.existsByRol(Rol.ADMIN)).thenReturn(true);
    con("root", "root@mail.com", "Clave1234").run();
    verify(usuarios, never()).save(any());
  }

  @org.junit.jupiter.api.Test
  void variablesIncompletasImpidenArrancar() {
    assertThatThrownBy(() -> con("root", "", "Clave1234").run())
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("incompleto");
    verify(usuarios, never()).save(any());
  }

  @org.junit.jupiter.api.Test
  void passwordDebilImpideArrancar() {
    assertThatThrownBy(() -> con("root", "root@mail.com", "corta").run())
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("ADMIN_PASSWORD");
    verify(usuarios, never()).save(any());
  }

  @org.junit.jupiter.api.Test
  void usuarioExistenteNoAdminImpideArrancar() {
    when(usuarios.existsByUsernameIgnoreCase("root")).thenReturn(true);
    assertThatThrownBy(() -> con("root", "root@mail.com", "Clave1234").run())
        .isInstanceOf(IllegalStateException.class);
    verify(usuarios, never()).save(any());
  }
}
