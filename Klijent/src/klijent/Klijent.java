/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package klijent;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 *
 * @author User
 */
public class Klijent {

    private static Scanner scanner ;
    
    public static void main(String[] args)
    {
        scanner = new Scanner(System.in);
        while(true)
        {
            menu();
            int izbor = izaberi();
            System.out.println("Pozivam odradi sa: " + izbor);
            odradi(izbor);
            System.out.println("Vratio sam se iz odradi()");
        }
        
    }
    private static int izaberi()
    {
        
        int x = scanner.nextInt();
        scanner.nextLine();
        
        if(x < 1 || x > 27)
        {
            System.err.println("Morate izabrati broj koji oznacava funkcionalnost.");
        }
        
        return x;
    }
    private static void odradi(int i) {
        switch(i)
        {
            case 1:
                napraviMesto();
                break;
            case 2:
                napraviKorisnik();
                break;
            case 3:
                promeniEmail();
                break;
            case 4:
                promeniMesto();
                break;
            case 5:
                napraviKategoriju();
                break;
            case 6:
                napraviVideo();
                break;
            case 7:
                noviNazivAudio();
                break;
            case 8:
                dodavanjeKategorije();
                break;
            case 9:
                napraviPaket();
                break;
            case 10:
                promeniCenu();
                break;
            case 11:
                napraviPretplatu();
                break;
            case 12:
                napraviSlusanje();
                break;
            case 13:
                dodajOmiljeni();
                break;
            case 14:
                napraviOcenu();
                break;
            case 15:
                promeniOcenu();
                break;
            case 16:
                obrisiOcenu();
                break;
            case 17:
                obrisiAudio();
                break;
            case 18:
                dohvatiKorisnike();
                break;
            case 19:
                dohvatiMesta();
                break;
            case 20:
                dohvatiKategorije();
                break;
            case 21:
                dohvatiAudie();
                break;
            case 22:
                dohvatiKategorijeAudia();
                break;
            case 23:
                dohvatiPakete();
                break;
            case 24:
                dohvatiPretplateKorisnika();
                break;
            case 25:
                dohvatiSlusanja();
                break;
            case 26:
                dohvatiOceneAudia();
                break;
            case 27:
                dohvatiOmiljene();
                break;
        }
    }
    private static void sendHttpRequest(String urlString, String method) {
        try 
        {
            URL url = new URL(urlString);
            HttpURLConnection httpURLConnection = (HttpURLConnection) url.openConnection();
            httpURLConnection.setRequestMethod(method);
            //httpURLConnection.setRequestProperty("Content-Type", "application/json; utf-8");
            //httpURLConnection.setRequestProperty("Accept", "application/json");

            int responseCode = httpURLConnection.getResponseCode();
            System.out.println("Response Code: " + responseCode);
            
            if (responseCode == 200) 
            {
                System.out.println("ok");
                BufferedReader in = new BufferedReader(new InputStreamReader(httpURLConnection.getInputStream()));
                String inputLine;
                StringBuilder response = new StringBuilder();
                
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();
                //System.out.println("Odgovor servera kao string:");
                //System.out.println(response.toString());
                Gson gson = new Gson();
                JsonArray jsonArray = JsonParser.parseString(response.toString()).getAsJsonArray();
                ArrayList<String> korisnici = new ArrayList<>();
                //System.out.println("klijent.Klijent.sendHttpRequest()");
                for (JsonElement jsonElement : jsonArray) {
                    korisnici.add(gson.toJson(jsonElement));
                }

                // Print all Korisnik
                System.out.println("Lista:");
                korisnici.forEach(korisnik ->
                {
                    System.out.println(korisnik.replace("\"", ""));
                });
            }
            
        } catch (JsonSyntaxException | IOException e) 
        {
        }
    }

    

    private static void napraviMesto() {
        System.out.println(" Pravljenje Mesto pocinje.");
        System.out.print("Unesi naziv mesta: " );
        String naziv = scanner.nextLine();
        String urlString = "http://localhost:8080/Server/resources/server/task1/" + naziv;
        sendHttpRequest(urlString, "POST");
    }

    private static void napraviKorisnik() {
        System.out.println("Pravljenje Korisnika.");
        System.out.print("Unesite ime korisnika: ");
        String ime = scanner.nextLine(); 
        System.out.print("Unesite Email adresu korisnika: ");
        String email = scanner.nextLine();    
        System.out.print("Unesite godiste korisnika: ");
        int godiste = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Unesite pol korisnika (M / Z): ");
        String pol = scanner.nextLine();
        System.out.print("Unestie mesto korisnika: ");
        String mesto = scanner.nextLine();
        String urlString = "http://localhost:8080/Server/resources/server/task2/" + ime + "/" + email + "/" + godiste + "/" + pol + "/" + mesto;
        sendHttpRequest(urlString, "POST");
    }

    private static void promeniEmail() {
        System.out.println("Promena Email-a. ");
        System.out.print("Unesite korisnicko ime: " );
        String Korisnik = scanner.nextLine();
        System.out.print("Unesite novu email adresu: " );
        String Email = scanner.nextLine();
       
        String urlString = "http://localhost:8080/Server/resources/server/task3/" + Korisnik + "/" + Email;
        sendHttpRequest(urlString, "POST");
    }

    private static void promeniMesto() {
        System.out.println("Promena mesta korisnika. ");
        System.out.print("Unesite korisnicko ime: " );
        String Korisnik = scanner.nextLine();
        System.out.print("Unesite novo mesto: " );
        String Mesto = scanner.nextLine();
        
        String urlString = "http://localhost:8080/Server/resources/server/task4/" + Korisnik + "/" + Mesto;
        sendHttpRequest(urlString, "POST");     }

    private static void dohvatiMesta() {
        String urlString = "http://localhost:8080/Server/resources/server/task19";
        sendHttpRequest(urlString, "GET");
    }

    private static void dohvatiKorisnike() {
        
        String urlString = "http://localhost:8080/Server/resources/server/task18";
        sendHttpRequest(urlString, "GET");
    }

    private static void napraviKategoriju() {
        System.out.println("Pravljenje nove Kategorije. ");
        System.out.print("Unesite naziv kategorije: " );
        String naziv = scanner.nextLine();
        String urlString = "http://localhost:8080/Server/resources/server/task5/" + naziv;
        sendHttpRequest(urlString, "POST");
    }

    private static void napraviVideo() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        System.out.println("Pravljenje novog audia. ");
        System.out.print("Unesite naziv audia: " );
        String naziv = scanner.nextLine();
        System.out.print("Unesite trajanje audia: " );
        Double trajanje = scanner.nextDouble();
        scanner.nextLine();
        System.out.print("Unesite korisnika: " );
        String korisnik = scanner.nextLine();

        System.out.print("Unesite datum postavljanja videa (format: yyyy-MM-dd HH:mm:ss): ");
        String datumString = scanner.nextLine();

        Date datumPostavljanja = null;
        try
        {
            datumPostavljanja = dateFormat.parse(datumString);
            
        } catch (ParseException ex)
        {
            System.out.println("Pogresno unet datum. Pokušajte ponovo.");
            return;
        }
        String encodedNaziv = naziv;
        String encodedDatumString = datumString;
        try
        {
            encodedNaziv = URLEncoder.encode(naziv, StandardCharsets.UTF_8.toString());
            encodedDatumString = URLEncoder.encode(datumString, StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException ex)
        {
            Logger.getLogger(Klijent.class.getName()).log(Level.SEVERE, null, ex);
        }
        String urlString = "http://localhost:8080/Server/resources/server/task6/" + encodedNaziv + "/" + trajanje + "/" + korisnik + "/" + encodedDatumString;
        sendHttpRequest(urlString, "POST");

    }

    private static void noviNazivAudio() {
        System.out.println("Promena naziva audio. ");
        System.out.print("Unesite naziv audia koji menjate: " );
        String nazivOld = scanner.nextLine();
        System.out.print("Unesite novi naziv: " );
        String nazivNew = scanner.nextLine();
        String urlString = "http://localhost:8080/Server/resources/server/task7/" + nazivOld + "/" + nazivNew;
        sendHttpRequest(urlString, "POST");
    }

    private static void dodavanjeKategorije() {
        System.out.println("Dodavanje Kategorije. ");
        System.out.print("Unesite naziv videa: " );
        String audio = scanner.nextLine();
        System.out.print("Unesite naziv kategorije: " );
        String kategorija = scanner.nextLine();
        String urlString = "http://localhost:8080/Server/resources/server/task8/" + audio + "/" + kategorija;
        sendHttpRequest(urlString, "POST");
    }

    private static void obrisiAudio() {
        System.out.println("Brisanje audia. ");
        System.out.print("Unesite naziv audia: " );
        String video = scanner.nextLine();
        System.out.print("Unesite naziv korisnika: " );
        String korisnik = scanner.nextLine();
        String urlString = "http://localhost:8080/Server/resources/server/task17/" + video + "/" + korisnik;
        sendHttpRequest(urlString, "POST");
    }

    private static void dohvatiKategorije() {
        String urlString = "http://localhost:8080/Server/resources/server/task20";
        sendHttpRequest(urlString, "GET");
    }

    private static void dohvatiAudie() {
        String urlString = "http://localhost:8080/Server/resources/server/task21";
        sendHttpRequest(urlString, "GET");
    }

    private static void dohvatiKategorijeAudia() {
        System.out.print("Unesite naziv videa: " );
        String a = scanner.nextLine();
        String urlString = "http://localhost:8080/Server/resources/server/task22/" + a;
        sendHttpRequest(urlString, "GET");
    }

    private static void napraviPaket() {
        System.out.println("Pravljenje Paketa. ");
        System.out.print("Unesite naziv paketa: " );
        String naziv = scanner.nextLine();
        System.out.print("Unesite cenu paketa: " );
        Double cena = scanner.nextDouble();
        scanner.nextLine();
        String urlString = "http://localhost:8080/Server/resources/server/task9/" + naziv + "/" + cena;
        sendHttpRequest(urlString, "POST");
    }

    private static void promeniCenu() {
        System.out.println("Promena cene. ");
        System.out.print("Unesite naziv paketa: " );
        String naziv = scanner.nextLine();
        System.out.print("Unesite novu cenu paketa: " );
        Double cena = scanner.nextDouble();
        scanner.nextLine();
        
        String urlString = "http://localhost:8080/Server/resources/server/task10/" + naziv + "/" + cena;
        sendHttpRequest(urlString, "POST");
    }

    private static void napraviPretplatu() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        System.out.println("Pravljenje pretplata. ");
        System.out.print("Unesite naziv korisnika: " );
        String korisnik = scanner.nextLine();
        System.out.print("Unesite naziv paketa: " );
        String paket = scanner.nextLine();
        
        System.out.print("Unesite cenu paketa: " );
        Double cena = scanner.nextDouble();
        scanner.nextLine();
        
        System.out.print("Unesite datum pocetka pretplate (format: yyyy-MM-dd HH:mm:ss): ");
        String datumString = scanner.nextLine();

        Date datumPostavljanja = null;
        try
        {
            datumPostavljanja = dateFormat.parse(datumString);
            
        } catch (ParseException ex)
        {
            System.out.println("Datum nije u ispravnom formatu. Pokušajte ponovo.");
            return;
        }
        String encodedDatumString = datumString;
        try
        {
            encodedDatumString = URLEncoder.encode(datumString, StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException ex)
        {
            Logger.getLogger(Klijent.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        String urlString = "http://localhost:8080/Server/resources/server/task11/" + korisnik + "/" + paket + "/" + cena + "/" + encodedDatumString;
        sendHttpRequest(urlString, "POST");
    }

    private static void napraviSlusanje() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        System.out.println("Pravljenje slusanja. ");
        System.out.print("Unesite naziv korisnika: " );
        String korisnik = scanner.nextLine();
        System.out.print("Unesite naziv audia: " );
        String audio = scanner.nextLine();

        
        System.out.print("Unesite datum pocetka gledanja (format: yyyy-MM-dd HH:mm:ss): ");
        String datumString = scanner.nextLine();

        Date datumPostavljanja = null;
        try
        {
            datumPostavljanja = dateFormat.parse(datumString);
            
        } catch (ParseException ex)
        {
            System.out.println("Datum nije u ispravnom formatu. Pokušajte ponovo.");
            return;
        }
        
        String encodedDatumString = datumString;
        
        try
        {
            encodedDatumString = URLEncoder.encode(datumString, StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException ex)
        {
            Logger.getLogger(Klijent.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        System.out.print("Unesite sekund pocetka: " );
        Integer SekundPocetka = scanner.nextInt();
        scanner.nextLine();
        
        System.out.print("Unesite sekund odslusano: " );
        Integer SekundOdslusano = scanner.nextInt();
        scanner.nextLine();
        
        String urlString = "http://localhost:8080/Server/resources/server/task12/" + korisnik + "/" + audio + "/" + encodedDatumString + "/" + SekundPocetka + "/" + SekundOdslusano;
        sendHttpRequest(urlString, "POST");
    }

    private static void napraviOcenu() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        System.out.println("Pravljenje Ocene. ");
        System.out.print("Unesite naziv korisnika: " );
        String korisnik = scanner.nextLine();
        System.out.print("Unesite naziv audia: " );
        String audio = scanner.nextLine();
        
        System.out.print("Ocena [1 - 5]): " );
        Integer ocena = scanner.nextInt();
        scanner.nextLine();
        
        System.out.print("Datum pocetka gledanja (format: yyyy-MM-dd HH:mm:ss): ");
        String datumString = scanner.nextLine();

        Date datumPostavljanja = null;
        try
        {
            datumPostavljanja = dateFormat.parse(datumString);
            
        } catch (ParseException ex)
        {
            System.out.println("Datum nije u ispravnom formatu. Pokušajte ponovo.");
            return;
        }
        
        String encodedDatumString = datumString;
        
        try
        {
            encodedDatumString = URLEncoder.encode(datumString, StandardCharsets.UTF_8.toString());
        } catch (UnsupportedEncodingException ex)
        {
            Logger.getLogger(Klijent.class.getName()).log(Level.SEVERE, null, ex);
        }
        
        String urlString = "http://localhost:8080/Server/resources/server/task14/" + korisnik + "/" + audio + "/" + ocena + "/" + encodedDatumString;
        sendHttpRequest(urlString, "POST");
    }

    private static void promeniOcenu() {
        System.out.println("Promena ocene. ");
        System.out.print("Unesite naziv korisnika: " );
        String korisnik = scanner.nextLine();
        System.out.print("Unesite naziv audia: " );
        String audio = scanner.nextLine();
        System.out.print("Nova ocena [1 - 5]: " );
        Integer ocena = scanner.nextInt();
        scanner.nextLine();
        
        String urlString = "http://localhost:8080/Server/resources/server/task15/" + korisnik + "/" + audio + "/" + ocena;
        sendHttpRequest(urlString, "POST");
    }

    private static void obrisiOcenu() {
        System.out.println("Brisanje ocene. ");
        System.out.print("Unesite naziv korisnika: " );
        String korisnik = scanner.nextLine();
        System.out.print("Unesite naziv audia: " );
        String audio = scanner.nextLine();
        
        String urlString = "http://localhost:8080/Server/resources/server/task16/" + korisnik + "/" + audio;
        sendHttpRequest(urlString, "POST");
    }

    private static void dohvatiPakete() {
        String urlString = "http://localhost:8080/Server/resources/server/task23";
        sendHttpRequest(urlString, "GET");
    }

    private static void dohvatiPretplateKorisnika() {
        System.out.print("Unesite naziv korisnika: " );
        String korisnik = scanner.nextLine();
        String urlString = "http://localhost:8080/Server/resources/server/task24/" + korisnik;
        sendHttpRequest(urlString, "GET");
    }

    private static void dohvatiSlusanja() {
        System.out.print("Unesite naziv audia: " );
        String a = scanner.nextLine();
        String urlString = "http://localhost:8080/Server/resources/server/task25/" + a;
        sendHttpRequest(urlString, "GET");
    }

    private static void dohvatiOceneAudia() {
        System.out.print("Unesite naziv audia: " );
        String a = scanner.nextLine();
        String urlString = "http://localhost:8080/Server/resources/server/task26/" + a;
        sendHttpRequest(urlString, "GET");
    }

    private static void dodajOmiljeni() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        
        System.out.println("Dodavanje omiljenog. ");
        System.out.print("Unesite naziv korisnika: " );
        String korisnik = scanner.nextLine();
        System.out.print("Unesite naziv audia: " );
        String audio = scanner.nextLine();
        String urlString = "http://localhost:8080/Server/resources/server/task13/" + korisnik + "/" + audio;
        sendHttpRequest(urlString, "POST");
    }

    private static void menu() {
        String choices =
            String.format("%-5s %-53s %-5s %-53s %-5s %-53s%n",
                          "1.", "Kreiranje grada",
                          "2.", "Kreiranje korisnika",
                          "3.", "Promena email adrese za korisnika") +
            String.format("%-5s %-53s %-5s %-53s %-5s %-53s%n",
                          "4.", "Promena mesta za korisnika",
                          "5.", "Kreiranje kategorije",
                          "6.", "Kreiranje audio snimka") +
            String.format("%-5s %-53s %-5s %-53s %-5s %-53s%n",
                          "7.", "Promena naziva audio snimka",
                          "8.", "Dodavanje kategorije audio snimku",
                          "9.", "Kreiranje paketa") +
            String.format("%-5s %-53s %-5s %-53s %-5s %-53s%n",
                          "10.", "Promena mesečne cene za paket",
                          "11.", "Kreiranje pretplate korisnika na paket",
                          "12.", "Kreiranje slušanja audio snimka od strane korisnika") +
            String.format("%-5s %-53s %-5s %-53s %-5s %-53s%n",
                          "13.", "Dodaj omiljeni audio",
                          "14.", "Kreiranje ocene korisnika za audio snimak",
                          "15.", "Menjanje ocene korisnika za audio snimak") +
            String.format("%-5s %-53s %-5s %-53s %-5s %-53s%n",
                          "16.", "Brisanje ocene korisnika za audio snimak",
                          "17.", "Brisanje audio snimka od strane korisnika koji ga je kreirao",
                          "18.", "Dohvatanje svih mesta") +
            String.format("%-5s %-53s %-5s %-53s %-5s %-53s%n",
                          "19.", "Dohvatanje svih korisnika",
                          "20.", "Dohvatanje svih kategorija",
                          "21.", "Dohvatanje svih audio snimaka") +
            String.format("%-5s %-53s %-5s %-53s %-5s %-53s%n",
                          "22.", "Dohvatanje kategorija za određeni audio snimak",
                          "23.", "Dohvatanje svih paketa",
                          "24.", "Dohvatanje svih pretplata za korisnika") +
            String.format("%-5s %-53s %-5s %-53s %-5s %-53s%n",
                          "25.", "Dohvatanje svih slušanja za audio snimak",
                          "26.", "Dohvatanje svih ocena za audio snimak",
                          "27.", "Dohvati omiljene audio snimke korisnika");

        System.out.println("Izaberi opciju:");
        System.out.println(choices);
    }

    private static void dohvatiOmiljene() {
        System.out.print("Unesite naziv korisnika: " );
        String korisnik = scanner.nextLine();
        String urlString = "http://localhost:8080/Server/resources/server/task27/" + korisnik;
        sendHttpRequest(urlString, "GET");
    }

}
