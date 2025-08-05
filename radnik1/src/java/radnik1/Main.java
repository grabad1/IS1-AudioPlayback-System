/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package radnik1;

import entiteti.Korisnik;
import entiteti.Mesto;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.jms.Connection;
import javax.annotation.Resource;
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

/**
 *
 * @author User
 */
public class Main {

    @Resource(lookup = "jms/__defaultConnectionFactory")
    private static ConnectionFactory connectionFactory;
    @Resource (lookup = "radnik1in")
    private static Queue radnik1in;
    @Resource (lookup = "radnik1out")
    private static Queue radnik1out;
    private static EntityManagerFactory emf ;
    private static EntityManager em;
    private static JMSContext context;
    private static Connection connection;
      
  
    public static void main(String[] args) {
        emf = Persistence.createEntityManagerFactory("radnik1PU");
        em  = emf.createEntityManager();
        context = connectionFactory.createContext(); 
        JMSConsumer consumer = context.createConsumer(radnik1in);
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
                producer.send(radnik1out, msg);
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
            case 1:
                return napraviMesto(message);
            case 2:
                return napraviKorisnika(message);
            case 3:
                return promeniEmail(message);
            case 4:
                return promeniMesto(message);
            case 18:
                return dohvatiKorisnike(message);
            case 19:
                return dohvatiMesta(message);
        }
        
        return null;
    }

    private static ObjectMessage napraviMesto(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Naziv = message.getStringProperty("Naziv");
            Mesto mesto = new Mesto();
            mesto.setNaziv(Naziv);
            
            em.getTransaction().begin();
            em.persist(mesto);
            em.getTransaction().commit();
            msg.setIntProperty("status", 1);
            return msg;
            
        } catch (JMSException ex)
        {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
        }
        return null;
    }

    private static ObjectMessage napraviKorisnika(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Ime = message.getStringProperty("Ime");
            String Email = message.getStringProperty("Email");
            int Godiste = message.getIntProperty("Godiste");
            String Pol = message.getStringProperty("Pol");
            String Mesto = message.getStringProperty("idMesta");
            em.getTransaction().begin();
            Mesto mesto = em.createNamedQuery("Mesto.findByNaziv", Mesto.class).setParameter("naziv", Mesto).getSingleResult();
            
            if(mesto != null)
            {
                Korisnik korisnik = new Korisnik();
                korisnik.setIme(Ime);
                korisnik.setEmail(Email);
                korisnik.setGodiste(Godiste);
                korisnik.setPol(Pol.charAt(0));
                korisnik.setIdMesto(mesto);
                em.persist(korisnik);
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

    private static ObjectMessage promeniEmail(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Korisnik = message.getStringProperty("Korisnik");
            String Email = message.getStringProperty("Email");
            em.getTransaction().begin();
            Korisnik korisnik = em.createNamedQuery("Korisnik.findByIme", Korisnik.class).setParameter("ime", Korisnik).getSingleResult();
            if (korisnik != null)
            {
                korisnik.setEmail(Email);
                em.getTransaction().commit();
                msg.setIntProperty("status", 1);
            }
            else
            {
                em.getTransaction().rollback();
                msg.setIntProperty("status", 0);
            }

        } catch (JMSException ex)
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

    private static ObjectMessage promeniMesto(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            String Korisnik = message.getStringProperty("Korisnik");
            String Mesto = message.getStringProperty("Mesto");

            em.getTransaction().begin();
            Korisnik korisnik = em.createNamedQuery("Korisnik.findByIme", Korisnik.class).setParameter("ime", Korisnik).getSingleResult();
            Mesto mesto = em.createNamedQuery("Mesto.findByNaziv", Mesto.class).setParameter("naziv", Mesto).getSingleResult();
            if (korisnik != null && mesto != null)
            {
                korisnik.setIdMesto(mesto);
                em.getTransaction().commit();
                msg.setIntProperty("status", 1);
            }
            else
            {
                em.getTransaction().rollback();
                msg.setIntProperty("status", 0);
            }

        } catch (JMSException ex)
        {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, ex);
            em.getTransaction().rollback();
            try {
                msg.setIntProperty("status", 0); // Failure
            } catch (JMSException e) {
                Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, e);
            }
        }
        return msg;
    }

    private static ObjectMessage dohvatiKorisnike(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            List<Korisnik> korisnici = em.createNamedQuery("Korisnik.findAll", Korisnik.class).getResultList();
            List<Korisnik> res = new ArrayList<>();
            System.out.println("radnik1.Main.dohvatiKorisnike()");
            korisnici.forEach(korisnik ->
            {
                Korisnik k = new Korisnik();
                Mesto m = new Mesto();
                m.setIdMesto(korisnik.getIdMesto().getIdMesto());
                k.setIdKorisnik(korisnik.getIdKorisnik());
                k.setIme(korisnik.getIme());
                k.setEmail(korisnik.getEmail());
                k.setGodiste(korisnik.getGodiste());
                k.setPol(korisnik.getPol());
                k.setIdMesto(m);
                res.add(k);
                System.out.println("k");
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
        return msg;    }

    private static ObjectMessage dohvatiMesta(ObjectMessage message) {
        ObjectMessage msg = context.createObjectMessage();
        try
        {
            List<Mesto> mesta = em.createNamedQuery("Mesto.findAll", Mesto.class).getResultList();
            List<Mesto> res = new ArrayList<>(); 
            mesta.forEach(mesto -> 
            {
                Mesto m = new Mesto();
                m.setIdMesto(mesto.getIdMesto());
                m.setNaziv(mesto.getNaziv());
                res.add(m);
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
    
}