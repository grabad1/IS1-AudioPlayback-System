/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package radnik3;

import entiteti.Ocena;
import entiteti.Omiljeniaudio;
import entiteti.Paket;
import entiteti.Pretplata;
import entiteti.Slusanje;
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
import entiteti.Audio;
import entiteti.Kategorija;
import stranientiteti.Korisnik;

/**
 *
 * @author User
 */
public class Main {
    @Resource(lookup = "jms/__defaultConnectionFactory")
    private static ConnectionFactory connectionFactory;
    @Resource (lookup = "radnik3in")
    private static Queue radnik3in;
    @Resource (lookup = "radnik3out")
    private static Queue radnik3out;
    private static EntityManagerFactory emf ;
    private static EntityManager em;
    private static EntityManagerFactory emf1 ;
    private static EntityManager em1;
    private static EntityManagerFactory emf2 ;
    private static EntityManager em2;
    private static JMSContext context;
    private static Connection connection;
    public static void main(String[] args) {
        emf = Persistence.createEntityManagerFactory("radnik3PU");
        em  = emf.createEntityManager();
        emf2 = Persistence.createEntityManagerFactory("radnik2PU");
        em2  = emf2.createEntityManager();
        emf1 = Persistence.createEntityManagerFactory("radnik1PU");
        em1  = emf1.createEntityManager();
        context = connectionFactory.createContext(); 
        JMSConsumer consumer = context.createConsumer(radnik3in);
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
                producer.send(radnik3out, msg);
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
            case 9:
                return napraviPaket(message);
            case 10:
                return promeniCenu(message);
            case 11:
                return napraviPretplatu(message);
            case 12:
                return napraviSlusanje(message);
            case 13:
                return dodajUOmiljene(message);
            case 14:
                return napraviOcenu(message);
            case 15:
                return promeniOcenu(message);
            case 16:
                return obrisiOcenu(message);
            case 23:
                return dohvatiPakete(message);
            case 24:
                return dohvatiPretplate(message);
            case 25:
                return dohvatiSlusanja(message);
            case 26:
                return dohvatiOcene(message);
            case 27:
                return dohvatiOmiljene(message);
        }
        
        return null;
    }

    private static ObjectMessage napraviPaket(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Naziv = message.getStringProperty("Naziv");
            BigDecimal Cena = BigDecimal.valueOf(message.getDoubleProperty("Cena"));
            Paket paket = new Paket();
            paket.setNaziv(Naziv);
            paket.setCena(Cena);
            em.getTransaction().begin();
            em.persist(paket);
            em.getTransaction().commit();
            msg.setIntProperty("status", 1);
            return msg;
            
        } catch (JMSException ex)
        {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    private static ObjectMessage promeniCenu(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Naziv = message.getStringProperty("Naziv");
            BigDecimal Cena = BigDecimal.valueOf(message.getDoubleProperty("Cena"));
            em.getTransaction().begin();
            Paket paket = em.createNamedQuery("Paket.findByNaziv", Paket.class).setParameter("naziv", Naziv).getSingleResult();
            
            if(paket != null)
            {
                paket.setCena(Cena);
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

    private static ObjectMessage napraviPretplatu(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Korisnik = message.getStringProperty("Korisnik");
            String Paket = message.getStringProperty("Paket");
            BigDecimal Cena = BigDecimal.valueOf(message.getDoubleProperty("Cena"));
            String datumString = message.getStringProperty("DatumPocetka");
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date datumPocetka = null;
            try 
            {
                datumPocetka = dateFormat.parse(datumString);
            } catch (ParseException e) 
            {
                msg.setIntProperty("status", 0);
                return msg;
            }
            
            em.getTransaction().begin();
            
            Korisnik korisnik = em1.createNamedQuery("Korisnik.findByIme", Korisnik.class).setParameter("ime", Korisnik).getSingleResult();
            Paket paket = em.createNamedQuery("Paket.findByNaziv", Paket.class).setParameter("naziv", Paket).getSingleResult();
            
            if(korisnik != null && paket != null)
            {
                Pretplata pretplata = new Pretplata();
                pretplata.setIdKorisnik(korisnik.getIdKorisnik());
                pretplata.setIdPaket(paket);
                pretplata.setDatumPocetka(datumPocetka);
                pretplata.setCena(Cena);
                em.persist(pretplata);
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

    private static ObjectMessage napraviSlusanje(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Korisnik = message.getStringProperty("Korisnik");
            String Audio = message.getStringProperty("Audio");
            String datumString = message.getStringProperty("DatumPocetka");
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date datumPocetka = null;
            try 
            {
                datumPocetka = dateFormat.parse(datumString);
            } catch (ParseException e) 
            {
                msg.setIntProperty("status", 0);
                return msg;
            }
            
            Integer SekundPocetka = message.getIntProperty("SekundPocetka");
            Integer SekundOdslusano = message.getIntProperty("SekundOdslusano");
            
            em.getTransaction().begin();
            
            
            Korisnik korisnik = em1.createNamedQuery("Korisnik.findByIme", Korisnik.class).setParameter("ime", Korisnik).getSingleResult();
            Audio audio = em2.createNamedQuery("Audio.findByNaziv", Audio.class).setParameter("naziv", Audio).getSingleResult();
            
            if(korisnik != null && audio != null)
            {
                Slusanje s = new Slusanje();
                s.setIdKorisnik(korisnik.getIdKorisnik());
                s.setIdAudio(audio.getIdAudio());
                s.setDatumPocetka(datumPocetka);
                s.setSekundPocetka(SekundPocetka);
                s.setSekundOdslusano(SekundOdslusano);
                
                em.persist(s);
                em.getTransaction().commit();
                msg.setIntProperty("status", 1);
            }
            else
            {
                em.getTransaction().rollback();
                msg.setIntProperty("status", 0);
            }
            
            return msg;
            
        } catch (JMSException ex)
        {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    private static ObjectMessage dodajUOmiljene(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Korisnik = message.getStringProperty("Korisnik");
            String Audio = message.getStringProperty("Audio");
           
            em.getTransaction().begin();
            
            
            Korisnik korisnik = em1.createNamedQuery("Korisnik.findByIme", Korisnik.class).setParameter("ime", Korisnik).getSingleResult();
            Audio audio = em2.createNamedQuery("Audio.findByNaziv", Audio.class).setParameter("naziv", Audio).getSingleResult();
            
            if(korisnik != null && audio != null)
            {
                Omiljeniaudio o = new Omiljeniaudio(korisnik.getIdKorisnik(), audio.getIdAudio());
                em.persist(o);
                em.getTransaction().commit();
                msg.setIntProperty("status", 1);
            }
            else
            {
                em.getTransaction().rollback();
                msg.setIntProperty("status", 0);
            }
            
            return msg;
            
        } catch (JMSException ex)
        {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    private static ObjectMessage napraviOcenu(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Korisnik = message.getStringProperty("Korisnik");
            String nazivAudio = message.getStringProperty("Audio");
            Integer Ocena = message.getIntProperty("Ocena");
            String datumString = message.getStringProperty("Datum");
            
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date datumPocetka = null;
            try 
            {
                datumPocetka = dateFormat.parse(datumString);
            } catch (ParseException e) 
            {
                System.out.println("Datum nije u ispravnom formatu. Pokušajte ponovo.");
                msg.setIntProperty("status", 0); 
                return msg;
            }
            em.getTransaction().begin();
            
            Korisnik korisnik = em1.createNamedQuery("Korisnik.findByIme", Korisnik.class).setParameter("ime", Korisnik).getSingleResult();
            Audio audio = em2.createNamedQuery("Audio.findByNaziv", Audio.class).setParameter("naziv", nazivAudio).getSingleResult();
            
            if(korisnik != null && audio != null && !ocenaPostoji(korisnik, audio))
            {
                Ocena ocena = new Ocena();
                ocena.setIdKorisnik(korisnik.getIdKorisnik());
                ocena.setIdAudio(audio.getIdAudio());
                ocena.setOcena(Ocena);
                ocena.setDatum(datumPocetka);
                
                em.persist(ocena);
                em.getTransaction().commit();
                msg.setIntProperty("status", 1);
            }
            else
            {
                em.getTransaction().rollback();
                msg.setIntProperty("status", 0);
            }
            
            return msg;
            
        } catch (JMSException ex)
        {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    private static ObjectMessage promeniOcenu(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Korisnik = message.getStringProperty("Korisnik");
            String Audio = message.getStringProperty("Audio");
            Integer Ocena = message.getIntProperty("Ocena");
            em.getTransaction().begin();
            
            Korisnik korisnik = em1.createNamedQuery("Korisnik.findByIme", Korisnik.class).setParameter("ime", Korisnik).getSingleResult();
            Audio audio = em2.createNamedQuery("Audio.findByNaziv", Audio.class).setParameter("naziv", Audio).getSingleResult();
            
            if(korisnik != null && audio != null && ocenaPostoji(korisnik, audio))
            {
                Ocena ocena = getOcena(korisnik, audio);
                ocena.setOcena(Ocena);
                em.getTransaction().commit();
                msg.setIntProperty("status", 1);
            }
            else
            {
                em.getTransaction().rollback();
                msg.setIntProperty("status", 0);
            }
            
            return msg;
            
        } catch (JMSException ex)
        {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }
    
    private static ObjectMessage obrisiOcenu(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Korisnik = message.getStringProperty("Korisnik");
            String Audio = message.getStringProperty("Audio");
            em.getTransaction().begin();
            
            Korisnik korisnik = em1.createNamedQuery("Korisnik.findByIme", Korisnik.class).setParameter("ime", Korisnik).getSingleResult();
            Audio audio = em2.createNamedQuery("Audio.findByNaziv", Audio.class).setParameter("naziv", Audio).getSingleResult();
            
            
            if(korisnik != null && audio != null && ocenaPostoji(korisnik, audio))
            {
                Ocena ocena = getOcena(korisnik, audio);
                em.remove(ocena);
                em.getTransaction().commit();
                msg.setIntProperty("status", 1);
            }
            else
            {
                em.getTransaction().rollback();
                msg.setIntProperty("status", 0);
            }
            
            return msg;
            
        } catch (JMSException ex)
        {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    private static ObjectMessage dohvatiPakete(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            List<Paket> paketList = em.createNamedQuery("Paket.findAll", Paket.class).getResultList();
            List<Paket> res = new ArrayList<>(); 
            paketList.forEach(paket -> 
            {
                Paket p = new Paket();
                p.setIdPaket(paket.getIdPaket());
                p.setNaziv(paket.getNaziv());
                p.setCena(paket.getCena());
                res.add(p);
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

    private static ObjectMessage dohvatiPretplate(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Korisnik = message.getStringProperty("Korisnik");
            Korisnik korisnik = em1.createNamedQuery("Korisnik.findByIme", Korisnik.class).setParameter("ime", Korisnik).getSingleResult();
            
            if(korisnik != null)
            {
                List<Pretplata> pretplataList = pretplate(korisnik);
                List<Pretplata> res = new ArrayList<>();

                pretplataList.forEach(pretplata -> 
                {
                    Pretplata p = new Pretplata();
                    p.setIdPretplata(pretplata.getIdPretplata());
                    p.setIdKorisnik(pretplata.getIdKorisnik());
                    
                    Paket pak = new Paket();
                    pak.setIdPaket(pretplata.getIdPaket().getIdPaket());
                    
                    p.setIdPaket(pak);
                    p.setDatumPocetka(pretplata.getDatumPocetka());
                    p.setCena(pretplata.getCena());
                    
                    res.add(p);
                });

                msg.setObject((Serializable) res);
                msg.setIntProperty("status", 1);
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

    private static ObjectMessage dohvatiSlusanja(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Audio = message.getStringProperty("Audio");
            Audio audio = em2.createNamedQuery("Audio.findByNaziv", Audio.class).setParameter("naziv", Audio).getSingleResult();
            
            if(audio != null)
            {
                List<Slusanje> slusanjeList = slusanja(audio);
                List<Slusanje> res = new ArrayList<>();
                slusanjeList.forEach(sl -> 
                {
                    Slusanje s = new Slusanje();
                    s.setIdSlusanje(sl.getIdSlusanje());
                    s.setIdKorisnik(sl.getIdKorisnik());
                    s.setIdAudio(sl.getIdAudio());
                    s.setDatumPocetka(sl.getDatumPocetka());
                    s.setSekundPocetka(sl.getSekundPocetka());
                    s.setSekundOdslusano(sl.getSekundOdslusano());
                    res.add(s);
                });

                msg.setObject((Serializable) res);
                msg.setIntProperty("status", 1);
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

    private static ObjectMessage dohvatiOcene(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Audio = message.getStringProperty("Audio");
            Audio audio = em2.createNamedQuery("Audio.findByNaziv", Audio.class).setParameter("naziv", Audio).getSingleResult();
            
            if(audio != null)
            {
                List<Ocena> ocenaList = ocene(audio);
                List<Ocena> res = new ArrayList<>();
                ocenaList.forEach(ocena -> 
                {
                    Ocena o = new Ocena();
                    o.setIdOcena(ocena.getIdOcena());
                    o.setIdKorisnik(ocena.getIdKorisnik());
                    o.setIdAudio(ocena.getIdAudio());
                    o.setOcena(ocena.getOcena());
                    o.setDatum(ocena.getDatum());
                    
                    res.add(o);
                });

                msg.setObject((Serializable) res);
                msg.setIntProperty("status", 1);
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

    private static ObjectMessage dohvatiOmiljene(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Korisnik = message.getStringProperty("Korisnik");
            Korisnik korisnik = em1.createNamedQuery("Korisnik.findByIme", Korisnik.class).setParameter("ime", Korisnik).getSingleResult();
            
            if(korisnik != null)
            {
                List<Omiljeniaudio> omiljeniList = omiljeni(korisnik);
                List<Audio> res = new ArrayList<>();

                omiljeniList.forEach(om -> 
                {
                    int id = om.getOmiljeniaudioPK().getIdAudio();
                    Audio a =em2.createNamedQuery("Audio.findByIdAudio", Audio.class).setParameter("idAudio", id).getSingleResult();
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
    
    
    private static boolean ocenaPostoji(Korisnik korisnik, Audio audio) 
    {
        TypedQuery<Ocena> query = em.createQuery(
                "SELECT o FROM Ocena o WHERE o.idKorisnik = :idKorisnik AND o.idAudio = :idAudio", Ocena.class);
        query.setParameter("idKorisnik", korisnik.getIdKorisnik());
        query.setParameter("idAudio", audio.getIdAudio());

        List<Ocena> results = query.getResultList();
        return !results.isEmpty();
    }
    
    private static Ocena getOcena(Korisnik korisnik, Audio audio)
    {
        TypedQuery<Ocena> query = em.createQuery(
                "SELECT o FROM Ocena o WHERE o.idKorisnik = :idKorisnik AND o.idAudio = :idAudio", Ocena.class);
            query.setParameter("idKorisnik", korisnik.getIdKorisnik());
            query.setParameter("idAudio", audio.getIdAudio());
            
        Ocena ocena = query.getSingleResult();
        
        return ocena;
    }
    private static List<Pretplata> pretplate(Korisnik korisnik) 
    {
        TypedQuery<Pretplata> query = em.createQuery(
            "SELECT p FROM Pretplata p WHERE p.idKorisnik = :idKorisnik", Pretplata.class);
        query.setParameter("idKorisnik", korisnik.getIdKorisnik());
        List<Pretplata> pretplataList = query.getResultList();
        return pretplataList;
    }
    
    
    private static List<Slusanje> slusanja(Audio audio) 
    {
        TypedQuery<Slusanje> query = em.createQuery(
            "SELECT s FROM Slusanje s WHERE s.idAudio = :idAudio", Slusanje.class);
        query.setParameter("idAudio", audio.getIdAudio());

        List<Slusanje> res = query.getResultList();

        return res;
    }

    private static List<Ocena> ocene(Audio audio) 
    {
        TypedQuery<Ocena> query = em.createQuery(
            "SELECT o FROM Ocena o WHERE o.idAudio = :idAudio", Ocena.class);
        query.setParameter("idAudio", audio.getIdAudio());

        List<Ocena> ocenaList = query.getResultList();

        return ocenaList;
    }

    private static List<Omiljeniaudio> omiljeni(Korisnik korisnik) {
        TypedQuery<Omiljeniaudio> query = em.createQuery(
                "SELECT o FROM Omiljeniaudio o WHERE o.omiljeniaudioPK.idKorisnik = :idKorisnik", Omiljeniaudio.class);
            query.setParameter("idKorisnik", korisnik.getIdKorisnik());
            
        List<Omiljeniaudio> o = query.getResultList();
        return o;
    }
}
