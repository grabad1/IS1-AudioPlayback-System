/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package entiteti;

import java.io.Serializable;
import javax.persistence.EmbeddedId;
import javax.persistence.Entity;
import javax.persistence.NamedQueries;
import javax.persistence.NamedQuery;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;

/**
 *
 * @author User
 */
@Entity
@Table(name = "omiljeniaudio")
@XmlRootElement
@NamedQueries({
    @NamedQuery(name = "Omiljeniaudio.findAll", query = "SELECT o FROM Omiljeniaudio o"),
    @NamedQuery(name = "Omiljeniaudio.findByIdKorisnik", query = "SELECT o FROM Omiljeniaudio o WHERE o.omiljeniaudioPK.idKorisnik = :idKorisnik"),
    @NamedQuery(name = "Omiljeniaudio.findByIdAudio", query = "SELECT o FROM Omiljeniaudio o WHERE o.omiljeniaudioPK.idAudio = :idAudio")})
public class Omiljeniaudio implements Serializable {

    private static final long serialVersionUID = 1L;
    @EmbeddedId
    protected OmiljeniaudioPK omiljeniaudioPK;

    public Omiljeniaudio() {
    }

    public Omiljeniaudio(OmiljeniaudioPK omiljeniaudioPK) {
        this.omiljeniaudioPK = omiljeniaudioPK;
    }

    public Omiljeniaudio(int idKorisnik, int idAudio) {
        this.omiljeniaudioPK = new OmiljeniaudioPK(idKorisnik, idAudio);
    }

    public OmiljeniaudioPK getOmiljeniaudioPK() {
        return omiljeniaudioPK;
    }

    public void setOmiljeniaudioPK(OmiljeniaudioPK omiljeniaudioPK) {
        this.omiljeniaudioPK = omiljeniaudioPK;
    }

    @Override
    public int hashCode() {
        int hash = 0;
        hash += (omiljeniaudioPK != null ? omiljeniaudioPK.hashCode() : 0);
        return hash;
    }

    @Override
    public boolean equals(Object object) {
        // TODO: Warning - this method won't work in the case the id fields are not set
        if (!(object instanceof Omiljeniaudio)) {
            return false;
        }
        Omiljeniaudio other = (Omiljeniaudio) object;
        if ((this.omiljeniaudioPK == null && other.omiljeniaudioPK != null) || (this.omiljeniaudioPK != null && !this.omiljeniaudioPK.equals(other.omiljeniaudioPK))) {
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        return "entiteti.Omiljeniaudio[ omiljeniaudioPK=" + omiljeniaudioPK + " ]";
    }
    
}
