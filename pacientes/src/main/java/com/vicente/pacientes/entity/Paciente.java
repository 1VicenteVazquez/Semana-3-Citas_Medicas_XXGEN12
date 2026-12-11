package com.vicente.pacientes.entity;

import com.vicente.commons.enums.EstadoRegistro;
import com.vicente.commons.exceptions.ConflictoException;
import com.vicente.commons.exceptions.DatoInvalidoException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Locale;

@Entity
@Table(name = "PACIENTES")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class Paciente {

    private static final String PATRON_EMAIL = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final String PATRON_TELEFONO = "^[0-9]{10}$";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PACIENTE")
    private Long id;

    @Column(name = "NOMBRE", length = 50, nullable = false)
    private String nombre;

    @Column(name = "APELLIDO_PATERNO", length = 50, nullable = false)
    private String apellidoPaterno;

    @Column(name = "APELLIDO_MATERNO", length = 50, nullable = false)
    private String apellidoMaterno;

    @Column(name = "EDAD", nullable = false)
    private Short edad;

    @Column(name = "PESO", nullable = false)
    private Double peso;

    @Column(name = "ESTATURA", nullable = false)
    private Double estatura;

    @Column(name = "IMC", nullable = false)
    private Double imc;

    @Column(name = "EMAIL", length = 100, nullable = false)
    private String email;

    @Column(name = "NUM_EXPEDIENTE", length = 20, nullable = false)
    private String numExpediente;

    @Column(name = "TELEFONO", length = 10, nullable = false)
    private String telefono;

    @Column(name = "DIRECCION", length = 150, nullable = false)
    private String direccion;

    @JdbcTypeCode(SqlTypes.NAMED_ENUM) //@JdbcTypeCode(SqlTypes.NAMED_ENUM): (Hibernate 6) indica que en la BD la columna es un tipo ENUM nativo con nombre, no un VARCHAR/entero.Sin esto, Hibernate enviaría el valor como texto y la BD podría rechazarlo.
    @Enumerated(EnumType.STRING) //guarda el NOMBRE del enum ("ACTIVO") en lugar de su posición (ORDINAL)

    @Column(name = "ESTADO_REGISTRO", nullable = false)
    private EstadoRegistro estadoRegistro;

    public static Paciente crear(
            String nombre,
            String apellidoPaterno,
            String apellidoMaterno,
            Short edad,
            Double peso,
            Double estatura,
            String email,
            String telefono,
            String direccion) {

        // Valida y normaliza (trim, email en minúsculas) antes de construir el objeto.
        DatosPaciente datos = validarDatos(
                nombre, apellidoPaterno, apellidoMaterno, edad,
                peso, estatura, email, telefono, direccion);
        double imc = calcularImc(datos.peso(), datos.estatura());

        return Paciente.builder()
                .nombre(datos.nombre())
                .apellidoPaterno(datos.apellidoPaterno())
                .apellidoMaterno(datos.apellidoMaterno())
                .edad(datos.edad())
                .peso(datos.peso())
                .estatura(datos.estatura())
                .imc(imc)
                .email(datos.email())
                .numExpediente(generarNumExpediente(datos.telefono()))
                .telefono(datos.telefono())
                .direccion(datos.direccion())
                .estadoRegistro(EstadoRegistro.ACTIVO) // Todo paciente nuevo nace activo.
                .build();
    }

    public void actualizar(
            String nombre,
            String apellidoPaterno,
            String apellidoMaterno,
            Short edad,
            Double peso,
            Double estatura,
            String email,
            String telefono,
            String direccion) {

        validarNoEliminado();
        DatosPaciente datos = validarDatos(
                nombre, apellidoPaterno, apellidoMaterno, edad,
                peso, estatura, email, telefono, direccion);
        double nuevoImc = calcularImc(datos.peso(), datos.estatura());

        this.nombre = datos.nombre();
        this.apellidoPaterno = datos.apellidoPaterno();
        this.apellidoMaterno = datos.apellidoMaterno();
        this.edad = datos.edad();
        this.peso = datos.peso();
        this.estatura = datos.estatura();
        this.imc = nuevoImc;
        this.email = datos.email();
        this.numExpediente = generarNumExpediente(datos.telefono());
        this.telefono = datos.telefono();
        this.direccion = datos.direccion();
    }

    public void eliminarLogicamente() {
        validarNoEliminado();
        this.estadoRegistro = EstadoRegistro.ELIMINADO;
    }

    public String obtenerNombreCompleto() {
        return String.join(" ", nombre, apellidoPaterno, apellidoMaterno);
    }

    private void validarNoEliminado() {
        if (estadoRegistro == EstadoRegistro.ELIMINADO) {
            throw new ConflictoException("El paciente ya está eliminado");
        }
    }

    private static DatosPaciente validarDatos(
            String nombre,
            String apellidoPaterno,
            String apellidoMaterno,
            Short edad,
            Double peso,
            Double estatura,
            String email,
            String telefono,
            String direccion) {

        String nombreValidado = validarTexto(nombre, 50, "El nombre");
        String paternoValidado = validarTexto(apellidoPaterno, 50, "El apellido paterno");
        String maternoValidado = validarTexto(apellidoMaterno, 50, "El apellido materno");
        String emailValidado = validarTexto(email, 100, "El email").toLowerCase(Locale.ROOT);
        String telefonoValidado = validarTexto(telefono, 10, "El teléfono");
        String direccionValidada = validarTexto(direccion, 150, "La dirección");

        if (edad == null || edad < 1 || edad > 100) {
            throw new DatoInvalidoException("La edad debe estar entre 1 y 100 años");
        }
        if (peso == null || !Double.isFinite(peso) || peso < 0.1 || peso > 200) {
            throw new DatoInvalidoException("El peso debe estar entre 0.1 y 200 kg");
        }
        if (estatura == null || !Double.isFinite(estatura)
                || estatura < 1.0 || estatura > 2.0) {
            throw new DatoInvalidoException("La estatura debe estar entre 1.0 y 2.0 m");
        }
        if (!emailValidado.matches(PATRON_EMAIL)) {
            throw new DatoInvalidoException("El email no tiene un formato válido");
        }
        if (!telefonoValidado.matches(PATRON_TELEFONO)) {
            throw new DatoInvalidoException("El teléfono debe contener exactamente 10 dígitos");
        }

        return new DatosPaciente(
                nombreValidado, paternoValidado, maternoValidado, edad,
                peso, estatura, emailValidado, telefonoValidado, direccionValidada);
    }

    private static String validarTexto(String valor, int maximo, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new DatoInvalidoException(campo + " es obligatorio");
        }
        String valorLimpio = valor.trim();
        if (valorLimpio.length() > maximo) {
            throw new DatoInvalidoException(campo + " no puede exceder " + maximo + " caracteres");
        }
        return valorLimpio;
    }

    private static double calcularImc(double peso, double estatura) {
        return peso / (estatura * estatura);
    }

    private static String generarNumExpediente(String telefono) {
        StringBuilder expediente = new StringBuilder(20);
        for (char digito : telefono.toCharArray()) {
            expediente.append(digito).append('X');
        }
        return expediente.toString();
    }

    private record DatosPaciente(
            String nombre,
            String apellidoPaterno,
            String apellidoMaterno,
            Short edad,
            Double peso,
            Double estatura,
            String email,
            String telefono,
            String direccion) {
    }
}
