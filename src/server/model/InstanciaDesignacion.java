package model;

import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.ManyToOne;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.FetchType;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.util.Calendar;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;
import javax.persistence.JoinColumn;
import javax.persistence.Column;

@Entity
public class InstanciaDesignacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    private int cargaHoraria;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern="yyyy-MM-dd")
    private Calendar fechaInicio;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern="yyyy-MM-dd")
    @Column(nullable = true)
    private Calendar fechaFin;

    @ManyToOne
    private TipoDesignacion tipoDesignacion;

    @ManyToOne
    @JoinColumn(nullable = true)
    private Division division;

    public int getId() {
        return this.id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCargaHoraria() {
        return this.cargaHoraria;
    }

    public void setCargaHoraria(int cargaHoraria) {
        this.cargaHoraria = cargaHoraria;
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

    public TipoDesignacion getTipoDesignacion() {
        return this.tipoDesignacion;
    }

    public void setTipoDesignacion(TipoDesignacion tipoDesignacion) {
        this.tipoDesignacion = tipoDesignacion;
    }

    public void setDivision(Division division) {
        this.division = division;
    }

    public Division getDivision() {
        return this.division;
    }

}
