/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package radnik2;

import entiteti.Audio;
import entiteti.Kategorija;
import java.io.Serializable;
import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.Resource;
import javax.jms.Connection;
import javax.jms.ConnectionFactory;
import javax.jms.JMSConsumer;
import javax.jms.JMSContext;
import javax.jms.JMSException;
import javax.jms.JMSProducer;
import javax.jms.ObjectMessage;
import javax.jms.Queue;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.NoResultException;
import javax.persistence.Persistence;
import javax.persistence.TypedQuery;
import straniEntiteti.Korisnik;

/**
 *
 * @author User
 */
public class Main {

    @Resource(lookup = "jms/__defaultConnectionFactory")
    private static ConnectionFactory connectionFactory;
    @Resource (lookup = "radnik2in")
    private static Queue radnik2in;
    @Resource (lookup = "radnik2out")
    private static Queue radnik2out;
    private static EntityManagerFactory emf ;
    private static EntityManager em;
    private static EntityManagerFactory emf1 ;
    private static EntityManager em1;
    private static JMSContext context;
    private static Connection connection;
    
    public static void main(String[] args) {
        emf = Persistence.createEntityManagerFactory("radnik2PU");
        em  = emf.createEntityManager();
        emf1 = Persistence.createEntityManagerFactory("radnik1PU");
        em1  = emf1.createEntityManager();
        context = connectionFactory.createContext(); 
        JMSConsumer consumer = context.createConsumer(radnik2in);
        JMSProducer producer = context.createProducer();
        try
        {
            connection = connectionFactory.createConnection();
            connection.start();
            while(true)
            {
                System.out.println("prima");
                ObjectMessage message = (ObjectMessage) consumer.receive();
                System.out.println("PRIMIO IZBOR");
                int choice = message.getIntProperty("task");
                ObjectMessage msg = doTask(choice, message);
                producer.send(radnik2out, msg);
                System.out.println("Poslao");
            }
            
        } catch (JMSException ex)
        {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
    }

    private static ObjectMessage doTask(int choice, ObjectMessage message) {
        switch(choice)
        {
            case 5:
                return napraviKategoriju(message);
            case 6:
                return napraviAudio(message);
            case 7:
                return promeniAudio(message);
            case 8:
                return dodajKategoriju(message);
            case 17:
                return brisanjeAudioKorisnika(message);
            case 20:
                return dohvatiKategorije(message);
            case 21:
                return dohvatiAudie(message);
            case 22:
                return dohvatiKategorijeAudia(message);
        }
        
        return null;
    }

    private static ObjectMessage napraviKategoriju(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Naziv = message.getStringProperty("Naziv");
            Kategorija kategorija = new Kategorija();
            kategorija.setNaziv(Naziv);
            
            em.getTransaction().begin();
            em.persist(kategorija);
            em.getTransaction().commit();
            
            msg.setIntProperty("status", 1);
            return msg;
            
        } catch (JMSException ex)
        {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;    }

    private static ObjectMessage napraviAudio(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try 
        {
            String naziv = message.getStringProperty("Naziv");
            BigDecimal trajanje = BigDecimal.valueOf(message.getDoubleProperty("Trajanje"));
            
            String datumString = message.getStringProperty("DatumPostavljanja");           
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date datumPostavljanja = null;
            try 
            {
                datumPostavljanja = dateFormat.parse(datumString);
            } catch (ParseException e) 
            {
                msg.setIntProperty("status", 0);
                return msg;
            }
            
            String Korisnik = message.getStringProperty("Korisnik");
            Korisnik korisnik = em1.createNamedQuery("Korisnik.findByIme", Korisnik.class).setParameter("ime", Korisnik).getSingleResult();
            em.getTransaction().begin();
            
            if(korisnik != null)
            {
                int idKorisnik = korisnik.getIdKorisnik();
                Audio a = new Audio();
                a.setNaziv(naziv);
                a.setTrajanje(trajanje);
                a.setIdKorisnik(idKorisnik);
                a.setDatumPostavljanja(datumPostavljanja);
                em.persist(a);
                em.getTransaction().commit();
                msg.setIntProperty("status", 1);
            }
            else
            {
                em.getTransaction().rollback();
                msg.setIntProperty("status", 0);
            }

        } catch (JMSException | RuntimeException ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
            if (em.getTransaction().isActive()) 
            {
                em.getTransaction().rollback();
            }
            try {
                msg.setIntProperty("status", 0);
            } catch (JMSException e) {
                Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, e);
            }
        }
        return msg;
    }

    private static ObjectMessage promeniAudio(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String NazivOld = message.getStringProperty("NazivOld");
            String NazivNew = message.getStringProperty("NazivNew");
            em.getTransaction().begin();
            Audio a = em.createNamedQuery("Audio.findByNaziv", Audio.class).setParameter("naziv", NazivOld).getSingleResult();
            
            if(a != null)
            {
                a.setNaziv(NazivNew);
                em.getTransaction().commit();
                msg.setIntProperty("status", 1);
            }
            else
            {
                em.getTransaction().rollback();
                msg.setIntProperty("status", 0);
            }
            
            msg.setIntProperty("status", 1);
            return msg;
            
        } catch (JMSException ex)
        {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    private static ObjectMessage dodajKategoriju(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();

        try {
            String audioNaziv = message.getStringProperty("Audio");
            String nazivKategorije = message.getStringProperty("Kategorija");

            em.getTransaction().begin();

            Audio trazeniAudio = em
                .createNamedQuery("Audio.findByNaziv", Audio.class)
                .setParameter("naziv", audioNaziv)
                .getSingleResult();

            Kategorija trazenaKategorija = em
                .createNamedQuery("Kategorija.findByNaziv", Kategorija.class)
                .setParameter("naziv", nazivKategorije)
                .getSingleResult();

            if (trazeniAudio != null && trazenaKategorija != null) {
                trazeniAudio.getKategorijaList().add(trazenaKategorija);
                trazenaKategorija.getAudioList().add(trazeniAudio);

                em.getTransaction().commit();
                msg.setIntProperty("status", 1);
            } else {
                em.getTransaction().rollback();
                msg.setIntProperty("status", 0);
            }

    return msg;

} catch (JMSException ex) {
    Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
}

return msg;
    }

    private static ObjectMessage brisanjeAudioKorisnika(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();

        try {
            String audioNaziv = message.getStringProperty("Audio");
            String korisnikIme = message.getStringProperty("Korisnik");

            em.getTransaction().begin();

            Audio audio = em.createNamedQuery("Audio.findByNaziv", Audio.class)
                            .setParameter("naziv", audioNaziv)
                            .getSingleResult();

            Korisnik korisnik = em1.createNamedQuery("Korisnik.findByIme", Korisnik.class)
                                    .setParameter("ime", korisnikIme)
                                    .getSingleResult();

            if (audio != null && korisnik != null && audio.getIdKorisnik().equals(korisnik.getIdKorisnik())) {
                em.remove(audio);
                em.getTransaction().commit();
                msg.setIntProperty("status", 1);
            } else {
                em.getTransaction().rollback();
                msg.setIntProperty("status", 0);
            }

            return msg;

        } catch (JMSException ex) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }

        return null;
    }

    private static ObjectMessage dohvatiKategorije(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            List<Kategorija> kategorijaList = em.createNamedQuery("Kategorija.findAll", Kategorija.class).getResultList();
            List<Kategorija> res = new ArrayList<>();
            kategorijaList.forEach(kategorija -> 
            {
                Kategorija k = new Kategorija();
                k.setIdKategorija(kategorija.getIdKategorija());
                k.setNaziv(kategorija.getNaziv());
                List<Audio> audioList = kategorija.getAudioList();
                List<Audio> al = new ArrayList<>();
                
                audioList.forEach(audio ->
                {
                    Audio a= new Audio();
                    a.setIdAudio(audio.getIdAudio());
                    a.setNaziv(audio.getNaziv());
                    a.setTrajanje(audio.getTrajanje());
                    a.setIdKorisnik(audio.getIdKorisnik());
                    a.setDatumPostavljanja(audio.getDatumPostavljanja());
                    
                    al.add(a);
                });
                k.setAudioList(al);
                res.add(k);
            });
            msg.setObject((Serializable) res);
            msg.setIntProperty("status", 1);

        }catch (NoResultException e) {
            System.out.println("Nema audio snimka sa zadatim nazivom.");
            try {
                msg.setIntProperty("status", 1);
                msg.setObject((Serializable) new ArrayList<>());
            } catch (JMSException ee) {
                Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ee);
            }}
         catch (JMSException ex)
        {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
            em.getTransaction().rollback();
            try {
                msg.setIntProperty("status", 0);
            } catch (JMSException e) {
                Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, e);
            }
        }
        return msg;
    }

    private static ObjectMessage dohvatiAudie(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            List<Audio> audioList = em.createNamedQuery("Audio.findAll", Audio.class).getResultList();
            List<Audio> res = new ArrayList<>();
            audioList.forEach(a -> 
            {
                Audio aa = new Audio();
                aa.setIdAudio(a.getIdAudio());
                aa.setNaziv(a.getNaziv());
                aa.setTrajanje(a.getTrajanje());
                aa.setIdKorisnik(a.getIdKorisnik());
                aa.setDatumPostavljanja(a.getDatumPostavljanja());
                List<Kategorija> kategorijaList = a.getKategorijaList();
                List<Kategorija> kategorijaListReturn = new ArrayList<>();
                kategorijaList.forEach(kategorija -> 
                {
                    Kategorija k = new Kategorija();
                    k.setIdKategorija(kategorija.getIdKategorija());
                    k.setNaziv(kategorija.getNaziv());
                    kategorijaListReturn.add(k);
                });
                aa.setKategorijaList(kategorijaListReturn);
                
                res.add(aa);
            });
            
            msg.setObject((Serializable) res);
            msg.setIntProperty("status", 1);

        }catch (NoResultException e) {
            System.out.println("Nema audio snimka sa zadatim nazivom.");
            try {
                msg.setIntProperty("status", 1);
                msg.setObject((Serializable) new ArrayList<>());
            } catch (JMSException ee) {
                Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ee);
            }}
         catch (JMSException ex)
        {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
            em.getTransaction().rollback();
            try {
                msg.setIntProperty("status", 0);
            } catch (JMSException e) {
                Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, e);
            }
        }
        return msg;
    }

    private static ObjectMessage dohvatiKategorijeAudia(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Audio = message.getStringProperty("Audio");
            Audio a = em.createNamedQuery("Audio.findByNaziv", Audio.class).setParameter("naziv", Audio).getSingleResult();
            
            if(a != null)
            {
                List<Kategorija> kategorijaList = kategorijeAudio(a);
                List<Kategorija> kategorijaListReturn = new ArrayList<>();
                kategorijaList.forEach(kategorija -> 
                {
                    Kategorija k = new Kategorija();
                    k.setIdKategorija(kategorija.getIdKategorija());
                    k.setNaziv(kategorija.getNaziv());
                    kategorijaListReturn.add(k);
                });
                msg.setObject((Serializable) kategorijaListReturn);
                msg.setIntProperty("status", 1);
            }
            else
            {
                msg.setIntProperty("status", 0);
            }

        }catch (NoResultException e) {
            System.out.println("Nema audio snimka sa zadatim nazivom.");
            try {
                msg.setIntProperty("status", 1);
                msg.setObject((Serializable) new ArrayList<>());
            } catch (JMSException ee) {
                Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ee);
            }}
         catch (JMSException ex)
        {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
            em.getTransaction().rollback();
            try {
                msg.setIntProperty("status", 0);
            } catch (JMSException e) {
                Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, e);
            }
        }
        return msg;
    }
    
    private static List<Kategorija> kategorijeAudio(Audio audio) 
    {
        TypedQuery<Kategorija> query = em.createQuery(
        "SELECT k FROM Kategorija k JOIN k.audioList a WHERE a.idAudio = :idAudio", Kategorija.class);
        query.setParameter("idAudio", audio.getIdAudio());
        List<Kategorija> kategorijaList = query.getResultList();
        System.err.println(kategorijaList);
        return kategorijaList;
    }
}
