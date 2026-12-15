package com.LUNA.Huespedes.entity;

import com.LUNA.commons.enums.EstadoRegistro;
import com.LUNA.commons.enums.TipoDocumento;
import com.LUNA.commons.exceptions.ConflictoException;
import com.LUNA.commons.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Locale;

@Entity
@Table(name = "HUESPEDES")
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Getter
public class Huesped {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_HUESPED")
    private Long id;

    @Column(name = "NOMBRE", length = 50, nullable = false)
    private String nombre;

    @Column(name = "APELLIDO_PATERNO", length = 50, nullable = false)
    private String apellidoPaterno;

    @Column(name = "APELLIDO_MATERNO", length = 50, nullable = false)
    private String apellidoMaterno;

    @Column(name = "EMAIL", length = 254, nullable = false)
    private String email;

    @Column(name = "TELEFONO", length = 10, nullable = false)
    private String telefono;

    @Enumerated(EnumType.STRING)
    @Column(name = "TIPO_DOCUMENTO", length = 15, nullable = false)
    private TipoDocumento tipoDocumento;

    @Column(name = "NUMERO_DOCUMENTO", length = 20, nullable = false)
    private String numeroDocumento;

    @Column(name = "NACIONALIDAD", length = 100, nullable = false)
    private String nacionalidad;

    @Enumerated(EnumType.STRING)
    @Column(name = "ESTADO_REGISTRO", length = 10, nullable = false)
    private EstadoRegistro estadoRegistro;


    private static void validarDatos(
            String nombre, String apellidoPaterno,
            String apellidoMaterno, String email,
            String telefono, TipoDocumento tipoDocumento,
            String numeroDocumento, String nacionalidad) {

        StringCustomUtils.validarTamanio(
                normalizarTexto(nombre), 2, 50,
                "El nombre es requerido y debe contener entre 2 y 50 caracteres");

        StringCustomUtils.validarTamanio(
                normalizarTexto(apellidoPaterno), 2, 50,
                "El apellido paterno es requerido y debe contener entre 2 y 50 caracteres");

        StringCustomUtils.validarTamanio(
                normalizarTexto(apellidoMaterno), 2, 50,
                "El apellido materno es requerido y debe contener entre 2 y 50 caracteres");

        StringCustomUtils.validarEmail(
                normalizarEmail(email),
                "El email es requerido y debe tener un formato válido");

        StringCustomUtils.validarTamanio(
                normalizarEmail(email), 1, 254,
                "El email debe contener hasta 254 caracteres");

        StringCustomUtils.validarTelefono(
                normalizarTexto(telefono),
                "El teléfono es requerido y debe contener exactamente 10 dígitos numéricos");

        StringCustomUtils.validarNoVacioGenerico(
                tipoDocumento,
                "El tipo de documento es requerido");

        StringCustomUtils.validarTamanio(
                normalizarTexto(numeroDocumento), 8, 20,
                "El número de documento es requerido y debe contener entre 8 y 20 caracteres");

        StringCustomUtils.validarTamanio(
                normalizarTexto(nacionalidad), 1, 100,
                "La nacionalidad es requerida y debe contener hasta 100 caracteres");
    }


    private static String normalizarTexto(String valor) {

        return valor == null ? null : valor.trim();
    }

    public String obtenerNombreCompleto() {
        return String.join(" ",
                this.getNombre(),
                this.getApellidoPaterno(),
                this.getApellidoMaterno());
    }


    private static String normalizarEmail(String email) {

        return email == null
                ? null
                : email.trim().toLowerCase(Locale.ROOT);
    }


    private void validarNoEliminado() {

        if (this.estadoRegistro == EstadoRegistro.ELIMINADO)
            throw new ConflictoException("El huésped ya está eliminado");
    }


    public void eliminar() {

        validarNoEliminado();

        this.estadoRegistro = EstadoRegistro.ELIMINADO;
    }


    public void actualizar(
            String nombre, String apellidoPaterno,
            String apellidoMaterno, String email,
            String telefono, TipoDocumento tipoDocumento,
            String numeroDocumento, String nacionalidad) {

        validarNoEliminado();

        validarDatos(nombre, apellidoPaterno, apellidoMaterno,
                email, telefono, tipoDocumento,
                numeroDocumento, nacionalidad);

        this.nombre = normalizarTexto(nombre);
        this.apellidoPaterno = normalizarTexto(apellidoPaterno);
        this.apellidoMaterno = normalizarTexto(apellidoMaterno);
        this.email = normalizarEmail(email);
        this.telefono = normalizarTexto(telefono);
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = normalizarTexto(numeroDocumento);
        this.nacionalidad = normalizarTexto(nacionalidad);
    }


    public static Huesped crear(
            String nombre, String apellidoPaterno,
            String apellidoMaterno, String email,
            String telefono, TipoDocumento tipoDocumento,
            String numeroDocumento, String nacionalidad) {

        validarDatos(nombre, apellidoPaterno, apellidoMaterno,
                email, telefono, tipoDocumento,
                numeroDocumento, nacionalidad);

        return Huesped.builder()
                .nombre(normalizarTexto(nombre))
                .apellidoPaterno(normalizarTexto(apellidoPaterno))
                .apellidoMaterno(normalizarTexto(apellidoMaterno))
                .email(normalizarEmail(email))
                .telefono(normalizarTexto(telefono))
                .tipoDocumento(tipoDocumento)
                .numeroDocumento(normalizarTexto(numeroDocumento))
                .nacionalidad(normalizarTexto(nacionalidad))
                .estadoRegistro(EstadoRegistro.ACTIVO)
                .build();
    }
}
