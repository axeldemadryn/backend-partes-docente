package model;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Column;
import javax.persistence.Temporal;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.TemporalType;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.CascadeType;
import javax.persistence.FetchType;

import com.fasterxml.jackson.annotation.JsonIgnore;

import javax.persistence.OneToMany;
import javax.persistence.ElementCollection;
import java.util.Collection;
import com.fasterxml.jackson.annotation.JsonFormat;
import javax.persistence.JoinColumn;

import java.util.Calendar;

@Entity
@NamedQueries({
      @NamedQuery(name = "Persona.findPersonaByDni", query = "SELECT p FROM Persona p WHERE p.dni = :dni")
})
public class Persona {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private int id;

   @Column(unique = true)
   private int numDocente;

   @Column(unique = true)
   private long dni;

   @Column(nullable = true, length = 30, unique = true)
   private String cuil;

   @Column(length = 90)
   private String nombre;

   @Column(length = 90)
   private String apellido;

   @Column(nullable = true, length = 90)
   private String titulo;

   @Temporal(TemporalType.DATE)
   @JsonFormat(pattern = "yyyy-MM-dd")
   @Column(nullable = true)
   private Calendar fechaInicioActividad;

   private char sexo;

   @Column(nullable = true, length = 90)
   private String domicilio;

   @Column(nullable = true, length = 30)
   private String telefono;

   @Temporal(TemporalType.DATE)
   @JsonFormat(pattern = "yyyy-MM-dd")
   @Column(nullable = true)
   private Calendar fechaNacimiento;

   @Column(nullable = true, length = 90)
   private String lugarNacimiento;

   @OneToMany(fetch = FetchType.LAZY, mappedBy = "persona")
   @JsonIgnore
   private Collection<Designacion> designaciones;

   public Persona() {
   }

   public int getId() {
      return this.id;
   }

   public void setId(int id) {
      this.id = id;
   }

   public int getNumDocente() {
      return this.numDocente;
   }

   public void setNumDocente(int numDocente) {
      this.numDocente = numDocente;
   }

   public long getDni() {
      return this.dni;
   }

   public void setDni(long dni) {
      this.dni = dni;
   }

   public String getCuil() {
      return this.cuil;
   }

   public void setCuil(String cuil) {
      this.cuil = cuil;
   }

   public String getNombre() {
      return this.nombre;
   }

   public void setNombre(String nombre) {
      this.nombre = nombre;
   }

   public String getApellido() {
      return this.apellido;
   }

   public void setApellido(String apellido) {
      this.apellido = apellido;
   }

   public String getTitulo() {
      return this.titulo;
   }

   public void setTitulo(String titulo) {
      this.titulo = titulo;
   }

   public Calendar getFechaInicioActividad() {
      return this.fechaInicioActividad;
   }

   public void setFechaInicioActividad(Calendar fechaInicioActividad) {
      this.fechaInicioActividad = fechaInicioActividad;
   }

   public char getSexo() {
      return this.sexo;
   }

   public void setSexo(char sexo) {
      this.sexo = sexo;
   }

   public String getDomicilio() {
      return this.domicilio;
   }

   public void setDomicilio(String domicilio) {
      this.domicilio = domicilio;
   }

   public String getTelefono() {
      return this.telefono;
   }

   public void setTelefono(String telefono) {
      this.telefono = telefono;
   }

   public Calendar getFechaNacimiento() {
      return this.fechaNacimiento;
   }

   public void setFechaNacimiento(Calendar fechaNacimiento) {
      this.fechaNacimiento = fechaNacimiento;
   }

   public String getLugarNacimiento() {
      return this.lugarNacimiento;
   }

   public void setLugarNacimiento(String lugarNacimiento) {
      this.lugarNacimiento = lugarNacimiento;
   }

   public void setDesignaciones(Collection<Designacion> designaciones) {
      this.designaciones = designaciones;
   }

   public Collection<Designacion> getDesignaciones() {
      return designaciones;
   }

}