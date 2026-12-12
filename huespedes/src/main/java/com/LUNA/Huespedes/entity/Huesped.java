package com.LUNA.Huespedes.entity;

import com.LUNA.commons.enums.EstadoRegistro;
import com.LUNA.commons.enums.TipoDocumento;
import com.LUNA.commons.exceptions.ConflictoException;
import com.LUNA.commons.exceptions.DatoInvalidoException;
import com.LUNA.commons.utils.StringCustomUtils;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.Locale;
import java.util.regex.Pattern;

@Entity
@Table(name = "HUESPEDES")
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
public class Huesped {

    private static final Pattern PATRON_EMAIL =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private static final Pattern PATRON_TELEFONO =
            Pattern.compile("^[0-9]{10}$");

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


    public static Huesped crear(
            String nombre,
            String apellidoPaterno,
            String apellidoMaterno,
            String email,
            String telefono,
            TipoDocumento tipoDocumento,
            String numeroDocumento,
            String nacionalidad
    ) {

        Huesped huesped = Huesped.builder()
                .estadoRegistro(EstadoRegistro.ACTIVO)
                .build();

        huesped.asignarDatos(
                nombre,
                apellidoPaterno,
                apellidoMaterno,
                email,
                telefono,
                tipoDocumento,
                numeroDocumento,
                nacionalidad
        );

        return huesped;
    }


    public void actualizar(
            String nombre,
            String apellidoPaterno,
            String apellidoMaterno,
            String email,
            String telefono,
            TipoDocumento tipoDocumento,
            String numeroDocumento,
            String nacionalidad
    ) {

        validarNoEliminado();

        asignarDatos(
                nombre,
                apellidoPaterno,
                apellidoMaterno,
                email,
                telefono,
                tipoDocumento,
                numeroDocumento,
                nacionalidad
        );
    }


    public void eliminar() {

        validarNoEliminado();

        this.estadoRegistro = EstadoRegistro.ELIMINADO;
    }


    private void asignarDatos(
            String nombre,
            String apellidoPaterno,
            String apellidoMaterno,
            String email,
            String telefono,
            TipoDocumento tipoDocumento,
            String numeroDocumento,
            String nacionalidad
    ) {

        nombre = validarTexto(
                nombre, 2, 50,
                "El nombre debe tener entre 2 y 50 caracteres"
        );

        apellidoPaterno = validarTexto(
                apellidoPaterno, 2, 50,
                "El apellido paterno debe tener entre 2 y 50 caracteres"
        );

        apellidoMaterno = validarTexto(
                apellidoMaterno, 2, 50,
                "El apellido materno debe tener entre 2 y 50 caracteres"
        );

        email = validarTexto(
                email, 1, 254,
                "El email es requerido y debe contener hasta 254 caracteres"
        ).toLowerCase(Locale.ROOT);

        telefono = validarTexto(
                telefono, 10, 10,
                "El teléfono debe contener exactamente 10 dígitos"
        );

        numeroDocumento = validarTexto(
                numeroDocumento, 8, 20,
                "El número de documento debe tener entre 8 y 20 caracteres"
        );

        nacionalidad = validarTexto(
                nacionalidad, 1, 100,
                "La nacionalidad es requerida y debe contener hasta 100 caracteres"
        );

        StringCustomUtils.validarNoVacioGenerico(
                tipoDocumento,
                "El tipo de documento es requerido"
        );

        StringCustomUtils.validarTamanio(
                email, 1, 254,
                "El email debe contener hasta 254 caracteres"
        );

        validarPatron(
                email,
                PATRON_EMAIL,
                "El email no tiene un formato válido"
        );

        validarPatron(
                telefono,
                PATRON_TELEFONO,
                "El teléfono debe contener exactamente 10 dígitos"
        );

        this.nombre = nombre;
        this.apellidoPaterno = apellidoPaterno;
        this.apellidoMaterno = apellidoMaterno;
        this.email = email;
        this.telefono = telefono;
        this.tipoDocumento = tipoDocumento;
        this.numeroDocumento = numeroDocumento;
        this.nacionalidad = nacionalidad;
    }


    private static String validarTexto(
            String valor,
            int minimo,
            int maximo,
            String mensaje
    ) {

        StringCustomUtils.validarNoVacio(valor, mensaje);

        String textoNormalizado = valor.trim();

        StringCustomUtils.validarTamanio(
                textoNormalizado,
                minimo,
                maximo,
                mensaje
        );

        return textoNormalizado;
    }


    private static void validarPatron(
            String valor,
            Pattern patron,
            String mensaje
    ) {

        if (!patron.matcher(valor).matches()) {
            throw new DatoInvalidoException(mensaje);
        }
    }


    private void validarNoEliminado() {

        if (estadoRegistro == EstadoRegistro.ELIMINADO) {
            throw new ConflictoException(
                    "El huésped ya está eliminado"
            );
        }
    }
}