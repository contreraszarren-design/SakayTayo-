package sakaytayo;

import com.sun.net.httpserver.HttpServer;
import java.io.File;
import java.io.IOException;
import java.net.InetSocketAddress;
import sakaytayo.repo.AccountRepository;
import sakaytayo.repo.ReservationRepository;
import sakaytayo.repo.RideRepository;
import sakaytayo.service.AccountService;
import sakaytayo.service.RideService;
import sakaytayo.service.ReservationService;
import sakaytayo.web.*;

/** Starts SakayTayo!: builds the objects, connects them, and starts the web server. */
public class Main {
    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;

        // repositories (talk to the database)
        AccountRepository accounts = new AccountRepository();
        RideRepository rideRepo = new RideRepository();
        ReservationRepository reservationRepo = new ReservationRepository();

        // services (the rules)
        AccountService accountService = new AccountService(accounts);
        RideService rideService = new RideService(rideRepo, reservationRepo);
        ReservationService reservationService = new ReservationService(reservationRepo, rideService);

        // handlers (the web endpoints)
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/api/auth", new AuthHandler(accounts, accountService));
        server.createContext("/api/account", new AccountHandler(accounts, accountService, rideService));
        server.createContext("/api/rides", new RideHandler(accounts, rideService));
        server.createContext("/api/reservations", new ReservationHandler(accounts, reservationService));
        server.createContext("/api/test", new TestHandler(accounts, rideService, reservationRepo));
        server.createContext("/", new StaticHandler(new File("frontend")));
        server.start();

        System.out.println("SakayTayo! is running. Open http://localhost:" + port + " in your browser.");
        System.out.println("Press Ctrl+C to stop.");
    }
}
