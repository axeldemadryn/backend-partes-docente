package model;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import com.fasterxml.jackson.annotation.JsonFormat;
import javax.persistence.Enumerated;
import javax.persistence.EnumType;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Embeddable;
import javax.persistence.JoinColumn;
import javax.persistence.FetchType;

import java.io.Serializable;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.CascadeType;
import javax.persistence.ElementCollection;

import java.util.Calendar;
import java.util.Collection;

@Entity
public class Designacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(nullable = true, length = 45)
    private String situacionRevista;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern="yyyy-MM-dd")
    private Calendar fechaInicio;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern="yyyy-MM-dd")
    @Column(nullable = true)
    private Calendar fechaFin;

    @ManyToOne
    private InstanciaDesignacion instanciaDesignacion;

    @ManyToOne
    @JoinColumn(name = "persona_id")
    private Persona persona;

    @ElementCollection(targetClass=Horario.class)
    private Collection<Horario> horarios;

    public void setId(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public String getSituacionRevista() {
        return this.situacionRevista;
    }

    public void setsituacionRevista(String situacionRevista) {
        this.situacionRevista = situacionRevista;
    }

    public Calendar getFechaInicio() {
        return this.fechaInicio;
    }

    public void setFechaInicio(Calendar fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public Calendar getFechaFin() {
        return this.fechaFin;
    }

    public void setFechaFin(Calendar fechaFin) {
        this.fechaFin = fechaFin;
    }

    public InstanciaDesignacion getInstanciaDesignacion() {
        return this.instanciaDesignacion;
    }

    public void setInstanciaDesignacion(InstanciaDesignacion instanciaDesignacion) {
        this.instanciaDesignacion = instanciaDesignacion;
    }

    public Persona getPersona() {
        return this.persona;
    }

    public void setPersona(Persona persona) {
        this.persona = persona;
    }

    public void setHorarios(Collection<Horario> horarios) {
        this.horarios = horarios;
    }

    public Collection<Horario> getHorarios() {
        return this.horarios;
    }
}