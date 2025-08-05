/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package server;

import entiteti.Audio;
import entiteti.Korisnik;
import entiteti.Ocena;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.annotation.Resource;
import javax.jms.ConnectionFactory;
import javax.jms.JMSConsumer;
import javax.jms.JMSContext;
import javax.jms.JMSException;
import javax.jms.JMSProducer;
import javax.jms.Message;
import javax.jms.ObjectMessage;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.jms.Queue;
import javax.ws.rs.POST;
import javax.ws.rs.PathParam;
import javax.ws.rs.core.Response;

/**
 *
 * @author User
 */
@Path("server")
public class Server {
    @PersistenceContext(unitName = "my_persistence_unit_1")
    private EntityManager entityManager1;
    @PersistenceContext(unitName = "my_persistence_unit_2")
    private EntityManager entityManager2;
    @PersistenceContext(unitName = "my_persistence_unit_3")
    private EntityManager entityManager3;
    
    @Resource(lookup = "jms/__defaultConnectionFactory")
    private ConnectionFactory connectionFactory;

    @Resource(lookup  = "radnik1in")
    private Queue radnik1in;
    @Resource(lookup  = "radnik1out")
    private Queue radnik1out;
    
    @Resource(lookup  = "radnik2in")
    private Queue radnik2in;
    @Resource(lookup  = "radnik2out")
    private Queue radnik2out;
    
    @Resource(lookup  = "radnik3in")
    private Queue radnik3in;
    @Resource(lookup  = "radnik3out")
    private Queue radnik3out;
    /*@GET
    @Path("test")
    public Response test(){
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik1out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 12);
            
            producer.send(radnik1in, objectMessage);
            Message message = consumer.receive(3000);
            if (message == null) {
                return Response.status(Response.Status.REQUEST_TIMEOUT)
                           .entity("Poruka nije primljena u roku.")
                           .build();
            }
             if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.CREATED).entity("Uspesno proslo: status " + message.getIntProperty("Status")).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        return Response.serverError().build();
    }*/
    
    @GET
    @Path("test2")
    public Audio get1(){
        return entityManager2.find(Audio.class, 1);
    }
    @GET
    @Path("test1")
    public Ocena get2(){
        return entityManager3.find(Ocena.class, 1);
    }
    
    
    @POST
    @Path("task1/{Naziv}")
    public Response napraviMesto(@PathParam("Naziv") String Naziv)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik1out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 1);
            objectMessage.setStringProperty("Naziv", Naziv);
            producer.send(radnik1in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.CREATED).entity("Uspesno odradjen task 1: Kreirano mesto. status"+ message.getIntProperty("status")).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        
        return Response.serverError().build();
    }
    
    
    
    @POST
    @Path("task2/{Ime}/{Email}/{Godiste}/{Pol}/{idMesta}")
    public Response napraviKorisnika(@PathParam("Ime") String Ime, @PathParam("Email") String Email, @PathParam("Godiste") int Godiste, @PathParam("Pol") String Pol, @PathParam("idMesta") String Mesto)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik1out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 2);
            objectMessage.setStringProperty("Ime", Ime);
            objectMessage.setStringProperty("Email", Email);
            objectMessage.setIntProperty("Godiste", Godiste);
            objectMessage.setStringProperty("Pol", Pol);
            objectMessage.setStringProperty("idMesta", Mesto);
            producer.send(radnik1in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.CREATED).entity("Uspesno odradjen task 2: Kreiran korisnik. status"+ message.getIntProperty("status")).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        return Response.serverError().build();
    }
    
    @POST
    @Path("task3/{Korisnik}/{Email}")
    public Response promeniEmail(@PathParam("Korisnik") String Korisnik, @PathParam("Email") String Email)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik1out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 3);
            objectMessage.setStringProperty("Korisnik", Korisnik);
            objectMessage.setStringProperty("Email", Email);
            producer.send(radnik1in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.ACCEPTED).entity("Uspesno odradjen task 3: Promenjen Email. status"+ message.getIntProperty("status")).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        return Response.serverError().build();
    }
    
    @POST
    @Path("task4/{Korisnik}/{Mesto}")
    public Response promeniMesto(@PathParam("Korisnik") String Korisnik, @PathParam("Mesto") String Mesto)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik1out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 4);
            objectMessage.setStringProperty("Korisnik", Korisnik);
            objectMessage.setStringProperty("Mesto", Mesto);
            producer.send(radnik1in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.ACCEPTED).entity("Uspesno odradjen task 4: Promenjeno mesto. status"+ message.getIntProperty("status")).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        return Response.serverError().build();
    }
    @GET
    @Path("task18")
    public Response dohvatiKorisnike()
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik1out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 18);
            producer.send(radnik1in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.OK).entity(((ObjectMessage)message).getObject()).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        return Response.serverError().build();
    }
    @GET
    @Path("task19")
    public Response dohvatiMesta()
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik1out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 19);
            producer.send(radnik1in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.OK).entity(((ObjectMessage)message).getObject()).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        return Response.serverError().build();
    }
    
    //RADNIK 2
    
    @POST
    @Path("task5/{Naziv}")
    public Response napraviKategoriju(@PathParam("Naziv") String Naziv)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik2out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 5);
            objectMessage.setStringProperty("Naziv", Naziv);
            producer.send(radnik2in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.CREATED).entity("Uspesno odradjen task 5: Kreirana aktegorija. status"+ message.getIntProperty("status")).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        
        return Response.serverError().build();
    }
    
    @POST
    @Path("task6/{Naziv}/{Trajanje}/{Korisnik}/{DatumPostavljanja}")
    public Response createVideo(@PathParam("Naziv") String Naziv, @PathParam("Trajanje") Double Trajanje, @PathParam("Korisnik") String Korisnik, @PathParam("DatumPostavljanja") String DatumPostavljanja )
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik2out);
        
        try
        {
            String naziv = Naziv;
            String datumString = DatumPostavljanja;      
            naziv = URLDecoder.decode(Naziv, StandardCharsets.UTF_8.toString());
            datumString = URLDecoder.decode(DatumPostavljanja, StandardCharsets.UTF_8.toString());
            
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 6);
            objectMessage.setStringProperty("Naziv", naziv);
            objectMessage.setDoubleProperty("Trajanje", Trajanje);
            objectMessage.setStringProperty("Korisnik", Korisnik);
            objectMessage.setStringProperty("DatumPostavljanja", datumString);
            producer.send(radnik2in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.CREATED).entity("Uspesno odradjen task 6: Kreiran audio. status"+ message.getIntProperty("status")).build();
            }
        } 
        catch (JMSException | UnsupportedEncodingException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        
        return Response.serverError().build();
    }
    
    @POST
    @Path("task7/{NazivOld}/{NazivNew}")
    public Response updateNaziv(@PathParam("NazivOld") String NazivOld, @PathParam("NazivNew") String NazivNew)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik2out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 7);
            objectMessage.setStringProperty("NazivOld", NazivOld);
            objectMessage.setStringProperty("NazivNew", NazivNew);
            producer.send(radnik2in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.CREATED).entity("Uspesno odradjen task 7: Promenjen naziv. status"+ message.getIntProperty("status")).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        
        return Response.serverError().build();
    }
    
    
    @POST
    @Path("task8/{Audio}/{Kategorija}")
    public Response dodajKategoriju(@PathParam("Audio") String Audio, @PathParam("Kategorija") String Kategorija)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik2out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 8);
            objectMessage.setStringProperty("Audio", Audio);
            objectMessage.setStringProperty("Kategorija", Kategorija);
            producer.send(radnik2in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.CREATED).entity("Uspesno odradjen task 8: Dodata kategorija. status"+ message.getIntProperty("status")).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        
        return Response.serverError().build();
    }
    
    
    @POST
    @Path("task17/{Audio}/{Korisnik}")
    public Response obrisiVideo(@PathParam("Audio") String Audio, @PathParam("Korisnik") String Korisnik)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik2out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 17);
            objectMessage.setStringProperty("Audio", Audio);
            objectMessage.setStringProperty("Korisnik", Korisnik);
            producer.send(radnik2in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.CREATED).entity("Uspesno odradjen task 17: Obrisan audio. status"+ message.getIntProperty("status")).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        
        return Response.serverError().build();
    }
    
    
    
    @GET
    @Path("task20")
    public Response dohvatiKategorije()
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik2out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 20);
            producer.send(radnik2in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.OK).entity(((ObjectMessage)message).getObject()).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        return Response.serverError().build();
    }
    
    @GET
    @Path("task21")
    public Response getAllVideo()
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik2out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 21);
            producer.send(radnik2in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.OK).entity(((ObjectMessage)message).getObject()).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        return Response.serverError().build();
    }
    
    @GET
    @Path("task22/{Audio}")
    public Response dohvatiKategorijaVideo(@PathParam("Audio") String Audio)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik2out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 22);
            objectMessage.setStringProperty("Audio", Audio);
            producer.send(radnik2in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.OK).entity(((ObjectMessage)message).getObject()).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        return Response.serverError().build();
    }
    
    
    
    
    //RADNIK 3
     @POST
    @Path("task9/{Naziv}/{Cena}")
    public Response createPaket(@PathParam("Naziv") String Naziv, @PathParam("Cena") Double Cena)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik3out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 9);
            objectMessage.setStringProperty("Naziv", Naziv);
            objectMessage.setDoubleProperty("Cena", Cena);
            producer.send(radnik3in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.CREATED).entity("Uspesno odradjen task 9: Napravljen paket. status"+ message.getIntProperty("status")).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        
        return Response.serverError().build();
    }
    
    @POST
    @Path("task10/{Naziv}/{Cena}")
    public Response updateCena(@PathParam("Naziv") String Naziv, @PathParam("Cena") Double Cena)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik3out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 10);
            objectMessage.setStringProperty("Naziv", Naziv);
            objectMessage.setDoubleProperty("Cena", Cena);
            producer.send(radnik3in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.CREATED).entity("Uspesno odradjen task 10: Promenjena cena. status"+ message.getIntProperty("status")).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        
        return Response.serverError().build();
    }
    
    
    @POST
    @Path("task11/{Korisnik}/{Paket}/{Cena}/{DatumPocetka}")
    public Response createPretplata(@PathParam("Korisnik") String Korisnik, @PathParam("Paket") String Paket, @PathParam("Cena") Double Cena, @PathParam("DatumPocetka") String DatumPocetka)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik3out);
        try
        {
            String datumString = DatumPocetka;
            
            datumString = URLDecoder.decode(DatumPocetka, StandardCharsets.UTF_8.toString());
            
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 11);
            objectMessage.setStringProperty("Korisnik", Korisnik);
            objectMessage.setStringProperty("Paket", Paket);
            objectMessage.setDoubleProperty("Cena", Cena);
            objectMessage.setStringProperty("DatumPocetka", datumString);
            producer.send(radnik3in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.CREATED).entity("Uspesno odradjen task 11: Napravljena pretplata. status"+ message.getIntProperty("status")).build();
            }
        } 
        catch (JMSException | UnsupportedEncodingException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        
        return Response.serverError().build();
    }
    
    @POST
    @Path("task12/{Korisnik}/{Audio}/{DatumPocetka}/{SekundPocetka}/{SekundOdslusano}")
    public Response createGledanje(@PathParam("Korisnik") String Korisnik, @PathParam("Audio") String Audio, @PathParam("DatumPocetka") String DatumPocetka, @PathParam("SekundPocetka") Integer SekundPocetka, @PathParam("SekundOdslusano") Integer SekundOdslusano)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik3out);
        try
        {
            String datumString = DatumPocetka;
            
            datumString = URLDecoder.decode(DatumPocetka, StandardCharsets.UTF_8.toString());
            
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 12);
            objectMessage.setStringProperty("Korisnik", Korisnik);
            objectMessage.setStringProperty("Audio", Audio);
            objectMessage.setStringProperty("DatumPocetka", datumString);
            objectMessage.setIntProperty("SekundPocetka", SekundPocetka);
            objectMessage.setIntProperty("SekundOdslusano", SekundOdslusano);
            
            producer.send(radnik3in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.CREATED).entity("Uspesno odradjen task 12: Napravljeno slusanje. status"+ message.getIntProperty("status")).build();
            }
        } 
        catch (JMSException | UnsupportedEncodingException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        
        return Response.serverError().build();
    }
    
    @POST
    @Path("task14/{Korisnik}/{Audio}/{Ocena}/{Datum}")
    public Response createOcena(@PathParam("Korisnik") String Korisnik, @PathParam("Audio") String Audio, @PathParam("Ocena") Integer Ocena , @PathParam("Datum") String Datum)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik3out);
        try
        {
            String datumString = Datum;
            datumString = URLDecoder.decode(Datum, StandardCharsets.UTF_8.toString());
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 14);
            objectMessage.setStringProperty("Korisnik", Korisnik);
            objectMessage.setStringProperty("Audio", Audio);
            objectMessage.setIntProperty("Ocena", Ocena);
            objectMessage.setStringProperty("Datum", datumString);
            producer.send(radnik3in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.CREATED).entity("Uspesno odradjen task 14: Napravljena ocena. status"+ message.getIntProperty("status")).build();
            }
            else return Response.status(Response.Status.NOT_ACCEPTABLE).entity("failire task 14 - ocena.").build();
        } 
        catch (JMSException | UnsupportedEncodingException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        
        return Response.serverError().build();
    }
    
    @POST
    @Path("task15/{Korisnik}/{Audio}/{Ocena}")
    public Response promenaOcena(@PathParam("Korisnik") String Korisnik, @PathParam("Audio") String Audio, @PathParam("Ocena") Integer Ocena)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik3out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 15);
            objectMessage.setStringProperty("Korisnik", Korisnik);
            objectMessage.setStringProperty("Audio", Audio);
            objectMessage.setIntProperty("Ocena", Ocena);
            
            producer.send(radnik3in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.ACCEPTED).entity("Uspesno odradjen task 15: Promenjena ocena. status"+ message.getIntProperty("status")).build();
            }
            else return Response.status(Response.Status.NOT_ACCEPTABLE).entity("failire task15 - Update Ocena.").build();
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        
        return Response.serverError().build();
    }
    
    @POST
    @Path("task16/{Korisnik}/{Audio}")
    public Response deleteOcena(@PathParam("Korisnik") String Korisnik, @PathParam("Audio") String Audio)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik3out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 16);
            objectMessage.setStringProperty("Korisnik", Korisnik);
            objectMessage.setStringProperty("Audio", Audio);
            producer.send(radnik3in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.ACCEPTED).entity("Uspesno odradjen task 16: Obrisana ocena. status"+ message.getIntProperty("status")).build();
            }
            else return Response.status(Response.Status.NOT_ACCEPTABLE).entity("failire query 16 - Delete Ocena").build();
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        
        return Response.serverError().build();
    }
    
    
    @GET
    @Path("task23")
    public Response dohvatiPakete()
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik3out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 23);
            producer.send(radnik3in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.OK).entity(((ObjectMessage)message).getObject()).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        return Response.serverError().build();
    }
    
    @GET
    @Path("task24/{Korisnik}")
    public Response dohvatiPretplate(@PathParam("Korisnik") String Korisnik)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik3out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 24);
            objectMessage.setStringProperty("Korisnik", Korisnik);
            producer.send(radnik3in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.OK).entity(((ObjectMessage)message).getObject()).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        return Response.serverError().build();
    }
    
    @GET
    @Path("task25/{Audio}")
    public Response dohvatiSlusanja(@PathParam("Audio") String Audio)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik3out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 25);
            objectMessage.setStringProperty("Audio", Audio);
            producer.send(radnik3in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.OK).entity(((ObjectMessage)message).getObject()).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        return Response.serverError().build();
    }
    
    @GET
    @Path("task26/{Audio}")
    public Response dohvatiOceneAudia(@PathParam("Audio") String Audio)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik3out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 26);
            objectMessage.setStringProperty("Audio", Audio);
            producer.send(radnik3in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.OK).entity(((ObjectMessage)message).getObject()).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        return Response.serverError().build();
    }
    
    
    @GET
    @Path("task27/{Korisnik}")
    public Response dohvatiOmiljene(@PathParam("Korisnik") String Korisnik)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik3out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 27);
            objectMessage.setStringProperty("Korisnik", Korisnik);
            producer.send(radnik3in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.OK).entity(((ObjectMessage)message).getObject()).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        return Response.serverError().build();
    }
    
    
    @POST
    @Path("task13/{Korisnik}/{Audio}")
    public Response createGledanje(@PathParam("Korisnik") String Korisnik, @PathParam("Audio") String Audio)
    {
        JMSContext context = connectionFactory.createContext();
        JMSProducer producer = context.createProducer();
        JMSConsumer consumer = context.createConsumer(radnik3out);
        try
        {
            ObjectMessage objectMessage = context.createObjectMessage();
            objectMessage.setIntProperty("task", 13);
            objectMessage.setStringProperty("Korisnik", Korisnik);
            objectMessage.setStringProperty("Audio", Audio);
            
            producer.send(radnik3in, objectMessage);
            Message message = consumer.receive(3000);
            if(message instanceof ObjectMessage)
            {
                return Response.status(Response.Status.CREATED).entity("Uspesno odradjen task 12: Napravljeno slusanje. status"+ message.getIntProperty("status")).build();
            }
        } 
        catch (JMSException ex)
        {
            Logger.getLogger(Server.class.getName()).log(Level.SEVERE, null, ex);
        }
        finally
        {
            consumer.close();
        }
        
        return Response.serverError().build();
    }
}
