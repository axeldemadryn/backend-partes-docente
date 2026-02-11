package model;

import javax.persistence.TemporalType;
import javax.persistence.CascadeType;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Column;
import javax.persistence.JoinColumn;
import javax.persistence.JoinTable;
import javax.persistence.Temporal;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.ManyToOne;
import javax.persistence.ManyToMany;
import javax.persistence.ElementCollection;
import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Collection;

import java.util.Calendar;

@Entity
public class Licencia {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Calendar pedidoDesde;

    @Temporal(TemporalType.DATE)
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Calendar pedidoHasta;

    @Column(nullable = true, length = 90)
    private String domicilio;

    private boolean certificadoMedico;

    @ManyToOne
    private Persona persona;

    @ManyToMany
    private Collection<Designacion> designaciones;

    @ManyToOne
    private ArticuloLicencia articuloLicencia;

    private Validacion licenciaValida;

    public Licencia() {

    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Validacion getLicenciaValida() {
        return licenciaValida;
    }

    public void setLicenciaValida(Validacion licenciaValida) {
        this.licenciaValida = licenciaValida;
    }

    public Calendar getPedidoDesde() {
        return pedidoDesde;
    }

    public void setPedidoDesde(Calendar pedidoDesde) {
        this.pedidoDesde = pedidoDesde;
    }

    public Calendar getPedidoHasta() {
        return pedidoHasta;
    }

    public void setPedidoHasta(Calendar pedidoHasta) {
        this.pedidoHasta = pedidoHasta;
    }

    public String getDomicilio() {
        return domicilio;
    }

    public void setDomicilio(String domicilio) {
        this.domicilio = domicilio;
    }

    public boolean isCertificadoMedico() {
        return certificadoMedico;
    }

    public void setCertificadoMedico(boolean certificadoMedico) {
        this.certificadoMedico = certificadoMedico;
    }

    public Persona getPersona() {
        return persona;
    }

    public void setPersona(Persona persona) {
        this.persona = persona;
    }

    public void setDesignaciones(Collection<Designacion> designaciones) {
        this.designaciones = designaciones;
    }

    public ArticuloLicencia getArticuloLicencia() {
        return articuloLicencia;
    }

    public void setArticuloLicencia(ArticuloLicencia articuloLicencia) {
        this.articuloLicencia = articuloLicencia;
    }

}
